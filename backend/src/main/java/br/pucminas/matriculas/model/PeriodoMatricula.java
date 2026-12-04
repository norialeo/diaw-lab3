package br.pucminas.matriculas.model;

import java.time.LocalDate;

/**
 * Período em que os alunos podem se matricular e cancelar matrículas.
 */
public class PeriodoMatricula {

    private LocalDate dataInicio;
    private LocalDate dataFim;

    public boolean contem(LocalDate data) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
}
