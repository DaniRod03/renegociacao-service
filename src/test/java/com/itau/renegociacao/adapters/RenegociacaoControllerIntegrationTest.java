package com.itau.renegociacao.adapters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itau.renegociacao.adapters.inbound.dto.request.EfetivarRequest;
import com.itau.renegociacao.adapters.inbound.dto.request.SimularRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Teste de integração — sobe o contexto Spring completo com:
 * - H2 em memória (banco real em memória)
 * - EmbeddedKafka (broker Kafka em memória, sem Docker)
 * - MockMvc (chamadas HTTP reais ao controller)
 *
 * Dados carregados via data.sql automaticamente.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("default")
@Transactional
@EmbeddedKafka(
        partitions = 1,
        topics = {"acordo-efetivado"},
        brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"}
)
@DisplayName("RenegociacaoController — testes de integração")
class RenegociacaoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /renegociacao/simular deve retornar 12 opções de parcelamento")
    void deveRetornarSimulacoesParaTodosOsPlanos() throws Exception {
        mockMvc.perform(get("/renegociacao/simular")
                        .param("clienteId", "cli-123")
                        .param("dividaId", "div-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12))
                .andExpect(jsonPath("$[0].numeroParcelas").value(1))
                .andExpect(jsonPath("$[11].numeroParcelas").value(12))
                .andExpect(jsonPath("$[0].valorFinal").isNumber())
                .andExpect(jsonPath("$[0].valorParcela").isNumber());
    }

    @Test
    @DisplayName("POST /renegociacao/simular deve retornar simulação para parcelas específicas")
    void deveSimularParcelasEspecificas() throws Exception {
        var request = new SimularRequest("cli-123", "div-001", 6);

        mockMvc.perform(post("/renegociacao/simular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroParcelas").value(6))
                .andExpect(jsonPath("$.valorFinal").isNumber())
                .andExpect(jsonPath("$.percentualDesconto").isNumber());
    }

    @Test
    @DisplayName("POST /renegociacao/efetivar deve criar acordo e retornar 200")
    void deveEfetivarAcordoComSucesso() throws Exception {
        var request = new EfetivarRequest("cli-123", "div-002", 3);

        mockMvc.perform(post("/renegociacao/efetivar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acordoId").isNotEmpty())
                .andExpect(jsonPath("$.clienteId").value("cli-123"))
                .andExpect(jsonPath("$.numeroParcelas").value(3))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.valorFinal").isNumber());
    }

    @Test
    @DisplayName("GET /renegociacao/simular deve retornar 404 para dívida inexistente")
    void deveRetornar404ParaDividaInexistente() throws Exception {
        mockMvc.perform(get("/renegociacao/simular")
                        .param("clienteId", "cli-123")
                        .param("dividaId", "div-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    @Test
    @DisplayName("POST /renegociacao/efetivar deve retornar 422 para dívida já renegociada")
    void deveRetornar422ParaDividaJaRenegociada() throws Exception {
        var request = new EfetivarRequest("cli-789", "div-005", 1);

        mockMvc.perform(post("/renegociacao/efetivar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    @Test
    @DisplayName("POST /renegociacao/simular deve retornar 400 para parcelas inválidas")
    void deveRetornar400ParaParcelasInvalidas() throws Exception {
        var request = new SimularRequest("cli-123", "div-001", 15);

        mockMvc.perform(post("/renegociacao/simular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
