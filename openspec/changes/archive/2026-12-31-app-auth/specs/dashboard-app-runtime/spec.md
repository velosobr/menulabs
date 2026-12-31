# Spec Delta

## MODIFIED Requirements

### Requirement: Dados protegidos no aparelho
O app publicado MUST NOT aceitar conexão sem TLS, fazer backup automático ou escrever no log. Nenhum app, publicado ou de desenvolvimento, SHALL escrever token ou senha no log.

#### Scenario: Escrita no log
- **WHEN** o código usa `println` ou o log do Android
- **THEN** o CI falha

#### Scenario: Sessão inteira
- **WHEN** a pessoa entra, renova e sai
- **THEN** nenhum token, senha ou e-mail aparece na saída do app

## ADDED Requirements

### Requirement: Nenhuma loja no build
O app, publicado ou de desenvolvimento, MUST NOT ter uma loja definida. A loja vem da conta de quem entrou.

#### Scenario: App sem sessão
- **WHEN** a pessoa abre o app sem ter entrado
- **THEN** Entrar aparece, e nenhuma loja é aberta

## REMOVED Requirements

### Requirement: Loja antes do login
**Reason**: o app agora entra com a conta do lojista.
**Migration**: entrar com a conta de exemplo no ambiente local. `menulabs.store-id` deixa de existir.
