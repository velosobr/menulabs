# Proposal

Chunk: `site-assembly-prototype` (`docs/breakdown/chunks/17-site-assembly-prototype.md`).
Requisitos do PRD: CAR-05, NF-01 e NF-04, só na parte da página do produto.

## Why

Escolher tamanho e acompanhamentos e ver o preço mudar é o centro da compra, e nenhuma página fazia isso. O chunk também devia escolher a tecnologia da montagem animada.

Em 30/12/2026, com o copo animado já feito, o mantenedor adiou a animação para o M3: não há resposta para ingredientes sem desenho nem para comidas de combinações infinitas. Esta proposta foi reescrita para o que de fato foi entregue.

## What Changes

- Página `/{loja}/products/{produto}`, com tamanho, acompanhamentos, limite e preço que muda a cada escolha.
- Regra de preço em TypeScript, em `rules-ts/`, com a mesma tabela de exemplos do Kotlin (ADR 0011).
- Montagem animada adiada para o M3, com o motivo e o que foi aprendido no ADR 0013.

### Provisório

| O que | Até |
|---|---|
| Um produto fixo nas lojas do ambiente local, sem link que leve a ele | `site-assembly` |
| Total sem o botão "Adicionar" nem a quantidade, porque ainda não há carrinho | `site-assembly` |

### Fora do escopo

| O que | Chunk |
|---|---|
| Foto, alergênicos, observação, opção repetida, esgotada ou obrigatória, limites que mudam com o tamanho | `site-assembly` |
| Carrinho | `site-cart` |
| Medição em celular real | `m0-gate` |
| Montagem animada | `site-assembly-animated` (M3) |

## Capabilities

### New Capabilities

- `product-assembly`: como o cliente monta um produto no site.

### Modified Capabilities

- `product-pricing`: sai a regra sobre dois modos de montagem.
- `storefront-pages`: o limite de script deixa de ter exceção para a animação.

## Impact

- `bff/`, `storefront/`, a pasta nova `rules-ts/`, o mapa de áreas do CI, o PRD e o breakdown.
- Nada muda em `app/`, `web/`, `design/`, `backend/` nem no contrato da API.
- Nenhuma dependência nova.
