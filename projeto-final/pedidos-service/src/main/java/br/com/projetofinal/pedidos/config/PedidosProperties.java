package br.com.projetofinal.pedidos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pedidos")
public record PedidosProperties(String trustHeaderName, boolean requireHttps) {
}
