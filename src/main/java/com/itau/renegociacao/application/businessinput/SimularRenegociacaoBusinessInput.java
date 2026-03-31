package com.itau.renegociacao.application.businessinput;

public record SimularRenegociacaoBusinessInput(
        String clienteId,
        String dividaId,
        int numeroParcelas
) {
}
