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
