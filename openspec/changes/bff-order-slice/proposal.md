# Proposal

Chunk: `bff-order-slice` (`docs/breakdown/chunks/22-bff-order-slice.md`).
Requisito do PRD: NF-02. Ajuda a provar PED-02, NF-03 e PAI-01 de ponta a ponta.

## Why

O backend já grava o pedido e o publica em um canal, mas nenhum cliente pode falar com ele. Falta provar que o pedido enviado ao BFF chega ao painel em até 5 s, mesmo quando uma das conexões cai.

## What Changes

- Criação do pedido pelo endereço da loja, com a resposta de acompanhamento do contrato.
- Fila, consulta de mudanças e canal de tempo real para o painel.
- Operação do canal acrescentada ao `api-contract`.
- Respostas do BFF conferidas com o contrato em todo build.
- O backend passa a informar os próximos estados do pedido e do pagamento, e se há reembolso a fazer.
- Teste no ambiente completo, no CI, que mede o tempo entre o envio e a chegada.
- ADR 0010: uma conexão com o backend por painel.

São quatro PRs empilhados: criação do pedido; fila e mudanças; tempo real; arquivamento.

### Provisório nesta fatia

| O que | Até |
|---|---|
| Duas lojas fictícias, só no ambiente local. Fora dele, toda loja responde 404 | `be-store-profile` |
| O código de acompanhamento é o ID do pedido, e o link ainda não abre página | `be-orders` |
| A chave de repetição é exigida e repassada, mas **repetir cria outro pedido** | `be-orders` |
| Tamanho, opção e observação são recusados, para não sumirem do pedido | `be-orders` |

### Fora do escopo

| O que | Chunk |
|---|---|
| Sessão do lojista e limite de requisições | `bff-auth` |
| Página da loja, acompanhamento e métricas | `bff-storefront` |
| Detalhe, mudança de estado, pedido manual e histórico | `bff-panel-operations` |
| Página que envia o pedido, e lista no app | `site-order-slice`, `app-order-slice` |

## Capabilities

### New Capabilities

- `storefront-ordering`: criação do pedido pelo cliente final, pelo endereço da loja.
- `dashboard-order-feed`: fila, mudanças e tempo real até o painel, atravessando o BFF.

### Modified Capabilities

- `client-api-contract`: descreve o canal e exige conferir as respostas do BFF.
- `bff-runtime`: tempo limite de uma conexão que fica aberta.
- `order-live-updates`: próximos estados junto do pedido.
- `log-privacy`: verificação de vazamento com pedido e canal também no BFF.

## Impact

- `bff/`, `api-contract/`, `backend/orders` e o job `local-environment` do CI.
- `docs/decisions/`, `README.md` e `CONTRIBUTING.md`.
- Dependência nova, só de teste: um validador de JSON Schema, gratuito e de código aberto.
