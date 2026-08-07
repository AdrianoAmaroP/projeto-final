package br.com.projetofinal.pedidos.controller;

import br.com.projetofinal.pedidos.dto.PedidoResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @GetMapping
    public List<PedidoResponse> listar() {
        return List.of(
                new PedidoResponse(1L, "Notebook", "APROVADO"),
                new PedidoResponse(2L, "Monitor", "EM_ANALISE"),
                new PedidoResponse(3L, "Teclado", "ENVIADO")
        );
    }
}
