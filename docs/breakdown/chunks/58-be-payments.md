# Pagamentos

| | |
|---|---|
| ID | `be-payments` |
| Área | Backend |
| Tamanho | M |
| Onda | 11 |
| Depende de | `be-orders` (pedido completo e link de acompanhamento) |
| Libera | `be-privacy`, `bff-storefront`, `bff-panel-operations` |
| Requisitos do PRD | PAG-01, PAG-02, PAG-03, SEG-08 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Chave Pix com nova autenticação, copia e cola com valor, confirmação manual, dinheiro com troco e cartão na entrega.

## Dentro do escopo
- Chave Pix com nova autenticação e registro da troca
- Copia e cola com valor
- Confirmação manual e devolução
- Dinheiro com troco e cartão na entrega
- Provedor atrás de uma interface

## Fora do escopo
- Confirmação automática (PAG-04)

## Parte de
- `be-orders`: pedido completo e link de acompanhamento.

## Entrega para os próximos
- Pagamentos e código Pix.

## Pronto quando
- O código Pix gerado é lido por um validador e a confirmação fica registrada.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger com o código Pix gerado e print de um app de banco lendo o valor certo, sem pagar.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- O preparo pode começar com o Pix pendente?
- Quem gera a imagem do QR code: servidor ou cliente?

## Para esta sessão, de `be-store-settings`
- Implementar `StorePaymentMethods`, em `:common`, e apagar `TemporaryPaymentMethodsConfig`. Até lá, só o ambiente local aceita dinheiro e cartão, e ninguém aceita Pix.
- Dar uma versão própria ao pagamento, em `stores.settings` ou na tabela do módulo, como em horários e entrega ([ADR 0026](../../decisions/0026-give-each-setting-of-a-store-its-own-version.md)).
- As lojas de exemplo precisam continuar aceitando dinheiro e cartão.

## Para esta sessão, de `be-orders`
- `GET /storefront/orders/{trackingCode}`, no backend, ainda não traz o código Pix.

## Para esta sessão, de `be-order-lifecycle`
- A trava, o registro e o aviso de uma mudança estão em `OrderLifecycle`, e `orders.order_events` já aceita mudanças de pagamento (`from_payment`, `to_payment`). A rota `payment-status` deve usar o mesmo caminho.
- `confirmPayment` já funciona ao concluir, só para dinheiro e cartão. Com Pix pendente, a resposta é `PAYMENT_NOT_CONFIRMED`.
- Os testes de Pix confirmam o pagamento direto no banco. Trocar pela rota.

## Para esta sessão, de `app-order-detail`
- O app não oferece desfazer uma confirmação do Pix, porque o design não tem essa tela. O contrato permite.
