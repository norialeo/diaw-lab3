package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Disciplina;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String>, DisciplinaRepositoryCustom {

    List<Disciplina> findByCurriculoIdOrderByCodigoAsc(String curriculoId);

    List<Disciplina> findByProfessorIdOrderByNomeAsc(String professorId);

    List<Disciplina> findByCursoIdOrderByNomeAsc(String cursoId);

    Optional<Disciplina> findByCurriculoIdAndCodigo(String curriculoId, String codigo);

    boolean existsByCursoId(String cursoId);

    boolean existsByProfessorId(String professorId);

    boolean existsByCurriculoId(String curriculoId);

    long countByCurriculoId(String curriculoId);
}
