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

## Perguntas respondidas
- **Expirar:** um pedido sem resposta não expira sozinho no M1.
- **Desfazer:** não desfaz. Um passo errado termina em cancelamento, com motivo.
- **Loja bloqueada:** o cliente continua sem acompanhar o pedido dela (404).
- As decisões e as alternativas estão no [ADR 0030](../../decisions/0030-record-each-change-of-an-order-with-its-account.md) e no `design.md` da mudança arquivada.

## Para os próximos chunks
- As notas de cada sessão estão nos arquivos de `be-payments`, `be-order-history`, `be-privacy`, `bff-storefront` e `bff-panel-operations`.
