# Proposal

Chunk: `be-payments` (`docs/breakdown/chunks/58-be-payments.md`).
Requisitos do PRD: PAG-01, PAG-02, PAG-03 e SEG-08. Mantém SEG-01, SEG-02, NF-02, NF-06 e NF-09.

## Why

Nenhuma loja consegue receber por Pix, e fora do ambiente local nenhuma recebe pedido: os meios de pagamento são fixos no código. Sem confirmar o Pix, um pedido pago assim nunca chega ao preparo. As regras do pagamento já existem em `shared/`; faltam a chave da loja, o código para pagar e a rota que registra o recebimento.

## What Changes

- A loja escolhe os meios aceitos e informa a conta Pix, com versão própria. Mudar a conta pede a senha de novo e fica registrado.
- O backend gera o copia e cola com o valor e o número do pedido, a partir da chave atual da loja.
- A consulta pública do acompanhamento traz o código enquanto houver Pix a pagar.
- A loja confirma, corrige e marca a devolução de um pagamento, com a trava, o registro e o aviso que já existem.
- A consulta pública da loja, no backend, traz os meios aceitos.
- `TemporaryPaymentMethodsConfig` e `StorePaymentMethods` saem. As lojas de exemplo continuam aceitando dinheiro e cartão.
- **BREAKING** no contrato dos clientes, que passa a `0.4.0`: `PUT /stores/{storeId}/payment` recebe `version` e `payment`, como horários e entrega, e `Store` ganha `paymentVersion`. Nenhum cliente usa essa rota: nem o painel web, nem o app, nem o BFF.
- ADR 0032.

São cinco PRs empilhados: plano e ADR; ajustes de pagamento; código Pix; mudança do pagamento; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Confirmação automática por um provedor | PAG-04, depois do M1 |
| Código Pix, meios aceitos e consulta do acompanhamento no BFF | `bff-storefront` |
| Rota `payment-status` no BFF | `bff-panel-operations` |
| Rota `payment` no BFF | `bff-panel-config` |
| Desenho do QR code e telas | `site-tracking`, `web-payment-settings` |
| Apagar a chave com os dados da loja | `be-privacy` |

## Capabilities

### New Capabilities

- `store-payment-settings`: meios aceitos, conta Pix, nova autenticação e registro da troca.
- `pix-code`: geração do copia e cola de um pedido.

### Modified Capabilities

- `payment-lifecycle`: mudança do pagamento pela loja, repetida, simultânea, registrada e avisada.
- `order-tracking`: código Pix na consulta pública.
- `order-placement`: meios de pagamento de cada loja no lugar dos fixos.
- `log-privacy`: chave Pix fora dos registros.

## Impact

- `backend/stores`, `backend/orders`, `backend/accounts` (conferência da senha recente), `backend/common` (interfaces entre eles) e `backend/app` (lojas de exemplo e testes).
- Duas colunas em `stores.settings` e uma tabela nova, `stores.pix_changes`, isolada por loja.
- `api-contract/openapi.yaml` e exemplos.
- `bff/`, `web/`, `app/` e `storefront/` não mudam. Nenhuma dependência nova.
