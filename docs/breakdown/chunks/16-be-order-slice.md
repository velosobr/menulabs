# Fatia do pedido no backend

| | |
|---|---|
| ID | `be-order-slice` |
| Área | Backend |
| Tamanho | M |
| Onda | 4 |
| Depende de | `be-tenant-isolation` (isolamento por loja e base de testes de invasão), `shared-kernel` (código Kotlin das regras, comum a backend, BFF e app), `api-contract` (contratos, modelo de erros e dados de exemplo) |
| Libera | `bff-order-slice` |
| Requisitos do PRD | PED-02, NF-03, PAI-01 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Pedido mínimo gravado com segurança e publicado em um canal de tempo real com recuperação após queda.

## Dentro do escopo
- Pedido mínimo gravado em uma transação
- Evento publicado depois da gravação
- Canal de tempo real com recuperação do que foi perdido
- ADR 5

## Fora do escopo
- Cardápio, taxas e proteção contra repetição (`be-orders`)
- Estados além de recebido (`be-order-lifecycle`)

## Parte de
- `be-tenant-isolation`: isolamento por loja e base de testes de invasão.
- `shared-kernel`: código Kotlin das regras, comum a backend, BFF e app.
- `api-contract`: contratos, modelo de erros e dados de exemplo.

## Entrega para os próximos
- Pedido mínimo gravado e canal de tempo real.

## Pronto quando
- Um pedido criado pela API é gravado e chega a um consumidor de teste, mesmo após reconexão.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger criando um pedido e log do evento chegando ao consumidor após reconexão.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas respondidas
- **Canal:** SSE, com a consulta `order-changes` do contrato como alternativa ([ADR 0009](../../decisions/0009-send-order-changes-with-server-sent-events.md)).
- **O que se perdeu sem rede:** o painel volta com o último cursor recebido, e o backend envia tudo desde então. Se não puder garantir isso, responde 410 com `CURSOR_EXPIRED`, e o painel carrega a fila de novo.

## Para os próximos chunks
- `bff-order-slice`: a operação do canal ainda não está em `api-contract`. O pedido do backend não tem `source`, `nextStatuses`, `cancellation`, `address`, `trackingUrl` nem `events`, que o contrato exige.
- `be-auth`: conferir o acesso à loja nas rotas de pedido, também durante um canal já aberto.
- `be-catalog`: substituir `TemporaryMenuConfig`.
