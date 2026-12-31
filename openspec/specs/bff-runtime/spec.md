# bff-runtime Specification

## Purpose

Define como o BFF sobe, informa sua saúde e se comporta quando o backend falha.

## Requirements

### Requirement: Endereço do backend obrigatório
O BFF SHALL falhar na subida quando o endereço do backend não estiver configurado.

#### Scenario: Sem endereço
- **WHEN** o BFF sobe sem o endereço do backend e fora do ambiente local
- **THEN** a subida falha com uma mensagem que aponta a configuração ausente

### Requirement: Pronto sem o backend
O BFF SHALL continuar vivo e pronto com o backend fora do ar, e SHALL informar a falha na verificação completa de saúde.

#### Scenario: Backend fora do ar
- **WHEN** o backend não responde
- **THEN** a verificação completa falha, e a de prontidão passa

### Requirement: Tempo limite
Toda chamada comum ao backend SHALL terminar em até 5 segundos, incluindo o corpo da resposta.

#### Scenario: Resposta que não termina
- **WHEN** o backend envia o corpo aos poucos, sem terminar
- **THEN** o BFF abandona a chamada e responde 503

### Requirement: Erros do contrato
Todo erro do BFF SHALL usar o formato e os códigos do contrato dos clientes.

#### Scenario: Erro conhecido do backend
- **WHEN** o backend responde um erro 4xx do contrato
- **THEN** o cliente recebe o mesmo erro, com todos os problemas

#### Scenario: Resposta que o contrato não prevê
- **WHEN** o backend responde um código desconhecido ou um corpo inválido
- **THEN** o cliente recebe 500, com `code` igual a `INTERNAL_ERROR`

#### Scenario: Backend indisponível
- **WHEN** o backend está fora do ar ou lento demais
- **THEN** o cliente recebe 503, com `code` igual a `SERVICE_UNAVAILABLE` e `Retry-After`

### Requirement: Sem repetição
O BFF MUST NOT repetir por conta própria uma chamada ao backend.

#### Scenario: Conexão encerrada
- **WHEN** o backend encerra a conexão sem responder
- **THEN** ele recebeu uma única chamada

### Requirement: Rastreamento iniciado pelo BFF
O BFF SHALL iniciar o rastreamento de cada requisição, ignorar o enviado pelo cliente e propagá-lo ao backend.

#### Scenario: Cliente envia um identificador
- **WHEN** a requisição traz um `traceparent`
- **THEN** BFF e backend registram um mesmo identificador, diferente do recebido

### Requirement: Conexão que fica aberta
Abrir um canal com o backend SHALL terminar em até 5 segundos, com sucesso ou erro. Depois de aberto, o canal não tem duração máxima, mas MUST ser abandonado após 10 segundos sem receber nada.

#### Scenario: Backend que não responde à abertura
- **WHEN** o backend aceita a conexão e não responde
- **THEN** o cliente recebe 503

#### Scenario: Canal longo
- **WHEN** o canal passa do tempo limite das chamadas comuns, com sinais de vida
- **THEN** ele continua aberto

### Requirement: Endereço do painel obrigatório
O BFF SHALL falhar na subida quando o endereço do painel não estiver configurado fora do ambiente local, ou quando não for um endereço completo sem caminho.

#### Scenario: Sem endereço do painel
- **WHEN** o BFF sobe sem o endereço do painel e fora do ambiente local
- **THEN** a subida falha com uma mensagem que aponta a configuração
