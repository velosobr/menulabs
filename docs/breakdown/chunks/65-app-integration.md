# Integração do app

| | |
|---|---|
| ID | `app-integration` |
| Área | App do painel (Compose) |
| Tamanho | M |
| Onda | 14 |
| Depende de | `app-auth` (sessão do lojista no app), `app-order-detail` (atendimento do pedido no app), `app-manual-order` (pedido manual no app), `app-history` (histórico no app), `app-availability` (esgotado e pausa no app), `app-push` (push no Android), `app-desktop` (app instalado no desktop), `bff-panel-operations` (API real da operação para app e web) |
| Libera | `release-e2e` |
| Requisitos do PRD | PAI-01, PAI-02, PAI-03, PED-06 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Troca dos stubs pelo BFF real em Android e desktop.

## Dentro do escopo
- Troca dos stubs pelo BFF
- Push real de ponta a ponta
- Tratamento de falhas

## Fora do escopo
- Novas telas

## Parte de
- `app-auth`: sessão do lojista no app.
- `app-order-detail`: atendimento do pedido no app.
- `app-manual-order`: pedido manual no app.
- `app-history`: histórico no app.
- `app-availability`: esgotado e pausa no app.
- `app-push`: push no Android.
- `app-desktop`: app instalado no desktop.
- `bff-panel-operations`: API real da operação para app e web.

## Entrega para os próximos
- App funcionando de ponta a ponta.

## Pronto quando
- O lojista atende um pedido do recebimento à conclusão contra o backend real.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo atendendo um pedido real até a conclusão.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.

## Perguntas em aberto para a sessão do chunk
- O que acontece se dois aparelhos mudam o mesmo pedido?

## Para esta sessão, de `app-order-detail`
- As ações do pedido estão prontas e desligadas. Apagar `menulabs.order-actions` de `gradle.properties`, dos dois `build.gradle.kts`, de `AppConfig` e de `dashboardModule`, e refazer o caminho contra o BFF.
- `OrderJourneyTest` ainda não aceita nem conclui pedidos.
