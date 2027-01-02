# Spec Delta

## MODIFIED Requirements

### Requirement: Pedido feito na página
O site SHALL oferecer uma página em que o cliente envia o carrinho, sem criar conta, com nome e celular.

#### Scenario: Pedido enviado
- **WHEN** o cliente informa os dados e toca em "Enviar pedido"
- **THEN** o pedido é gravado na loja da página, e o cliente vê o número, os itens e o total

#### Scenario: Dados que faltam
- **WHEN** o nome está vazio ou o celular está incompleto
- **THEN** cada campo mostra o seu erro, e nada é enviado

#### Scenario: Loja sem produto
- **WHEN** a loja não existe
- **THEN** a resposta é 404
- **AND** quando ela existe e não tem produto, a página leva ao cardápio

### Requirement: Falha sem promessa falsa
Quando o envio falha, a página SHALL manter o que foi digitado, dizer que não sabe se o pedido chegou e que tentar de novo não o duplica. Ela MUST NOT tentar de novo sozinha.

#### Scenario: Queda de rede
- **WHEN** a conexão cai ou a resposta não chega em 15 segundos
- **THEN** o cliente é avisado e decide se tenta de novo

#### Scenario: Falha do servidor
- **WHEN** a resposta é um erro 5xx, ou outro envio com a mesma chave ainda está em andamento
- **THEN** o cliente recebe o mesmo cuidado, sem detalhe da falha

#### Scenario: Pedido recusado
- **WHEN** o pedido é recusado
- **THEN** o cliente vê que ele não foi enviado, e o problema de um campo aparece nele

### Requirement: Dados do cliente só no corpo do pedido
Nome, celular e endereço MUST NOT aparecer no endereço da página, no console nem em outra requisição além do envio do pedido.

#### Scenario: Toque antes de a página estar pronta
- **WHEN** o cliente tenta enviar antes de o script carregar, ou sem JavaScript
- **THEN** nada é enviado, e o endereço da página não muda

#### Scenario: Depois do envio
- **WHEN** o pedido é enviado, com ou sem sucesso
- **THEN** só a requisição do pedido leva os dados do cliente
