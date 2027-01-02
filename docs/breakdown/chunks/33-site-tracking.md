# Acompanhamento do pedido

| | |
|---|---|
| ID | `site-tracking` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `site-integration` |
| Requisitos do PRD | PED-05, PAG-01, WPP-01, WPP-02 |

## Unidades do inventário
- Acompanhamento do pedido

## Objetivo
Status, Pix com QR code e copia e cola, e botão do WhatsApp com resumo.

## Dentro do escopo
- Status do pedido atualizado
- Pix com QR code e copia e cola
- Botão do WhatsApp com resumo

## Fora do escopo
- Mensagens da loja ao cliente (`web-order-detail`, `app-order-detail`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.

## Entrega para os próximos
- Página de acompanhamento.

## Pronto quando
- Todos os estados do pedido e do pagamento aparecem com dados simulados.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints de cada estado e do resumo pronto no WhatsApp.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- O M1 tem só a montagem simples. A animada fica para o M3 (ADR 0013).
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- A página atualiza em tempo real ou de tempos em tempos?
- O link deixa de funcionar depois de quanto tempo?

## Para esta sessão, de `be-orders`
- O código de acompanhamento não vence. Decidir aqui por quanto tempo a página mostra o pedido.
- A resposta nunca traz a observação dos itens, nem o endereço: links são encaminhados.

## Para esta sessão, de `site-checkout`
- Ler "Para os próximos chunks" em [`site-checkout`](31-site-checkout.md).
- O envio devolve `trackingUrl`. Até esta página existir, o checkout mostra uma confirmação própria, com "a loja ainda não confirmou" para o Pix.
- `ask`, em `dialog.ts`, e `dialogTemplate`, em `Dialogs.kt`, abrem diálogos. `checkout-tools.mjs` tem as respostas simuladas dos testes.
