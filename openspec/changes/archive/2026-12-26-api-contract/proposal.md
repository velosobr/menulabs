# Proposal

Chunk: `api-contract` (`docs/breakdown/chunks/05-api-contract.md`).
Requisitos do PRD: nenhum direto. O contrato serve às telas de site, web e app.

## Why

As telas são feitas antes do backend. Sem um contrato com exemplos, cada área inventaria os próprios dados, e a integração descobriria as diferenças. Um app instalado também pode ficar meses sem atualizar, e a API não pode quebrá-lo.

## What Changes

- `api-contract/openapi.yaml`: as 43 operações entre os clientes e o BFF, com exemplos fictícios da loja Açaí do Brunão.
- Modelo de erros, com a lista fechada de códigos.
- CI valida o contrato e os exemplos, compara os exemplos com `domain-examples/` e recusa quebra sem aviso.
- Swagger navegável, gerado pelo CI em um arquivo só.
- ADR 6: contrato escrito antes, que só cresce.
- Chunk ajustado: o contrato entre BFF e backend nasce do código de cada `be-*`, e os exemplos cobrem as unidades que têm tela.
- `docs/domain/rules.md` ganha os dados da loja que faltavam: WhatsApp, endereço e recebedor do Pix.

As decisões foram tomadas por um agente, a pedido do mantenedor.

### Fora do escopo

| O que | Chunk |
|---|---|
| Implementação dos endpoints | `be-*` e `bff-*` |
| Tipos gerados em TypeScript | `web-scaffolding`, `site-foundation` |
| DTOs em Kotlin | cada área |
| Canal de tempo real | `be-order-slice` |
| Transporte da sessão | `be-auth`, `bff-auth` |
| Formatos e tamanho de imagem | `be-media` |

## Capabilities

### New Capabilities

- `client-api-contract`: contrato, erros, exemplos e regras de mudança da API usada pelos clientes.

### Modified Capabilities

Nenhuma. O backend passa a usar os códigos novos quando implementar cada operação.

## Impact

- `api-contract/`, `docs/decisions/`, `docs/domain/rules.md`, `docs/breakdown/chunks/05-api-contract.md`.
- `.github/`: job novo, mapa de áreas e Dependabot. `api-contract` deixa de ser área Gradle.
- Dependências de desenvolvimento: Redocly CLI e Swagger UI. No CI, a imagem do oasdiff.
