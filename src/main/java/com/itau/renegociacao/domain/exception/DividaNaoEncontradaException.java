package com.itau.renegociacao.domain.exception;

public class DividaNaoEncontradaException extends RuntimeException {
    public DividaNaoEncontradaException(String dividaId) {
        super("Dívida não encontrada: " + dividaId);
    }
}
