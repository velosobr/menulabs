# Proposal

Chunk: `site-cart` (`docs/breakdown/chunks/30-site-cart.md`).
Requisitos do PRD: PED-01, PED-02, NF-01 e NF-09.

## Why

A montagem entrega um item pronto, mas nada o guarda. O cliente não consegue juntar produtos, ver quanto vai pagar nem corrigir uma escolha.

## What Changes

- "Adicionar" guarda o item neste aparelho e abre o carrinho, sem criar conta.
- Página do carrinho com quantidade, remoção com desfazer, edição e total.
- Barra "Ver carrinho" na página da loja.
- Pedido mínimo, que só vale para entrega.
- Prévia do total em TypeScript, testada com a mesma tabela do Kotlin.
- Avisos de item esgotado, preço que mudou e loja que fechou, sem esvaziar o carrinho.
- "Continuar" entrega um pedido válido, no formato do contrato, para `site-checkout`.
- NF-01 medida no CI com o carrinho cheio.

São sete PRs empilhados: plano, regra do total, carrinho guardado, página no servidor, carrinho com itens, edição e avisos do design, e situações que o design não desenhou. O último espera a aprovação do mantenedor. O arquivamento vem depois.

### Fora do escopo

| O que | Chunk |
|---|---|
| Entrega ou retirada, bairro, dados do cliente, pagamento e envio | `site-checkout` |
| Esvaziar o carrinho depois do envio | `site-checkout` |
| Trocar os dados simulados pelos do backend | `bff-storefront`, `site-integration` |
| Montagem animada | `site-assembly-animated` (M3) |

## Capabilities

### New Capabilities

- `storefront-cart`: guardar, conferir e corrigir os itens escolhidos em uma loja, até o pedido ficar pronto para o envio.

### Modified Capabilities

- `product-assembly`: o item pronto passa a ir para o carrinho, e um item do carrinho pode ser editado.
- `storefront-pages`: o limite de 3 segundos passa a valer para o carrinho, e o que o cliente digita só fica na aba.
- `shared-domain-rules`: a prévia do total no navegador passa a rodar os mesmos exemplos do Kotlin.

## Impact

- `bff/`, só nas páginas do site, `storefront/` e `rules-ts/`.
- `CONTRIBUTING.md`: a regra sobre o que o cliente digita ganha uma exceção, só para a observação do item.
- O contrato da API não muda, e não há dependência nova.
