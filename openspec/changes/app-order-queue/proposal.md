# Proposal

Chunk: `app-order-queue` (`docs/breakdown/chunks/38-app-order-queue.md`).
Requisitos do PRD: PAI-01 (fila por status em tempo real), PAI-02 (alerta sonoro até o pedido ser visto) e PAI-04 (aviso de falta de conexão).

## Why

A fila do app já recebe os pedidos ao vivo, mas em silêncio e em uma lista só. No balcão, ninguém olha a tela o tempo todo: um pedido novo precisa chamar a loja até alguém o abrir.

## What Changes

- **Alerta sonoro** repetido, sem limite de tempo, até cada pedido novo ser aberto neste aparelho ou deixar de estar Recebido.
- **Aviso "Pedido novo"** acima da lista, que leva ao pedido e aparece com qualquer filtro.
- **Filtros por status**, com a quantidade de cada um.
- **Pedido aberto:** número, cliente, entrega, itens, total e pagamento, ao lado da lista ou em tela própria. Sem ações.
- **Forma de pagamento** no cartão da fila, com destaque para Pix a conferir e devolução.
- **Menu do design** na tela larga, com o nome da loja. O ícone que abre "Suas lojas" continua no topo.
- **Tela acesa** enquanto o alerta toca, para o aparelho não se calar sozinho.

São cinco PRs: plano; menu e filtros; pedido aberto; alerta; vídeos e arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Aceitar, recusar e mudar o status, também pelo cartão da fila | `app-order-detail`; no servidor, `be-order-lifecycle` e `bff-panel-operations` |
| Loja aberta, pausada ou fechada, no menu e na fila | `app-availability`; no BFF, `bff-panel-operations` |
| Abas Esgotados e Histórico | `app-availability` e `app-history` |
| Botão "Novo pedido" | `app-manual-order` |
| Aviso com o app fora da tela no Android | `app-push` |
| Aviso com a janela do computador minimizada | `app-desktop` |
| Fila e alerta na web | `web-order-queue` |

## Capabilities

### New Capabilities

- `dashboard-app-order-alert`: quando o app chama a loja por um pedido novo, e quando se cala.

### Modified Capabilities

- `dashboard-app-orders`: a fila ganha filtros, pagamento, pedido aberto e menu, e o aviso de conexão convive com eles.

## Impact

- `app/`, `docs/` e `CONTRIBUTING.md`. O contrato, `bff/`, `backend/`, `storefront/` e `web/` não mudam.
- O build passa a citar a `navigationevent-compose`, que já vinha com a navegação. O som é gerado por um script do projeto, sem licença de terceiros.
- ADR 24.
