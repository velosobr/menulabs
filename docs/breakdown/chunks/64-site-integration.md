# Integração do site

| | |
|---|---|
| ID | `site-integration` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 13 |
| Depende de | `site-menu` (página da loja), `site-assembly` (montagem do produto), `site-cart` (carrinho salvo no navegador), `site-checkout` (envio do pedido), `site-tracking` (página de acompanhamento), `bff-storefront` (API real do site) |
| Libera | `release-e2e` |
| Requisitos do PRD | PED-01, NF-01 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Troca dos stubs pelo BFF real, erros, métricas e revisão de desempenho.

## Dentro do escopo
- Troca dos stubs pelo BFF
- Tratamento de falhas de rede
- Envio das métricas
- Revisão de desempenho

## Fora do escopo
- Novas telas

## Parte de
- `site-menu`: página da loja.
- `site-assembly`: montagem do produto.
- `site-cart`: carrinho salvo no navegador.
- `site-checkout`: envio do pedido.
- `site-tracking`: página de acompanhamento.
- `bff-storefront`: API real do site.

## Entrega para os próximos
- Site funcionando de ponta a ponta.

## Pronto quando
- O cliente faz e acompanha um pedido completo contra o backend real.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo de uma compra completa contra o backend real.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- A montagem animada é opcional para cada loja (CAR-08). Opções, regras e preço são os mesmos com ou sem ela.

## Perguntas em aberto para a sessão do chunk
- O que o cliente vê se a loja fechar durante a compra?
