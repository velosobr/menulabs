# order-placement Specification

## Purpose

Define como um pedido entra no sistema: o servidor calcula o total, e o cliente só recebe a confirmação de um pedido já gravado.

## Requirements

### Requirement: Total calculado no servidor
O backend SHALL calcular preços e total do pedido com os dados da loja. O total enviado pelo cliente MUST ser usado só para comparação.

#### Scenario: Total correto
- **WHEN** o cliente envia dois itens e o total que viu
- **THEN** o pedido é gravado com os preços da loja

#### Scenario: Total diferente
- **WHEN** o total enviado é diferente do calculado
- **THEN** o pedido é recusado com `TOTAL_CHANGED`, e nada é gravado

### Requirement: Confirmação só depois de gravado
O backend SHALL confirmar um pedido somente depois de gravar o pedido inteiro. Uma falha no meio da gravação MUST NOT deixar partes dele.

#### Scenario: Falha no meio
- **WHEN** a gravação falha depois da primeira parte
- **THEN** a resposta é um erro, e não existe pedido, item nem mudança

### Requirement: Estado inicial
Um pedido novo SHALL ser `RECEIVED`, com pagamento `PENDING` e versão 1.

#### Scenario: Pedido novo
- **WHEN** um pedido é criado
- **THEN** ele aparece como `RECEIVED`, com pagamento `PENDING`

### Requirement: Número curto por loja
Cada pedido SHALL ter um número curto, único e em sequência dentro da loja, inclusive com pedidos simultâneos. O número MUST NOT revelar pedidos de outras lojas.

#### Scenario: Pedidos simultâneos
- **WHEN** vários pedidos da mesma loja chegam juntos
- **THEN** eles recebem números seguidos, sem repetição

#### Scenario: Duas lojas
- **WHEN** outra loja recebe o seu primeiro pedido
- **THEN** ele é o número 1

### Requirement: Todos os problemas de uma vez
Um pedido que viola regras SHALL ser recusado com todos os problemas, e nada MUST ser gravado.

#### Scenario: Produto inexistente e pagamento não aceito
- **WHEN** o pedido tem um produto que a loja não vende e um pagamento que ela não aceita
- **THEN** a resposta lista os dois problemas
