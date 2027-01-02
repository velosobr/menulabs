# Spec Delta

## ADDED Requirements

### Requirement: Mudança do pagamento registrada e avisada
Cada mudança do pagamento SHALL registrar quem, quando, de e para, e chegar ao canal ao vivo da loja. O estado, o registro e o aviso SHALL ser gravados juntos. A mudança MUST NOT alterar o estado do pedido.

#### Scenario: Pix confirmado
- **WHEN** a loja confirma o Pix de um pedido aceito
- **THEN** o pagamento passa a `CONFIRMED`, o registro mostra quem confirmou, o canal entrega o pedido, e o preparo fica liberado

#### Scenario: Mudança desfeita
- **WHEN** a gravação falha no fim
- **THEN** o pagamento continua como estava, sem registro e sem aviso

### Requirement: Mudança repetida ou simultânea do pagamento
Pedir o estado em que o pagamento já está SHALL ter sucesso, sem registro, sem versão nova e sem aviso. Mudanças simultâneas do mesmo pedido SHALL ser avaliadas uma por vez, cada uma contra o que a anterior deixou.

#### Scenario: Confirmação repetida
- **WHEN** a loja confirma de novo um pagamento `CONFIRMED`
- **THEN** a resposta é de sucesso, com o pedido como está

#### Scenario: Duas confirmações juntas
- **WHEN** vários aparelhos confirmam o mesmo pagamento ao mesmo tempo
- **THEN** todos recebem sucesso, e há um só registro

#### Scenario: Correção e preparo juntos
- **WHEN** um aparelho desfaz a confirmação de um Pix e outro começa o preparo ao mesmo tempo
- **THEN** só uma das mudanças acontece, e o pedido nunca fica em preparo com o Pix pendente

#### Scenario: Espera longa
- **WHEN** outra mudança do mesmo pedido demora mais de 3 segundos
- **THEN** a resposta é 409, com `REQUEST_IN_PROGRESS`, e nada muda

### Requirement: Recusa clara da mudança do pagamento
Uma mudança que não vale para o estado atual SHALL receber 409, com `ORDER_CONFLICT` e `INVALID_PAYMENT_TRANSITION`, e MUST NOT mudar nada.

#### Scenario: Devolução sem confirmação
- **WHEN** a loja marca como devolvido um pagamento `PENDING`
- **THEN** a resposta é 409, e o pagamento continua pendente

#### Scenario: Correção depois do preparo
- **WHEN** a loja desfaz a confirmação de um pedido `PREPARING`
- **THEN** a resposta é 409, e o pagamento continua confirmado

### Requirement: Só quem é da loja muda o pagamento
Mudar o pagamento SHALL exigir a sessão de quem tem vínculo com a loja do pedido.

#### Scenario: Pagamento de outra loja
- **WHEN** o dono de uma loja usa o identificador de um pedido de outra
- **THEN** a resposta é 404, igual à de um pedido que não existe, e nada muda

#### Scenario: Loja bloqueada
- **WHEN** a dona de uma loja bloqueada confirma um pagamento
- **THEN** a resposta é 403, com `STORE_BLOCKED`, e nada muda
