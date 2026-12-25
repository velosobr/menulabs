# Montagem do produto

| | |
|---|---|
| ID | `site-assembly` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `site-integration` |
| Requisitos do PRD | CAR-02, CAR-04, CAR-05, CAR-08 |

## Unidades do inventário
- Montagem do produto

## Objetivo
Montagem simples, completa para qualquer produto, e o primeiro modelo animado, usado só quando a loja deixa a animação ligada.

## Dentro do escopo
- Montagem simples completa para qualquer produto, no formato convencional e com visual moderno
- Modelo animado do copo de açaí
- Uso da montagem simples em toda a loja quando a animação está desligada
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
- Vídeo montando o mesmo açaí com a opção da loja ligada e desligada, com o mesmo preço no fim.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- A montagem animada é opcional para cada loja (CAR-08). Opções, regras e preço são os mesmos com ou sem ela.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como a animação se comporta com muitos toppings?
- O que um novo modelo precisa fornecer?
