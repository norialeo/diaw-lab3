package br.pucminas.matriculas.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Currículo gerado pela secretaria para um semestre. Define o período de matrículas;
 * as disciplinas ofertadas guardam o id do currículo.
 */
@Document(collection = "curriculos")
public class Curriculo {

    @Id
    private String id;
    /** Semestre no formato AAAA/1 ou AAAA/2. */
    @Indexed(unique = true)
    private String semestre;
    private PeriodoMatricula periodoMatricula;
    private boolean matriculasEncerradas;

    public Curriculo() {
    }

    public Curriculo(String semestre, PeriodoMatricula periodoMatricula) {
        this.semestre = semestre;
        this.periodoMatricula = periodoMatricula;
    }

    /** Alunos podem se matricular e cancelar matrículas. */
    public boolean periodoMatriculaAberto(LocalDate hoje) {
        return !matriculasEncerradas && periodoMatricula.contem(hoje);
    }

    /** O período já terminou, mas o encerramento ainda não foi processado. */
    public boolean prazoMatriculaEsgotado(LocalDate hoje) {
        return !matriculasEncerradas && periodoMatricula.terminouAntesDe(hoje);
    }

    public void encerrarMatriculas() {
        this.matriculasEncerradas = true;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public PeriodoMatricula getPeriodoMatricula() {
        return periodoMatricula;
    }

    public void setPeriodoMatricula(PeriodoMatricula periodoMatricula) {
        this.periodoMatricula = periodoMatricula;
    }

    public boolean isMatriculasEncerradas() {
        return matriculasEncerradas;
    }

    public void setMatriculasEncerradas(boolean matriculasEncerradas) {
        this.matriculasEncerradas = matriculasEncerradas;
    }
}
