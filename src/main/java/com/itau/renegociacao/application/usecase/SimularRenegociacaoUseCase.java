package com.itau.renegociacao.application.usecase;

import com.itau.renegociacao.application.businessinput.SimularRenegociacaoBusinessInput;
import com.itau.renegociacao.application.businessinput.SimularTodosPlanosBusinessInput;
import com.itau.renegociacao.domain.exception.DividaNaoEncontradaException;
import com.itau.renegociacao.domain.service.SimulacaoParcelaService;
import com.itau.renegociacao.domain.service.ValidarElegibilidadeRenegociacaoService;
import com.itau.renegociacao.domain.model.Divida;
import com.itau.renegociacao.domain.model.SimulacaoParcela;
import com.itau.renegociacao.domain.ports.DividaRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Caso de uso: simular opções de renegociação para um cliente.
 *
 * Retorna uma simulação para cada número de parcelas disponível (1 a 12),
 * calculando juros simples de 3% ao mês e desconto progressivo pela
 * combinação de idade da dívida e número de parcelas.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SimularRenegociacaoUseCase {

    private final DividaRepositoryPort dividaRepository;
    private final ValidarElegibilidadeRenegociacaoService validarElegibilidadeService;
    private final SimulacaoParcelaService simulacaoParcelaService;

    public SimulacaoParcela executar(SimularRenegociacaoBusinessInput input) {
        log.info("Simulando renegociação — clienteId={} dividaId={} parcelas={}",
                input.clienteId(), input.dividaId(), input.numeroParcelas());

        Divida divida = dividaRepository.buscarPorId(input.dividaId())
                .orElseThrow(() -> new DividaNaoEncontradaException(input.dividaId()));

        validarElegibilidadeService.validar(divida, input.clienteId());

        SimulacaoParcela simulacao = simulacaoParcelaService.calcular(divida, input.numeroParcelas());

        log.info("Simulação concluída — valorFinal={} desconto={}% parcela={}",
                simulacao.valorFinal(), simulacao.percentualDesconto(), simulacao.valorParcela());

        return simulacao;
    }

    /**
     * Retorna simulações para todos os planos de parcelamento disponíveis.
     */
    public List<SimulacaoParcela> simularDividas(SimularTodosPlanosBusinessInput input) {
        Divida divida = dividaRepository.buscarPorId(input.dividaId())
                .orElseThrow(() -> new DividaNaoEncontradaException(input.dividaId()));

        validarElegibilidadeService.validar(divida, input.clienteId());

        return IntStream.rangeClosed(1, 12)
                .mapToObj(parcelas -> simulacaoParcelaService.calcular(divida, parcelas))
                .toList();
    }

}
