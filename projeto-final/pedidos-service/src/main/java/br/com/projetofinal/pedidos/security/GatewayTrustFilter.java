package br.com.projetofinal.pedidos.security;

import br.com.projetofinal.pedidos.config.PedidosProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class GatewayTrustFilter extends OncePerRequestFilter {

    private final PedidosProperties properties;
    private final SecurityErrorWriter errorWriter;

    public GatewayTrustFilter(PedidosProperties properties, SecurityErrorWriter errorWriter) {
        this.properties = properties;
        this.errorWriter = errorWriter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!"true".equalsIgnoreCase(request.getHeader(properties.trustHeaderName()))) {
            errorWriter.write(response, HttpStatus.FORBIDDEN, "Acesso permitido somente pelo gateway");
            return;
        }
        chain.doFilter(request, response);
    }
}
