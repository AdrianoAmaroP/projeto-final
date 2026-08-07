package br.com.projetofinal.gateway.dto;

public record TokenResponse(String token, String role, int expiresInSeconds) {
}
