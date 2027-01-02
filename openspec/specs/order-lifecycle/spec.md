# order-lifecycle Specification

## Purpose

Define por quais estados um pedido passa, quem pode mudá-los e o que cada mudança exige.

## Requirements

### Requirement: Transições permitidas
O pedido SHALL seguir de `RECEIVED` para `ACCEPTED`, `PREPARING`, `READY`, `OUT_FOR_DELIVERY` e `COMPLETED`, sem pular nem voltar. Na retirada, `READY` vai direto para `COMPLETED`.

#### Scenario: Etapa pulada
- **WHEN** a loja tenta levar um pedido de `RECEIVED` para `READY`
- **THEN** a mudança é recusada com `INVALID_ORDER_TRANSITION`

#### Scenario: Retirada
- **WHEN** a loja conclui uma retirada paga em `READY`
- **THEN** o pedido passa a `COMPLETED`

#### Scenario: Entrega sem sair
- **WHEN** a loja tenta concluir uma entrega em `READY`
- **THEN** a mudança é recusada com `INVALID_ORDER_TRANSITION`

### Requirement: Recusa e cancelamento
A loja SHALL poder recusar um pedido `RECEIVED` e cancelar um pedido aceito e ainda não concluído, sempre com motivo.

#### Scenario: Sem motivo
- **WHEN** a loja cancela sem informar o motivo
- **THEN** a mudança é recusada com `REASON_REQUIRED`

#### Scenario: Pedido concluído
- **WHEN** a loja tenta cancelar um pedido `COMPLETED`
- **THEN** a mudança é recusada com `INVALID_ORDER_TRANSITION`

### Requirement: Mudanças feitas pela loja
Somente a loja SHALL mudar o estado de um pedido. O cliente cria o pedido e pede o cancelamento à loja.

#### Scenario: Cliente desiste
- **WHEN** o cliente pede o cancelamento pela conversa
- **THEN** a loja recusa ou cancela com o motivo `CUSTOMER_REQUEST`

### Requirement: Pagamento antecipado antes do preparo
Um pedido com pagamento antecipado SHALL ir para `PREPARING` somente com o pagamento confirmado.

#### Scenario: Pix pendente
- **WHEN** a loja tenta preparar um pedido com Pix pendente
- **THEN** a mudança é recusada com `PAYMENT_NOT_CONFIRMED`

#### Scenario: Pagamento na entrega
- **WHEN** a loja prepara um pedido a pagar em dinheiro
- **THEN** a mudança é aceita com o pagamento pendente

### Requirement: Conclusão exige pagamento
Um pedido SHALL ir para `COMPLETED` somente com o pagamento confirmado.

#### Scenario: Dinheiro não recebido
- **WHEN** a loja tenta concluir uma entrega com pagamento pendente
- **THEN** a mudança é recusada com `PAYMENT_NOT_CONFIRMED`

### Requirement: Registro das mudanças
Cada mudança SHALL registrar quem a fez, quando, o estado anterior, o novo e o motivo. Pedir o estado atual MUST ter sucesso sem novo registro.

#### Scenario: Toque repetido
- **WHEN** a loja pede `ACCEPTED` para um pedido já `ACCEPTED`
- **THEN** a resposta é de sucesso e nenhum registro é criado

#### Scenario: Linha do tempo
- **WHEN** a loja leva um pedido do recebimento à conclusão
- **THEN** o pedido mostra cada passo em ordem, com quem, quando, de e para

#### Scenario: Cancelamento repetido com outro motivo
- **WHEN** a loja cancela de novo um pedido já cancelado, com outro motivo
- **THEN** a resposta é de sucesso, e o primeiro motivo continua

### Requirement: Mudanças simultâneas
Quando dois aparelhos mudam o mesmo pedido ao mesmo tempo, o sistema SHALL avaliar cada mudança contra o estado deixado pela anterior, e MUST NOT registrar o mesmo passo duas vezes.

