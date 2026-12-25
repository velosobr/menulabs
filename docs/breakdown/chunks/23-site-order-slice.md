# Fatia do pedido no site

| | |
|---|---|
| ID | `site-order-slice` |
| Área | Site da loja |
| Tamanho | S |
| Onda | 6 |
| Depende de | `site-foundation` (HTML no servidor, base TypeScript e componentes do site), `bff-order-slice` (criação de pedido e tempo real para os clientes) |
| Libera | `m0-gate` |
| Requisitos do PRD | PED-01 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Página mínima que cria um pedido real pelo BFF.

## Dentro do escopo
- Página mínima com um açaí fixo
- Envio do pedido real

## Fora do escopo
- Cardápio, montagem e checkout reais

## Parte de
- `site-foundation`: HTML no servidor, base TypeScript e componentes do site.
- `bff-order-slice`: criação de pedido e tempo real para os clientes.

## Entrega para os próximos
- Página que cria um pedido real.

## Pronto quando
- O pedido feito no navegador aparece gravado no backend.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do pedido feito no celular e print do registro no banco.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- A montagem animada é opcional para cada loja (CAR-08). Opções, regras e preço são os mesmos com ou sem ela.

## Perguntas em aberto para a sessão do chunk
- A página fica como teste ou é apagada depois do portão?
