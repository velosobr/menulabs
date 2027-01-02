# dashboard-order-feed Specification

## Purpose

Leva a fila e cada mudança de pedido do backend até o painel, através do BFF, em poucos segundos e sem perder nada quando uma das conexões cai.

## Requirements

### Requirement: Fila e mudanças no formato do contrato
O BFF SHALL entregar a fila e as mudanças desde um cursor com todos os campos do contrato. A mesma forma do pedido SHALL ser usada na fila, na consulta e no canal.

#### Scenario: Fila
- **WHEN** o painel carrega a fila
- **THEN** ele recebe os pedidos abertos e o cursor

#### Scenario: Cursor vencido
- **WHEN** o cursor pode esconder uma mudança
- **THEN** a resposta é 410, com `code` igual a `CURSOR_EXPIRED`, na consulta e no canal

#### Scenario: Loja desconhecida
- **WHEN** a loja não existe
- **THEN** a resposta é 404

### Requirement: Do envio à chegada em 5 segundos
Um pedido enviado ao BFF SHALL chegar em até 5 segundos a cada painel conectado da loja.

#### Scenario: Ambiente completo
- **WHEN** um pedido é enviado ao BFF, com backend e banco reais e um painel conectado
- **THEN** o painel o recebe em até 5 segundos

### Requirement: Queda em qualquer trecho
Uma queda entre painel e BFF, ou entre BFF e backend, MUST NOT esconder um pedido. O painel volta com o último cursor recebido e SHALL receber tudo o que faltou, em ordem.

#### Scenario: Queda entre painel e BFF
- **WHEN** o painel perde a conexão, pedidos chegam e ele volta com o último cursor
- **THEN** ele recebe os que faltavam

#### Scenario: Queda entre BFF e backend
- **WHEN** a conexão com o backend cai com o canal aberto
- **THEN** o BFF encerra o canal do painel, que volta com o último cursor e recebe os que faltavam

#### Scenario: Backend em silêncio
- **WHEN** a conexão com o backend continua aberta, mas nada chega por 10 segundos
- **THEN** o BFF encerra o canal do painel

#### Scenario: Backend fora do ar na volta
- **WHEN** o painel tenta voltar com o backend fora do ar
- **THEN** a resposta é 503, com `Retry-After`, e uma nova tentativa funciona quando ele retorna

#### Scenario: Mudança ilegível
- **WHEN** o backend envia uma mudança que o BFF não entende
- **THEN** o canal termina sem pular a mudança nem avançar o cursor

### Requirement: Somente a própria loja
O canal, a consulta e a fila SHALL trazer somente pedidos da loja pedida.

#### Scenario: Pedido de outra loja
- **WHEN** outra loja recebe um pedido
- **THEN** ele não chega ao painel desta loja

### Requirement: Conexões liberadas
O BFF SHALL encerrar a conexão com o backend quando o painel sair e MUST encerrar os canais ao ser desligado, sem esperar por eles.

#### Scenario: Painel que sai
- **WHEN** o painel fecha a conexão
- **THEN** a conexão correspondente com o backend termina em poucos segundos

#### Scenario: Desligamento
- **WHEN** o BFF é desligado com um canal aberto
- **THEN** o canal termina, e o desligamento não espera o painel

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

### Requirement: Pedido completo no painel
A fila, a consulta e o canal SHALL trazer a origem do pedido, o endereço da entrega, o link de acompanhamento e, em cada item, tamanho, opções, unidades inclusas, valor cobrado e observação.

#### Scenario: Entrega com opções
- **WHEN** a loja recebe uma entrega com tamanho, opções e observação
- **THEN** o painel mostra tudo o que o cliente escolheu, e o endereço com o bairro

#### Scenario: Pedido manual sem telefone
- **WHEN** a fila tem um pedido manual só com o nome do cliente
- **THEN** o painel o recebe com origem `MANUAL` e sem telefone

#### Scenario: Link de acompanhamento
- **WHEN** o painel recebe um pedido
- **THEN** o link traz o código de acompanhamento, e não o identificador do pedido

### Requirement: Registro e motivo no painel
A fila, a consulta e o canal do BFF SHALL trazer o registro do pedido, do mais antigo ao mais novo, e, quando recusado ou cancelado, o motivo e o texto.

#### Scenario: Pedido aceito
- **WHEN** o painel recebe um pedido aceito por alguém da loja
- **THEN** ele traz o recebimento, sem nome, e o aceite, com o nome da pessoa

#### Scenario: Pedido cancelado com texto
- **WHEN** um pedido é cancelado com um motivo escrito
- **THEN** o painel recebe o motivo e o texto

#### Scenario: Envio repetido de um pedido recusado
- **WHEN** o cliente repete o envio de um pedido que a loja já recusou
- **THEN** a resposta traz o motivo, sem o texto
