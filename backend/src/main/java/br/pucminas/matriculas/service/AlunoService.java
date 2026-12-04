package br.pucminas.matriculas.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.UsuarioDtos.AlunoRequest;
import br.pucminas.matriculas.dto.UsuarioDtos.AlunoResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final UsuarioService usuarioService;

    public AlunoService(AlunoRepository alunoRepository, CursoRepository cursoRepository,
            MatriculaRepository matriculaRepository, UsuarioService usuarioService) {
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
        this.matriculaRepository = matriculaRepository;
        this.usuarioService = usuarioService;
    }

    public List<AlunoResponse> listar() {
        Map<String, String> cursos = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome));
        return alunoRepository.findAll(Sort.by("nome")).stream()
                .map(aluno -> AlunoResponse.de(aluno, cursos.get(aluno.getCursoId())))
                .toList();
    }

    public AlunoResponse criar(AlunoRequest requisicao) {
        String login = UsuarioService.normalizarLogin(requisicao.login());
        String matricula = requisicao.matricula().trim();
        Curso curso = buscarCurso(requisicao.cursoId());
        usuarioService.garantirLoginDisponivel(login, null);
        garantirMatriculaDisponivel(matricula, null);
        Aluno aluno = new Aluno(requisicao.nome().trim(), login, null, matricula, curso.getId());
        usuarioService.definirSenha(aluno, requisicao.senha(), true);
        return AlunoResponse.de(alunoRepository.save(aluno), curso.getNome());
    }

    public AlunoResponse atualizar(String id, AlunoRequest requisicao) {
        Aluno aluno = buscarEntidade(id);
        String login = UsuarioService.normalizarLogin(requisicao.login());
        String matricula = requisicao.matricula().trim();
        Curso curso = buscarCurso(requisicao.cursoId());
        usuarioService.garantirLoginDisponivel(login, id);
        garantirMatriculaDisponivel(matricula, id);
        aluno.setNome(requisicao.nome().trim());
        aluno.setLogin(login);
        aluno.setMatricula(matricula);
        aluno.setCursoId(curso.getId());
        usuarioService.definirSenha(aluno, requisicao.senha(), false);
        return AlunoResponse.de(alunoRepository.save(aluno), curso.getNome());
    }

    public void excluir(String id) {
        Aluno aluno = buscarEntidade(id);
        if (matriculaRepository.existsByAlunoIdAndStatus(id, StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("O aluno " + aluno.getNome() + " possui matrículas ativas e não pode ser excluído.");
        }
        matriculaRepository.deleteByAlunoId(id);
        alunoRepository.delete(aluno);
    }

    public Aluno buscarEntidade(String id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
    }

    private Curso buscarCurso(String cursoId) {
        return cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RegraNegocioException("Curso informado não existe."));
    }

    private void garantirMatriculaDisponivel(String matricula, String idAtual) {
        alunoRepository.findByMatricula(matricula)
                .filter(existente -> !existente.getId().equals(idAtual))
                .ifPresent(existente -> {
                    throw new RegraNegocioException("Já existe um aluno com o número de matrícula " + matricula + ".");
                });
    }
}
