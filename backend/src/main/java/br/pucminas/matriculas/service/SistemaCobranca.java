package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;

/**
 * Sistema de cobranças (externo), notificado pelo sistema de matrículas para que o aluno
 * seja cobrado pelas disciplinas do semestre.
 */
public interface SistemaCobranca {

    /** Aluno se matriculou: cobrar o valor da disciplina. */
    void notificarMatricula(Matricula matricula, Disciplina disciplina, String semestre);

    /** Matrícula cancelada (pelo aluno ou por cancelamento da disciplina): estornar o valor. */
    void notificarCancelamento(Matricula matricula, Disciplina disciplina, String semestre);
}
