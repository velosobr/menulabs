# Histórico e total do dia

| | |
|---|---|
| ID | `be-order-history` |
| Área | Backend |
| Tamanho | S |
| Onda | 12 |
| Depende de | `be-order-lifecycle` (mudanças de estado e registro de eventos) |
| Libera | `bff-panel-operations` |
| Requisitos do PRD | PAI-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Consulta de pedidos passados e total vendido no dia, no fuso da loja.

## Dentro do escopo
- Consulta de pedidos passados
- Total vendido no dia no fuso da loja

## Fora do escopo
- Relatórios avançados (depois do M2)

## Parte de
- `be-order-lifecycle`: mudanças de estado e registro de eventos.

## Entrega para os próximos
- Histórico e total do dia.

## Pronto quando
- A consulta devolve o total correto na virada do dia no fuso da loja.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger com o total correto na virada do dia.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- O total conta pedidos concluídos ou pagamentos confirmados?

## Para esta sessão, de `be-order-lifecycle`
- `orders.order_events` tem o instante de cada mudança. A virada do dia pode usar o instante do pedido, da conclusão ou do recebimento: decidir qual.
- `GET /stores/{storeId}/orders/{orderId}`, no backend, já abre um pedido encerrado, com o registro completo.
