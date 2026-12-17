package com.br.escola.controle_vistos_api.infrastructure.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        Map<String, String> campos
) {
    public static ErrorResponse of(int status, String erro) {
        return new ErrorResponse(LocalDateTime.now(), status, erro, Map.of());
    }
}