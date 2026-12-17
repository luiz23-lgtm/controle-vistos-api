package com.br.escola.controle_vistos_api.infrastructure.dto;

import com.br.escola.controle_vistos_api.infrastructure.entity.Usuario;
import com.br.escola.controle_vistos_api.infrastructure.enums.PerfilUsuario;

public record UsuarioResponse(
        Long id,
        String nomeCompleto,
        String login,
        PerfilUsuario perfil,
        boolean ativo
) {
    public static UsuarioResponse fromEntity(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNomeCompleto(),
                usuario.getLogin(),
                usuario.getPerfil(),
                usuario.isAtivo()
        );
    }
}