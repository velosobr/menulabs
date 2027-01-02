# Spec Delta

## MODIFIED Requirements

### Requirement: Pedido pronto para o checkout
Ao continuar, a página SHALL abrir o checkout com os itens no formato do pedido do contrato, só com o que pode ser pedido. Um pedido que o servidor recusaria em qualquer forma de entrega MUST NOT continuar.

#### Scenario: Pedido válido
- **WHEN** o cliente toca em "Continuar"
- **THEN** o checkout abre com produtos, tamanhos, opções, quantidades e observações

#### Scenario: Um item esgotado entre outros
- **WHEN** um dos itens acabou
- **THEN** o pedido segue sem ele

#### Scenario: Itens demais
- **WHEN** o carrinho tem mais de 50 linhas
- **THEN** a página diz quantas retirar, e o cliente não pode continuar
