package br.pucminas.matriculas.exception;

/**
 * Violação de uma regra de negócio (limite de matrículas, período encerrado, login duplicado...).
 * Vira HTTP 422.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
