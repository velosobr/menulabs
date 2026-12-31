# Lista do cardápio

| | |
|---|---|
| ID | `web-menu-list` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-config-integration`, `web-operations-integration` |
| Requisitos do PRD | CAR-01, CAR-03 |

## Unidades do inventário
- Lista do cardápio

## Objetivo
Categorias, ordem dos produtos, esgotado e pausa.

## Dentro do escopo
- Categorias e ordem
- Lista de produtos
- Esgotado com um toque

## Fora do escopo
- Edição do produto (`web-product-editor`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Lista do cardápio.

## Pronto quando
- Categorias e produtos são organizados com dados simulados.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints em celular e computador e vídeo esgotando um item.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como reordenar no celular?

## Para esta sessão, de `be-catalog`
- A ordem envia o cardápio inteiro. Se outra tela criou ou apagou algo, a resposta é `EDIT_CONFLICT`: recarregar.
- Trocar um produto de categoria tira o destaque dele.
- Limites: 50 categorias e 250 produtos, com `MENU_LIMIT_REACHED`.
