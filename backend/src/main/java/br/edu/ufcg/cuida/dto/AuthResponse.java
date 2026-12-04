package br.edu.ufcg.cuida.dto;

import br.edu.ufcg.cuida.model.UserRole;

/**
 * Resposta autenticada retornada ao realizar login ou cadastro.
 */
public record AuthResponse(
        String token,
        UserProfileDto user
) {

    /**
     * Dados do proprio usuario autenticado.
     */
    public record UserProfileDto(
            Long id,
            String firstName,
            String fullName,
            String email,
            UserRole role,
            String roleLabel
    ) {
    }
}
