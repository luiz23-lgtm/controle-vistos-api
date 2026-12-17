package com.br.escola.controle_vistos_api.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Nome completo é obrigatório.")
        @Size(min = 3, max = 150, message = "Nome completo deve ter entre 3 e 150 caracteres.")
        String nomeCompleto,

        @Size(max = 100, message = "Login deve ter no máximo 100 caracteres.")
        String login,

        @NotBlank(message = "Senha é obrigatória.")
        @Size(min = 6, max = 72, message = "Senha deve ter entre 6 e 72 caracteres.")
        String senha,

        boolean gestor,

        String codigoGestor
) {
}