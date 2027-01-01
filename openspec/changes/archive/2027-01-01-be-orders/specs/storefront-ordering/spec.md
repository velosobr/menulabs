# Spec Delta

## ADDED Requirements

### Requirement: Pedido completo repassado
O BFF SHALL repassar ao backend tamanho, opções, observação, bairro e endereço, sem descartar nem alterar nenhum.

#### Scenario: Entrega com opções
- **WHEN** o cliente envia uma entrega com tamanho, opções, observação e endereço
- **THEN** o backend recebe todos, como foram enviados

#### Scenario: Campo inválido
- **WHEN** o backend recusa um campo do endereço ou de um item
- **THEN** o cliente recebe o caminho do campo

## MODIFIED Requirements

### Requirement: Resposta sem dado do cliente
A resposta da criação MUST NOT conter nome, telefone, endereço ou observação do cliente. Em retirada, SHALL trazer o endereço da loja.

#### Scenario: Pedido para retirar
- **WHEN** um pedido de retirada é criado
- **THEN** a resposta traz o endereço da loja e não traz o nome nem o telefone enviados

#### Scenario: Entrega com observação
- **WHEN** uma entrega com observação é criada
- **THEN** a resposta traz os itens com tamanho e opções, e não traz a observação nem o endereço

### Requirement: Chave de repetição exigida
O BFF SHALL exigir a chave de repetição do contrato e repassá-la ao backend. Repetir o envio com a mesma chave SHALL devolver o mesmo pedido.

#### Scenario: Sem chave
- **WHEN** o pedido chega sem chave, ou com uma chave que não é UUID
- **THEN** a resposta é 400, e o backend não é chamado

#### Scenario: Mesma chave
- **WHEN** o cliente repete o envio com a mesma chave
- **THEN** a resposta tem o mesmo número e o mesmo código de acompanhamento, e a fila da loja tem um só pedido

## REMOVED Requirements

### Requirement: Nada do pedido some calado
**Reason**: O backend passa a guardar tamanho, opções e observação, e nada mais precisa ser recusado.
**Migration**: Nenhuma. Ver "Pedido completo repassado".
