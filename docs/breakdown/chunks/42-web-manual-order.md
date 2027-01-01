# Pedido manual na web

| | |
|---|---|
| ID | `web-manual-order` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-operations-integration` |
| Requisitos do PRD | PED-07 |

## Unidades do inventário
- Lançar pedido manual

## Objetivo
Lançar um pedido recebido na conversa.

## Dentro do escopo
- Escolha de produtos e opções
- Cliente, entrega e pagamento

## Fora do escopo
- Item fora do cardápio, salvo decisão em `be-orders`

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Pedido manual na web.

## Pronto quando
- Um pedido com opções e entrega é lançado contra a API simulada.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo lançando um pedido.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- A prévia do total usa as regras em TypeScript ou uma cotação do servidor?
- Vale ter atalhos de teclado no computador?

## Para esta sessão, de `be-orders`
- Só entram itens do cardápio. O telefone é opcional, e o endereço é obrigatório na entrega.
- O servidor aceita abaixo do mínimo sem avisar. O aviso é da tela, com o mínimo dos ajustes da loja.
