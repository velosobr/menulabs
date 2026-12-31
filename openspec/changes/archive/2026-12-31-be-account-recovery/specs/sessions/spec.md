# Spec Delta

## ADDED Requirements

### Requirement: Troca de senha encerra as sessões
A troca da senha pela recuperação SHALL encerrar na hora todas as sessões da conta, em todos os aparelhos.

#### Scenario: Aparelho que já tinha entrado
- **WHEN** a senha é trocada
- **THEN** o token de acesso e o refresh token de qualquer sessão anterior recebem 401

#### Scenario: Fila aberta
- **WHEN** a senha é trocada com o canal de tempo real aberto
- **THEN** o canal termina

#### Scenario: Login em andamento
- **WHEN** a senha é trocada enquanto um login com a senha antiga é conferido
- **THEN** o login recebe a resposta de senha errada, e nenhuma sessão fica aberta

#### Scenario: Outra conta
- **WHEN** uma conta troca a senha
- **THEN** as sessões das outras contas continuam
