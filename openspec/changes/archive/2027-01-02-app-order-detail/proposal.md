# Proposal

Chunk: `app-order-detail` (`docs/breakdown/chunks/37-app-order-detail.md`).
Requisitos do PRD: PED-06 (aceitar, recusar com motivo e cancelar), PAG-02 (confirmar o recebimento), WPP-03 (mensagem de status pronta) e ENT-01 (endereço no mapa).

## Why

O app mostra os pedidos e chama a loja, mas quem atende ainda precisa da web para aceitar um pedido, confirmar o Pix ou ver o endereço. Falta o atendimento, do aceite à conclusão.

## What Changes

- **Detalhe completo:** contato, endereço, tamanhos, opções, observações, valores, orientação do pagamento e registro de quem fez o quê.
- **WhatsApp e mapa:** mensagem pronta para cada estado, e o endereço no mapa.
- **Ações:** aceitar, avançar, confirmar o Pix, receber na entrega, marcar a devolução, recusar e cancelar com motivo. Só as que o servidor permite naquele momento.
- **Cartão da fila:** um botão com o próximo passo, igual ao do detalhe.
- **Falhas:** mudança feita em outro aparelho, resposta perdida e falta de conexão têm tratamento próprio.
- **Chave de configuração:** as ações ficam desligadas até o BFF atendê-las.
- **Correção:** uma entrega sem bairro deixa de impedir a leitura da fila.

São sete PRs: plano; detalhe; WhatsApp e mapa; regras e envio das ações; tela das ações; cartão da fila; e recusa, cancelamento, situações fora do design, vídeo e arquivamento. O usuário aprovou o visual do último em 2027-01-02.

### Fora do escopo

| O que | Chunk |
|---|---|
| Atender às mudanças no servidor | `be-order-lifecycle`, `be-payments` e `bff-panel-operations` |
| Ligar as ações no ambiente real | `app-integration` |
| Cidade da loja na busca do mapa | `app-availability`, que lê a loja |
| Lançar pedido manual | `app-manual-order` |
| Ver pedidos encerrados | `app-history` |
| Imprimir o pedido | `app-order-printing` |
| Desfazer uma confirmação errada do Pix | Sem tela no design; decisão do usuário |

## Capabilities

### New Capabilities

- `dashboard-app-order-handling`: quais ações o app oferece para cada pedido, e o que acontece quando elas dão certo, falham ou chegam tarde.

### Modified Capabilities

- `dashboard-app-orders`: o pedido aberto mostra tudo o que a cozinha e o balcão precisam, e fica na tela quando a própria pessoa o encerra.
- `dashboard-app-order-alert`: aceitar pelo cartão também cala o alerta.

## Impact

- `app/`, `gradle.properties`, `docs/` e `CONTRIBUTING.md`. O contrato, `bff/`, `backend/`, `storefront/` e `web/` não mudam.
- Nenhuma dependência nova. ADR 29.
