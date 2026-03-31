package com.itau.renegociacao.adapters.outbound.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itau.renegociacao.domain.model.Acordo;
import com.itau.renegociacao.domain.ports.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Adapter de saída — implementação real do EventPublisherPort usando Spring Kafka.
 * Ativo nos profiles: default, prod.
 *
 * Em produção conecta ao Amazon MSK via variável de ambiente:
 * SPRING_KAFKA_BOOTSTRAP_SERVERS=<broker-url>
 */
@Slf4j
@Component
@Profile("!dev")
@RequiredArgsConstructor
public class KafkaEventPublisher implements EventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.acordo-efetivado:acordo-efetivado}")
    private String topicAcordoEfetivado;

    @Override
    public void publicarAcordoEfetivado(Acordo acordo) {
        try {
            AcordoEfetivadoEvent event = AcordoEfetivadoEvent.from(acordo);
            String payload = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(topicAcordoEfetivado, acordo.getClienteId(), payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Falha ao publicar evento AcordoEfetivado — acordoId={} erro={}",
                                    acordo.getId(), ex.getMessage());
                        } else {
                            log.info("Evento AcordoEfetivado publicado — acordoId={} topic={} partition={} offset={}",
                                    acordo.getId(),
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (JsonProcessingException e) {
            throw new EventPublicationException("Erro ao serializar evento AcordoEfetivado", e);
        }
    }

    public record AcordoEfetivadoEvent(
            String acordoId,
            String clienteId,
            String dividaId,
            int numeroParcelas,
            String valorFinal,
            String valorParcela,
            String percentualDesconto,
            String ocorridoEm
    ) {
        static AcordoEfetivadoEvent from(Acordo acordo) {
            return new AcordoEfetivadoEvent(
                    acordo.getId(),
                    acordo.getClienteId(),
                    acordo.getDividaId(),
                    acordo.getNumeroParcelas(),
                    acordo.getValorFinal().toPlainString(),
                    acordo.getValorParcela().toPlainString(),
                    acordo.getPercentualDesconto().toPlainString(),
                    LocalDateTime.now().toString()
            );
        }
    }
}
