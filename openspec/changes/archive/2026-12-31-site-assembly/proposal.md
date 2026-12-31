# Proposal

Chunk: `site-assembly` (`docs/breakdown/chunks/29-site-assembly.md`).
Requisitos do PRD: CAR-02, CAR-05, CAR-06 e NF-01.

## Why

A página do produto só monta o caso simples: um tamanho e acompanhamentos sem repetição. Ela não mostra foto nem alergênicos, não aceita observação ou quantidade, ignora os limites que mudam com o tamanho e não tem como concluir a escolha.

## What Changes

- O botão "+" do cardápio abre a página do produto, que passa a existir para todo produto da loja.
- Foto e alergênicos na página, como no design aprovado.
- Opção obrigatória, repetida e esgotada, com erros junto do grupo.
- Regra, contador e limite de cada grupo mudam com o tamanho.
- Observação, quantidade e botão "Adicionar" com o preço. O botão entrega um item pronto para o carrinho.
- A página percebe que algo esgotou ou que a loja fechou, sem perder a montagem.
- NF-01 medida no CI com a foto do produto.

São quatro PRs empilhados: plano, página com foto, montagem completa e mudanças durante a montagem. O último mostra avisos que o design não tem nesta página e espera a aprovação do mantenedor. O arquivamento vem depois.

### Fora do escopo

| O que | Chunk |
|---|---|
| Guardar, mostrar e editar os itens | `site-cart` |
| Enviar o pedido montado | `site-checkout` |
| Trocar os dados simulados pelos do backend | `bff-storefront`, `site-integration` |
| Montagem animada | `site-assembly-animated` (M3) |

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `product-assembly`: a montagem passa a valer para qualquer produto, com foto, alergênicos, erros, observação, quantidade, item pronto e mudanças durante a escolha.
- `storefront-pages`: o limite de 3 segundos passa a valer para a página do produto com foto.

## Impact

- `bff/`, só nas páginas do site, `storefront/` e `rules-ts/`.
- Mais duas fotos de exemplo em tamanhos maiores, só para testes. São as do design aprovado.
- O contrato da API não muda, e não há dependência nova.
