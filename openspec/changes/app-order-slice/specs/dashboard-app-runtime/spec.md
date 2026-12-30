# Spec Delta

## ADDED Requirements

### Requirement: Tema do sistema
O app SHALL seguir o tema claro ou escuro do sistema, com as cores do design aprovado.

#### Scenario: Sistema no escuro
- **WHEN** o sistema está no tema escuro
- **THEN** o app abre com as cores escuras

### Requirement: Loja antes do login
Enquanto não há login, só o app de desenvolvimento SHALL abrir direto a fila de uma loja, definida na configuração do build. O app publicado MUST NOT ter uma loja definida.

#### Scenario: App de desenvolvimento
- **WHEN** a pessoa abre o app de desenvolvimento
- **THEN** a fila da loja configurada aparece

#### Scenario: App publicado
- **WHEN** a pessoa abre o app publicado
- **THEN** nenhuma loja é aberta sozinha
