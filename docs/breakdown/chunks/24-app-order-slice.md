# Fatia do pedido no app

| | |
|---|---|
| ID | `app-order-slice` |
| Área | App do painel (Compose) |
| Tamanho | S |
| Onda | 6 |
| Depende de | `app-scaffolding` (estrutura, navegação e cliente HTTP do app), `bff-order-slice` (criação de pedido e tempo real para os clientes) |
| Libera | `m0-gate` |
| Requisitos do PRD | PAI-01, PAI-04 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Cliente de tempo real com reconexão e lista mínima de pedidos.

## Dentro do escopo
- Cliente de tempo real com reconexão
- Lista mínima de pedidos em Android e desktop

## Fora do escopo
- Alerta sonoro e fila completa (`app-order-queue`)
- Login (`app-auth`)

## Parte de
- `app-scaffolding`: estrutura, navegação e cliente HTTP do app.
- `bff-order-slice`: criação de pedido e tempo real para os clientes.

## Entrega para os próximos
- Cliente de tempo real do app.

## Pronto quando
- A lista em Android e desktop recebe o pedido novo e se recupera após queda de rede.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do pedido aparecendo em Android e desktop, com queda e volta da rede.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.

## Perguntas em aberto para a sessão do chunk
- O que o app faz quando volta de segundo plano?
