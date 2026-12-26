# payment-lifecycle Specification

## Purpose

Define os estados do pagamento, separados dos do pedido, já que a plataforma não recebe nem devolve dinheiro.

## Requirements

### Requirement: Confirmação pela loja
O pagamento SHALL começar `PENDING` e passar a `CONFIRMED` somente por ação da loja, em qualquer estado do pedido.

#### Scenario: Pix recebido depois do cancelamento
- **WHEN** a loja confirma o pagamento de um pedido `CANCELLED`
- **THEN** o pagamento passa a `CONFIRMED` e a devolução fica pendente

### Requirement: Devolução pendente
O sistema SHALL indicar devolução pendente quando o pagamento estiver `CONFIRMED` e o pedido, `REJECTED` ou `CANCELLED`. O cancelamento MUST NOT mudar o pagamento sozinho.

#### Scenario: Pedido pago é cancelado
- **WHEN** a loja cancela um pedido com pagamento `CONFIRMED`
- **THEN** o pagamento continua `CONFIRMED` e a devolução fica pendente

### Requirement: Registro da devolução
A loja SHALL poder marcar `REFUNDED`, pelo valor integral, um pagamento `CONFIRMED` de pedido `REJECTED`, `CANCELLED` ou `COMPLETED`.

#### Scenario: Pedido em andamento
- **WHEN** a loja tenta marcar como devolvido o pagamento de um pedido `PREPARING`
- **THEN** a mudança é recusada com `INVALID_PAYMENT_TRANSITION`

#### Scenario: Depois da devolução
- **WHEN** a loja tenta mudar um pagamento `REFUNDED`
- **THEN** a mudança é recusada com `INVALID_PAYMENT_TRANSITION`

### Requirement: Correção de confirmação errada
A loja SHALL poder voltar um pagamento de `CONFIRMED` para `PENDING` em pedidos `RECEIVED`, `ACCEPTED`, `REJECTED` ou `CANCELLED`, com registro.

#### Scenario: Preparo já começou
- **WHEN** a loja tenta desfazer a confirmação de um pedido `PREPARING`
- **THEN** a mudança é recusada com `INVALID_PAYMENT_TRANSITION`

### Requirement: Meio de pagamento não fixo no domínio
As regras SHALL depender do momento do pagamento, antecipado ou na entrega, e não do nome do meio.

#### Scenario: Novo meio antecipado
- **WHEN** um novo meio de pagamento antecipado é acrescentado
- **THEN** ele segue as regras já existentes, sem alterá-las
