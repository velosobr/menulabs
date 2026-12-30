# store-isolation Specification

## Purpose

Garante, no próprio banco, que uma loja nunca leia nem grave dados de outra, mesmo quando o código esquece de filtrar.

## Requirements

### Requirement: Dados visíveis só para a própria loja
O banco SHALL limitar toda leitura e gravação de dados de negócio à loja declarada na transação, sem depender de filtro na consulta.

#### Scenario: Leitura sem filtro
- **GIVEN** dados de duas lojas
- **WHEN** a transação de uma delas lê a tabela inteira
- **THEN** só os dados dela aparecem

#### Scenario: Alteração ou exclusão em outra loja
- **WHEN** a transação de uma loja tenta alterar ou apagar um registro de outra
- **THEN** nenhum registro da outra loja muda

#### Scenario: Gravação em nome de outra loja
- **WHEN** a transação de uma loja tenta inserir ou mover um registro para outra
- **THEN** o banco recusa

### Requirement: Loja obrigatória
O banco MUST responder com erro, e não com uma lista vazia, quando dados de negócio forem acessados sem uma loja declarada.

#### Scenario: Loja esquecida
- **WHEN** uma consulta a dados de negócio roda sem loja
- **THEN** ela falha

### Requirement: Uma loja por transação
A loja SHALL valer somente até o fim da transação que a declarou, e uma transação MUST NOT trocar de loja.

#### Scenario: Conexão reaproveitada
- **WHEN** uma transação termina, com sucesso ou erro, e a conexão é reaproveitada
- **THEN** a loja anterior não está mais declarada

#### Scenario: Troca de loja
- **WHEN** um código dentro da transação de uma loja tenta operar em outra
- **THEN** a operação falha

#### Scenario: Requisições simultâneas
- **WHEN** muitas transações de lojas diferentes dividem as conexões
- **THEN** cada uma só vê os dados da sua loja

### Requirement: Existência de dados de outra loja não revelada
Uma referência a um registro de outra loja SHALL falhar da mesma forma que uma referência a um registro inexistente, e um valor usado por uma loja MUST NOT impedir outra de usá-lo.

#### Scenario: Identificador de outra loja
- **WHEN** uma loja referencia um registro de outra
- **THEN** o erro é igual ao de um registro que não existe

#### Scenario: Mesmo valor único em duas lojas
- **WHEN** duas lojas gravam o mesmo valor em um campo único por loja
- **THEN** as duas gravações são aceitas

### Requirement: Tabela fora das regras barrada no build
O build SHALL falhar quando uma migração criar ou alterar uma estrutura do banco de forma que permita contornar o isolamento, e informar a estrutura e a regra violada.

#### Scenario: Tabela nova sem isolamento
- **WHEN** uma migração cria uma tabela sem o isolamento por loja
- **THEN** o build falha e aponta a tabela

#### Scenario: Isolamento enfraquecido
- **WHEN** uma migração desliga, abre ou complementa a política de isolamento
- **THEN** o build falha

#### Scenario: Tabela que não pertence a uma loja
- **WHEN** a tabela está na lista de exceções, com o motivo
- **THEN** o build passa

### Requirement: Toda tabela isolada é atacada nos testes
O build SHALL tentar ler, inserir, alterar, mover e apagar dados de outra loja em cada tabela isolada, e falhar quando uma tabela não tiver dados de exemplo.

#### Scenario: Tabela nova
- **WHEN** um módulo acrescenta uma tabela e os dados de exemplo dela
- **THEN** os ataques passam a incluí-la, sem teste novo

#### Scenario: Tabela sem dados de exemplo
- **WHEN** uma tabela isolada não tem dados de exemplo
- **THEN** o build falha e aponta a tabela
