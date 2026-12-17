package com.br.escola.controle_vistos_api.infrastructure.service;

import com.br.escola.controle_vistos_api.infrastructure.dto.AuthResponse;
import com.br.escola.controle_vistos_api.infrastructure.dto.LoginRequest;
import com.br.escola.controle_vistos_api.infrastructure.dto.RegisterRequest;
import com.br.escola.controle_vistos_api.infrastructure.dto.UsuarioResponse;
import com.br.escola.controle_vistos_api.infrastructure.entity.Usuario;
import com.br.escola.controle_vistos_api.infrastructure.enums.PerfilUsuario;
import com.br.escola.controle_vistos_api.infrastructure.exception.ConflitoException;
import com.br.escola.controle_vistos_api.infrastructure.exception.CredenciaisInvalidasException;
import com.br.escola.controle_vistos_api.infrastructure.exception.RegraNegocioException;
import com.br.escola.controle_vistos_api.infrastructure.repository.UsuarioRepository;
import com.br.escola.controle_vistos_api.infrastructure.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String gestorSecretCode;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${security.gestor.secret-code:}") String gestorSecretCode
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.gestorSecretCode = gestorSecretCode != null ? gestorSecretCode.trim() : "";
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        PerfilUsuario perfil = resolverPerfil(request);
        String login = resolverLogin(request.login(), request.nomeCompleto());
        String senhaHash = passwordEncoder.encode(request.senha());

        Usuario usuario = usuarioRepository.save(
                new Usuario(request.nomeCompleto().trim(), login, senhaHash, perfil)
        );
        JwtService.TokenGerado token = jwtService.gerarToken(usuario);

        return new AuthResponse(
                token.token(),
                "Bearer",
                token.expiraEmEpochSeconds(),
                UsuarioResponse.fromEntity(usuario)
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String loginNormalizado = request.login().trim().toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository.findByLogin(loginNormalizado)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new CredenciaisInvalidasException("Login ou senha inválidos."));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException("Login ou senha inválidos.");
        }

        JwtService.TokenGerado token = jwtService.gerarToken(usuario);
        return new AuthResponse(
                token.token(),
                "Bearer",
                token.expiraEmEpochSeconds(),
                UsuarioResponse.fromEntity(usuario)
        );
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new CredenciaisInvalidasException("Usuário não encontrado ou inativo."));
        return UsuarioResponse.fromEntity(usuario);
    }

    private PerfilUsuario resolverPerfil(RegisterRequest request) {
        if (!request.gestor()) {
            return PerfilUsuario.PROFESSOR;
        }
        if (gestorSecretCode.isEmpty() || request.codigoGestor() == null) {
            throw new RegraNegocioException("Código da gestão inválido.");
        }
        boolean valido = MessageDigest.isEqual(
                gestorSecretCode.getBytes(StandardCharsets.UTF_8),
                request.codigoGestor().trim().getBytes(StandardCharsets.UTF_8)
        );
        if (!valido) {
            throw new RegraNegocioException("Código da gestão inválido.");
        }
        return PerfilUsuario.GESTOR;
    }

    private String resolverLogin(String loginInformado, String nomeCompleto) {
        if (loginInformado != null && !loginInformado.isBlank()) {
            String login = loginInformado.trim().toLowerCase(Locale.ROOT);
            if (usuarioRepository.existsByLogin(login)) {
                throw new ConflitoException("Já existe um usuário com este login.");
            }
            return login;
        }

        String base = gerarSlugLogin(nomeCompleto);
        String candidato = base;
        int sufixo = 2;
        while (usuarioRepository.existsByLogin(candidato)) {
            candidato = base + sufixo;
            sufixo++;
        }
        return candidato;
    }

    private String gerarSlugLogin(String nomeCompleto) {
        String semAcento = Normalizer.normalize(nomeCompleto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String slug = semAcento.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", ".")
                .replaceAll("^\\.+|\\.+$", "");
        if (slug.isEmpty()) {
            return "usuario";
        }
        return slug.length() > 90 ? slug.substring(0, 90) : slug;
    }
}