# Design

Decisões tomadas por um agente Opus em 2026-12-26, a pedido do mantenedor, e provadas em um protótipo fora do repositório.

## Context

O BFF é o único cliente do backend (ADR 2) e vai renderizar o site (ADR 4). O contrato define a lista fechada de erros (ADR 6). O backend já tem máscara de log, convenção de rastreamento e teste de vazamento.

## Goals / Non-Goals

**Goals:** o cliente sempre recebe um erro do contrato; nenhuma chamada fica presa; nenhum dado pessoal nos logs.

**Non-Goals:** rotas, sessão, HTML e cache.

## Decisions

### D1. Um módulo, com a mesma stack do backend

`:bff` usa MVC com virtual threads. O MVC atende o tempo real por SSE. WebFlux foi descartado, porque traria um segundo modelo de programação sem necessidade medida. O ArchUnit impede que `storefront` e `dashboard` dependam um do outro quando existirem.

### D2. Copiar a proteção de logs

São poucas linhas, com um uso em cada aplicação. Um módulo comum exigiria uma área nova e mudaria as fronteiras. Reavaliar se surgir um terceiro uso.

### D3. Cliente do backend

- Interfaces `@HttpExchange`, que obrigam o endereço a ter um modelo e mantêm valores fora das métricas.
- 1 s para conectar e 5 s no total, incluindo o corpo.
- **Sem repetição.** O cliente já repete com `Idempotency-Key`. Repetir nos dois lados multiplicaria a carga quando o backend está mal.
- **Sem circuit breaker.** Há uma dependência só, e o tempo limite já protege.
- Sem o endereço do backend, a subida falha.

### D4. Tradução de erros

| Backend | Cliente recebe |
|---|---|
| 4xx do contrato | O mesmo erro |
| Código desconhecido, corpo inválido, ou 405, 406 e 415 | 500 `INTERNAL_ERROR` |
| 500, ou resposta ilegível | 500 `INTERNAL_ERROR` |
| 502, 503, 504, conexão recusada ou tempo esgotado | 503 `SERVICE_UNAVAILABLE`, com `Retry-After` |

Repassar um código desconhecido foi descartado, porque um defeito chegaria calado ao cliente. Os códigos são enums, e um teste os compara com `api-contract/openapi.yaml`.

### D5. Pronto mesmo sem o backend

Se o BFF saísse do ar junto, o cliente perderia o 503 do contrato. `/actuator/health` consulta o backend e serve ao ambiente local, que assim acusa um endereço errado.

### D6. O BFF inicia o rastreamento

Qualquer pessoa pode enviar `traceparent`, então o que vem do cliente é ignorado. O BFF envia o seu ao backend.

### D7. Identidade do BFF

Por enquanto, só a rede separa o backend. A sessão vem com `be-auth` e `bff-auth`, e um segredo entre serviços é decidido em `deploy`.

## Risks / Trade-offs

- [As duas cópias da máscara podem divergir] → `CONTRIBUTING.md` avisa, e os testes são os mesmos.
- [Nenhum teste percebe a falta do tempo de conexão] → Medido no ambiente local: 1 s com o backend parado.
- [`/actuator/health` chama o backend] → `deploy` não deve expô-lo.

## Migration Plan

Duas entregas: a aplicação, com saúde, erros próprios e proteção de logs; depois, falhas do backend, imagem e ambiente local.
