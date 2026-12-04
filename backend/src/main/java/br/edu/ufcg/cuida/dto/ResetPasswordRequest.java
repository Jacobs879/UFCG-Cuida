package br.edu.ufcg.cuida.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Confirmacao de redefinicao de senha com token (RF-11).
 */
public record ResetPasswordRequest(
        @NotBlank(message = "Token de redefinição é obrigatório.")
        String token,

        @NotBlank(message = "Nova senha é obrigatória.")
        @Size(min = 6, max = 100, message = "A nova senha deve ter no mínimo 6 caracteres.")
        String newPassword
) {
}
