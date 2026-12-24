# Conta e dados na web

| | |
|---|---|
| ID | `web-account-data` |
| Área | Painel web (React) |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-config-integration` |
| Requisitos do PRD | LOJ-05 |

## Unidades do inventário
- Conta e dados

## Objetivo
Exportar dados, excluir a conta e excluir dados de um cliente.

## Dentro do escopo
- Exportar dados
- Excluir a conta
- Excluir dados de um cliente

## Fora do escopo
- Regras de exclusão (`be-privacy`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Conta e dados na web.

## Pronto quando
- As três ações pedem confirmação e funcionam com API simulada.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints das três confirmações.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como mostrar o que será apagado antes de confirmar?
