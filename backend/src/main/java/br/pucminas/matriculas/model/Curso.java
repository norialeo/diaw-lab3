package br.pucminas.matriculas.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Curso da universidade: tem nome, número de créditos e é constituído por diversas disciplinas.
 */
@Document(collection = "cursos")
public class Curso {

    @Id
    private String id;
    private String nome;
    private int creditos;
    private List<Disciplina> disciplinas = new ArrayList<>();

    public void adicionarDisciplina(Disciplina disciplina) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public int getCreditos() { return creditos; }
    public List<Disciplina> getDisciplinas() { return disciplinas; }
}
