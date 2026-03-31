package com.itau.renegociacao.domain.ports;

import com.itau.renegociacao.domain.model.Divida;

import java.util.List;
import java.util.Optional;

/**
 * Port de saída — define o contrato de persistência de dívidas.
 * O domínio depende desta interface; nunca da implementação concreta (JPA).
 */
public interface DividaRepositoryPort {
    List<Divida> buscarDividasAtivasPorCliente(String clienteId);
    Optional<Divida> buscarPorId(String dividaId);
    Divida salvar(Divida divida);
}
