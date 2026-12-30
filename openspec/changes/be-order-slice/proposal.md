# Proposal

Chunk: `be-order-slice` (`docs/breakdown/chunks/16-be-order-slice.md`).
Requisitos do PRD: PED-02, NF-03 e PAI-01.

## Why

A arquitetura ainda não foi provada com um pedido de verdade. Antes do BFF, do site e do app, o backend precisa gravar um pedido sem perdê-lo e avisar o painel, mesmo quando a conexão cai.

## What Changes

- Primeiro módulo de negócio do backend, com as primeiras tabelas de loja.
- Criação de um pedido mínimo pela API, com o total calculado no servidor.
- Fila de pedidos com o ponto de partida para acompanhar as mudanças.
- Canal de tempo real por SSE, que retoma do último evento recebido.
- Consulta do que mudou desde um ponto, já prevista no contrato dos clientes.
- Erros de regra do domínio no formato de erro do backend.
- ADR 0009, que responde à decisão 5 da seção 10.2 do PRD.

São três PRs empilhados: criação do pedido; mudanças e tempo real; arquivamento.

O pedido mínimo é só de retirada, com produtos sem tamanho nem opções. Até `be-catalog`, só o ambiente local tem produtos, iguais em qualquer loja e fictícios.

### Fora do escopo

| O que | Chunk |
|---|---|
| Cardápio, preços reais e taxas | `be-catalog`, `be-store-settings` |
| Tamanhos, opções, entrega, chave de repetição, link de acompanhamento e pedido manual | `be-orders` |
| Estados além de recebido | `be-order-lifecycle` |
| Pix | `be-payments` |
| Quem pode criar, ver e acompanhar pedidos | `be-auth` |
| Tempo real até os clientes, e a operação no `api-contract` | `bff-order-slice` |
| Push | `be-push` |

## Capabilities

### New Capabilities

- `order-placement`: criação do pedido, com total calculado no servidor e confirmação só depois de gravado.
- `order-live-updates`: fila, canal de tempo real e recuperação do que foi perdido.

### Modified Capabilities

- `error-contract`: erros de regra do domínio.
- `log-privacy`: verificação de vazamento também no pedido real e no canal de tempo real.

## Impact

- Novo módulo `:backend:orders`; `backend/app` e `backend/common`.
- `:backend:common` passa a depender de `:shared`.
- `docs/decisions/`. Nenhuma dependência nova no projeto.
- `api-contract/` não muda.
