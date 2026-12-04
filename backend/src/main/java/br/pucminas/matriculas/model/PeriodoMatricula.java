package br.pucminas.matriculas.model;

import java.time.LocalDate;

/**
 * Período em que os alunos podem se matricular e cancelar matrículas
 * (datas de início e fim inclusivas). Fica embutido no documento do {@link Curriculo}.
 */
public class PeriodoMatricula {

    private LocalDate dataInicio;
    private LocalDate dataFim;

    public PeriodoMatricula() {
    }

    public PeriodoMatricula(LocalDate dataInicio, LocalDate dataFim) {
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public boolean contem(LocalDate data) {
        return !data.isBefore(dataInicio) && !data.isAfter(dataFim);
    }

    public boolean terminouAntesDe(LocalDate data) {
        return dataFim.isBefore(data);
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }
}
