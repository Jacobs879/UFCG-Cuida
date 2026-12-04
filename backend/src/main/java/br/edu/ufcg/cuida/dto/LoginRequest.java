package br.edu.ufcg.cuida.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Credenciais de acesso (RF-01).
 */
public record LoginRequest(
        @NotBlank(message = "E-mail institucional é obrigatório.")
        @Email(message = "Formato de e-mail inválido.")
        String email,

        @NotBlank(message = "Senha é obrigatória.")
        String password
) {
}
