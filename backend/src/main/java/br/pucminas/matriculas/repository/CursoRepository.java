package br.pucminas.matriculas.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Curso;

public interface CursoRepository extends MongoRepository<Curso, String> {

    Optional<Curso> findByNomeIgnoreCase(String nome);
}
