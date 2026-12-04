package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    Optional<Matricula> findByAlunoIdAndDisciplinaId(String alunoId, String disciplinaId);

    List<Matricula> findByAlunoIdOrderByDataMatriculaDesc(String alunoId);

    List<Matricula> findByAlunoIdAndCurriculoIdOrderByDataMatriculaDesc(String alunoId, String curriculoId);

    long countByAlunoIdAndCurriculoIdAndTipoAndStatus(String alunoId, String curriculoId, TipoMatricula tipo,
            StatusMatricula status);

    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    long countByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    boolean existsByAlunoIdAndStatus(String alunoId, StatusMatricula status);

    boolean existsByDisciplinaId(String disciplinaId);

    void deleteByAlunoId(String alunoId);

    void deleteByDisciplinaId(String disciplinaId);
}
