# Proposal

Chunk: `design-direction` (`docs/breakdown/chunks/02-design-direction.md`).
Requisitos do PRD: LOJ-02 e NF-04.

## Why

Site, app e painel web serão feitos em códigos diferentes. Sem uma direção visual e valores comuns antes deles, cada um teria a própria aparência. A cor de cada loja também precisa de uma regra, ou uma cor clara deixaria botões e textos ilegíveis.

## What Changes

- Direção visual da plataforma, escolhida entre três, e identidade da MenuLabs.
- Pasta `design/`, sob Apache-2.0, com os tokens em formato padrão e o CSS gerado a partir deles.
- Regra que transforma a cor e o logo da loja em cores legíveis, com exemplos em `domain-examples/`.
- Linguagem visual da montagem animada, começando pelo copo de açaí, e da montagem simples.
- Página de referência com as três direções e as telas principais.
- CI passa a conhecer `design/` e quem depende dela.

As decisões foram tomadas por um agente, a pedido do mantenedor. O que ele precisa confirmar está no `design.md`.

### Fora do escopo

| O que | Chunk |
|---|---|
| Componentes em código e saída dos tokens em Kotlin | `site-foundation`, `app-design-system`, `web-design-system` |
| Código da regra da marca | `site-foundation`, `web-store-identity` |
| Animação em código | `site-assembly-prototype` |
| Envio do logo | `be-media`, `web-store-identity` |
| Hambúrguer e pizza | M2 |
| Tema escuro | depois do M1 |

## Capabilities

### New Capabilities

- `design-tokens`: valores visuais comuns aos três códigos de interface.
- `store-branding`: como a cor, o nome e o logo da loja aparecem no site sem perder legibilidade.

### Modified Capabilities

Nenhuma.

## Impact

- `design/`, `docs/design/`, `domain-examples/`, `docs/domain/rules.md`, `LICENSING.md`.
- `.github/`: mapa de áreas e `ci.yml`.
- `api-contract` e `be-catalog` precisam prever a forma e a cor de cada opção na montagem.
