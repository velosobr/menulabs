# order-tracking Specification

## Purpose

Define como o cliente encontra o próprio pedido sem ter conta, por um código que não dá para adivinhar, e o que quem tem o código pode ver.

## Requirements

### Requirement: Código difícil de adivinhar
Cada pedido SHALL ter um código de acompanhamento próprio, aleatório, com 128 bits ou mais, que cabe em um endereço. O código MUST NOT ser o identificador nem o número do pedido, e MUST NOT revelar a loja.

#### Scenario: Pedido novo
- **WHEN** um pedido é gravado
- **THEN** ele tem um código no formato do contrato, diferente do de todos os outros

#### Scenario: Pedidos antigos
- **WHEN** o sistema é atualizado com pedidos já gravados
- **THEN** cada um ganha um código próprio, e a consulta o encontra

#### Scenario: Registro que liga o código à loja
- **WHEN** alguém lê o registro que liga códigos a lojas
- **THEN** não encontra nenhum código que abra um pedido

### Requirement: Consulta pública pelo código
Quem tem o código SHALL ver, sem conta, o estado, os itens, os valores e o pagamento do pedido.

#### Scenario: Código certo
- **WHEN** alguém consulta o código de um pedido
- **THEN** a resposta traz o pedido como está agora

#### Scenario: Código desconhecido
- **WHEN** o código não existe, ou é o identificador ou o número de um pedido
- **THEN** a resposta é 404

#### Scenario: Pedidos de duas lojas
- **WHEN** duas lojas têm pedidos com o mesmo número
- **THEN** cada código mostra só o pedido da loja dele

#### Scenario: Loja bloqueada
- **WHEN** a plataforma bloqueia a loja do pedido
- **THEN** a resposta é 404

### Requirement: Nenhum dado do cliente na consulta
A consulta pública MUST NOT mostrar nome, telefone, endereço, bairro ou observação.

#### Scenario: Entrega com observação
- **WHEN** alguém consulta uma entrega que tem observação em um item
- **THEN** a resposta não traz o nome, o telefone, o endereço nem a observação

### Requirement: Motivo na consulta pública
A consulta pública SHALL trazer o motivo da lista quando o pedido foi recusado ou cancelado. Ela MUST NOT trazer o texto escrito pela loja nem quem fez a mudança.

#### Scenario: Pedido recusado
- **WHEN** alguém consulta um pedido recusado por falta de item
- **THEN** a resposta traz `REJECTED` e `ITEM_UNAVAILABLE`

#### Scenario: Motivo escrito
- **WHEN** a loja cancelou com `OTHER` e um texto
- **THEN** a resposta traz `OTHER`, sem o texto

#### Scenario: Pedido em andamento
- **WHEN** o pedido não foi recusado nem cancelado
- **THEN** o motivo vem vazio
