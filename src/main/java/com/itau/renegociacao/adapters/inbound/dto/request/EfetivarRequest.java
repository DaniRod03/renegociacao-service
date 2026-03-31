package com.itau.renegociacao.adapters.inbound.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record EfetivarRequest(
        @NotBlank String clienteId,
        @NotBlank String dividaId,
        @Min(1) @Max(12) int numeroParcelas
) {
}
