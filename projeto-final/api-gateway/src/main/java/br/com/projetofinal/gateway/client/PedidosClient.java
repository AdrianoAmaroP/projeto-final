package br.com.projetofinal.gateway.client;

import br.com.projetofinal.gateway.config.GatewayProperties;
import br.com.projetofinal.gateway.dto.PedidoResponse;
import br.com.projetofinal.gateway.exception.BackendServiceException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class PedidosClient {

    private static final ParameterizedTypeReference<List<PedidoResponse>> LIST_OF_ORDERS =
            new ParameterizedTypeReference<>() { };

    private final RestClient client;

    public PedidosClient(GatewayProperties properties, RestClient.Builder builder) {
        this.client = builder.baseUrl(properties.pedidosUrl()).build();
    }

    public List<PedidoResponse> listar() {
        try {
            List<PedidoResponse> pedidos = client.get()
                    .uri("/api/pedidos")
                    .header("X-Gateway-Authenticated", "true")
                    .retrieve()
                    .body(LIST_OF_ORDERS);
            return pedidos == null ? List.of() : pedidos;
        } catch (RestClientException exception) {
            throw new BackendServiceException();
        }
    }
}
