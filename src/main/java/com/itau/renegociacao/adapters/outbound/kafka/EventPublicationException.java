package com.itau.renegociacao.adapters.outbound.kafka;

public class EventPublicationException extends RuntimeException {
    public EventPublicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
