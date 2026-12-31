# Spec Delta

## ADDED Requirements

### Requirement: Fila e canal só com sessão
A fila, a consulta e o canal SHALL exigir a sessão de quem tem vínculo com a loja. O canal SHALL terminar em até 5 segundos depois da saída e SHALL continuar quando só o token de acesso vence.

#### Scenario: Loja de outra conta
- **WHEN** uma conta pede a fila, as mudanças ou o canal de uma loja que não é dela
- **THEN** a resposta é 404, igual à de uma loja que não existe

#### Scenario: Saída com o canal aberto
- **WHEN** a pessoa sai com o canal aberto, e a loja recebe um pedido depois
- **THEN** o canal termina, e o pedido não chega por ele

#### Scenario: Token vencido com o canal aberto
- **WHEN** o canal passa dos 15 minutos do token
- **THEN** ele continua, e uma reconexão com o token vencido recebe 401
