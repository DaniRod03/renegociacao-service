package com.itau.renegociacao.adapters.outbound.repository;

import com.itau.renegociacao.domain.model.Divida;
import com.itau.renegociacao.domain.model.StatusDivida;
import com.itau.renegociacao.domain.ports.DividaRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adapter de saída (outbound) — implementa a port de repositório usando JPA.
 * O domínio nunca vê esta classe; depende apenas da interface DividaRepositoryPort.
 */
@Component
@RequiredArgsConstructor
public class DividaRepositoryAdapter implements DividaRepositoryPort {

    private final DividaJpaRepository jpaRepository;

    @Override
    public List<Divida> buscarDividasAtivasPorCliente(String clienteId) {
        return jpaRepository.findByClienteIdAndStatusIn(
                clienteId,
                List.of(StatusDivida.ATIVA, StatusDivida.NEGATIVADA)
        );
    }

    @Override
    public Optional<Divida> buscarPorId(String dividaId) {
        return jpaRepository.findById(dividaId);
    }

    @Override
    public Divida salvar(Divida divida) {
        return jpaRepository.save(divida);
    }
}
