package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "alunos")
public class Aluno extends Usuario {

    private String matricula;
    private Curso curso;

    public Matricula matricular(Disciplina disciplina, TipoMatricula tipo) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void cancelarMatricula(Matricula matricula) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getMatricula() { return matricula; }
    public Curso getCurso() { return curso; }
}
