package br.edu.ufcg.cuida.dto;

/**
 * Resposta para alternancia do apoio coletivo ("Eu tambem") em um relato (RF-12).
 */
public record SupportToggleResponse(
        Long reportId,
        int supportCount,
        boolean supportedByCurrentUser
) {
}
