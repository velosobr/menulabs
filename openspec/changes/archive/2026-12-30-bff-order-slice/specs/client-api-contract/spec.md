# Spec Delta

## ADDED Requirements

### Requirement: Canal de tempo real descrito
O contrato SHALL descrever o canal: como retomar, o formato de cada evento e o que fazer quando ele termina ou recusa o cursor.

#### Scenario: Exemplo do canal
- **WHEN** o exemplo do canal traz um evento com campo ausente ou a mais
- **THEN** o CI falha

### Requirement: Respostas conferidas com o contrato
O build SHALL conferir as respostas do BFF com o contrato e falhar com campo ausente, de tipo errado ou que o contrato não descreve.

#### Scenario: Campo esquecido
- **WHEN** o BFF deixa de enviar um campo obrigatório
- **THEN** o build falha

#### Scenario: Backend real
- **WHEN** o CI sobe o ambiente completo
- **THEN** as respostas do BFF ligado ao backend real são conferidas da mesma forma
