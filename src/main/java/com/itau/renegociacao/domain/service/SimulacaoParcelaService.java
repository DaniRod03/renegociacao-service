

package com.itau.renegociacao.domain.service;

import com.itau.renegociacao.domain.model.Divida;
import com.itau.renegociacao.domain.model.SimulacaoParcela;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Domain Service responsável pelo cálculo de simulações de parcelamento.
 *
 * Regras de negócio:
 * - Juros simples de 3% ao mês sobre o valorAtualizado
 * - Desconto base progressivo pela idade da dívida (quanto mais antiga, maior o desconto)
 * - Redutor de desconto por número de parcelas (mais parcelas = menos desconto)
 *
 * Tabela de desconto base por idade:
 *   até 90 dias   → 10%
 *   91–180 dias   → 20%
 *   181–365 dias  → 35%
 *   1–2 anos      → 50%
 *   2–3 anos      → 70%
 *   acima 3 anos  → 90%
 *
 * Redutor por número de parcelas:
 *   1 parcela     → 0%
 *   2–3 parcelas  → 5%
 *   4–6 parcelas  → 10%
 *   7–12 parcelas → 20%
 *
 * É um serviço utilitário reutilizável, sem estado, sem dependência de infraestrutura.
 */

@Component
public class SimulacaoParcelaService {

    private static final BigDecimal TAXA_JUROS_MENSAL = new BigDecimal("0.03");

    public SimulacaoParcela calcular(Divida divida, int numeroParcelas) {
        BigDecimal valorComJuros = aplicarJuros(divida.getValorAtualizado(), numeroParcelas);
        BigDecimal percentualDesconto = calcularDesconto(divida.idadeEmDias(), numeroParcelas);
        BigDecimal valorDesconto = valorComJuros.multiply(percentualDesconto)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorFinal = valorComJuros.subtract(valorDesconto)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorParcela = valorFinal.divide(
                BigDecimal.valueOf(numeroParcelas), 2, RoundingMode.HALF_UP);

        return new SimulacaoParcela(
                numeroParcelas,
                divida.getValorOriginal(),
                valorComJuros,
                percentualDesconto,
                valorDesconto,
                valorFinal,
                valorParcela
        );
    }

    private BigDecimal aplicarJuros(BigDecimal valorAtualizado, int meses) {
        BigDecimal fator = BigDecimal.ONE.add(
                TAXA_JUROS_MENSAL.multiply(BigDecimal.valueOf(meses)));
        return valorAtualizado.multiply(fator).setScale(2, RoundingMode.HALF_UP);
    }

    BigDecimal calcularDesconto(long idadeEmDias, int numeroParcelas) {
        BigDecimal descontoBase = descontoBasePorIdade(idadeEmDias);
        BigDecimal redutor = redutorPorParcelas(numeroParcelas);
        BigDecimal desconto = descontoBase.subtract(redutor);
        return desconto.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal descontoBasePorIdade(long dias) {
        if (dias <= 90)   return new BigDecimal("0.10");
        if (dias <= 180)  return new BigDecimal("0.20");
        if (dias <= 365)  return new BigDecimal("0.35");
        if (dias <= 730)  return new BigDecimal("0.50");
        if (dias <= 1095) return new BigDecimal("0.70");
        return new BigDecimal("0.90");
    }

    private BigDecimal redutorPorParcelas(int parcelas) {
        if (parcelas == 1) return new BigDecimal("0.00");
        if (parcelas <= 3) return new BigDecimal("0.05");
        if (parcelas <= 6) return new BigDecimal("0.10");
        return new BigDecimal("0.20");
    }
}