#### Scenario: Aceitar e recusar juntos
- **WHEN** um aparelho aceita e outro recusa o mesmo pedido ao mesmo tempo
- **THEN** só uma mudança acontece, e a outra recebe 409 com `INVALID_ORDER_TRANSITION`

#### Scenario: Aceitar duas vezes juntos
- **WHEN** vários aparelhos aceitam o mesmo pedido ao mesmo tempo
- **THEN** todos recebem sucesso, e há um só registro

#### Scenario: Espera longa
- **WHEN** outra mudança do mesmo pedido demora mais de 3 segundos
- **THEN** a resposta é 409 com `REQUEST_IN_PROGRESS`, e nada muda

### Requirement: Mudança inteira ou nenhuma
O estado, o registro e o aviso de uma mudança SHALL ser gravados juntos.

#### Scenario: Mudança desfeita
- **WHEN** a gravação de uma mudança falha no fim
- **THEN** o pedido continua como estava, sem registro e sem aviso

### Requirement: Recebimento junto com a conclusão
A loja SHALL poder confirmar o pagamento em dinheiro ou cartão no mesmo pedido que conclui. Um pagamento antecipado MUST NOT ser confirmado assim.

#### Scenario: Dinheiro recebido na entrega
- **WHEN** a loja conclui uma entrega em dinheiro e declara que recebeu
- **THEN** o pagamento passa a `CONFIRMED`, o pedido a `COMPLETED`, e os dois ficam registrados

#### Scenario: Conclusão recusada
- **WHEN** a loja declara que recebeu, mas o pedido ainda não pode ser concluído
- **THEN** a mudança é recusada, e o pagamento continua pendente

#### Scenario: Declaração fora da conclusão
- **WHEN** a loja declara que recebeu ao pedir outro estado
- **THEN** a resposta é 400, e nada muda

### Requirement: Autor conhecido
Uma mudança feita pela loja MUST NOT ser gravada sem a conta que a fez. O registro SHALL continuar depois que a conta é apagada, sem o nome, e MUST NOT mostrar o cliente como autor.

#### Scenario: Conta apagada
- **WHEN** a conta de quem aceitou é apagada
- **THEN** o registro continua, com autor da loja e sem nome

#### Scenario: Pedido feito pelo site
- **WHEN** um cliente envia um pedido
- **THEN** o registro começa com `RECEIVED`, feito pelo cliente

#### Scenario: Pedidos antigos
- **WHEN** o sistema é atualizado com pedidos já gravados
- **THEN** cada um mostra o recebimento no instante do pedido, e os manuais também o aceite, com autor desconhecido

### Requirement: Texto do motivo só para a loja
O texto escrito pela loja SHALL ter até 200 caracteres, SHALL ser lido só por quem tem vínculo com ela e MUST NOT aparecer em logs, métricas ou rastreamento.

#### Scenario: Motivo com texto
- **WHEN** a loja cancela com `OTHER` e um texto com o nome do cliente
- **THEN** quem é da loja lê o texto no pedido, e ele não está nos logs nem na consulta pública

#### Scenario: Motivo fora da recusa
- **WHEN** a loja envia um motivo ao aceitar
- **THEN** o pedido é aceito, e o motivo não é guardado

### Requirement: Só quem é da loja muda o pedido
Mudar o estado e abrir um pedido pelo identificador SHALL exigir a sessão de quem tem vínculo com a loja do pedido.

#### Scenario: Pedido de outra loja
- **WHEN** o dono de uma loja usa o identificador de um pedido de outra, na própria loja ou na outra
- **THEN** a resposta é 404, igual à de um pedido que não existe, e nada muda

#### Scenario: Loja bloqueada
- **WHEN** a dona de uma loja bloqueada tenta mudar um pedido
- **THEN** a resposta é 403 com `STORE_BLOCKED`, e nada muda

#### Scenario: Pedido encerrado
- **WHEN** quem é da loja abre um pedido concluído, recusado ou cancelado
- **THEN** a resposta traz o pedido, com o registro completo
