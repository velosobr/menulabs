# Proposal

Chunk: `be-store-settings` (`docs/breakdown/chunks/53-be-store-settings.md`).
Requisitos do PRD: LOJ-03 e LOJ-04. Mantém SEG-01, SEG-02, NF-06 e NF-09.

## Why

Uma loja já tem marca e cardápio, mas não diz quando abre, onde entrega nem quanto cobra. Fora do ambiente local, todo pedido é recusado, e no local toda loja aceita retirada a qualquer hora, por uma configuração temporária. Pedidos completos, site e painel esperam por esses ajustes.

## What Changes

- Horários da semana, com vários intervalos por dia, inclusive os que passam da meia-noite.
- Pausa manual, que vale na hora e dura até a loja retomar.
- Entrega com taxa fixa ou por bairro, retirada, pedido mínimo e endereço.
- Horários e entrega têm versão própria. A pausa não tem e nunca é recusada por causa de uma edição.
- O backend responde se a loja está aberta, por que não está e quando abre, para o painel e para o site.
- O pedido passa a obedecer aos ajustes da loja. `TemporaryOrderRulesConfig` sai.
- Meios de pagamento ganham uma interface própria, até `be-payments`: só o ambiente local aceita dinheiro e cartão. Ninguém aceita Pix.
- Brasa 27 e Massa da Praça nascem abertas 24 horas, com retirada no endereço que o site mostra.
- Contrato `0.3.0`: **BREAKING** `version` obrigatório ao salvar horários e entrega; `hoursVersion` e `fulfillmentVersion` na loja. Nenhum cliente salva esses ajustes ainda.
- ADR 0026.

São cinco PRs empilhados: plano e ADR; horários e pausa; entrega, retirada e consulta pública; pedido e lojas de exemplo; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Taxa por distância (LOJ-07) | sem chunk, P2 |
| Pedido de entrega gravado, com endereço, bairro e cópia do nome dele. Até lá, a rota de pedido só aceita retirada | `be-orders` |
| Pedido manual, que ignora loja fechada e pausa | `be-orders` |
| Meios de pagamento da loja e chave Pix | `be-payments` |
| Site lendo os ajustes do backend | `bff-storefront` |
| Painel salvando os ajustes pelo BFF | `bff-panel-config` |
| Telas | `web-store-settings`, `app-availability` |
| Escolha de moeda e fuso | sem chunk; toda loja nasce com `BRL` e `America/Sao_Paulo` |

## Capabilities

### New Capabilities

- `store-settings`: horários, pausa, entrega, retirada, pedido mínimo e endereço de uma loja, com versões, limites e consulta.

### Modified Capabilities

- `store-availability`: horário em dia de mudança de relógio, próxima abertura e mudança de fuso.
- `order-placement`: o pedido obedece aos ajustes da loja, e a entrega espera o endereço no pedido.
- `store-profile`: a consulta pública traz o que o site precisa para vender.
- `store-access`: os ajustes de outra loja não são lidos nem mudados.
- `local-environment`: as lojas de exemplo aceitam pedidos a qualquer hora.

## Impact

- `backend/stores`, `backend/orders`, `backend/common` e `backend/app`. Uma tabela nova, `stores.settings`.
- `api-contract/`, na versão `0.3.0`.
- Nenhum código do BFF, do site, do painel nem do app muda. Um teste do ambiente local, no BFF, compara o endereço e a abertura.
- Nenhuma dependência nova.
