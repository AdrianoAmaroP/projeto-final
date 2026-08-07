package br.com.projetofinal.gateway.controller;

import br.com.projetofinal.gateway.client.PedidosClient;
import br.com.projetofinal.gateway.dto.PedidoResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidosProxyController {

    private final PedidosClient pedidosClient;

    public PedidosProxyController(PedidosClient pedidosClient) {
        this.pedidosClient = pedidosClient;
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return pedidosClient.listar();
    }
}
