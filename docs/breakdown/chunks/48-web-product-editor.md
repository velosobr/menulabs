# Editor de produto

| | |
|---|---|
| ID | `web-product-editor` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-onboarding` |
| Requisitos do PRD | CAR-01, CAR-04, CAR-05, CAR-06, CAR-09 |

## Unidades do inventário
- Editor de produto

## Objetivo
Foto, descrição, preço, alergênicos e modelo visual.

## Dentro do escopo
- Foto, descrição, preço e alergênicos
- Escolha do modelo visual
- Destacar o produto na categoria, com aviso ao substituir o destaque atual

## Fora do escopo
- Grupos de opções (`web-option-groups`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Editor de produto.

## Pronto quando
- Um produto com foto é criado e editado com API simulada.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo cadastrando um açaí com foto.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- O lojista vê uma prévia da montagem?
- O que mostrar no modelo visual quando a loja desligou a animação?
- Como ligar cada topping ao desenho?
