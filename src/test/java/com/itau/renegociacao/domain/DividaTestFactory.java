package com.itau.renegociacao.domain;

import com.itau.renegociacao.domain.model.Divida;
import com.itau.renegociacao.domain.model.StatusDivida;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Factory de testes para criar instâncias de Divida sem depender do banco.
 */
public class DividaTestFactory {

    public static Divida criar(BigDecimal valorAtualizado, long idadeEmDias) {
        return Divida.builder()
                .id("div-test-001")
                .clienteId("cli-test-123")
                .valorOriginal(valorAtualizado)
                .valorAtualizado(valorAtualizado)
                .dataVencimento(LocalDate.now().minusDays(idadeEmDias))
                .status(StatusDivida.ATIVA)
                .build();
    }

    public static Divida criar(BigDecimal valorAtualizado, long idadeEmDias, StatusDivida status) {
        return Divida.builder()
                .id("div-test-001")
                .clienteId("cli-test-123")
                .valorOriginal(valorAtualizado)
                .valorAtualizado(valorAtualizado)
                .dataVencimento(LocalDate.now().minusDays(idadeEmDias))
                .status(status)
                .build();
    }
}
