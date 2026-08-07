package br.com.projetofinal.gateway.controller;

import br.com.projetofinal.gateway.dto.AdminResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping
    public AdminResponse acessar(Authentication authentication) {
        return new AdminResponse("Acesso administrativo permitido", authentication.getName());
    }
}
