package br.pucminas.matriculas.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Currículo gerado pela secretaria para cada semestre.
 */
@Document(collection = "curriculos")
public class Curriculo {

    @Id
    private String id;
    private String semestre;
    private PeriodoMatricula periodoMatricula;
    private List<Disciplina> disciplinas = new ArrayList<>();

    public boolean periodoAberto(LocalDate data) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() { return id; }
    public String getSemestre() { return semestre; }
    public PeriodoMatricula getPeriodoMatricula() { return periodoMatricula; }
    public List<Disciplina> getDisciplinas() { return disciplinas; }
}
