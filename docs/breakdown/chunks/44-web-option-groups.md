# Editor de grupos de opções

| | |
|---|---|
| ID | `web-option-groups` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-config-integration` |
| Requisitos do PRD | CAR-02, CAR-03 |

## Unidades do inventário
- Editor de grupos de opções

## Objetivo
Grupos com mínimo, máximo e preço adicional.

## Dentro do escopo
- Grupos com mínimo, máximo e adicional
- Opções e esgotado

## Fora do escopo
- Editor de produto (`web-product-editor`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Editor de grupos de opções.

## Pronto quando
- Combinações inválidas de mínimo e máximo são recusadas na tela.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo criando o grupo de toppings do açaí.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como explicar mínimo e máximo sem jargão?

## Para esta sessão, de `be-catalog`
- O grupo pertence a um produto ([ADR 0023](../../decisions/0023-keep-the-options-inside-each-product.md)). Para reaproveitar, copiar o grupo de outro produto, com os mesmos identificadores.
- Limites: 20 grupos, 60 opções por grupo e 200 por produto.
