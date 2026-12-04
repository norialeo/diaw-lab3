package br.pucminas.matriculas.repository;

/**
 * Operações atômicas sobre o contador de vagas da disciplina, para que duas matrículas
 * simultâneas nunca ultrapassem o limite de 60 alunos.
 */
public interface DisciplinaRepositoryCustom {

    /** Ocupa uma vaga se a disciplina estiver aberta e com vagas. Retorna {@code false} se não houver vaga. */
    boolean reservarVaga(String disciplinaId);

    /** Libera uma vaga ocupada. */
    void liberarVaga(String disciplinaId);
}
