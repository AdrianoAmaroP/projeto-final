package br.com.projetofinal.gateway.controller;

import br.com.projetofinal.gateway.dto.TokenResponse;
import br.com.projetofinal.gateway.security.JwtService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class DemoTokenController {

    private final JwtService jwtService;

    public DemoTokenController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/demo-token")
    public TokenResponse criarToken(
            @RequestParam(defaultValue = "aluno") String usuario,
            @RequestParam(defaultValue = "USER") String role
    ) {
        if (usuario.isBlank()) {
            throw new IllegalArgumentException("Usuario obrigatorio");
        }
        return new TokenResponse(jwtService.createDemoToken(usuario, role), role.toUpperCase(), 3600);
    }
}
