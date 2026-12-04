package br.edu.ufcg.cuida.exception;

/**
 * Excecao lancada quando o servico Python/Folium de mapas esta indisponivel.
 */
public class MapServiceUnavailableException extends RuntimeException {

    public MapServiceUnavailableException(final String message, final Throwable cause) {
        super(message, cause);
    }

    public MapServiceUnavailableException(final String message) {
        super(message);
    }
}
