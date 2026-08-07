package br.com.projetofinal.gateway.security;

import br.com.projetofinal.gateway.config.GatewayProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Service
public class JwtService {

    private final SecretKey key;
    private final String issuer;

    public JwtService(GatewayProperties properties) {
        byte[] secret = Decoders.BASE64.decode(properties.jwtSecret());
        if (secret.length < 32) {
            throw new IllegalArgumentException("JWT secret must have at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(secret);
        this.issuer = properties.jwtIssuer();
    }

    public String createDemoToken(String username, String role) {
        String normalizedRole = role.toUpperCase(Locale.ROOT);
        if (!List.of("USER", "ADMIN").contains(normalizedRole)) {
            throw new IllegalArgumentException("Role must be USER or ADMIN");
        }

        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(3_600)))
                .claim("roles", List.of(normalizedRole))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Authentication authenticate(String token) {
        Jws<Claims> parsed = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token);

        if (!"HS256".equals(parsed.getHeader().getAlgorithm())) {
            throw new IllegalArgumentException("Unexpected JWT algorithm");
        }

        Claims claims = parsed.getPayload();
        if (claims.getSubject() == null || claims.getSubject().isBlank() || claims.getExpiration() == null) {
            throw new IllegalArgumentException("Incomplete JWT claims");
        }

        return UsernamePasswordAuthenticationToken.authenticated(
                claims.getSubject(),
                token,
                rolesFrom(claims).stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role)).toList()
        );
    }

    private List<String> rolesFrom(Claims claims) {
        Object rawRoles = claims.get("roles");
        if (!(rawRoles instanceof Collection<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(role -> role.toUpperCase(Locale.ROOT))
                .filter(role -> role.equals("USER") || role.equals("ADMIN"))
                .distinct()
                .toList();
    }
}
