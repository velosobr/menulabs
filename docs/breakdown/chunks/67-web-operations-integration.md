# Integração da operação na web

| | |
|---|---|
| ID | `web-operations-integration` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 14 |
| Depende de | `web-auth` (sessão do lojista na web), `web-order-queue` (fila e alerta na web), `web-order-detail` (atendimento do pedido na web), `web-manual-order` (pedido manual na web), `web-history` (histórico na web), `web-menu-list` (lista do cardápio), `bff-panel-operations` (API real da operação para app e web) |
| Libera | `release-e2e` |
| Requisitos do PRD | PAI-01, PED-06, PED-07 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Troca dos stubs pelo BFF real nas telas do dia a dia.

## Dentro do escopo
- Troca dos stubs pelo BFF nas telas do dia a dia
- Tratamento de falhas

## Fora do escopo
- Configuração (`web-config-integration`)

## Parte de
- `web-auth`: sessão do lojista na web.
- `web-order-queue`: fila e alerta na web.
- `web-order-detail`: atendimento do pedido na web.
- `web-manual-order`: pedido manual na web.
- `web-history`: histórico na web.
- `web-menu-list`: lista do cardápio.
- `bff-panel-operations`: API real da operação para app e web.

## Entrega para os próximos
- Operação da web de ponta a ponta.

## Pronto quando
- O lojista atende um pedido completo pela web contra o backend real.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo atendendo um pedido real pelo navegador.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.

## Perguntas em aberto para a sessão do chunk
- App e web abertos juntos ficam sincronizados?
