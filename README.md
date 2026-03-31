# renegociacao-service

Microsserviço de Renegociação de Dívidas — proposta de modernização do sistema legado de cobrança e renegociação do Itaú.

## Tecnologias

- Java 21
- Spring Boot 3.5
- Spring Data JPA + H2 (desenvolvimento) / PostgreSQL (produção)
- Spring Kafka + EmbeddedKafka (testes)
- Lombok
- JUnit 5 + Mockito + MockMvc

## Arquitetura

O projeto segue a **Arquitetura Hexagonal (Ports and Adapters)** com **DDD**:

```
src/main/java/com/itau/renegociacao/
├── domain/
│   ├── model/          # Entidades e value objects (Divida, Acordo, SimulacaoParcela)
│   └── ports/          # Interfaces de entrada e saída (contratos do domínio)
├── application/
│   └── usecase/        # Casos de uso (SimularRenegociacaoUseCase, EfetivarAcordoUseCase)
├── adapters/
│   ├── inbound/        # Controllers REST
│   └── outbound/       # Repositórios JPA, publishers Kafka
└── infrastructure/     # Configurações Spring, exception handler
```

## Como executar

### Pré-requisitos
- Java 21+
- Maven 3.8+

### Rodando localmente (profile dev — sem Kafka)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

O profile `dev` usa o `LogEventPublisher` — os eventos são logados no console ao invés de publicados no Kafka. Não é necessário Docker ou Kafka rodando localmente.

### Rodando testes

```bash
mvn test
```

Os testes de integração usam **EmbeddedKafka** e **H2 em memória** — nenhuma dependência externa necessária.

## Endpoints

### Simular todas as opções de parcelamento
```
GET /renegociacao/simular?clienteId={clienteId}&dividaId={dividaId}
```

**Resposta:**
```json
[
  {
    "numeroParcelas": 1,
    "valorOriginalDivida": 5000.00,
    "valorComJuros": 5150.00,
    "percentualDesconto": 0.10,
    "valorDesconto": 515.00,
    "valorFinal": 4635.00,
    "valorParcela": 4635.00
  },
  ...
]
```

### Simular parcelamento específico
```
POST /renegociacao/simular
Content-Type: application/json

{
  "clienteId": "cli-123",
  "dividaId": "div-001",
  "numeroParcelas": 6
}
```

### Efetivar acordo
```
POST /renegociacao/efetivar
Content-Type: application/json

{
  "clienteId": "cli-123",
  "dividaId": "div-001",
  "numeroParcelas": 6
}
```

**Resposta:**
```json
{
  "acordoId": "uuid-gerado",
  "clienteId": "cli-123",
  "dividaId": "div-001",
  "numeroParcelas": 6,
  "valorFinal": 4200.00,
  "valorParcela": 700.00,
  "percentualDesconto": 0.10,
  "status": "ATIVO",
  "efetivadoEm": "2026-03-29T10:00:00"
}
```

## Dados de exemplo (carregados automaticamente)

| dividaId | clienteId | valorAtualizado | Idade | Status     |
|----------|-----------|-----------------|-------|------------|
| div-001  | cli-123   | R$ 5.800        | 60d   | ATIVA      |
| div-002  | cli-123   | R$ 15.200       | 200d  | ATIVA      |
| div-003  | cli-456   | R$ 4.100        | 400d  | NEGATIVADA |
| div-004  | cli-789   | R$ 11.500       | 900d  | ATIVA      |
| div-005  | cli-789   | R$ 2.500        | 30d   | RENEGOCIADA|

## H2 Console

Disponível em: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:renegociacaodb`
- User: `sa` / Password: (vazio)

## Regras de negócio

### Juros simples
`valorComJuros = valorAtualizado * (1 + 0.03 * numeroParcelas)`

### Desconto base por idade da dívida
| Idade          | Desconto |
|----------------|----------|
| Até 90 dias    | 10%      |
| 91–180 dias    | 20%      |
| 181–365 dias   | 35%      |
| 1–2 anos       | 50%      |
| 2–3 anos       | 70%      |
| Acima de 3 anos| 90%      |

### Redutor por número de parcelas
| Parcelas  | Redutor |
|-----------|---------|
| 1         | 0%      |
| 2–3       | 5%      |
| 4–6       | 10%     |
| 7–12      | 20%     |

`descontoFinal = descontoBase - redutor`
