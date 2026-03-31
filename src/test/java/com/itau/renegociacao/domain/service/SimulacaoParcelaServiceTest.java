package com.itau.renegociacao.domain.service;

import com.itau.renegociacao.domain.DividaTestFactory;
import com.itau.renegociacao.domain.model.SimulacaoParcela;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("SimulacaoParcela — regras de negócio")
class SimulacaoParcelaServiceTest {

    private SimulacaoParcelaService service;

    @BeforeEach
    void setUp() {
        service = new SimulacaoParcelaService();
    }

    @Nested
    @DisplayName("Desconto base por idade da dívida")
    class DescontoBaseTest {

        @ParameterizedTest(name = "{0} dias → {1}% de desconto")
        @CsvSource({
                "30,   0.10",
                "90,   0.10",
                "91,   0.20",
                "180,  0.20",
                "181,  0.35",
                "365,  0.35",
                "366,  0.50",
                "730,  0.50",
                "731,  0.70",
                "1095, 0.70",
                "1096, 0.90",
                "2000, 0.90",
        })
        void deveCalcularDescontoBasePorIdade(long dias, String esperado) {
            BigDecimal desconto = service.calcularDesconto(dias, 1);
            assertThat(desconto).isEqualByComparingTo(new BigDecimal(esperado));
        }
    }

    @Nested
    @DisplayName("Redutor progressivo por número de parcelas")
    class RedutorParcelasTest {

        @ParameterizedTest(name = "{0} parcelas → desconto final {1}% (dívida de 731 dias = base 70%)")
        @CsvSource({
                "1,  0.70",
                "2,  0.65",
                "3,  0.65",
                "4,  0.60",
                "6,  0.60",
                "7,  0.50",
                "12, 0.50",
        })
        void deveReduzirDescontoComMaisParcelas(int parcelas, String esperado) {
            BigDecimal desconto = service.calcularDesconto(731, parcelas);
            assertThat(desconto).isEqualByComparingTo(new BigDecimal(esperado));
        }

        @Test
        @DisplayName("Desconto nunca deve ser negativo")
        void descontoNuncaDeveSerNegativo() {
            // Dívida nova (10 dias, base 10%) com 12 parcelas (redutor 20%) → não pode ser negativo
            BigDecimal desconto = service.calcularDesconto(10, 12);
            assertThat(desconto).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("Cálculo completo da simulação")
    class SimulacaoCompletaTest {

        @Test
        @DisplayName("Deve calcular juros simples de 3% ao mês corretamente")
        void deveAplicarJurosSimplesDeTreePorCento() {
            // valorAtualizado = 1000, parcelas = 1 → juros = 1000 * (1 + 0.03 * 1) = 1030
            var divida = DividaTestFactory.criar(new BigDecimal("1000.00"), 100);
            SimulacaoParcela simulacao = service.calcular(divida, 1);

            assertThat(simulacao.valorComJuros()).isEqualByComparingTo(new BigDecimal("1030.00"));
        }

        @Test
        @DisplayName("Deve calcular valor final descontado corretamente")
        void deveCalcularValorFinalComDesconto() {
            // valorAtualizado = 1000, 100 dias (desconto base 20%), 1 parcela (sem redutor)
            // valorComJuros = 1000 * 1.03 = 1030
            // desconto = 1030 * 0.20 = 206
            // valorFinal = 1030 - 206 = 824
            var divida = DividaTestFactory.criar(new BigDecimal("1000.00"), 100);
            SimulacaoParcela simulacao = service.calcular(divida, 1);

            assertThat(simulacao.valorFinal()).isEqualByComparingTo(new BigDecimal("824.00"));
        }

        @Test
        @DisplayName("Deve calcular valor da parcela corretamente")
        void deveCalcularValorDaParcela() {
            var divida = DividaTestFactory.criar(new BigDecimal("1000.00"), 100);
            SimulacaoParcela simulacao = service.calcular(divida, 4);

            // 4 parcelas → redutor 10% → desconto = 20% - 10% = 10%
            // valorComJuros = 1000 * (1 + 0.03 * 4) = 1120
            // desconto = 1120 * 0.10 = 112
            // valorFinal = 1120 - 112 = 1008
            // valorParcela = 1008 / 4 = 252
            assertThat(simulacao.valorParcela()).isEqualByComparingTo(new BigDecimal("252.00"));
        }

        @Test
        @DisplayName("Deve lançar exceção para número de parcelas inválido")
        void deveLancarExcecaoParaParcelasInvalidas() {
            var divida = DividaTestFactory.criar(new BigDecimal("1000.00"), 100);

            assertThatThrownBy(() -> service.calcular(divida, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("entre 1 e 12");

            assertThatThrownBy(() -> service.calcular(divida, 13))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("entre 1 e 12");
        }
    }
}