# Base do site da loja

| | |
|---|---|
| ID | `site-foundation` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 3 |
| Depende de | `bff-scaffolding` (aplicação do BFF e cliente do backend), `design-direction` (tokens, identidade da MenuLabs e regra de marca da loja) |
| Libera | `site-assembly-prototype`, `site-order-slice` |
| Requisitos do PRD | LOJ-02, NF-01, NF-04, NF-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Geração de HTML em Kotlin, código TypeScript do navegador, componentes base, marca da loja, textos traduzíveis e acessibilidade.

## Dentro do escopo
- Geração de HTML em Kotlin no BFF
- Código TypeScript do navegador, seu empacotamento e testes no CI
- Componentes base e marca da loja
- Textos preparados para tradução
- Base de acessibilidade

## Fora do escopo
- Páginas reais (chunks `site-*` da onda 8)
- Animação (`site-assembly-prototype`)

## Parte de
- `bff-scaffolding`: aplicação do BFF e cliente do backend.
- `design-direction`: tokens, identidade da MenuLabs e regra de marca da loja.

## Entrega para os próximos
- HTML no servidor, base TypeScript e componentes do site.

## Pronto quando
- Uma página de exemplo com a marca de uma loja sai pronta no HTML e o código TypeScript roda sobre ela.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints da página de exemplo com a marca de uma loja fictícia no celular e no computador, mais o relatório de desempenho.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- A montagem animada é opcional para cada loja (CAR-08). Opções, regras e preço são os mesmos com ou sem ela.

## Perguntas respondidas
- **HTML:** kotlinx.html ([ADR 0011](../../decisions/0011-write-the-storefront-with-kotlinx-html-and-plain-typescript.md)).
- **Interface no navegador:** TypeScript puro. Se `site-assembly` ou `site-checkout` ficarem difíceis de manter, rever; Preact cabe no limite.
- **Limite:** 30 KB de script e 15 KB de estilo por página, comprimidos. A animação fica fora da conta e terá limite próprio.
- **Antes de o JavaScript carregar:** a página já está completa. O script só melhora o que existe.
- **Regras em TypeScript:** um pacote só para site e painel web, `rules-ts/`, com `domain-examples/`. O primeiro chunk que precisar de uma regra no navegador o cria.

## Para os próximos chunks
- Página nova: `PageRenderer` no BFF traz cores, política de segurança e textos. Os testes ficam em `storefront/pages.test.mjs`. O passo a passo está no `CONTRIBUTING.md`.
- `site-order-slice`: criar os campos de formulário. A página da loja vende os mesmos produtos do backend local.
- `site-assembly-prototype`: medir NF-01 em celular real e definir o limite da animação. Aqui o tempo é simulado e sem fotos.
- `site-menu`: substituir `TemporaryMenuConfig`; horário, taxa, destaque, esgotado e prévia do link.
- `site-assembly`: o botão "+" ainda leva ao próprio produto.
- `site-tracking`: rever a compressão, porque a página terá um código secreto no endereço.
- `be-store-profile`: usar `parseBrandColor`, de `:shared`, e recusar endereços de loja que o BFF já usa: `api`, `assets`, `actuator` e `error`.
- `be-media`: servir as imagens pelo mesmo endereço do site, porque a página recusa qualquer outro.
