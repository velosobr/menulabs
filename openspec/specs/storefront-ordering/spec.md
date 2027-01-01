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

### Requirement: Pedido feito na página
O site SHALL oferecer uma página em que o cliente informa nome e celular, sem criar conta, vê o item e o total, e envia um pedido real para retirar na loja.

#### Scenario: Pedido enviado
- **WHEN** o cliente informa nome e celular e toca em "Enviar pedido"
- **THEN** o pedido é gravado na loja da página, e o cliente vê o número, o item, o total e o endereço de retirada

#### Scenario: Dados que faltam
- **WHEN** o nome está vazio ou o celular está incompleto
- **THEN** cada campo mostra o seu erro, o foco vai para o primeiro, e nada é enviado

#### Scenario: Loja sem produto
- **WHEN** a loja não existe ou não tem produto
- **THEN** a resposta é 404

### Requirement: Um envio por vez
A página MUST NOT enviar outro pedido enquanto um envio está em andamento, e toda nova tentativa do mesmo pedido SHALL usar a mesma chave de repetição.

#### Scenario: Toque duplo
- **WHEN** o cliente toca várias vezes no botão ou usa a tecla Enter durante o envio
- **THEN** um só pedido é enviado

#### Scenario: Nova tentativa depois de falha
- **WHEN** o envio falha e o cliente tenta de novo
- **THEN** a nova tentativa usa a mesma chave

### Requirement: Falha sem promessa falsa
Quando o envio falha, a página SHALL manter o que foi digitado e dizer se o pedido pode ter chegado. Ela MUST NOT tentar de novo sozinha nem prometer que repetir não duplica, enquanto isso não for garantido.

#### Scenario: Queda de rede
- **WHEN** a conexão cai ou a resposta não chega em 15 segundos
- **THEN** o cliente é avisado de que o pedido pode ter chegado e decide se tenta de novo

#### Scenario: Falha do servidor
- **WHEN** a resposta é um erro 5xx
- **THEN** o cliente recebe o mesmo cuidado, sem detalhe da falha

#### Scenario: Pedido recusado
- **WHEN** o pedido é recusado
- **THEN** o cliente vê que ele não foi enviado, e um problema no nome ou no celular aparece no próprio campo

### Requirement: Dados do cliente só no corpo do pedido
Nome e celular MUST NOT aparecer no endereço da página, no armazenamento do navegador nem em outra requisição além do envio do pedido.

#### Scenario: Toque antes de a página estar pronta
- **WHEN** o cliente tenta enviar antes de o script carregar, ou sem JavaScript
- **THEN** nada é enviado, e o endereço da página não muda

#### Scenario: Depois do envio
- **WHEN** o pedido é enviado, com ou sem sucesso
- **THEN** só a requisição do pedido leva nome e celular

### Requirement: Pedido completo repassado
O BFF SHALL repassar ao backend tamanho, opções, observação, bairro e endereço, sem descartar nem alterar nenhum.

#### Scenario: Entrega com opções
- **WHEN** o cliente envia uma entrega com tamanho, opções, observação e endereço
- **THEN** o backend recebe todos, como foram enviados

#### Scenario: Campo inválido
- **WHEN** o backend recusa um campo do endereço ou de um item
- **THEN** o cliente recebe o caminho do campo
