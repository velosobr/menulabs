# Proposal

Chunk: `bff-scaffolding` (`docs/breakdown/chunks/07-bff-scaffolding.md`).

## Why

Site, painel web e app falam só com o BFF. Antes da primeira rota, ele precisa subir, chamar o backend com limite de tempo e responder sempre com os erros do contrato, mesmo com o backend fora do ar.

## What Changes

- Aplicação `:bff`, em Spring MVC com virtual threads.
- Cliente do backend com tempo limite e tradução de erros para a lista do contrato.
- Saúde: `/actuator/health` consulta o backend; a prontidão não depende dele.
- Rastreamento único entre BFF e backend, iniciado pelo BFF.
- Máscara de log e teste de vazamento, como no backend.
- BFF no ambiente local completo, na porta 8081.
- Chunk ajustado: o entregável troca o Swagger do BFF por log e respostas, porque ainda não há rota e o contrato já tem uma página.

As decisões foram tomadas por um agente, a pedido do mantenedor.

### Fora do escopo

| O que | Chunk |
|---|---|
| Sessão, limite de requisições, cabeçalhos de segurança e `Retry-After` do 429 | `bff-auth` |
| HTML, CSP e compressão | `site-foundation` |
| Primeira rota, tamanho do corpo e respostas conferidas com o contrato | `bff-order-slice` |
| Cache | `bff-storefront` |
| Versão do app e 410 | `bff-panel-operations` |
| Cabeçalhos de proxy e prova de identidade entre serviços | `deploy` |

## Capabilities

### New Capabilities

- `bff-runtime`: subida, saúde, falhas do backend e rastreamento do BFF.

### Modified Capabilities

- `log-privacy`: as mesmas proteções valem para o BFF.

## Impact

- `bff/`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `compose.yaml`, `backend/Dockerfile`.
- `.github/`: ambiente local também roda para o BFF, e o Dependabot cobre a imagem dele.
- `README.md`, `CONTRIBUTING.md` e o arquivo do chunk.
