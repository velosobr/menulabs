# Proposal

Chunk: `app-availability` (`docs/breakdown/chunks/34-app-availability.md`).
Requisitos do PRD: CAR-03 (esgotar produto ou opção com um toque) e LOJ-03 (pausar e retomar a loja).

## Why

Quando um ingrediente acaba ou a cozinha não dá conta, a loja precisa parar de vender na hora. Hoje o app só mostra pedidos: não diz se a loja está aberta, não a pausa e não marca nada como esgotado.

## What Changes

- **Aba Esgotados:** produtos e opções com um interruptor, busca, filtros e Desfazer. A mesma opção em vários produtos muda em todos, em um envio só.
- **Situação da loja:** aberta, pausada ou fechada no menu, com avisos na fila.
- **Pausar e retomar,** com confirmação para pausar. A pausa dura até alguém retomar.
- **Conexão e som da fila** passam a valer para a loja inteira: o pedido novo chama em qualquer aba.
- **Barra de baixo** escondida com um pedido aberto no celular.
- **Mapa:** a busca ganha a cidade da loja.
- **Chave de configuração:** tudo isso fica desligado até o BFF atender a loja, o cardápio, a pausa e a disponibilidade. Hoje ele não atende nenhum dos quatro.

São sete PRs: plano; situação da loja; pausa; regras e envio do esgotado; aba e som; fotos; e situações fora do design, vídeo e arquivamento. O último espera a aprovação visual do usuário.

### Fora do escopo

| O que | Chunk |
|---|---|
| Atender às chamadas no servidor | `bff-panel-config` e `bff-panel-operations` |
| Ligar no ambiente real | `app-integration` |
| Editar o cardápio e os horários | `web-product-editor` e `web-store-settings` |
| Esgotar um tamanho | Sem tela no design; decisão do usuário |
| Lançar pedido com a loja fechada | `app-manual-order` |
| Avisar com o app fora da tela | `app-push` |

## Capabilities

### New Capabilities

- `dashboard-app-availability`: como a equipe marca no app o que acabou e o que voltou, e o que acontece quando a mudança falha.
- `dashboard-app-store-situation`: como o app mostra se a loja está aberta, pausada ou fechada, e como a pausa e a retomada funcionam.

### Modified Capabilities

- `dashboard-app-orders`: o menu tem mais de uma aba e diz a situação da loja.
- `dashboard-app-order-alert`: o alerta vale com a loja na tela, em qualquer aba.
- `dashboard-app-order-handling`: a busca do mapa leva a cidade da loja.

## Impact

- `app/`, `gradle.properties`, `docs/` e `CONTRIBUTING.md`. O contrato, `bff/`, `backend/`, `storefront/`, `web/` e `design/` não mudam.
- Nenhuma dependência nova. ADR 31.
