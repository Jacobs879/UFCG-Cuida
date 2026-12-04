package br.edu.ufcg.cuida.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Estrutura padrao de erro retornada pela API.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors,
        LocalDateTime timestamp
) {
}
