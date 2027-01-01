# Spec Delta

## ADDED Requirements

### Requirement: Entrega com endereço
Um pedido de entrega SHALL trazer rua e número do cliente. Com taxa por bairro, o pedido SHALL guardar o nome do bairro da loja, e não o digitado. Um pedido de retirada MUST NOT guardar endereço.

#### Scenario: Entrega aceita
- **WHEN** um cliente pede entrega com endereço em um bairro atendido
- **THEN** o pedido é gravado com a taxa do bairro, o nome dele e o endereço

#### Scenario: Entrega sem endereço
- **WHEN** o pedido de entrega chega sem endereço, ou com rua ou número em branco
- **THEN** a resposta é 400, com cada campo, e nada é gravado

#### Scenario: Taxa única
- **WHEN** a loja cobra uma taxa única, e o cliente digita o bairro
- **THEN** o pedido guarda o bairro digitado

#### Scenario: Endereço em uma retirada
- **WHEN** um pedido de retirada traz um endereço
- **THEN** ele é aceito, e o endereço não é guardado

### Requirement: Preço enviado pelo cliente ignorado
O backend MUST NOT usar preço, taxa ou nome enviados no pedido.

#### Scenario: Preço adulterado
- **WHEN** o pedido traz um preço de item menor que o do cardápio e o total certo
- **THEN** o pedido é gravado com o preço do cardápio

#### Scenario: Preço e total adulterados
- **WHEN** o pedido traz o preço e o total menores
- **THEN** ele é recusado com `TOTAL_CHANGED`, com os dois valores, e nada é gravado

### Requirement: Envio repetido devolve o mesmo pedido
Todo pedido SHALL trazer uma chave de repetição. Repetir o envio com a mesma chave e o mesmo conteúdo, na mesma loja, SHALL devolver o pedido já gravado, sem criar outro, enquanto ele existir.

#### Scenario: Resposta perdida
- **WHEN** o cliente envia de novo o mesmo pedido com a mesma chave
- **THEN** a resposta é 201 com o mesmo pedido, e a loja tem um só

#### Scenario: Envios ao mesmo tempo
- **WHEN** vários envios iguais chegam juntos
- **THEN** todos recebem o mesmo pedido, e a numeração não pula

#### Scenario: Loja que fechou entre os envios
- **WHEN** a loja fecha, ou um item esgota, depois do primeiro envio
- **THEN** a repetição ainda devolve o pedido

#### Scenario: Espera longa
- **WHEN** o primeiro envio ainda não terminou depois de 3 segundos
- **THEN** o segundo recebe 409 com `REQUEST_IN_PROGRESS`, e nada é duplicado

#### Scenario: Sem chave
- **WHEN** o pedido chega sem chave, ou com uma que não é UUID
- **THEN** a resposta é 400, e nada é gravado

### Requirement: Chave usada só para um pedido
A mesma chave com outro conteúdo SHALL ser recusada com `IDEMPOTENCY_KEY_REUSED`. Um pedido recusado MUST NOT gastar a chave, e a chave usada em uma loja MUST NOT afetar outra.

#### Scenario: Outro conteúdo
- **WHEN** a chave de um pedido gravado chega com outro item, cliente ou total
- **THEN** a resposta é 422 com `IDEMPOTENCY_KEY_REUSED`, sem mostrar o pedido gravado

#### Scenario: Pedido recusado e corrigido
- **WHEN** um pedido é recusado por uma regra e volta corrigido com a mesma chave
- **THEN** ele é gravado

#### Scenario: Outra loja
- **WHEN** a mesma chave chega em duas lojas
- **THEN** cada uma grava o seu pedido

## REMOVED Requirements

### Requirement: Entrega espera o endereço no pedido
**Reason**: O pedido passa a guardar o endereço do cliente.
**Migration**: Enviar `address` na entrega. Ver "Entrega com endereço".
