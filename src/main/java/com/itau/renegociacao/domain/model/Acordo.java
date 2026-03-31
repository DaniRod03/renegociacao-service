package com.itau.renegociacao.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade de domínio que representa um acordo de renegociação efetivado.
 */
@Entity
@Table(name = "acordos")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Acordo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String clienteId;

    @Column(nullable = false)
    private String dividaId;

    @Column(nullable = false)
    private int numeroParcelas;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorOriginalDivida;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorFinal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorParcela;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualDesconto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAcordo status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime efetivadoEm;

    @PrePersist
    protected void prePersist() {
        this.efetivadoEm = LocalDateTime.now();
        this.status = StatusAcordo.ATIVO;
    }

    public static Acordo criar(Divida divida, SimulacaoParcela simulacao) {
        return Acordo.builder()
                .clienteId(divida.getClienteId())
                .dividaId(divida.getId())
                .numeroParcelas(simulacao.numeroParcelas())
                .valorOriginalDivida(simulacao.valorOriginalDivida())
                .valorFinal(simulacao.valorFinal())
                .valorParcela(simulacao.valorParcela())
                .percentualDesconto(simulacao.percentualDesconto())
                .status(StatusAcordo.ATIVO)
                .efetivadoEm(LocalDateTime.now())
                .build();
    }
}
