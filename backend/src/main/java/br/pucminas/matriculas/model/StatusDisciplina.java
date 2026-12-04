package br.pucminas.matriculas.model;

/**
 * Situação da disciplina no semestre.
 */
public enum StatusDisciplina {
    /** Período de matrículas em andamento. */
    ABERTA,
    /** Teve pelo menos 3 alunos ao final do período: vai ocorrer no semestre. */
    ATIVA,
    /** Teve menos de 3 alunos ao final do período: não vai ocorrer. */
    CANCELADA
}
