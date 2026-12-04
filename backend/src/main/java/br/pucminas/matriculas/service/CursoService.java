package br.pucminas.matriculas.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CursoDtos.CursoRequest;
import br.pucminas.matriculas.dto.CursoDtos.CursoResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AlunoRepository alunoRepository;

    public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository,
            AlunoRepository alunoRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.alunoRepository = alunoRepository;
    }

    public List<CursoResponse> listar() {
        Map<String, List<Disciplina>> porCurso = disciplinaRepository.findAll().stream()
                .collect(Collectors.groupingBy(Disciplina::getCursoId));
        return cursoRepository.findAll(Sort.by("nome")).stream()
                .map(curso -> CursoResponse.de(curso, nomesDisciplinas(porCurso.getOrDefault(curso.getId(), List.of()))))
                .toList();
    }

    public CursoResponse buscar(String id) {
        Curso curso = buscarEntidade(id);
        return CursoResponse.de(curso, nomesDisciplinas(disciplinaRepository.findByCursoIdOrderByNomeAsc(id)));
    }

    public CursoResponse criar(CursoRequest requisicao) {
        String nome = requisicao.nome().trim();
        garantirNomeDisponivel(nome, null);
        Curso curso = cursoRepository.save(new Curso(nome, requisicao.creditos()));
        return CursoResponse.de(curso, List.of());
    }

    public CursoResponse atualizar(String id, CursoRequest requisicao) {
        Curso curso = buscarEntidade(id);
        String nome = requisicao.nome().trim();
        garantirNomeDisponivel(nome, id);
        curso.setNome(nome);
        curso.setCreditos(requisicao.creditos());
        cursoRepository.save(curso);
        return buscar(id);
    }

    public void excluir(String id) {
        Curso curso = buscarEntidade(id);
        if (disciplinaRepository.existsByCursoId(id)) {
            throw new RegraNegocioException("O curso \"" + curso.getNome() + "\" possui disciplinas e não pode ser excluído.");
        }
        if (alunoRepository.existsByCursoId(id)) {
            throw new RegraNegocioException("O curso \"" + curso.getNome() + "\" possui alunos e não pode ser excluído.");
        }
        cursoRepository.delete(curso);
    }

    public Curso buscarEntidade(String id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado."));
    }

    private void garantirNomeDisponivel(String nome, String idAtual) {
        cursoRepository.findByNomeIgnoreCase(nome)
                .filter(existente -> !existente.getId().equals(idAtual))
                .ifPresent(existente -> {
                    throw new RegraNegocioException("Já existe um curso com o nome \"" + nome + "\".");
                });
    }

    /** Disciplinas que constituem o curso, sem repetir as que são ofertadas em vários semestres. */
    private static List<String> nomesDisciplinas(List<Disciplina> disciplinas) {
        return disciplinas.stream()
                .map(d -> d.getCodigo() + " – " + d.getNome())
                .distinct()
                .sorted()
                .toList();
    }
}
