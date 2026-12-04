package br.edu.ufcg.cuida.exception;

/**
 * Excecao lancada quando o usuario nao possui permissao para a acao.
 */
public class UnauthorizedActionException extends RuntimeException {

    public UnauthorizedActionException(final String message) {
        super(message);
    }
}
