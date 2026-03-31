package com.itau.renegociacao.domain.service;

import com.itau.renegociacao.domain.exception.AcessoNegadoException;
import com.itau.renegociacao.domain.exception.DividaNaoNegociavelException;
import com.itau.renegociacao.domain.model.Divida;
import org.springframework.stereotype.Component;

/**
 * Serviço de aplicação para validar regras de elegibilidade da renegociação.
 * Centraliza regras reutilizadas por diferentes casos de uso.
 */
@Component
public class ValidarElegibilidadeRenegociacaoService {

    public void validar(Divida divida, String clienteId) {
        if (!divida.pertenceAoCliente(clienteId)) {
            throw new AcessoNegadoException("Dívida não pertence ao cliente informado.");
        }
        if (!divida.isNegociavel()) {
            throw new DividaNaoNegociavelException(divida.getId(), divida.getStatus());
        }
    }
}
