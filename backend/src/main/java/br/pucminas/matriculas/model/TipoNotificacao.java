package br.pucminas.matriculas.model;

public enum TipoNotificacao {
    /** Matrícula realizada: o aluno deve ser cobrado pela disciplina. */
    COBRANCA,
    /** Matrícula cancelada: o valor cobrado deve ser estornado. */
    ESTORNO
}
