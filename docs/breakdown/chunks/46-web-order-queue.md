# Fila de pedidos na web

| | |
|---|---|
| ID | `web-order-queue` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-operations-integration` |
| Requisitos do PRD | PAI-01, PAI-02, PAI-04 |

## Unidades do inventário
- Fila de pedidos

## Objetivo
Fila em tempo real, alerta sonoro, aviso de conexão e orientação de manter a aba aberta.

## Dentro do escopo
- Fila por status em tempo real
- Alerta sonoro repetido
- Aviso de falta de conexão
- Orientação para manter a aba aberta

## Fora do escopo
- Push no navegador

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Fila e alerta na web.

## Pronto quando
- O alerta toca com a aba aberta, e o limite do navegador é explicado.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo com som do pedido chegando e print do aviso de conexão.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como liberar o som, que o navegador bloqueia antes do primeiro toque?
