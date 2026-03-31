package com.itau.renegociacao.domain.ports;

import com.itau.renegociacao.domain.model.Acordo;

/**
 * Port de saída — define o contrato de publicação de eventos.
 * Desacopla o domínio do Kafka: a implementação real usa Spring Kafka,
 * a implementação de dev/log apenas registra no console.
 */
public interface EventPublisherPort {
    void publicarAcordoEfetivado(Acordo acordo);
}
