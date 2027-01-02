# Esgotado e pausa no app

| | |
|---|---|
| ID | `app-availability` |
| Área | App do painel (Compose) |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `app-design-system` (tema e componentes Compose) |
| Libera | `app-integration` |
| Requisitos do PRD | CAR-03, LOJ-03 |

## Unidades do inventário
- Esgotado e pausa

## Objetivo
Marcar produto ou opção como esgotado e pausar a loja.

## Dentro do escopo
- Esgotar produto ou opção com um toque
- Pausar e reabrir a loja

## Fora do escopo
- Edição do cardápio, só na web

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `app-design-system`: tema e componentes Compose.

## Entrega para os próximos
- Esgotado e pausa no app.

## Pronto quando
- As duas ações respondem com um toque e se desfazem com a API simulada.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo esgotando um topping e pausando a loja.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Ler "Para os próximos chunks" em [`app-order-queue`](38-app-order-queue.md).
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- A pausa termina sozinha?

## Para esta sessão, de `be-catalog`
- Esgotar não muda a versão do produto. Se um alvo não existe mais, a resposta é 404 e nada muda: recarregar e repetir.
- A mesma opção em vários produtos é uma cópia em cada um. Juntar pelos identificadores de grupo e opção ([ADR 0023](../../decisions/0023-keep-the-options-inside-each-product.md)).

## Para esta sessão, de `be-store-settings`
- A pausa diz o estado desejado e não tem versão. Repetir é seguro, também depois de uma resposta perdida.
- Retomar fora do horário não abre a loja: mostrar `availability` da resposta.

## Para esta sessão, de `app-order-detail`
- Ao ler `GET /stores/{id}`, acrescentar a cidade da loja à busca do mapa: `mapLinks`, em `OrderLinks.kt`, tem um `TODO`. Sem ela, o mapa pode achar a rua em outra cidade.
