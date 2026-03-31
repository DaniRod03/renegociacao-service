package com.itau.renegociacao.adapters.outbound.repository;

import com.itau.renegociacao.domain.model.Acordo;
import com.itau.renegociacao.domain.ports.AcordoRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Adapter de saída — implementa a port de persistência de acordos usando JPA.
 */
@Component
@RequiredArgsConstructor
public class AcordoRepositoryAdapter implements AcordoRepositoryPort {

    private final AcordoJpaRepository jpaRepository;

    @Override
    public Acordo salvar(Acordo acordo) {
        return jpaRepository.save(acordo);
    }
}
