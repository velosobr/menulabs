# Carrinho

| | |
|---|---|
| ID | `site-cart` |
| Área | Site da loja |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `site-integration` |
| Requisitos do PRD | PED-02 |

## Unidades do inventário
- Carrinho

## Objetivo
Itens, quantidades, prévia do total e pedido mínimo.

## Dentro do escopo
- Itens, quantidades e edição
- Prévia do total em TypeScript, testada com os exemplos de `domain-rules`
- Pedido mínimo

## Fora do escopo
- Envio (`site-checkout`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.

## Entrega para os próximos
- Carrinho salvo no navegador.

## Pronto quando
- O carrinho sobrevive a recarregar a página e mostra a prévia correta.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints do carrinho vazio, abaixo do mínimo e completo.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- A montagem animada é opcional para cada loja (CAR-08). Opções, regras e preço são os mesmos com ou sem ela.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Por quanto tempo o carrinho fica guardado?
