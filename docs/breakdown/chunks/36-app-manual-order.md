# Pedido manual no app

| | |
|---|---|
| ID | `app-manual-order` |
| Área | App do painel (Compose) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `app-design-system` (tema e componentes Compose) |
| Libera | `app-integration` |
| Requisitos do PRD | PED-07 |

## Unidades do inventário
- Lançar pedido manual

## Objetivo
Lançar pela operação um pedido recebido na conversa.

## Dentro do escopo
- Escolha de produtos e opções
- Cliente, entrega e pagamento

## Fora do escopo
- Item fora do cardápio, salvo decisão em `be-orders`

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `app-design-system`: tema e componentes Compose.

## Entrega para os próximos
- Pedido manual no app.

## Pronto quando
- Um pedido com opções e entrega é lançado contra a API simulada.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo lançando um açaí pedido pelo WhatsApp.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como lançar rápido com uma mão?

## Para esta sessão, de `be-orders`
- Só entram itens do cardápio. O telefone é opcional, e o endereço é obrigatório na entrega.
- O servidor aceita abaixo do mínimo sem avisar. O aviso é da tela, com o mínimo dos ajustes da loja.
