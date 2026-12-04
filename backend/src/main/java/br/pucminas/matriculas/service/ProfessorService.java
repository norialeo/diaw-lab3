package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.DisciplinaDtos.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.DisciplinaDtos.DisciplinaResponse;
import br.pucminas.matriculas.dto.UsuarioDtos.ProfessorRequest;
import br.pucminas.matriculas.dto.UsuarioDtos.ProfessorResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final DisciplinaService disciplinaService;
    private final UsuarioService usuarioService;

    public ProfessorService(ProfessorRepository professorRepository, DisciplinaRepository disciplinaRepository,
            DisciplinaService disciplinaService, UsuarioService usuarioService) {
        this.professorRepository = professorRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.disciplinaService = disciplinaService;
        this.usuarioService = usuarioService;
    }

    public List<ProfessorResponse> listar() {
        return professorRepository.findAll(Sort.by("nome")).stream().map(ProfessorResponse::de).toList();
    }

    public ProfessorResponse criar(ProfessorRequest requisicao) {
        String login = UsuarioService.normalizarLogin(requisicao.login());
        usuarioService.garantirLoginDisponivel(login, null);
        Professor professor = new Professor(requisicao.nome().trim(), login, null);
        usuarioService.definirSenha(professor, requisicao.senha(), true);
        return ProfessorResponse.de(professorRepository.save(professor));
    }

    public ProfessorResponse atualizar(String id, ProfessorRequest requisicao) {
        Professor professor = buscarEntidade(id);
        String login = UsuarioService.normalizarLogin(requisicao.login());
        usuarioService.garantirLoginDisponivel(login, id);
        professor.setNome(requisicao.nome().trim());
        professor.setLogin(login);
        usuarioService.definirSenha(professor, requisicao.senha(), false);
        return ProfessorResponse.de(professorRepository.save(professor));
    }

    public void excluir(String id) {
        Professor professor = buscarEntidade(id);
        if (disciplinaRepository.existsByProfessorId(id)) {
            throw new RegraNegocioException("O professor " + professor.getNome() + " está vinculado a disciplinas e não pode ser excluído.");
        }
        professorRepository.delete(professor);
    }

    /** Disciplinas em que o professor é o responsável (todos os semestres). */
    public List<DisciplinaResponse> listarDisciplinas(String professorId) {
        return disciplinaService.paraResposta(disciplinaRepository.findByProfessorIdOrderByNomeAsc(professorId));
    }

    /** Alunos matriculados em uma disciplina do professor. */
    public List<AlunoMatriculadoResponse> listarAlunosMatriculados(String professorId, String disciplinaId) {
        Disciplina disciplina = disciplinaService.buscarEntidade(disciplinaId);
        if (!professorId.equals(disciplina.getProfessorId())) {
            throw new RecursoNaoEncontradoException("Disciplina não encontrada entre as suas disciplinas.");
        }
        return disciplinaService.listarAlunosMatriculados(disciplinaId);
    }

    public Professor buscarEntidade(String id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado."));
    }
}
