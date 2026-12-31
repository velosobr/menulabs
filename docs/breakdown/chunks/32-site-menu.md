# Página da loja

| | |
|---|---|
| ID | `site-menu` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `site-integration` |
| Requisitos do PRD | WPP-04, CAR-01, CAR-06, CAR-09 |

## Unidades do inventário
- Página da loja

## Objetivo
Cardápio, loja aberta ou fechada, esgotados e prévia do link no WhatsApp.

## Dentro do escopo
- Cardápio por categoria, com o produto em destaque
- Foto de capa, ou a cor da loja quando não houver
- Loja aberta, fechada e pausada
- Esgotados e alergênicos
- Metadados da prévia do link
- Fotos com carga leve, e NF-01 medida no CI com elas. No M0, a página foi medida sem fotos

## Fora do escopo
- Montagem (`site-assembly`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.

## Entrega para os próximos
- Página da loja.

## Pronto quando
- A página abre com dados simulados e os metadados trazem nome e logo da loja.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints em celular e computador, com a loja aberta e fechada, e dos metadados da prévia.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- O M1 tem só a montagem simples. A animada fica para o M3 (ADR 0013).
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- O que mostrar com a loja fechada: só consulta ou montagem do carrinho?
