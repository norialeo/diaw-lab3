package br.pucminas.matriculas.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "professores")
public class Professor extends Usuario {

    private List<Disciplina> disciplinas = new ArrayList<>();

    public List<Aluno> consultarAlunosMatriculados(Disciplina disciplina) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public List<Disciplina> getDisciplinas() { return disciplinas; }
}
