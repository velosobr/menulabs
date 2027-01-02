# Detalhe do pedido na web

| | |
|---|---|
| ID | `web-order-detail` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-operations-integration` |
| Requisitos do PRD | PED-06, PAG-02, WPP-03, ENT-01 |

## Unidades do inventário
- Detalhe do pedido

## Objetivo
As mesmas ações de atendimento do app.

## Dentro do escopo
- Mudanças de estado, recusa e cancelamento
- Confirmação do Pix com orientação
- Mensagem pronta no WhatsApp
- Endereço no mapa

## Fora do escopo
- Pedido manual (`web-manual-order`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Atendimento do pedido na web.

## Pronto quando
- Cada estado mostra só as ações válidas, com dados simulados.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints de cada estado em celular e computador.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- O detalhe abre ao lado da fila no computador?

## Para esta sessão, de `app-order-detail`
- Textos, motivos por situação e proteções contra toque acidental já foram decididos no app: seguir `OrderAction.kt`, `OrderQuestions.kt` e o [ADR 0029](../../decisions/0029-ask-the-server-before-saying-that-a-change-failed.md), para os dois painéis dizerem o mesmo.
