# Histórico no app

| | |
|---|---|
| ID | `app-history` |
| Área | App do painel (Compose) |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `app-design-system` (tema e componentes Compose) |
| Libera | `app-integration` |
| Requisitos do PRD | PAI-05 |

## Unidades do inventário
- Histórico e total do dia

## Objetivo
Pedidos passados e total vendido no dia.

## Dentro do escopo
- Pedidos passados
- Total do dia

## Fora do escopo
- Consulta sem internet (PAI-06, M2)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `app-design-system`: tema e componentes Compose.

## Entrega para os próximos
- Histórico no app.

## Pronto quando
- A lista e o total aparecem com dados simulados, inclusive no dia sem vendas.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints com e sem vendas no dia.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Ler "Para os próximos chunks" em [`app-order-queue`](38-app-order-queue.md).
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Que filtros o lojista usa de verdade?

## Para esta sessão, de `app-order-detail`
- O detalhe de um pedido encerrado já existe (`OrderDetails`), com registro, WhatsApp e mapa, e sem ações.
- Um pedido `COMPLETED` e pago aceita `REFUNDED`, mas o app só oferece a devolução de recusados e cancelados, como no design.
