# Fila de pedidos no app

| | |
|---|---|
| ID | `app-order-queue` |
| Área | App do painel (Compose) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `app-design-system` (tema e componentes Compose) |
| Libera | `app-desktop` |
| Requisitos do PRD | PAI-01, PAI-02, PAI-04 |

## Unidades do inventário
- Fila de pedidos

## Objetivo
Fila por status em tempo real, alerta sonoro repetido e aviso de falta de conexão.

## Dentro do escopo
- Fila por status em tempo real
- Alerta sonoro repetido até ver
- Aviso de falta de conexão

## Fora do escopo
- Push (`app-push`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `app-design-system`: tema e componentes Compose.

## Entrega para os próximos
- Fila, alerta e aviso de conexão do app.

## Pronto quando
- O alerta toca até o pedido ser visto, e a queda de conexão aparece com clareza.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo com som do pedido chegando e da conexão caindo.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas respondidas
- **Pedido visto:** aberto por alguém, neste aparelho. Mudar o estado cala todos ([ADR 0024](../../decisions/0024-ring-in-the-app-until-each-order-is-opened.md)).
- **Silencioso:** toca, no volume do despertador do Android. No computador, no volume do sistema.
- **Aceitar pela fila:** em `app-order-detail`, com as outras mudanças de estado.
- **Nome e situação da loja:** o nome vem de `/account`. A situação espera `app-availability`.

## Para os próximos chunks
- `app-order-detail`: contato, endereço completo, registro e ações entram em `OrderDetails`. O botão do cartão da fila usa a mesma ação. Sem conexão, as ações ficam desligadas.
- `app-availability` e `app-history`: cada aba é um item em `StoreMenu`. Hoje a conexão e o som vivem na tela da fila; ao trazer a segunda aba, levá-los para cima dela, para o pedido novo chamar em qualquer aba. Esconder a barra de baixo com um pedido aberto no celular (`isInsideDetail`).
- `app-availability`: a situação da loja vem de `GET /stores/{id}` e entra em `StoreMenu`. Faltam também os avisos de loja pausada e fechada na fila.
- `app-push`: com a fila na tela, o som já toca. Não tocar duas vezes pelo mesmo pedido.
- `app-desktop`: com a janela minimizada, a conexão fecha e nada toca.
