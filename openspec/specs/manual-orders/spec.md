# manual-orders Specification

## Purpose

Define como a loja lança um pedido que chegou pela conversa, pelo telefone ou no balcão, com as mesmas contas de um pedido do site.

## Requirements

### Requirement: Pedido lançado pela loja
Quem tem vínculo com a loja SHALL poder lançar um pedido com itens do cardápio. Ele SHALL começar como `ACCEPTED`, com origem `MANUAL`, e chegar à fila e ao canal como os outros.

#### Scenario: Pedido aceito
- **WHEN** alguém da loja lança um pedido válido
- **THEN** ele é gravado como `ACCEPTED`, com número na sequência da loja, e aparece na fila

#### Scenario: Cliente sem telefone
- **WHEN** o pedido traz só o nome do cliente
- **THEN** ele é aceito

#### Scenario: Envio repetido
- **WHEN** o mesmo lançamento chega duas vezes com a mesma chave
- **THEN** a loja tem um só pedido

### Requirement: Horário e mínimo ignorados
O pedido manual SHALL ser aceito com a loja fechada ou pausada e abaixo do pedido mínimo.

#### Scenario: Loja fechada
- **WHEN** a loja está fechada ou pausada, e alguém dela lança um pedido
- **THEN** ele é aceito

#### Scenario: Entrega abaixo do mínimo
- **WHEN** o subtotal de uma entrega manual é menor que o mínimo
- **THEN** o pedido é aceito

### Requirement: Regras mantidas no pedido manual
Preços, limites, esgotados, bairros atendidos, meios de pagamento e total SHALL valer como no site. Um item fora do cardápio MUST NOT ser aceito.

#### Scenario: Item fora do cardápio
- **WHEN** o pedido manual traz um produto que a loja não tem ou que esgotou
- **THEN** ele é recusado com `PRODUCT_UNAVAILABLE`

#### Scenario: Total diferente
- **WHEN** o total enviado é diferente do calculado
- **THEN** ele é recusado com `TOTAL_CHANGED`

### Requirement: Só quem é da loja lança pedido manual
O pedido manual SHALL exigir a sessão de quem tem vínculo com a loja.

#### Scenario: Sem sessão
- **WHEN** alguém sem sessão tenta lançar um pedido manual
- **THEN** a resposta é 401, e nada é gravado

#### Scenario: Outra conta
- **WHEN** uma conta tenta lançar um pedido em uma loja que não é dela
- **THEN** a resposta é 404, igual à de uma loja que não existe

### Requirement: Registro de quem lançou
O pedido manual SHALL nascer com o registro do recebimento e do aceite, os dois com a conta de quem o lançou.

#### Scenario: Pedido lançado
- **WHEN** alguém da loja lança um pedido
- **THEN** o pedido mostra `RECEIVED` e `ACCEPTED`, com o nome dessa pessoa

#### Scenario: Envio repetido por outra pessoa
- **WHEN** o mesmo lançamento chega de novo com a mesma chave
- **THEN** o registro continua com quem lançou primeiro, sem linha nova
