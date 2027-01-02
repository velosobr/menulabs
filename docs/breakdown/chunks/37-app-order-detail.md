# Detalhe do pedido no app

| | |
|---|---|
| ID | `app-order-detail` |
| Área | App do painel (Compose) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `app-design-system` (tema e componentes Compose) |
| Libera | `app-integration` |
| Requisitos do PRD | PED-06, PAG-02, WPP-03, ENT-01 |

## Unidades do inventário
- Detalhe do pedido

## Objetivo
Aceitar, recusar, cancelar, mudar status, confirmar Pix, avisar no WhatsApp e abrir o mapa.

## Dentro do escopo
- Mudanças de estado, recusa e cancelamento
- Confirmação do Pix com orientação
- Mensagem pronta no WhatsApp
- Endereço no app de mapas

## Fora do escopo
- Pedido manual (`app-manual-order`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `app-design-system`: tema e componentes Compose.

## Entrega para os próximos
- Atendimento do pedido no app.

## Pronto quando
- Cada estado mostra só as ações válidas, com dados simulados.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints de cada estado com suas ações.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Ler "Para os próximos chunks" em [`app-order-queue`](38-app-order-queue.md).
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas respondidas
- **Toque acidental em cancelar:** botão de texto longe do principal, folha com motivo, nenhum motivo escolhido e botão desligado até escolher.
- **Mudança feita em outro aparelho, resposta perdida e queda:** o app pergunta ao servidor antes de dizer que falhou ([ADR 0029](../../decisions/0029-ask-the-server-before-saying-that-a-change-failed.md)).
- **Ações no ambiente real:** desligadas por configuração até `app-integration`.

## Para esta sessão, de `be-orders`
- A fila já traz o endereço completo, o tamanho, as opções e a observação dos itens, a origem e o link do cliente.
- **Corrigido:** uma entrega sem bairro impedia a leitura da fila inteira.
- Um pedido manual pode vir sem telefone.
