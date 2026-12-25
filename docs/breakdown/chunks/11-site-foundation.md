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
- Prints da página de exemplo com a marca do Açaí do Brunão no celular e no computador, mais o relatório de desempenho.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- A montagem animada é opcional para cada loja (CAR-08). Opções, regras e preço são os mesmos com ou sem ela.

## Perguntas em aberto para a sessão do chunk
- kotlinx.html ou um motor de templates?
- TypeScript puro ou uma biblioteca pequena de interface?
- Qual o limite de tamanho do JavaScript para atender NF-01?
- Como o site funciona antes de o JavaScript carregar?
- As regras em TypeScript ficam em um pacote usado também pelo painel web?
