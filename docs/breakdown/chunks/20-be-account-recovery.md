# Recuperação de acesso por e-mail

| | |
|---|---|
| ID | `be-account-recovery` |
| Área | Backend |
| Tamanho | S |
| Onda | 5 |
| Depende de | `be-auth` (contas, identidade e reautenticação) |
| Libera | `be-admin`, `bff-panel-config` |
| Requisitos do PRD | LOJ-01 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Envio de e-mail atrás de uma interface e token de uso único para redefinir a senha.

## Dentro do escopo
- Interface de envio de e-mail
- Token de uso único para redefinir a senha
- Encerramento das sessões antigas
- Ligação das duas rotas no BFF, que hoje respondem 503, com limite de requisições

## Fora do escopo
- Provedor real de e-mail, configurado em `deploy`

## Parte de
- `be-auth`: contas, identidade e reautenticação.

## Entrega para os próximos
- Redefinição de senha e envio de e-mail.

## Pronto quando
- O fluxo de redefinição passa localmente com uma caixa de e-mail de teste.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Print do e-mail na caixa de teste local e chamada de redefinição no Swagger.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- Qual provedor de e-mail usar na publicação?
