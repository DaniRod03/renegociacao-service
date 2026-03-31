package com.itau.renegociacao.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Value Object que representa o resultado de uma simulação de parcelamento.
 *
 * Responsabilidade: carregar os dados calculados de uma simulação.
 */

public record SimulacaoParcela(
        int numeroParcelas,
        BigDecimal valorOriginalDivida,
        BigDecimal valorComJuros,
        BigDecimal percentualDesconto,
        BigDecimal valorDesconto,
        BigDecimal valorFinal,
        BigDecimal valorParcela
) {
}
