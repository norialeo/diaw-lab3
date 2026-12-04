package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.MatriculaDtos.MatriculaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

/**
 * Matrícula e cancelamento de matrícula pelo aluno, dentro do período de matrículas.
 */
@Service
public class MatriculaService {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoRepository curriculoRepository;
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final SistemaCobranca sistemaCobranca;
    private final Clock clock;

    public MatriculaService(MatriculaRepository matriculaRepository, DisciplinaRepository disciplinaRepository,
            CurriculoRepository curriculoRepository, AlunoRepository alunoRepository,
            ProfessorRepository professorRepository, SistemaCobranca sistemaCobranca, Clock clock) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.sistemaCobranca = sistemaCobranca;
        this.clock = clock;
    }

    public MatriculaResponse matricular(String alunoId, String disciplinaId, TipoMatricula tipo) {
        if (!alunoRepository.existsById(alunoId)) {
            throw new RecursoNaoEncontradoException("Aluno não encontrado.");
        }
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada."));
        Curriculo curriculo = curriculo(disciplina.getCurriculoId());
        garantirPeriodoAberto(curriculo);
        if (disciplina.getStatus() != StatusDisciplina.ABERTA) {
            throw new RegraNegocioException("A disciplina " + disciplina.getNome() + " não está aberta para matrículas.");
        }

        Optional<Matricula> existente = matriculaRepository.findByAlunoIdAndDisciplinaId(alunoId, disciplinaId);
        if (existente.isPresent() && existente.get().isAtiva()) {
            throw new RegraNegocioException("Você já está matriculado em " + disciplina.getNome() + ".");
        }
        long matriculasDoTipo = matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatus(alunoId,
                curriculo.getId(), tipo, StatusMatricula.ATIVA);
        if (matriculasDoTipo >= tipo.getLimite()) {
            throw new RegraNegocioException("Limite atingido: no máximo " + tipo.getLimite() + " disciplinas "
                    + tipo.getDescricao() + " por semestre.");
        }
        if (!disciplinaRepository.reservarVaga(disciplinaId)) {
            throw new RegraNegocioException("As inscrições para " + disciplina.getNome()
                    + " estão encerradas: a disciplina atingiu o máximo de " + Disciplina.MAX_ALUNOS + " alunos.");
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        Matricula matricula;
        try {
            matricula = existente.map(m -> {
                m.reativar(tipo, agora);
                return m;
            }).orElseGet(() -> new Matricula(alunoId, disciplinaId, curriculo.getId(), tipo, agora));
            matricula = matriculaRepository.save(matricula);
        } catch (RuntimeException erro) {
            disciplinaRepository.liberarVaga(disciplinaId);
            throw erro;
        }
        sistemaCobranca.notificarMatricula(matricula, disciplina, curriculo.getSemestre());
        return paraResposta(List.of(matricula)).getFirst();
    }

    public MatriculaResponse cancelar(String alunoId, String matriculaId) {
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .filter(m -> m.getAlunoId().equals(alunoId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada."));
        if (!matricula.isAtiva()) {
            throw new RegraNegocioException("Esta matrícula já está cancelada.");
        }
        Curriculo curriculo = curriculo(matricula.getCurriculoId());
        garantirPeriodoAberto(curriculo);
        Disciplina disciplina = disciplinaRepository.findById(matricula.getDisciplinaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada."));

        matricula.cancelar(LocalDateTime.now(clock));
        matriculaRepository.save(matricula);
        disciplinaRepository.liberarVaga(disciplina.getId());
        sistemaCobranca.notificarCancelamento(matricula, disciplina, curriculo.getSemestre());
        return paraResposta(List.of(matricula)).getFirst();
    }

    /** Matrículas do aluno (de um semestre, se {@code curriculoId} for informado). */
    public List<MatriculaResponse> listarDoAluno(String alunoId, String curriculoId) {
        List<Matricula> matriculas = curriculoId == null || curriculoId.isBlank()
                ? matriculaRepository.findByAlunoIdOrderByDataMatriculaDesc(alunoId)
                : matriculaRepository.findByAlunoIdAndCurriculoIdOrderByDataMatriculaDesc(alunoId, curriculoId);
        return paraResposta(matriculas);
    }

    private Curriculo curriculo(String curriculoId) {
        return curriculoRepository.findById(curriculoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Currículo não encontrado."));
    }

    private void garantirPeriodoAberto(Curriculo curriculo) {
        if (curriculo.periodoMatriculaAberto(LocalDate.now(clock))) {
            return;
        }
        if (curriculo.isMatriculasEncerradas()) {
            throw new RegraNegocioException("As matrículas do semestre " + curriculo.getSemestre() + " já foram encerradas.");
        }
        PeriodoMatricula periodo = curriculo.getPeriodoMatricula();
        throw new RegraNegocioException("Fora do período de matrículas do semestre " + curriculo.getSemestre()
                + " (" + DATA.format(periodo.getDataInicio()) + " a " + DATA.format(periodo.getDataFim()) + ").");
    }

    private List<MatriculaResponse> paraResposta(List<Matricula> matriculas) {
        Set<String> disciplinaIds = new HashSet<>();
        Set<String> curriculoIds = new HashSet<>();
        matriculas.forEach(m -> {
            disciplinaIds.add(m.getDisciplinaId());
            curriculoIds.add(m.getCurriculoId());
        });
        Map<String, Disciplina> disciplinas = new HashMap<>();
        disciplinaRepository.findAllById(disciplinaIds).forEach(d -> disciplinas.put(d.getId(), d));
        Map<String, String> semestres = new HashMap<>();
        curriculoRepository.findAllById(curriculoIds).forEach(c -> semestres.put(c.getId(), c.getSemestre()));
        Set<String> professorIds = new HashSet<>();
        disciplinas.values().forEach(d -> professorIds.add(d.getProfessorId()));
        Map<String, String> professores = new HashMap<>();
        professorRepository.findAllById(professorIds).forEach(p -> professores.put(p.getId(), p.getNome()));

        return matriculas.stream().map(m -> {
            Disciplina d = disciplinas.get(m.getDisciplinaId());
            return new MatriculaResponse(m.getId(), m.getDisciplinaId(),
                    d == null ? null : d.getCodigo(),
                    d == null ? null : d.getNome(),
                    d == null ? null : professores.get(d.getProfessorId()),
                    m.getCurriculoId(), semestres.get(m.getCurriculoId()), m.getTipo(), m.getStatus(),
                    d == null ? null : d.getStatus(),
                    d == null ? null : d.getValor(),
                    m.getDataMatricula(), m.getDataCancelamento());
        }).toList();
    }
}
