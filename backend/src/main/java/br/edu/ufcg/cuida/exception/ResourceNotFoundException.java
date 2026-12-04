package br.edu.ufcg.cuida.exception;

/**
 * Excecao lancada quando um recurso solicitado nao e encontrado.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(final String message) {
        super(message);
    }
}
