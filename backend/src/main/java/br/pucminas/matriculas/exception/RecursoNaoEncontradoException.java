package br.pucminas.matriculas.exception;

/**
 * Recurso (curso, aluno, disciplina...) não encontrado. Vira HTTP 404.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
