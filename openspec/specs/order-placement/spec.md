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

### Requirement: Preço do cardápio da loja
O pedido SHALL usar nome, preço e disponibilidade do cardápio atual da loja que o recebe. Um produto de outra loja MUST ser tratado como inexistente.

#### Scenario: Preço que mudou
- **GIVEN** um cliente que viu o produto por um preço
- **WHEN** a loja muda o preço, e o cliente envia o pedido com o total antigo
- **THEN** o pedido é recusado com `TOTAL_CHANGED`, com os dois valores

#### Scenario: Item que esgotou
- **WHEN** o cliente pede um produto que a loja marcou como esgotado
- **THEN** o pedido é recusado com `PRODUCT_UNAVAILABLE`, e nada é gravado

#### Scenario: Produto de outra loja
- **WHEN** o pedido traz um produto que só outra loja vende
- **THEN** o pedido é recusado com `PRODUCT_UNAVAILABLE`

### Requirement: Pedido só com a loja configurada
Uma loja sem entrega e sem retirada SHALL recusar todo pedido, mesmo com cardápio. Fora do ambiente local, toda loja SHALL recusar todo pedido até que os meios de pagamento existam. Pix MUST NOT ser aceito sem a chave da loja.

#### Scenario: Loja com cardápio e sem configuração
- **WHEN** um cliente envia um pedido para uma loja recém-criada
- **THEN** ele é recusado com `FULFILLMENT_NOT_AVAILABLE`

#### Scenario: Pix sem chave
- **WHEN** um cliente escolhe Pix no ambiente local
- **THEN** o pedido é recusado com `PAYMENT_METHOD_NOT_AVAILABLE`

### Requirement: Pedido conforme os ajustes da loja
O pedido SHALL usar horários, pausa, entrega, retirada e pedido mínimo que a loja tem quando ele chega ao servidor. Um pedido já aceito MUST NOT mudar quando a loja muda.

#### Scenario: Loja fechada
- **WHEN** o pedido chega fora do horário
- **THEN** ele é recusado com `STORE_CLOSED` e a próxima abertura, junto com os outros problemas, e nada é gravado

#### Scenario: Loja pausada com o carrinho aberto
- **WHEN** a loja pausa, e o cliente envia o pedido
- **THEN** ele é recusado com `STORE_PAUSED`

#### Scenario: Taxa que mudou com o carrinho aberto
- **GIVEN** um cliente que viu a taxa do bairro por um valor
- **WHEN** a loja muda a taxa, e o total é calculado de novo
- **THEN** o total antigo é recusado com `TOTAL_CHANGED`, com os dois valores

#### Scenario: Bairro que saiu da lista ou é de outra loja
- **WHEN** o pedido traz um bairro que a loja apagou ou que só outra loja atende
- **THEN** ele é recusado com `NEIGHBORHOOD_NOT_SERVED`

#### Scenario: Loja inexistente
- **WHEN** o pedido é enviado para uma loja que não existe
- **THEN** a resposta é 404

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
