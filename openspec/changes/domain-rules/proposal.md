# Proposal

Chunk: `domain-rules` (`docs/breakdown/chunks/01-domain-rules.md`).
Requisitos do PRD: PED-02, PED-03, CAR-02, LOJ-04 e NF-06.

## Why

Backend, BFF, app, site e painel web vão aplicar as mesmas regras de preço, opções e estados, em duas linguagens. Sem uma definição única e testável antes do código, cada um chegaria a um total diferente.

## What Changes

- Glossário do domínio, com o nome de cada conceito em português e em inglês.
- Regras de opções, tamanhos, total, entrega, horário, estados do pedido e do pagamento.
- Exemplos em JSON na nova pasta `domain-examples/`, sob Apache-2.0, para os testes em Kotlin e TypeScript.
- PRD atualizado onde as regras o detalham: CAR-02 e estados do pedido.
- CI passa a conhecer a nova pasta e quem depende dela.

As decisões foram tomadas por um agente, a pedido do mantenedor. As hipóteses que ele precisa confirmar estão no `design.md`.

### Fora do escopo

| O que | Chunk |
|---|---|
| Código Kotlin das regras | `shared-kernel` |
| Código TypeScript das regras | `site-assembly`, `site-cart` |
| Formato da API e textos de erro | `api-contract` e clientes |
| Proteção contra pedido repetido | `be-orders` |
| Quem pode agir em cada loja | `be-auth`, `be-order-lifecycle` |
| Prazo de retenção de dados | `be-privacy` |
| Pizza meio a meio | M2 |

## Capabilities

### New Capabilities

- `product-pricing`: escolha de tamanho e opções e o preço unitário resultante.
- `order-pricing`: subtotal, entrega, pedido mínimo, total, troco e o que o pedido guarda.
- `order-lifecycle`: estados do pedido e suas condições.
- `payment-lifecycle`: estados do pagamento e devolução.
- `store-availability`: quando a loja aceita pedidos.

### Modified Capabilities

Nenhuma.

## Impact

- `docs/domain/`, `domain-examples/`, `PRD.md`, `LICENSING.md`.
- `.github/scripts/affected-areas.sh` e seu teste.
- Nenhum código de aplicação.
