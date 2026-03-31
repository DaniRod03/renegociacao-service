package com.itau.renegociacao.adapters.inbound.dto.response;

import com.itau.renegociacao.domain.model.SimulacaoParcela;

import java.math.BigDecimal;

public record SimulacaoResponse(
        int numeroParcelas,
        BigDecimal valorOriginalDivida,
        BigDecimal valorComJuros,
        BigDecimal percentualDesconto,
        BigDecimal valorDesconto,
        BigDecimal valorFinal,
        BigDecimal valorParcela
) {
    public static SimulacaoResponse from(SimulacaoParcela s) {
        return new SimulacaoResponse(
                s.numeroParcelas(),
                s.valorOriginalDivida(),
                s.valorComJuros(),
                s.percentualDesconto(),
                s.valorDesconto(),
                s.valorFinal(),
                s.valorParcela()
        );
    }
}
