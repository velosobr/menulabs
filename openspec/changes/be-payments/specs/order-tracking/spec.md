# Spec Delta

## ADDED Requirements

### Requirement: Código Pix na consulta pública
A consulta pública SHALL trazer o código Pix enquanto o pedido for pago por Pix, o pagamento estiver `PENDING` e o pedido não estiver recusado nem cancelado. Nos outros casos, e quando a loja não tem conta Pix, o código SHALL vir vazio.

#### Scenario: Pix a pagar
- **WHEN** alguém consulta um pedido recebido ou aceito, com Pix pendente
- **THEN** a resposta traz o código, com o total do pedido

#### Scenario: Pix confirmado e depois corrigido
- **WHEN** a loja confirma o Pix e depois desfaz a confirmação
- **THEN** o código some e depois volta

#### Scenario: Pedido recusado ou cancelado
- **WHEN** o pedido com Pix pendente é recusado ou cancelado
- **THEN** a resposta não traz código, para ninguém pagar por ele

#### Scenario: Dinheiro ou cartão
- **WHEN** o pedido é pago na entrega
- **THEN** a resposta não traz código
