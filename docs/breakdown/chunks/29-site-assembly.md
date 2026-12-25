# Montagem do produto

| | |
|---|---|
| ID | `site-assembly` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `site-integration` |
| Requisitos do PRD | CAR-02, CAR-04, CAR-05 |

## Unidades do inventário
- Montagem do produto

## Objetivo
Montagem simples para qualquer produto e o primeiro modelo animado, com mínimo, máximo e adicionais.

## Dentro do escopo
- Montagem simples para qualquer produto
- Modelo animado do copo de açaí
- Regras de mínimo, máximo e adicionais em TypeScript, testadas com os exemplos de `domain-rules`
- Estrutura que aceite novos modelos

## Fora do escopo
- Modelos de hambúrguer e pizza (M2, CAR-07 ampliado)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.

## Entrega para os próximos
- Montagem do produto.

## Pronto quando
- O produto pode ser montado com e sem animação, com o mesmo resultado e preço.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo montando um açaí com e sem animação, com o mesmo preço no fim.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- Preço e regras não dependem da animação.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como a animação se comporta com muitos toppings?
- O que um novo modelo precisa fornecer?
