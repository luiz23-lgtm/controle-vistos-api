package com.br.escola.controle_vistos_api.infrastructure.security;

import com.br.escola.controle_vistos_api.infrastructure.enums.PerfilUsuario;

public record UsuarioPrincipal(
        Long id,
        String login,
        String nomeCompleto,
        PerfilUsuario perfil
) {
}