package com.itau.renegociacao.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidade de domínio que representa uma dívida do cliente.
 * Núcleo do negócio — sem dependência de frameworks externos.
 */
@Entity
@Table(name = "dividas")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Divida {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String clienteId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorOriginal;

    /**
     * Valor já com juros aplicados pelo sistema legado (mainframe).
     * Recebido via CDC do DB2.
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorAtualizado;

    @Column(nullable = false)
    private LocalDate dataVencimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDivida status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void prePersist() {
        this.criadoEm = LocalDateTime.now();
    }

    /**
     * Calcula a idade da dívida em dias a partir do vencimento.
     */
    public long idadeEmDias() {
        return java.time.temporal.ChronoUnit.DAYS.between(dataVencimento, LocalDate.now());
    }

    public boolean isNegociavel() {
        return status == StatusDivida.ATIVA || status == StatusDivida.NEGATIVADA;
    }

    public boolean pertenceAoCliente(String clienteId) {
        return this.clienteId.equals(clienteId);
    }

    public Divida marcarComoRenegociada() {
        return Divida.builder()
                .id(this.id)
                .clienteId(this.clienteId)
                .valorOriginal(this.valorOriginal)
                .valorAtualizado(this.valorAtualizado)
                .dataVencimento(this.dataVencimento)
                .status(StatusDivida.RENEGOCIADA)
                .criadoEm(this.criadoEm)
                .build();
    }
}
