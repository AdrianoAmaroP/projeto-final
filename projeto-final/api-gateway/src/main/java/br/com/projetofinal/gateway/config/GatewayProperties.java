package br.com.projetofinal.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gateway")
public record GatewayProperties(
        String pedidosUrl,
        String jwtSecret,
        String jwtIssuer,
        int rateLimitPerMinute,
        boolean requireHttps
) {
}
