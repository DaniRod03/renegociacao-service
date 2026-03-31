package com.itau.renegociacao.adapters.inbound.dto.response;

import com.itau.renegociacao.domain.model.Acordo;

import java.math.BigDecimal;

public record AcordoResponse(
        String acordoId,
        String clienteId,
        String dividaId,
        int numeroParcelas,
        BigDecimal valorFinal,
        BigDecimal valorParcela,
        BigDecimal percentualDesconto,
        String status,
        String efetivadoEm
) {
    public static AcordoResponse from(Acordo a) {
        return new AcordoResponse(
                a.getId(),
                a.getClienteId(),
                a.getDividaId(),
                a.getNumeroParcelas(),
                a.getValorFinal(),
                a.getValorParcela(),
                a.getPercentualDesconto(),
                a.getStatus().name(),
                a.getEfetivadoEm().toString()
        );
    }
}
