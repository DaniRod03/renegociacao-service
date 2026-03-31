package com.itau.renegociacao.adapters.outbound.repository;

import com.itau.renegociacao.domain.model.Acordo;
import org.springframework.data.jpa.repository.JpaRepository;

interface AcordoJpaRepository extends JpaRepository<Acordo, String> {
}
