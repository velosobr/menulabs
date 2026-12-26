# order-lifecycle Specification

## Purpose

Define por quais estados um pedido passa, quem pode mudá-los e o que cada mudança exige.

## Requirements

### Requirement: Transições permitidas
O pedido SHALL seguir de `RECEIVED` para `ACCEPTED`, `PREPARING`, `READY`, `OUT_FOR_DELIVERY` e `COMPLETED`, sem pular nem voltar. Na retirada, `READY` vai direto para `COMPLETED`.

#### Scenario: Etapa pulada
- **WHEN** a loja tenta levar um pedido de `RECEIVED` para `READY`
- **THEN** a mudança é recusada com `INVALID_ORDER_TRANSITION`

#### Scenario: Retirada
- **WHEN** a loja conclui uma retirada paga em `READY`
- **THEN** o pedido passa a `COMPLETED`

#### Scenario: Entrega sem sair
- **WHEN** a loja tenta concluir uma entrega em `READY`
- **THEN** a mudança é recusada com `INVALID_ORDER_TRANSITION`

### Requirement: Recusa e cancelamento
A loja SHALL poder recusar um pedido `RECEIVED` e cancelar um pedido aceito e ainda não concluído, sempre com motivo.

#### Scenario: Sem motivo
- **WHEN** a loja cancela sem informar o motivo
- **THEN** a mudança é recusada com `REASON_REQUIRED`

#### Scenario: Pedido concluído
- **WHEN** a loja tenta cancelar um pedido `COMPLETED`
- **THEN** a mudança é recusada com `INVALID_ORDER_TRANSITION`

### Requirement: Mudanças feitas pela loja
Somente a loja SHALL mudar o estado de um pedido. O cliente cria o pedido e pede o cancelamento à loja.

#### Scenario: Cliente desiste
- **WHEN** o cliente pede o cancelamento pela conversa
- **THEN** a loja recusa ou cancela com o motivo `CUSTOMER_REQUEST`

### Requirement: Pagamento antecipado antes do preparo
Um pedido com pagamento antecipado SHALL ir para `PREPARING` somente com o pagamento confirmado.

#### Scenario: Pix pendente
- **WHEN** a loja tenta preparar um pedido com Pix pendente
- **THEN** a mudança é recusada com `PAYMENT_NOT_CONFIRMED`

#### Scenario: Pagamento na entrega
- **WHEN** a loja prepara um pedido a pagar em dinheiro
- **THEN** a mudança é aceita com o pagamento pendente

### Requirement: Conclusão exige pagamento
Um pedido SHALL ir para `COMPLETED` somente com o pagamento confirmado.

#### Scenario: Dinheiro não recebido
- **WHEN** a loja tenta concluir uma entrega com pagamento pendente
- **THEN** a mudança é recusada com `PAYMENT_NOT_CONFIRMED`

### Requirement: Registro das mudanças
Cada mudança SHALL registrar quem a fez, quando, o estado anterior, o novo e o motivo. Pedir o estado atual MUST ter sucesso sem novo registro.

#### Scenario: Toque repetido
- **WHEN** a loja pede `ACCEPTED` para um pedido já `ACCEPTED`
- **THEN** a resposta é de sucesso e nenhum registro é criado
