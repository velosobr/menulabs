# Horários e entrega na web

| | |
|---|---|
| ID | `web-store-settings` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-onboarding` |
| Requisitos do PRD | LOJ-03, LOJ-04 |

## Unidades do inventário
- Horários e pausa
- Entrega

## Objetivo
Horários, pausa, taxas, bairros e pedido mínimo.

## Dentro do escopo
- Horários e pausa
- Taxas, bairros e pedido mínimo

## Fora do escopo
- Taxa por distância (LOJ-07)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Horários e entrega na web.

## Pronto quando
- As configurações são salvas com API simulada, com erros claros.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints das telas em celular e computador.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Os bairros são digitados ou escolhidos de uma lista?
