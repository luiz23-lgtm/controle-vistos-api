package com.br.escola.controle_vistos_api.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Login é obrigatório.")
        String login,

        @NotBlank(message = "Senha é obrigatória.")
        String senha
) {
}