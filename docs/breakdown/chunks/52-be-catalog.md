# Cardápio

| | |
|---|---|
| ID | `be-catalog` |
| Área | Backend |
| Tamanho | M |
| Onda | 9 |
| Depende de | `be-store-profile` (loja, marca e link) |
| Libera | `be-orders` |
| Requisitos do PRD | CAR-01, CAR-02, CAR-03, CAR-05, CAR-06, CAR-09 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Categorias, produtos, grupos de opções, esgotado, alergênicos e interface de consulta para o pedido.

## Dentro do escopo
- Categorias, produtos e grupos de opções
- Esgotado para produto e opção
- Alergênicos
- Produto em destaque, no máximo um por categoria
- Interface de consulta em `:common`
- Uso da foto declarado com `StoreImages`, na mesma transação que grava ou apaga o produto

## Fora do escopo
- Imagens (`be-media`)

## Parte de
- `be-store-profile`: loja, marca e link.

## Entrega para os próximos
- Cardápio e consulta de preços para o pedido.

## Pronto quando
- Um cardápio completo é criado, alterado e consultado pela interface de :common.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger com o cardápio do Açaí do Brunão completo.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- Um grupo de toppings pode ser usado por vários produtos?

## Para esta sessão, de `be-store-profile`
- `SampleStores` cria Brasa 27 e Massa da Praça no ambiente local. O cardápio de exemplo entra ali, no lugar de `TemporaryMenuConfig`.
