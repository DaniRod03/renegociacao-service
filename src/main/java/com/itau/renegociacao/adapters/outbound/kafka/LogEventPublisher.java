package com.itau.renegociacao.adapters.outbound.kafka;

import com.itau.renegociacao.domain.model.Acordo;
import com.itau.renegociacao.domain.ports.EventPublisherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Adapter de saída — implementação de desenvolvimento do EventPublisherPort.
 * Ativo no profile: dev
 *
 * Simula a publicação do evento logando no console, sem necessidade de
 * Kafka rodando localmente. Em produção, o KafkaEventPublisher substitui esta classe.
 */
@Slf4j
@Component
@Profile("dev")
public class LogEventPublisher implements EventPublisherPort {

    @Override
    public void publicarAcordoEfetivado(Acordo acordo) {
        log.info("""
                [DEV] Evento AcordoEfetivado simulado (sem Kafka):
                  acordoId        : {}
                  clienteId       : {}
                  dividaId        : {}
                  numeroParcelas  : {}
                  valorFinal      : R$ {}
                  valorParcela    : R$ {}
                  desconto        : {}%
                  status          : {}
                """,
                acordo.getId(),
                acordo.getClienteId(),
                acordo.getDividaId(),
                acordo.getNumeroParcelas(),
                acordo.getValorFinal(),
                acordo.getValorParcela(),
                acordo.getPercentualDesconto(),
                acordo.getStatus()
        );
    }
}