package com.itau.renegociacao.adapters.outbound.repository;

import com.itau.renegociacao.domain.model.Divida;
import com.itau.renegociacao.domain.model.StatusDivida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface DividaJpaRepository extends JpaRepository<Divida, String> {
    List<Divida> findByClienteIdAndStatusIn(String clienteId, List<StatusDivida> statuses);
}
