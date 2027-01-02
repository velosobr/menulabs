# Ciclo de vida do pedido

| | |
|---|---|
| ID | `be-order-lifecycle` |
| Área | Backend |
| Tamanho | M |
| Onda | 11 |
| Depende de | `be-orders` (pedido completo e link de acompanhamento) |
| Libera | `be-order-history`, `be-privacy`, `bff-storefront` |
| Requisitos do PRD | PED-06 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Mudanças de estado, recusa e cancelamento com motivo e registro de quem fez e quando.

## Dentro do escopo
- Transições válidas do pedido
- Recusa e cancelamento com motivo
- Registro de quem fez e quando
- Aviso em tempo real de cada mudança

## Fora do escopo
- Estado do pagamento (`be-payments`)

## Parte de
- `be-orders`: pedido completo e link de acompanhamento.

## Entrega para os próximos
- Mudanças de estado e registro de eventos.

## Pronto quando
- Todas as transições válidas passam, e as inválidas são recusadas.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger percorrendo todos os estados e print da linha do tempo registrada.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- Pedido sem resposta expira sozinho?
- Dá para desfazer um toque errado?

## Para esta sessão, de `be-admin`
- Decidir se o cliente ainda acompanha um pedido de uma loja bloqueada. Uma rota com `{storeId}` já recusa sozinha; uma que usa só o código do pedido precisa perguntar a `StoreBlocks`.

## Para esta sessão, de `be-orders`
- Um pedido manual já nasce `ACCEPTED`, na versão 2. Falta registrar quem o lançou e as duas mudanças.
- `GET /storefront/orders/{trackingCode}`, no backend, já responde 404 para uma loja bloqueada. Confirmar ou mudar essa decisão. Falta nela o motivo da recusa ou do cancelamento.
- Mudar o estado não muda `idempotency_key`: a repetição do envio devolve o pedido como está.

## Para esta sessão, de `app-order-detail`
- O app pede o estado desejado e, depois de um 409 ou de uma resposta perdida, lê `GET /orders/{id}`. Pedir o estado atual precisa dar 200 sem criar registro.
- O aviso "João já começou o preparo" vem do último item de `events`, com `actor`.
- `confirmPayment` confirma e conclui em uma transação só. O pedido precisa chegar já concluído.
