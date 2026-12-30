## MODIFIED Requirements

### Requirement: Acompanhamento sem dado pessoal
O acompanhamento do pedido MUST NOT exigir conta nem mostrar nome, telefone ou endereço do cliente. Em retirada, SHALL trazer o endereço da loja.

#### Scenario: Link compartilhado
- **WHEN** outra pessoa abre o link de acompanhamento
- **THEN** ela vê o estado e os itens, sem saber quem comprou

#### Scenario: Pedido para retirar
- **WHEN** o cliente acompanha um pedido de retirada
- **THEN** a resposta traz o endereço da loja
