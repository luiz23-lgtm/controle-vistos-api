package com.br.escola.controle_vistos_api.infrastructure.controller;

import com.br.escola.controle_vistos_api.infrastructure.dto.AuthResponse;
import com.br.escola.controle_vistos_api.infrastructure.dto.LoginRequest;
import com.br.escola.controle_vistos_api.infrastructure.dto.RegisterRequest;
import com.br.escola.controle_vistos_api.infrastructure.dto.UsuarioResponse;
import com.br.escola.controle_vistos_api.infrastructure.security.UsuarioPrincipal;
import com.br.escola.controle_vistos_api.infrastructure.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> me(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(authService.buscarPorId(principal.id()));
    }
}