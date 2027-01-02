# Histórico na web

| | |
|---|---|
| ID | `web-history` |
| Área | Painel web (React) |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-operations-integration` |
| Requisitos do PRD | PAI-05 |

## Unidades do inventário
- Histórico e total do dia

## Objetivo
Pedidos passados e total vendido no dia.

## Dentro do escopo
- Pedidos passados
- Total do dia

## Fora do escopo
- Relatórios avançados (depois do M2)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Histórico na web.

## Pronto quando
- A lista e o total aparecem com dados simulados.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints com e sem vendas no dia.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Que filtros o lojista usa de verdade?
