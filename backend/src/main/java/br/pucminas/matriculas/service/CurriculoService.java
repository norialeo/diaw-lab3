package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CurriculoDtos.CurriculoRequest;
import br.pucminas.matriculas.dto.CurriculoDtos.CurriculoResponse;
import br.pucminas.matriculas.dto.CurriculoDtos.EncerramentoResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;

/**
 * Currículo semestral e período de matrículas, incluindo o encerramento do período,
 * que define quais disciplinas ficam ativas e quais são canceladas.
 */
@Service
public class CurriculoService {

    private static final Logger log = LoggerFactory.getLogger(CurriculoService.class);

    private final CurriculoRepository curriculoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final SistemaCobranca sistemaCobranca;
    private final Clock clock;

    public CurriculoService(CurriculoRepository curriculoRepository, DisciplinaRepository disciplinaRepository,
            MatriculaRepository matriculaRepository, SistemaCobranca sistemaCobranca, Clock clock) {
        this.curriculoRepository = curriculoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.sistemaCobranca = sistemaCobranca;
        this.clock = clock;
    }

    public List<CurriculoResponse> listar() {
        return curriculoRepository.findAllByOrderBySemestreDesc().stream().map(this::paraResposta).toList();
    }

    public CurriculoResponse buscar(String id) {
        return paraResposta(buscarEntidade(id));
    }

    public CurriculoResponse gerarCurriculo(CurriculoRequest requisicao) {
        garantirSemestreDisponivel(requisicao.semestre(), null);
        Curriculo origem = null;
        if (requisicao.copiarDisciplinasDe() != null && !requisicao.copiarDisciplinasDe().isBlank()) {
            origem = buscarEntidade(requisicao.copiarDisciplinasDe());
        }
        Curriculo curriculo = curriculoRepository.save(new Curriculo(requisicao.semestre(), periodo(requisicao)));
        if (origem != null) {
            List<Disciplina> copias = disciplinaRepository.findByCurriculoIdOrderByCodigoAsc(origem.getId()).stream()
                    .map(d -> new Disciplina(d.getCodigo(), d.getNome(), d.getValor(), d.getCursoId(),
                            d.getProfessorId(), curriculo.getId()))
                    .toList();
            disciplinaRepository.saveAll(copias);
        }
        return paraResposta(curriculo);
    }

    public CurriculoResponse atualizar(String id, CurriculoRequest requisicao) {
        Curriculo curriculo = buscarEntidade(id);
        garantirNaoEncerrado(curriculo);
        garantirSemestreDisponivel(requisicao.semestre(), id);
        curriculo.setSemestre(requisicao.semestre());
        curriculo.setPeriodoMatricula(periodo(requisicao));
        return paraResposta(curriculoRepository.save(curriculo));
    }

    public void excluir(String id) {
        Curriculo curriculo = buscarEntidade(id);
        if (disciplinaRepository.existsByCurriculoId(id)) {
            throw new RegraNegocioException("O currículo " + curriculo.getSemestre() + " possui disciplinas e não pode ser excluído.");
        }
        curriculoRepository.delete(curriculo);
    }

    /**
     * Encerra o período de matrículas: disciplinas com pelo menos 3 alunos ficam ativas; as demais
     * são canceladas, suas matrículas são canceladas e o sistema de cobranças é notificado (estorno).
     */
    public EncerramentoResponse encerrarPeriodoMatriculas(String curriculoId) {
        Curriculo curriculo = buscarEntidade(curriculoId);
        garantirNaoEncerrado(curriculo);
        LocalDateTime agora = LocalDateTime.now(clock);
        int ativas = 0;
        int canceladas = 0;
        int matriculasCanceladas = 0;
        for (Disciplina disciplina : disciplinaRepository.findByCurriculoIdOrderByCodigoAsc(curriculoId)) {
            List<Matricula> matriculas = matriculaRepository.findByDisciplinaIdAndStatus(disciplina.getId(), StatusMatricula.ATIVA);
            disciplina.encerrarPeriodoMatriculas(matriculas.size());
            disciplinaRepository.save(disciplina);
            if (disciplina.getStatus() == StatusDisciplina.ATIVA) {
                ativas++;
                continue;
            }
            canceladas++;
            for (Matricula matricula : matriculas) {
                matricula.cancelar(agora);
                matriculaRepository.save(matricula);
                sistemaCobranca.notificarCancelamento(matricula, disciplina, curriculo.getSemestre());
                matriculasCanceladas++;
            }
        }
        curriculo.encerrarMatriculas();
        curriculoRepository.save(curriculo);
        log.info("Matrículas do semestre {} encerradas: {} disciplina(s) ativa(s), {} cancelada(s).",
                curriculo.getSemestre(), ativas, canceladas);
        return new EncerramentoResponse(curriculo.getSemestre(), ativas, canceladas, matriculasCanceladas);
    }

    /** Encerra automaticamente os períodos de matrícula cuja data final já passou. */
    public List<EncerramentoResponse> encerrarPeriodosVencidos() {
        LocalDate hoje = LocalDate.now(clock);
        return curriculoRepository.findByMatriculasEncerradasFalse().stream()
                .filter(curriculo -> curriculo.prazoMatriculaEsgotado(hoje))
                .map(curriculo -> encerrarPeriodoMatriculas(curriculo.getId()))
                .toList();
    }

    public Curriculo buscarEntidade(String id) {
        return curriculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Currículo não encontrado."));
    }

    private CurriculoResponse paraResposta(Curriculo curriculo) {
        LocalDate hoje = LocalDate.now(clock);
        PeriodoMatricula periodo = curriculo.getPeriodoMatricula();
        String situacao;
        if (curriculo.isMatriculasEncerradas()) {
            situacao = "Matrículas encerradas";
        } else if (curriculo.periodoMatriculaAberto(hoje)) {
            situacao = "Matrículas abertas";
        } else if (hoje.isBefore(periodo.getDataInicio())) {
            situacao = "Aguardando período de matrículas";
        } else {
            situacao = "Prazo esgotado (aguardando encerramento)";
        }
        return new CurriculoResponse(curriculo.getId(), curriculo.getSemestre(), periodo.getDataInicio(),
                periodo.getDataFim(), curriculo.isMatriculasEncerradas(), curriculo.periodoMatriculaAberto(hoje),
                situacao, disciplinaRepository.countByCurriculoId(curriculo.getId()));
    }

    private static PeriodoMatricula periodo(CurriculoRequest requisicao) {
        if (requisicao.dataInicioMatricula().isAfter(requisicao.dataFimMatricula())) {
            throw new RegraNegocioException("A data de início das matrículas deve ser anterior ou igual à data de fim.");
        }
        return new PeriodoMatricula(requisicao.dataInicioMatricula(), requisicao.dataFimMatricula());
    }

    private void garantirSemestreDisponivel(String semestre, String idAtual) {
        curriculoRepository.findBySemestre(semestre)
                .filter(existente -> !existente.getId().equals(idAtual))
                .ifPresent(existente -> {
                    throw new RegraNegocioException("Já existe um currículo para o semestre " + semestre + ".");
                });
    }

    private static void garantirNaoEncerrado(Curriculo curriculo) {
        if (curriculo.isMatriculasEncerradas()) {
            throw new RegraNegocioException("As matrículas do semestre " + curriculo.getSemestre() + " já foram encerradas.");
        }
    }
}
