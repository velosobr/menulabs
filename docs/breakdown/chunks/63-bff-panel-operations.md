# BFF da operação

| | |
|---|---|
| ID | `bff-panel-operations` |
| Área | BFF |
| Tamanho | M |
| Onda | 13 |
| Depende de | `bff-auth` (sessão dos clientes e limite de requisições), `be-order-history` (histórico e total do dia), `be-payments` (pagamentos e código Pix), `be-push` (envio de push por loja) |
| Libera | `app-integration`, `web-operations-integration` |
| Requisitos do PRD | PAI-01, PED-06, PED-07, PAG-02 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Fila, detalhe, pedido manual, histórico, esgotado, pausa e registro de push.

## Dentro do escopo
- Fila, detalhe e mudanças de estado
- Pedido manual e histórico
- Esgotado e pausa
- Registro de push
- Recusa de versões antigas do app com `APP_UPDATE_REQUIRED` (ADR 0006)

## Fora do escopo
- Configuração (`bff-panel-config`)

## Parte de
- `bff-auth`: sessão dos clientes e limite de requisições.
- `be-order-history`: histórico e total do dia.
- `be-payments`: pagamentos e código Pix.
- `be-push`: envio de push por loja.

## Entrega para os próximos
- API real da operação para app e web.

## Pronto quando
- Os testes de contrato da operação passam contra o backend real.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger do BFF atendendo um pedido do recebimento à conclusão.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Uma aplicação Spring separada e única para site e painel, na frente do monólito.
- O BFF não tem regra de negócio nem banco próprio: agrega, adapta e protege.

## Perguntas em aberto para a sessão do chunk
- App e web recebem a mesma resposta ou versões próprias?

## Para esta sessão, de `be-orders`
- Falta a rota do pedido manual: o backend responde em `/stores/{storeId}/manual-orders`, com a sessão e `Idempotency-Key`. O corpo é o do contrato.

## Para esta sessão, de `be-order-lifecycle`
- Faltam as rotas do contrato para abrir um pedido e mudar o estado. O backend responde em `GET /stores/{storeId}/orders/{orderId}` e `PUT .../status`, com a sessão e o corpo do contrato. Os erros 409 e 422 já vêm no formato dele.
- A fila, a consulta e o canal já trazem `cancellation` e `events`.

## Para esta sessão, de `app-order-detail`
- O app usa `GET /orders/{id}`, `PUT .../status` e `PUT .../payment-status`, e não repete uma mudança sozinho.
