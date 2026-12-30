# Proposal

Chunk: `site-foundation` (`docs/breakdown/chunks/11-site-foundation.md`).
Requisitos do PRD: LOJ-02, NF-01, NF-04 e NF-05.

## Why

O design do site está aprovado e o BFF está de pé, mas nenhuma página sai dele. `site-assembly-prototype` e `site-order-slice` precisam de uma base comum de HTML, estilo e TypeScript, e são parte do que falta para o `m0-gate`.

## What Changes

- Página da loja em HTML pronto, no link público dela, com nome, cor, logo ou monograma e capa.
- Regra da cor e do monograma em Kotlin, conferida com `domain-examples/`.
- Páginas de loja não encontrada e de falha, com o texto aprovado.
- Pasta `storefront/`, com CSS e TypeScript do navegador, servidos pelo próprio BFF.
- Textos em um só lugar, prontos para outro idioma.
- Verificação no Chrome, no CI: acessibilidade, política de segurança, página sem JavaScript, tamanho e tempo em 4G simulado.
- ADR 0011: HTML com kotlinx.html e TypeScript sem biblioteca de interface.

São seis PRs empilhados: marca; estilo e scripts; base das páginas; página da loja; verificação no navegador; arquivamento.

### Provisório

| O que | Até |
|---|---|
| Três produtos fictícios, só no ambiente local, iguais aos do backend | `site-menu` |
| O botão "+" leva ao próprio produto, porque a montagem ainda não existe | `site-assembly` |

### Fora do escopo

| O que | Chunk |
|---|---|
| Cardápio real, horário, taxa, avisos de loja fechada e prévia do link | `site-menu` |
| Animação e medição em celular real | `site-assembly-prototype` |
| Campos de formulário e envio do pedido | `site-order-slice` |
| Carrinho, checkout e acompanhamento | `site-cart`, `site-checkout`, `site-tracking` |
| Cor, logo e capa vindos do backend | `be-store-profile`, `be-media` |

## Capabilities

### New Capabilities

- `storefront-pages`: como as páginas do site saem do servidor, funcionam sem JavaScript, carregam rápido e ficam protegidas.

### Modified Capabilities

- `store-branding`: o texto na cor da loja também precisa ser legível sobre o fundo suave dela.
- `shared-domain-rules`: a cor e o monograma entram na implementação única em Kotlin.
- `log-privacy`: a verificação de vazamento cobre as páginas do site.

## Impact

- `storefront/` (nova), `bff/`, `shared/`, CI, `Dockerfile` do BFF e Dependabot.
- Compilar o BFF passa a exigir Node, além de Java. O ambiente com Docker continua sem exigir nada.
- Dependência nova no BFF: kotlinx.html. No `storefront/`, só ferramentas de desenvolvimento. Todas gratuitas e de código aberto.
