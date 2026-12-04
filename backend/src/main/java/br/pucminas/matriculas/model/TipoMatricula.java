package br.pucminas.matriculas.model;

/**
 * Tipo da matrícula e quantas matrículas ativas desse tipo o aluno pode ter por semestre.
 */
public enum TipoMatricula {
    /** 1ª opção: até 4 disciplinas. */
    OBRIGATORIA(4, "obrigatórias (1ª opção)"),
    /** Alternativa: até 2 disciplinas. */
    OPTATIVA(2, "optativas (alternativas)");

    private final int limite;
    private final String descricao;

    TipoMatricula(int limite, String descricao) {
        this.limite = limite;
        this.descricao = descricao;
    }

    public int getLimite() {
        return limite;
    }

    public String getDescricao() {
        return descricao;
    }
}
