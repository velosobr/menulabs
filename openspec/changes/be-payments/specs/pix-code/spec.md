# Spec Delta

## Purpose

Gera o código "copia e cola" que leva o Pix de um pedido direto à conta da loja, com o valor certo e um identificador para a loja achar o pagamento no extrato.

## ADDED Requirements

### Requirement: Código no padrão do Banco Central
O código SHALL seguir o padrão BR Code estático, com a chave, o valor, a moeda, o recebedor, a cidade, o identificador e a conferência CRC16 no fim.

#### Scenario: Exemplo oficial
- **WHEN** o código é gerado com os dados do exemplo do manual do Banco Central
- **THEN** ele é igual ao do manual, inclusive a conferência

#### Scenario: Leitor independente
- **WHEN** um leitor que não usa o gerador lê o código de um pedido
- **THEN** encontra a chave da loja, o total do pedido e a conferência correta

#### Scenario: Chave mais comprida
- **WHEN** a chave é um e-mail de 77 caracteres
- **THEN** o código continua válido

### Requirement: Valor do pedido
O código SHALL ter o total do pedido, com duas casas decimais e ponto.

#### Scenario: Centavos
- **WHEN** o total é R$ 0,05, R$ 49,00 ou R$ 1.234,56
- **THEN** o código traz `0.05`, `49.00` ou `1234.56`

### Requirement: Recebedor sem acentos
O nome e a cidade SHALL aparecer no código sem acentos, com os tamanhos contados sobre o texto escrito nele.

#### Scenario: Nome com acento
- **WHEN** o recebedor é "Açaí da Praça", de "São Paulo"
- **THEN** o código traz "Acai da Praca" e "Sao Paulo"

### Requirement: Identificador do pedido
O identificador SHALL ser `PEDIDO` seguido do número do pedido na loja. Ele MUST NOT trazer o código de acompanhamento nem dado do cliente.

#### Scenario: Pedido 128
- **WHEN** o código do pedido 128 é gerado
- **THEN** o identificador é `PEDIDO128`

### Requirement: Chave atual da loja
O código SHALL usar a conta Pix que a loja tem quando ele é lido, e MUST NOT usar a de outra loja.

#### Scenario: Chave trocada com pedido em aberto
- **WHEN** a loja troca a chave com um Pix a pagar
- **THEN** o código do pedido passa a trazer a chave nova, com o mesmo valor e o mesmo identificador

#### Scenario: Conta removida
- **WHEN** a loja remove a conta com um Pix a pagar
- **THEN** o pedido continua a pagar, sem código

#### Scenario: Pix desligado com a conta guardada
- **WHEN** a loja deixa de aceitar Pix e mantém a conta
- **THEN** os pedidos já feitos continuam com o código

#### Scenario: Duas lojas
- **WHEN** duas lojas têm pedidos com o mesmo número e valor
- **THEN** cada código traz a chave da sua loja
