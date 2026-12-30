# Contas e autenticação

| | |
|---|---|
| ID | `be-auth` |
| Área | Backend |
| Tamanho | M |
| Onda | 4 |
| Depende de | `be-tenant-isolation` (isolamento por loja e base de testes de invasão), `api-contract` (contratos, modelo de erros e dados de exemplo) |
| Libera | `be-account-recovery`, `bff-auth`, `be-push`, `be-store-profile` |
| Requisitos do PRD | LOJ-01, SEG-08 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Cadastro, login por e-mail e senha, JWT, refresh token, vínculo com a loja e nova autenticação para ações sensíveis.

## Dentro do escopo
- Cadastro e login por e-mail e senha
- JWT e refresh token rotativo
- Vínculo entre usuário e loja
- Nova autenticação para ações sensíveis
- ADR 4

## Fora do escopo
- Recuperação de acesso (`be-account-recovery`)
- Funcionários com permissões (LOJ-06, M2)

## Parte de
- `be-tenant-isolation`: isolamento por loja e base de testes de invasão.
- `api-contract`: contratos, modelo de erros e dados de exemplo.

## Entrega para os próximos
- Contas, identidade e reautenticação.

## Pronto quando
- Os fluxos de cadastro, login, renovação e reautenticação passam nos testes de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger com cadastro, login e renovação, e print da recusa com token vencido.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas respondidas
- **Confirmar o e-mail:** não no M1, porque não há envio de e-mail. `be-account-recovery` pode acrescentar ([ADR 0012](../../decisions/0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md)).
- **Mais de uma loja por conta:** sim, sem limite no backend. As telas do M1 podem tratar só a primeira.
- **Sessão no celular de balcão:** 60 dias sem uso, sem prazo máximo. Ações sensíveis pedem a senha de novo.
- **Tabelas sem loja:** as quatro de contas são exceções ao isolamento, com o motivo no teste, e só o módulo de contas as lê.

## Para os próximos chunks
- `bff-auth`: enviar `Authorization: Bearer` ao backend e apagar `store-access-check` de `application-local.yml`, de `compose.yaml` e do CONTRIBUTING. O backend sempre devolve o refresh token no corpo; o cookie é do BFF. Limitar também o cadastro, que revela se um e-mail tem conta. As rotas públicas do backend ignoram o cabeçalho `Authorization`.
- `be-account-recovery`: redefinir a senha apaga todas as sessões da conta. O usuário da aplicação ainda não tem permissão de alterar `accounts.users`; a migração precisa dar.
- `be-store-profile`: gravar o dono com a loja, por uma interface em `:backend:common`, e apagar `TemporaryStoreOwners`. `GET /account` ainda não traz o nome de cada loja, que o contrato exige.
- `be-payments` e `be-privacy`: marcar as rotas sensíveis com `@SensitiveAction`.
- `web-auth` e `app-auth`: tratar `PASSWORD_TOO_COMMON` e mostrar o e-mail digitado no cadastro, porque ele não é confirmado.
- `deploy`: definir `MENULABS_AUTH_SIGNING_KEY` e impedir que alguém além do BFF alcance o backend. O pedido do cliente é público no backend.
