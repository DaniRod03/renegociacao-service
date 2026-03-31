package com.itau.renegociacao.domain.ports;

import com.itau.renegociacao.domain.model.Acordo;

/**
 * Port de saída — define o contrato de persistência de acordos.
 */
public interface AcordoRepositoryPort {
    Acordo salvar(Acordo acordo);
}
