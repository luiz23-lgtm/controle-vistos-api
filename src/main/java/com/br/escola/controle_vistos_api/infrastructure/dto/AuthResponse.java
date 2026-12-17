package com.br.escola.controle_vistos_api.infrastructure.dto;

public record AuthResponse(
        String token,
        String tipo,
        long expiraEmEpochSeconds,
        UsuarioResponse usuario
) {
}