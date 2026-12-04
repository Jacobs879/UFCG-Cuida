package br.edu.ufcg.cuida.security;

import br.edu.ufcg.cuida.model.UserRole;

/**
 * Representa o usuario autenticado extraido do token JWT.
 */
public record AuthenticatedUser(
        Long id,
        String email,
        String firstName,
        UserRole role
) {
}
