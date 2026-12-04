package br.edu.ufcg.cuida.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dados de cadastro de usuario com e-mail institucional (RF-01, RNF/SEG-06).
 */
public record RegisterRequest(
        @NotBlank(message = "Nome completo é obrigatório.")
        @Size(min = 2, max = 160, message = "Nome completo deve ter entre 2 e 160 caracteres.")
        String fullName,

        @NotBlank(message = "E-mail institucional é obrigatório.")
        @Email(message = "Formato de e-mail inválido.")
        @Pattern(
                regexp = "^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\\.)+ufcg\\.edu\\.br$",
                message = "Informe um e-mail institucional válido (@*.ufcg.edu.br)."
        )
        String email,

        @NotBlank(message = "Senha é obrigatória.")
        @Size(min = 6, max = 100, message = "A senha deve ter no mínimo 6 caracteres.")
        String password,

        @Size(max = 40, message = "Matrícula deve ter no máximo 40 caracteres.")
        String registrationNumber
) {
}
