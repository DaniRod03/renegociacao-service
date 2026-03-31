package com.itau.renegociacao.adapters.inbound.mapper;

import com.itau.renegociacao.adapters.inbound.dto.request.EfetivarRequest;
import com.itau.renegociacao.adapters.inbound.dto.request.SimularRequest;
import com.itau.renegociacao.application.businessinput.EfetivarAcordoBusinessInput;
import com.itau.renegociacao.application.businessinput.SimularRenegociacaoBusinessInput;
import com.itau.renegociacao.application.businessinput.SimularTodosPlanosBusinessInput;
import org.springframework.stereotype.Component;

@Component
public class RenegociacaoRequestMapper {

    public SimularTodosPlanosBusinessInput toSimularTodosPlanosBusinessInput(String clienteId, String dividaId) {
        return new SimularTodosPlanosBusinessInput(clienteId, dividaId);
    }

    public SimularRenegociacaoBusinessInput toSimularRenegociacaoBusinessInput(SimularRequest request) {
        return new SimularRenegociacaoBusinessInput(
                request.clienteId(),
                request.dividaId(),
                request.numeroParcelas()
        );
    }

    public EfetivarAcordoBusinessInput toEfetivarAcordoBusinessInput(EfetivarRequest request) {
        return new EfetivarAcordoBusinessInput(
                request.clienteId(),
                request.dividaId(),
                request.numeroParcelas()
        );
    }
}
