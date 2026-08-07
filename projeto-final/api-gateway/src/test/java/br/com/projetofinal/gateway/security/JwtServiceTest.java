package br.com.projetofinal.gateway.security;

import br.com.projetofinal.gateway.config.GatewayProperties;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(new GatewayProperties(
            "http://localhost:8081",
            "cHJvamV0by1maW5hbC1kZXYtc2VjcmV0LWNoYW5nZS1tZS0xMjM0NTY=",
            "projeto-academico",
            10,
            false
    ));

    @Test
    void acceptsTokenCreatedWithExpectedIssuerAndSignature() {
        String token = jwtService.createDemoToken("ana", "USER");

        Authentication authentication = jwtService.authenticate(token);

        assertThat(authentication.getName()).isEqualTo("ana");
        assertThat(authentication.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");
    }

    @Test
    void rejectsMalformedToken() {
        assertThatThrownBy(() -> jwtService.authenticate("not-a-token"))
                .isInstanceOf(JwtException.class);
    }
}
