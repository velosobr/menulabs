# order-live-updates Specification

## Purpose

Leva cada mudança de pedido até quem opera a loja em poucos segundos, e garante que uma queda de conexão atrase o aviso, mas nunca o perca.

## Requirements

### Requirement: Fila com ponto de partida
A fila SHALL trazer os pedidos ainda não concluídos, do mais antigo para o mais novo, e um cursor. Acompanhar as mudanças a partir desse cursor MUST NOT deixar nenhuma de fora.

#### Scenario: Pedido depois da fila
- **WHEN** o painel carrega a fila e um pedido chega em seguida
- **THEN** as mudanças a partir do cursor da fila incluem esse pedido

#### Scenario: Loja sem pedidos
- **WHEN** uma loja sem pedidos carrega a fila
- **THEN** a lista vem vazia, com um cursor que pode ser usado

### Requirement: Aviso em tempo real
Um pedido gravado SHALL chegar em até 5 segundos a cada conexão aberta da loja, mesmo quando o aviso interno se perder. Um pedido não gravado MUST NOT ser anunciado.

#### Scenario: Painel conectado
- **WHEN** um pedido é criado com o painel conectado
- **THEN** o painel recebe o pedido e o cursor dele

#### Scenario: Pedido desfeito
- **WHEN** a gravação do pedido é desfeita
- **THEN** nenhuma conexão recebe esse pedido

#### Scenario: Aviso interno perdido
- **WHEN** um pedido é gravado por outra instância do backend
- **THEN** a conexão o recebe em até 5 segundos

### Requirement: Recuperação após queda
Quem reconecta com o último cursor recebido SHALL receber tudo o que mudou desde então, em ordem, e depois as mudanças novas. A mesma mudança MAY chegar mais de uma vez.

#### Scenario: Pedidos durante a queda
- **GIVEN** um painel que recebeu um pedido e perdeu a conexão
- **WHEN** mais pedidos chegam e ele reconecta
- **THEN** ele recebe todos os que faltavam, em ordem, sem repetir o primeiro

#### Scenario: Pedidos simultâneos
- **WHEN** vários pedidos são gravados ao mesmo tempo, enquanto o painel cai e volta
- **THEN** ele recebe todos

#### Scenario: Consulta sem canal
- **WHEN** o cliente não consegue manter uma conexão aberta
- **THEN** ele obtém as mesmas mudanças por consulta, com o mesmo cursor

### Requirement: Cursor que não serve mais
O backend SHALL responder `CURSOR_EXPIRED` quando não puder garantir que o cursor leva a todas as mudanças. O cliente então carrega a fila de novo.

#### Scenario: Mudanças antigas removidas
- **WHEN** parte das mudanças depois do cursor já foi removida
- **THEN** a resposta é 410, com `code` igual a `CURSOR_EXPIRED`

#### Scenario: Cursor à frente do banco
- **WHEN** o cursor é de um ponto que o banco não conhece, como depois de restaurar um backup
- **THEN** a resposta é 410, com `code` igual a `CURSOR_EXPIRED`

### Requirement: Mudanças só da própria loja
A fila, a consulta e o canal SHALL mostrar somente pedidos da loja pedida, e a atividade de uma loja MUST NOT ser percebida por outra.

#### Scenario: Pedido de outra loja
- **WHEN** outra loja recebe um pedido
- **THEN** ele não aparece na fila, na consulta nem no canal desta loja, e o cursor dela não muda

### Requirement: Conexões encerradas
O backend SHALL liberar uma conexão que caiu e MUST encerrar as abertas ao ser desligado, sem esperar por elas.

#### Scenario: Desligamento com painel conectado
- **WHEN** o backend é desligado com um canal aberto
- **THEN** o canal termina, e o desligamento não espera o cliente

### Requirement: Próximos passos junto do pedido
O backend SHALL informar, em cada pedido, os próximos estados possíveis do pedido e do pagamento, e se há reembolso a fazer, pelas regras do domínio.

#### Scenario: Pedido novo
- **WHEN** um pedido novo aparece na fila ou no canal
- **THEN** ele pode ser aceito ou recusado, o pagamento pode ser confirmado, e não há reembolso a fazer

### Requirement: Mudança de estado no canal
Cada mudança de estado gravada SHALL chegar em até 5 segundos a cada conexão aberta da loja, também quando encerra o pedido. Um pedido repetido que não muda nada MUST NOT avançar o cursor.

#### Scenario: Pedido aceito em outro aparelho
- **WHEN** alguém aceita um pedido com outro aparelho conectado
- **THEN** o outro recebe o pedido como `ACCEPTED`, com o registro

#### Scenario: Pedido encerrado
- **WHEN** um pedido é concluído, recusado ou cancelado
- **THEN** ele chega ao canal e sai da fila

#### Scenario: Estado repetido
- **WHEN** a loja pede o estado em que o pedido já está
- **THEN** nada chega ao canal
