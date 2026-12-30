# Proposal

Chunk: `site-assembly-prototype` (`docs/breakdown/chunks/17-site-assembly-prototype.md`).
Requisitos do PRD: CAR-04, CAR-08, NF-01 e NF-04, só na parte que decide a tecnologia.

## Why

A montagem animada é a parte mais arriscada do site: pode pesar no celular, atrapalhar o toque ou mudar o preço. O `m0-gate` só abre as funcionalidades depois que a tecnologia for escolhida e medida em um celular Android real.

## What Changes

- Página `/{loja}/products/{produto}`, com tamanho, acompanhamentos e preço que muda a cada escolha.
- Copo de açaí do design aprovado, que recebe cada acompanhamento, em loja com a animação ligada.
- A mesma página sem copo e sem nenhum código da animação, em loja que a desligou.
- Regra de preço em TypeScript, em `rules-ts/`, com a mesma tabela de exemplos do Kotlin (ADR 0011).
- Limite de tamanho para a animação, verificado pelo CI.
- Medição em celular real, com e sem animação, e o comando que a repete.
- ADR 0013, com a tecnologia escolhida.

São cinco PRs empilhados: regra de preço; página sem animação; copo animado; medição e ADR; arquivamento.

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
| Opção da loja no painel | `web-store-settings`, `be-store-settings` |
| Modelos de hambúrguer e pizza | M2 |

## Capabilities

### New Capabilities

- `product-assembly`: como o cliente monta um produto no site, com e sem animação.

### Modified Capabilities

- `storefront-pages`: a animação ganha limite próprio de tamanho.

## Impact

- `bff/`, `storefront/`, a pasta nova `rules-ts/` e o mapa de áreas do CI.
- Nada muda em `app/`, `web/`, `design/`, `backend/` nem no contrato da API.
- Nenhuma dependência nova.
