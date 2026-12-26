# Proposal

Chunk: `shared-kernel` (`docs/breakdown/chunks/04-shared-kernel.md`).
Requisitos do PRD: PED-02 e NF-06.

## Why

O backend calcula o total oficial, e o app mostra a prévia do pedido manual. Se cada um tivesse o próprio cálculo, a loja veria um valor e o cliente pagaria outro.

## What Changes

- Módulo `:shared`, em Kotlin Multiplatform, com dinheiro, erros, preço do produto, total do pedido e estados do pedido e do pagamento.
- Os exemplos de `domain-examples/` passam a rodar como testes.
- Plugin de build para módulos multiplataforma.
- CodeQL passa a analisar o módulo.
- Chunk ajustado: o Android usa o artefato JVM, em vez de um alvo próprio, e o BFF não usa o módulo agora.

As decisões foram tomadas por um agente, a pedido do mantenedor.

### Fora do escopo

| O que | Chunk |
|---|---|
| Horário da loja | `be-store-settings` |
| Cor da loja e monograma | `site-foundation`, `web-store-identity`, `be-store-profile` |
| Regras em TypeScript | `site-assembly`, `site-cart` |
| Gravação e API | `be-orders`, `be-order-lifecycle`, `be-payments` |
| Módulo Android que usa o `:shared` | `app-scaffolding` |

## Capabilities

### New Capabilities

- `shared-domain-rules`: uma única implementação em Kotlin das regras de preço e de estados.

### Modified Capabilities

Nenhuma. As regras são as de `product-pricing`, `order-pricing`, `order-lifecycle` e `payment-lifecycle`.

## Impact

- `shared/`, `build-logic/convention`, `settings.gradle.kts`, `.github/workflows/codeql.yml`.
- `docs/breakdown/chunks/04-shared-kernel.md`.
- Nenhuma dependência nova de produção.
