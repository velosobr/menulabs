# Spec Delta

## ADDED Requirements

### Requirement: Configuração do envio de e-mail
Fora do ambiente local, o backend MUST NOT subir sem o endereço do painel, o servidor de e-mail e o remetente, e SHALL enviar só por conexão cifrada. Uma falha do servidor de e-mail MUST NOT mudar a saúde do backend.

#### Scenario: Configuração ausente
- **WHEN** falta um dos três valores
- **THEN** a subida falha e diz qual variável preencher

#### Scenario: Servidor de e-mail sem cifra
- **WHEN** o servidor não aceita conexão cifrada fora do ambiente local
- **THEN** o e-mail não é enviado

#### Scenario: Servidor de e-mail fora do ar
- **WHEN** o servidor de e-mail não responde
- **THEN** o backend continua saudável e recebe pedidos
