package com.br.escola.controle_vistos_api.infrastructure.exception;

public class ConflitoException extends RuntimeException {
    public ConflitoException(String message) {
        super(message);
    }
}