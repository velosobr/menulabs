# Proposal

Chunk: `site-menu` (`docs/breakdown/chunks/32-site-menu.md`).
Requisitos do PRD: WPP-04, CAR-01, CAR-06, CAR-09 e NF-01.

## Why

A página da loja mostra nome, cor e produtos, mas não diz se a loja está aberta, quanto custa a entrega nem o que esgotou. O link enviado no WhatsApp não tem prévia, e NF-01 só foi medida sem fotos.

## What Changes

- Situação da loja no topo: aberta até, fechada com a próxima abertura, ou pausada. Também taxa de entrega e pedido mínimo.
- Produto em destaque, esgotado, preço "a partir de" e cardápio vazio, como no design aprovado.
- Fotos leves: cada aparelho baixa o menor tamanho que serve, e só as próximas da tela.
- Metadados da prévia do link, com nome e logo.
- A página aberta percebe sozinha que a loja fechou ou que um produto esgotou.
- Alergênicos no cardápio. Não estão nesta página do design, então o PR espera a aprovação do mantenedor.
- NF-01 medida no CI com capa e mais de 50 produtos com foto.

São sete PRs empilhados: plano, situação da loja, produtos, fotos, prévia, atualização e alergênicos. O arquivamento vem depois.

### Fora do escopo

| O que | Chunk |
|---|---|
| Abrir a montagem pelo botão "+", e os alergênicos dentro dela | `site-assembly` |
| Barra "Ver carrinho" | `site-cart` |
| Impedir o envio com a loja fechada ou o item esgotado | `site-checkout` |
| Trocar os dados simulados pelos do backend | `bff-storefront`, `site-integration` |
| Gerar e servir os tamanhos das fotos | `be-media` |
| Frase da loja, abaixo do nome no design | Sem requisito no PRD nem campo no contrato |

## Capabilities

### New Capabilities

- `storefront-menu`: o que a página da loja informa sobre a situação da loja e de cada produto, e quando essa informação se renova.
- `link-preview`: o que aparece quando o link da loja é enviado em uma conversa.

### Modified Capabilities

- `storefront-pages`: o limite de 3 segundos passa a valer também para uma página com muitas fotos.

## Impact

- `bff/`, só nas páginas do site, e `storefront/`.
- Fotos de exemplo no repositório, só para testes. São as do design aprovado, com licença do Unsplash.
- O contrato da API não muda, e não há dependência nova.
