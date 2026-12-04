package br.edu.ufcg.cuida.exception;

/**
 * Excecao para violacoes de regra de negocio ou validacoes de entrada.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(final String message) {
        super(message);
    }

    public BusinessException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
