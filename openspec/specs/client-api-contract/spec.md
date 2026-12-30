# client-api-contract Specification

## Purpose

Descreve a API que o site, o painel web e o app usam, para que cada área avance sozinha e um app antigo continue funcionando.

## Requirements

### Requirement: Contrato com exemplos
Toda operação usada pelos clientes SHALL estar descrita no contrato, com exemplo de cada corpo de requisição e de resposta em JSON.

#### Scenario: Exemplo fora do esquema
- **WHEN** um exemplo tem um campo desconhecido, ausente ou de tipo errado
- **THEN** o CI falha

### Requirement: Exemplos iguais ao domínio
Cardápio, totais e códigos de erro dos exemplos SHALL ser os de `domain-examples/`.

#### Scenario: Código de regra sem contrato
- **WHEN** um caso de `domain-examples/` usa um código que o contrato não lista
- **THEN** o CI falha

### Requirement: Lista fechada de erros
Todo erro SHALL ter um `code` da lista do contrato. Erros de validação e de regra SHALL trazer todos os problemas em `errors`.

#### Scenario: Pedido com dois problemas
- **WHEN** o pedido viola duas regras
- **THEN** a resposta é 422, com `code` igual a `RULE_VIOLATION` e os dois problemas na lista

#### Scenario: Sessão encerrada
- **WHEN** a sessão não é mais válida
- **THEN** a resposta é 401, e nenhum outro erro usa esse status

### Requirement: Mudança compatível
Uma mudança que quebra clientes SHALL falhar no CI, salvo com a versão correspondente ou depois do prazo de descontinuação.

#### Scenario: Campo removido sem aviso
- **WHEN** um PR remove um campo de resposta sem subir a versão
- **THEN** o CI falha

#### Scenario: Campo acrescentado
- **WHEN** um PR acrescenta um campo de resposta
- **THEN** o CI passa

### Requirement: Acompanhamento sem dado pessoal
O acompanhamento do pedido MUST NOT exigir conta nem mostrar nome, telefone ou endereço do cliente. Em retirada, SHALL trazer o endereço da loja.

#### Scenario: Link compartilhado
- **WHEN** outra pessoa abre o link de acompanhamento
- **THEN** ela vê o estado e os itens, sem saber quem comprou

#### Scenario: Pedido para retirar
- **WHEN** o cliente acompanha um pedido de retirada
- **THEN** a resposta traz o endereço da loja

### Requirement: Pedido sem duplicação
A criação de pedido SHALL exigir uma chave de repetição, e a mesma chave SHALL devolver o mesmo pedido.

#### Scenario: Resposta perdida
- **WHEN** a conexão cai depois do envio e o cliente repete com a mesma chave
- **THEN** ele recebe o pedido já criado

### Requirement: Documentação navegável
O CI SHALL publicar uma página que mostra todas as operações e exemplos sem servidor nem serviço externo.

#### Scenario: Consulta sem internet
- **WHEN** a página é aberta sem conexão
- **THEN** as operações e os exemplos aparecem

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
