# storefront-ordering Specification

## Purpose

Define como o pedido do cliente final entra pelo BFF, a partir do endereço da loja, e o que ele recebe de volta.

## Requirements

### Requirement: Pedido pelo endereço da loja
O BFF SHALL criar o pedido na loja indicada pelo endereço público e responder com o acompanhamento do contrato, só depois da confirmação do backend.

#### Scenario: Pedido aceito
- **WHEN** o cliente envia um pedido válido ao endereço de uma loja
- **THEN** a resposta é 201, com número, itens, total, estado e link do pedido, e o pedido existe só nessa loja

#### Scenario: Loja inexistente
- **WHEN** o endereço não é de nenhuma loja
- **THEN** a resposta é 404, e o backend não é chamado

#### Scenario: Regra violada
- **WHEN** o backend recusa o pedido
- **THEN** o cliente recebe todos os problemas, sem alteração

### Requirement: Resposta sem dado do cliente
A resposta da criação MUST NOT conter nome, telefone ou endereço do cliente. Em retirada, SHALL trazer o endereço da loja.

#### Scenario: Pedido para retirar
- **WHEN** um pedido de retirada é criado
- **THEN** a resposta traz o endereço da loja e não traz o nome nem o telefone enviados

### Requirement: Nada do pedido some calado
O BFF SHALL recusar um pedido com informação que ainda não pode ser gravada, apontando cada campo.

#### Scenario: Item com observação
- **WHEN** um item traz tamanho, opção ou observação, que ainda não são gravados
- **THEN** a resposta é 400, com cada campo em `errors`, e nenhum pedido é criado

### Requirement: Chave de repetição exigida
O BFF SHALL exigir a chave de repetição do contrato e repassá-la ao backend.

#### Scenario: Sem chave
- **WHEN** o pedido chega sem chave, ou com uma chave que não é UUID
- **THEN** a resposta é 400, e o backend não é chamado
