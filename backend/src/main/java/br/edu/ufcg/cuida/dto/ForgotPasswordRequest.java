package br.edu.ufcg.cuida.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Solicitacao de recuperacao de senha (RF-11).
 */
public record ForgotPasswordRequest(
        @NotBlank(message = "E-mail institucional é obrigatório.")
        @Email(message = "Formato de e-mail inválido.")
        String email
) {
}
