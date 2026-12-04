package br.edu.ufcg.cuida.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ufcg.cuida.model.User;
import br.edu.ufcg.cuida.model.UserRole;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET =
            "ufcg-cuida-unit-test-secret-key-with-more-than-256-bits-length";

    @Test
    void shouldGenerateAndParseValidToken() {
        final JwtService jwtService = new JwtService(SECRET, 60_000L);
        final User user = new User(
                "maria@estudante.ufcg.edu.br",
                "hash",
                "Maria",
                "Maria Silva",
                "123456",
                UserRole.USER
        );
        user.setId(15L);

        final String token = jwtService.generateToken(user);
        assertTrue(jwtService.isTokenValid(token));

        final AuthenticatedUser parsed = jwtService.parseToken(token);
        assertEquals(15L, parsed.id());
        assertEquals("maria@estudante.ufcg.edu.br", parsed.email());
        assertEquals("Maria", parsed.firstName());
        assertEquals(UserRole.USER, parsed.role());
    }

    @Test
    void shouldRejectInvalidOrTamperedToken() {
        final JwtService jwtService = new JwtService(SECRET, 60_000L);
        assertFalse(jwtService.isTokenValid("token.invalido.aqui"));
        assertFalse(jwtService.isTokenValid(""));
    }

    @Test
    void shouldRejectExpiredToken() {
        final JwtService expiredService = new JwtService(SECRET, -1_000L);
        final User user = new User("a@ufcg.edu.br", "h", "Ana", "Ana", null, UserRole.TRIAGE);
        user.setId(1L);

        final String token = expiredService.generateToken(user);
        assertFalse(expiredService.isTokenValid(token));
    }
}
