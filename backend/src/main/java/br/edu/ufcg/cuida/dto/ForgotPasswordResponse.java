package br.edu.ufcg.cuida.dto;

/**
 * Resposta para solicitacao de recuperacao de senha (RF-11).
 */
public record ForgotPasswordResponse(
        String message,
        boolean demoMode,
        String resetToken,
        String resetUrl
) {
}
