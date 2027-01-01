# Spec Delta

## ADDED Requirements

### Requirement: Recuperação fora dos registros
O token de recuperação, o link e o e-mail do destinatário MUST NOT aparecer em logs, métricas ou rastreamento do backend nem do BFF, inclusive quando o envio falha.

#### Scenario: Recuperação completa
- **WHEN** alguém pede o link, erra a senha nova, troca a senha e repete o link
- **THEN** e-mail, senha e token não aparecem em logs, métricas ou rastreamento

#### Scenario: Recuperação pelo BFF
- **WHEN** o pedido e a troca passam pelo BFF, inclusive com o backend falhando com um erro que repete o token
- **THEN** e-mail, senha e token não aparecem em logs, métricas ou rastreamento do BFF

#### Scenario: Falha que repete a mensagem
- **WHEN** o servidor de e-mail falha com um erro que contém o endereço e o link
- **THEN** o log mostra a falha com os dois mascarados
