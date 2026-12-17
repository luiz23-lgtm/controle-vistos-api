package com.br.escola.controle_vistos_api.infrastructure.exception;

public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String message) {
        super(message);
    }
}