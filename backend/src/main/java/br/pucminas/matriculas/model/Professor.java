package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Professor responsável por disciplinas. Consulta os alunos matriculados em cada uma delas.
 */
@Document(collection = "professores")
public class Professor extends Usuario {

    public Professor() {
    }

    public Professor(String nome, String login, String senha) {
        super(nome, login, senha);
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.PROFESSOR;
    }
}
