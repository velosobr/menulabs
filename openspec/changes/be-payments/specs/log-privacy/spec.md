# Spec Delta

## ADDED Requirements

### Requirement: Conta Pix fora dos registros
A chave Pix, o recebedor, a cidade e o código "copia e cola" MUST NOT aparecer em logs, métricas ou rastreamento, também quando a mudança é recusada ou a leitura do pedido falha.

#### Scenario: Troca da chave
- **WHEN** a conta Pix é aceita, recusada por formato, por versão antiga ou por falta da senha
- **THEN** nada da conta aparece em logs, métricas ou rastreamento

#### Scenario: Código lido pelo cliente
- **WHEN** alguém consulta um pedido com Pix a pagar
- **THEN** o código e a chave não aparecem em logs, métricas ou rastreamento
