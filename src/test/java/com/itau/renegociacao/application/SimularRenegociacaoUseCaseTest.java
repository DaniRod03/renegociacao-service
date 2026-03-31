package com.itau.renegociacao.application;

import com.itau.renegociacao.application.businessinput.SimularRenegociacaoBusinessInput;
import com.itau.renegociacao.domain.exception.AcessoNegadoException;
import com.itau.renegociacao.domain.exception.DividaNaoEncontradaException;
import com.itau.renegociacao.domain.exception.DividaNaoNegociavelException;
import com.itau.renegociacao.domain.service.ValidarElegibilidadeRenegociacaoService;
import com.itau.renegociacao.application.usecase.SimularRenegociacaoUseCase;
import com.itau.renegociacao.domain.DividaTestFactory;
import com.itau.renegociacao.domain.model.SimulacaoParcela;
import com.itau.renegociacao.domain.model.StatusDivida;
import com.itau.renegociacao.domain.ports.DividaRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SimularRenegociacaoUseCase")
class SimularRenegociacaoUseCaseTest {

    @Mock
    private DividaRepositoryPort dividaRepository;

    @Mock
    private ValidarElegibilidadeRenegociacaoService validarElegibilidadeService;

    @InjectMocks
    private SimularRenegociacaoUseCase useCase;

    @Test
    @DisplayName("Deve simular renegociação com sucesso para dívida ativa")
    void deveSimularComSucesso() {
        var divida = DividaTestFactory.criar(new BigDecimal("5000.00"), 200);
        when(dividaRepository.buscarPorId("div-test-001")).thenReturn(Optional.of(divida));

        var input = new SimularRenegociacaoBusinessInput("cli-test-123", "div-test-001", 3);
        SimulacaoParcela resultado = useCase.executar(input);

        assertThat(resultado).isNotNull();
        assertThat(resultado.numeroParcelas()).isEqualTo(3);
        assertThat(resultado.valorFinal()).isPositive();
        assertThat(resultado.valorParcela()).isPositive();
        verify(dividaRepository).buscarPorId("div-test-001");
    }

    @Test
    @DisplayName("Deve lançar exceção quando dívida não encontrada")
    void deveLancarExcecaoQuandoDividaNaoEncontrada() {
        when(dividaRepository.buscarPorId("div-inexistente")).thenReturn(Optional.empty());

        var input = new SimularRenegociacaoBusinessInput("cli-test-123", "div-inexistente", 3);

        assertThatThrownBy(() -> useCase.executar(input))
                .isInstanceOf(DividaNaoEncontradaException.class)
                .hasMessageContaining("div-inexistente");
    }

    @Test
    @DisplayName("Deve lançar exceção quando dívida já está renegociada")
    void deveLancarExcecaoQuandoDividaJaRenegociada() {
        var divida = DividaTestFactory.criar(new BigDecimal("5000.00"), 200, StatusDivida.RENEGOCIADA);
        when(dividaRepository.buscarPorId("div-test-001")).thenReturn(Optional.of(divida));

        var input = new SimularRenegociacaoBusinessInput("cli-test-123", "div-test-001", 3);

        doThrow(new DividaNaoNegociavelException("div-test-001", StatusDivida.RENEGOCIADA))
                .when(validarElegibilidadeService).validar(any(), eq("cli-test-123"));

        assertThatThrownBy(() -> useCase.executar(input))
                .isInstanceOf(DividaNaoNegociavelException.class);
    }

    @Test
    @DisplayName("Deve lançar exceção quando dívida não pertence ao cliente")
    void deveLancarExcecaoQuandoDividaNaoPertenceAoCliente() {
        var divida = DividaTestFactory.criar(new BigDecimal("5000.00"), 200);
        when(dividaRepository.buscarPorId("div-test-001")).thenReturn(Optional.of(divida));

        var input = new SimularRenegociacaoBusinessInput("cli-outro", "div-test-001", 3);

        doThrow(new AcessoNegadoException("Dívida não pertence ao cliente informado."))
                .when(validarElegibilidadeService).validar(any(), eq("cli-outro"));

        assertThatThrownBy(() -> useCase.executar(input))
                .isInstanceOf(AcessoNegadoException.class);
    }
}
