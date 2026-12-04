package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Matricula;

/**
 * Sistema de cobranças (externo), notificado pelo sistema de matrículas.
 */
public interface SistemaCobranca {

    void notificarMatricula(Matricula matricula);

    void notificarCancelamento(Matricula matricula);
}
