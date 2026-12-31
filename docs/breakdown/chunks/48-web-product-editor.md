# Editor de produto

| | |
|---|---|
| ID | `web-product-editor` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-onboarding` |
| Requisitos do PRD | CAR-01, CAR-05, CAR-06, CAR-09 |

## Unidades do inventário
- Editor de produto

## Objetivo
Foto, descrição, preço e alergênicos.

## Dentro do escopo
- Foto, descrição, preço e alergênicos
- Destacar o produto na categoria, com aviso ao substituir o destaque atual
- Campo de foto que pede só JPEG, PNG e WebP: assim o iPhone converte HEIC sozinho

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
- Como ligar cada topping ao desenho?

## Para esta sessão, de `be-catalog`
- `EDIT_CONFLICT` também aparece quando outro produto tomou o destaque deste.
- Mudar de categoria é uma ordem nova do cardápio, e não parte da edição do produto.
- Se a resposta da criação se perder, consultar o cardápio antes de repetir, para não criar o produto duas vezes.
