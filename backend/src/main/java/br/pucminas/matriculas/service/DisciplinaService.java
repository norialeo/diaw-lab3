package br.pucminas.matriculas.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.DisciplinaDtos.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.DisciplinaDtos.DisciplinaRequest;
import br.pucminas.matriculas.dto.DisciplinaDtos.DisciplinaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final CursoRepository cursoRepository;
    private final ProfessorRepository professorRepository;
    private final CurriculoRepository curriculoRepository;
    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository, CursoRepository cursoRepository,
            ProfessorRepository professorRepository, CurriculoRepository curriculoRepository,
            MatriculaRepository matriculaRepository, AlunoRepository alunoRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.cursoRepository = cursoRepository;
        this.professorRepository = professorRepository;
        this.curriculoRepository = curriculoRepository;
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
    }

    public List<DisciplinaResponse> listarPorCurriculo(String curriculoId) {
        return paraResposta(disciplinaRepository.findByCurriculoIdOrderByCodigoAsc(curriculoId));
    }

    public DisciplinaResponse buscar(String id) {
        return paraResposta(List.of(buscarEntidade(id))).getFirst();
    }

    public DisciplinaResponse criar(DisciplinaRequest requisicao) {
        Curriculo curriculo = curriculoEditavel(requisicao.curriculoId());
        validarCursoEProfessor(requisicao);
        String codigo = normalizarCodigo(requisicao.codigo());
        garantirCodigoDisponivel(curriculo.getId(), codigo, null);
        Disciplina disciplina = new Disciplina(codigo, requisicao.nome().trim(), requisicao.valor(),
                requisicao.cursoId(), requisicao.professorId(), curriculo.getId());
        return buscar(disciplinaRepository.save(disciplina).getId());
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest requisicao) {
        Disciplina disciplina = buscarEntidade(id);
        curriculoEditavel(disciplina.getCurriculoId());
        if (!disciplina.getCurriculoId().equals(requisicao.curriculoId())) {
            if (disciplina.getTotalMatriculados() > 0) {
                throw new RegraNegocioException("A disciplina já tem alunos matriculados e não pode mudar de currículo.");
            }
            curriculoEditavel(requisicao.curriculoId());
        }
        validarCursoEProfessor(requisicao);
        String codigo = normalizarCodigo(requisicao.codigo());
        garantirCodigoDisponivel(requisicao.curriculoId(), codigo, id);
        disciplina.setCodigo(codigo);
        disciplina.setNome(requisicao.nome().trim());
        disciplina.setValor(requisicao.valor());
        disciplina.setCursoId(requisicao.cursoId());
        disciplina.setProfessorId(requisicao.professorId());
        disciplina.setCurriculoId(requisicao.curriculoId());
        disciplinaRepository.save(disciplina);
        return buscar(id);
    }

    public void excluir(String id) {
        Disciplina disciplina = buscarEntidade(id);
        curriculoEditavel(disciplina.getCurriculoId());
        if (matriculaRepository.countByDisciplinaIdAndStatus(id, StatusMatricula.ATIVA) > 0) {
            throw new RegraNegocioException("A disciplina " + disciplina.getNome() + " possui matrículas ativas e não pode ser excluída.");
        }
        matriculaRepository.deleteByDisciplinaId(id);
        disciplinaRepository.delete(disciplina);
    }

    /** Alunos com matrícula ativa na disciplina, em ordem alfabética. */
    public List<AlunoMatriculadoResponse> listarAlunosMatriculados(String disciplinaId) {
        List<Matricula> matriculas = matriculaRepository.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
        Map<String, Aluno> alunos = porId(alunoRepository.findAllById(matriculas.stream().map(Matricula::getAlunoId).toList()), Aluno::getId);
        Map<String, Curso> cursos = porId(cursoRepository.findAll(), Curso::getId);
        return matriculas.stream()
                .filter(m -> alunos.containsKey(m.getAlunoId()))
                .map(m -> {
                    Aluno aluno = alunos.get(m.getAlunoId());
                    Curso curso = cursos.get(aluno.getCursoId());
                    return new AlunoMatriculadoResponse(aluno.getId(), aluno.getNome(), aluno.getMatricula(),
                            curso == null ? null : curso.getNome(), m.getTipo(), m.getDataMatricula());
                })
                .sorted(Comparator.comparing(AlunoMatriculadoResponse::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Disciplina buscarEntidade(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada."));
    }

    /** Monta as respostas resolvendo os nomes de curso, professor e semestre com poucas consultas. */
    public List<DisciplinaResponse> paraResposta(List<Disciplina> disciplinas) {
        Set<String> cursoIds = new HashSet<>();
        Set<String> professorIds = new HashSet<>();
        Set<String> curriculoIds = new HashSet<>();
        disciplinas.forEach(d -> {
            cursoIds.add(d.getCursoId());
            professorIds.add(d.getProfessorId());
            curriculoIds.add(d.getCurriculoId());
        });
        Map<String, Curso> cursos = porId(cursoRepository.findAllById(cursoIds), Curso::getId);
        Map<String, Professor> professores = porId(professorRepository.findAllById(professorIds), Professor::getId);
        Map<String, Curriculo> curriculos = porId(curriculoRepository.findAllById(curriculoIds), Curriculo::getId);
        return disciplinas.stream().map(d -> DisciplinaResponse.de(d,
                nome(cursos.get(d.getCursoId()), Curso::getNome),
                nome(professores.get(d.getProfessorId()), Professor::getNome),
                nome(curriculos.get(d.getCurriculoId()), Curriculo::getSemestre)))
                .toList();
    }

    private Curriculo curriculoEditavel(String curriculoId) {
        Curriculo curriculo = curriculoRepository.findById(curriculoId)
                .orElseThrow(() -> new RegraNegocioException("Currículo informado não existe."));
        if (curriculo.isMatriculasEncerradas()) {
            throw new RegraNegocioException("As matrículas do semestre " + curriculo.getSemestre()
                    + " já foram encerradas; as disciplinas desse currículo não podem ser alteradas.");
        }
        return curriculo;
    }

    private void validarCursoEProfessor(DisciplinaRequest requisicao) {
        if (!cursoRepository.existsById(requisicao.cursoId())) {
            throw new RegraNegocioException("Curso informado não existe.");
        }
        if (!professorRepository.existsById(requisicao.professorId())) {
            throw new RegraNegocioException("Professor informado não existe.");
        }
    }

    private void garantirCodigoDisponivel(String curriculoId, String codigo, String idAtual) {
        disciplinaRepository.findByCurriculoIdAndCodigo(curriculoId, codigo)
                .filter(existente -> !existente.getId().equals(idAtual))
                .ifPresent(existente -> {
                    throw new RegraNegocioException("Já existe a disciplina " + codigo + " neste currículo.");
                });
    }

    private static String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase(Locale.ROOT);
    }

    private static <T> Map<String, T> porId(Iterable<T> itens, Function<T, String> id) {
        Map<String, T> mapa = new HashMap<>();
        itens.forEach(item -> mapa.put(id.apply(item), item));
        return mapa;
    }

    private static <T> String nome(T entidade, Function<T, String> nome) {
        return entidade == null ? null : nome.apply(entidade);
    }
}
