package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Aluno de um curso. Pode se matricular em até 4 disciplinas obrigatórias (1ª opção)
 * e 2 optativas (alternativas) por semestre.
 */
@Document(collection = "alunos")
public class Aluno extends Usuario {

    /** Número de matrícula do aluno na universidade. */
    @Indexed(unique = true)
    private String matricula;
    @Indexed
    private String cursoId;

    public Aluno() {
    }

    public Aluno(String nome, String login, String senha, String matricula, String cursoId) {
        super(nome, login, senha);
        this.matricula = matricula;
        this.cursoId = cursoId;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.ALUNO;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }
}
