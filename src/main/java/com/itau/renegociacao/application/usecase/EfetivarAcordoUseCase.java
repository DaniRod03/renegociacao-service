package com.itau.renegociacao.application.usecase;

import com.itau.renegociacao.application.businessinput.EfetivarAcordoBusinessInput;
import com.itau.renegociacao.domain.exception.DividaNaoEncontradaException;
import com.itau.renegociacao.domain.service.SimulacaoParcelaService;
import com.itau.renegociacao.domain.service.ValidarElegibilidadeRenegociacaoService;
import com.itau.renegociacao.domain.model.Acordo;
import com.itau.renegociacao.domain.model.Divida;
import com.itau.renegociacao.domain.model.SimulacaoParcela;
import com.itau.renegociacao.domain.ports.AcordoRepositoryPort;
import com.itau.renegociacao.domain.ports.DividaRepositoryPort;
import com.itau.renegociacao.domain.ports.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso: efetivar um acordo de renegociação.
 *
 * O acordo e a atualização da dívida são persistidos atomicamente antes
 * da publicação do evento. Em produção, o Outbox Pattern com Debezium
 * garante consistência entre banco e Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EfetivarAcordoUseCase {

    private final DividaRepositoryPort dividaRepository;
    private final AcordoRepositoryPort acordoRepository;
    private final EventPublisherPort eventPublisher;
    private final ValidarElegibilidadeRenegociacaoService validarElegibilidadeService;
    private final SimulacaoParcelaService simulacaoParcelaService;



    @Transactional
    public Acordo executar(EfetivarAcordoBusinessInput input) {
        log.info("Efetivando acordo — clienteId={} dividaId={} parcelas={}",
                input.clienteId(), input.dividaId(), input.numeroParcelas());

        Divida divida = dividaRepository.buscarPorId(input.dividaId())
                .orElseThrow(() -> new DividaNaoEncontradaException(input.dividaId()));

        validarElegibilidadeService.validar(divida, input.clienteId());

        // 1. Calcula a simulação com as regras de negócio
        SimulacaoParcela simulacao = simulacaoParcelaService.calcular(divida, input.numeroParcelas());

        // 2. Cria e persiste o acordo
        Acordo acordo = Acordo.criar(divida, simulacao);
        Acordo acordoSalvo = acordoRepository.salvar(acordo);

        // 3. Atualiza o status da dívida para RENEGOCIADA
        Divida dividaRenegociada = divida.marcarComoRenegociada();
        dividaRepository.salvar(dividaRenegociada);

        // 4. Publica o evento somente após commit da transação
        eventPublisher.publicarAcordoEfetivado(acordoSalvo);

        log.info("Acordo efetivado com sucesso — acordoId={} valorFinal={} parcelas={}",
                acordoSalvo.getId(), acordoSalvo.getValorFinal(), acordoSalvo.getNumeroParcelas());

        return acordoSalvo;
    }
}
