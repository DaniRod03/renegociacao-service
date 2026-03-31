package com.itau.renegociacao.domain.exception;

import com.itau.renegociacao.domain.model.StatusDivida;

public class DividaNaoNegociavelException extends RuntimeException {
    public DividaNaoNegociavelException(String dividaId, StatusDivida status) {
        super("Dívida " + dividaId + " não é negociável. Status atual: " + status);
    }
}
