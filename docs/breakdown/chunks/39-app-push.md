# Push no Android

| | |
|---|---|
| ID | `app-push` |
| Área | App do painel (Compose) |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `app-integration` |
| Requisitos do PRD | PAI-03 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Recebimento de push com o app fechado e abertura no pedido certo.

## Dentro do escopo
- Permissão de notificação
- Recebimento com o app fechado
- Abertura no pedido certo

## Fora do escopo
- Envio (`be-push`)
- Push no iOS (M2)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.

## Entrega para os próximos
- Push no Android.

## Pronto quando
- Um push de teste toca com o app fechado e abre o pedido.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do push chegando com o app fechado.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Ler "Para os próximos chunks" em [`app-order-queue`](38-app-order-queue.md).
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como lidar com fabricantes que matam apps em segundo plano?
