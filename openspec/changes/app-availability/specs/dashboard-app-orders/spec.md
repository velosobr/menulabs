# Spec Delta

## MODIFIED Requirements

### Requirement: Menu da loja
Na tela larga, o app SHALL mostrar o menu com o nome da loja aberta. O menu SHALL listar só o que já existe no app, com a situação da loja quando o servidor a informa. Na tela estreita, as abas SHALL ficar embaixo, e sair da tela enquanto um pedido está aberto. "Suas lojas", onde fica Sair, SHALL estar a um toque da fila em qualquer largura.

#### Scenario: Nome da loja
- **WHEN** a fila abre na tela larga
- **THEN** o menu mostra o nome da loja, vindo da conta

#### Scenario: Nome que não chegou
- **WHEN** a conta não responde
- **THEN** a fila funciona sem o nome, e ele aparece quando a conta responder

#### Scenario: Caminho para sair
- **WHEN** a pessoa toca no ícone de loja, na tela larga ou estreita
- **THEN** "Suas lojas" abre, com Sair

#### Scenario: Pedido aberto no celular
- **WHEN** a pessoa abre um pedido na tela estreita
- **THEN** a barra de baixo some, e volta com a fila

#### Scenario: Volta do sistema em outra aba
- **WHEN** a pessoa usa o voltar do sistema em Esgotados
- **THEN** o app vai para Pedidos

#### Scenario: Fila como estava
- **WHEN** a pessoa vai a outra aba e volta
- **THEN** o filtro e o pedido aberto são os mesmos, e a conexão não foi refeita
