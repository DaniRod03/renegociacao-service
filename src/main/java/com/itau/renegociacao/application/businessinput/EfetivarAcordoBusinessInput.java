package com.itau.renegociacao.application.businessinput;

public record EfetivarAcordoBusinessInput(
        String clienteId,
        String dividaId,
        int numeroParcelas
) {
}
