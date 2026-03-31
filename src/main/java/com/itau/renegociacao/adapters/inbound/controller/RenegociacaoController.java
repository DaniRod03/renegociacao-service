package com.itau.renegociacao.adapters.inbound.controller;

import com.itau.renegociacao.adapters.inbound.dto.response.AcordoResponse;
import com.itau.renegociacao.adapters.inbound.dto.request.EfetivarRequest;
import com.itau.renegociacao.adapters.inbound.dto.response.SimulacaoResponse;
import com.itau.renegociacao.adapters.inbound.dto.request.SimularRequest;
import com.itau.renegociacao.adapters.inbound.mapper.RenegociacaoRequestMapper;
import com.itau.renegociacao.application.usecase.EfetivarAcordoUseCase;
import com.itau.renegociacao.application.usecase.SimularRenegociacaoUseCase;
import com.itau.renegociacao.domain.model.Acordo;
import com.itau.renegociacao.domain.model.SimulacaoParcela;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Adapter de entrada (inbound) — expõe os casos de uso via REST.
 * Não contém regra de negócio: apenas traduz HTTP para o domínio.
 */
@RestController
@RequestMapping("/renegociacao")
@RequiredArgsConstructor
public class RenegociacaoController {

    private final SimularRenegociacaoUseCase simularUseCase;
    private final EfetivarAcordoUseCase efetivarUseCase;
    private final RenegociacaoRequestMapper requestMapper;

    /**
     * Simula todas as opções de parcelamento (1 a 12 parcelas) para uma dívida.
     * GET /renegociacao/simular?clienteId=X&dividaId=Y
     */
    @GetMapping("/simular")
    public ResponseEntity<List<SimulacaoResponse>> simularDividas(
            @RequestParam @NotBlank String clienteId,
            @RequestParam @NotBlank String dividaId) {

        List<SimulacaoParcela> simulacoes = simularUseCase.simularDividas(
                requestMapper.toSimularTodosPlanosBusinessInput(clienteId, dividaId)
        );
        List<SimulacaoResponse> response = simulacoes.stream()
                .map(SimulacaoResponse::from)
                .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * Simula uma opção específica de parcelamento.
     * POST /renegociacao/simular
     */
    @PostMapping("/simular")
    public ResponseEntity<SimulacaoResponse> simular(@Valid @RequestBody SimularRequest request) {
        SimulacaoParcela simulacao = simularUseCase.executar(
                requestMapper.toSimularRenegociacaoBusinessInput(request));
        return ResponseEntity.ok(SimulacaoResponse.from(simulacao));
    }

    /**
     * Efetiva o acordo de renegociação escolhido pelo cliente.
     * POST /renegociacao/efetivar
     */
    @PostMapping("/efetivar")
    public ResponseEntity<AcordoResponse> efetivar(@Valid @RequestBody EfetivarRequest request) {
        Acordo acordo = efetivarUseCase.executar(
                requestMapper.toEfetivarAcordoBusinessInput(request));
        return ResponseEntity.ok(AcordoResponse.from(acordo));
    }
}
