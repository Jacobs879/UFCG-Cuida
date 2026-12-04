package br.edu.ufcg.cuida.security;

import br.edu.ufcg.cuida.model.User;
import br.edu.ufcg.cuida.model.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Servico responsavel pela geracao e validacao de tokens JWT.
 */
@Service
public final class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") final String secret,
            @Value("${app.jwt.expiration-ms}") final long expirationMs
    ) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(final User user) {
        final Date now = new Date();
        final Date expiration = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("firstName", user.getFirstName())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(signingKey)
                .compact();
    }

    public AuthenticatedUser parseToken(final String token) {
        final Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        final Long userId = claims.get("userId", Number.class).longValue();
        final String email = claims.getSubject();
        final String firstName = claims.get("firstName", String.class);
        final UserRole role = UserRole.valueOf(claims.get("role", String.class));
        return new AuthenticatedUser(userId, email, firstName, role);
    }

    public boolean isTokenValid(final String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
