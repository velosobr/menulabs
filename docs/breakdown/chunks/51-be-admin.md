# Operações administrativas

| | |
|---|---|
| ID | `be-admin` |
| Área | Backend |
| Tamanho | S |
| Onda | 9 |
| Depende de | `be-store-profile` (loja, marca e link), `be-account-recovery` (redefinição de senha e envio de e-mail) |
| Libera | `release-e2e` |
| Requisitos do PRD | nenhum direto |

## Unidades do inventário
- Nenhuma.

## Objetivo
Endpoints protegidos para o dono da plataforma bloquear loja e ajudar na recuperação de acesso.

## Dentro do escopo
- Bloqueio e desbloqueio de loja
- Ajuda na recuperação de acesso
- Registro de cada operação

## Fora do escopo
- Tela administrativa

## Parte de
- `be-store-profile`: loja, marca e link.
- `be-account-recovery`: redefinição de senha e envio de e-mail.

## Entrega para os próximos
- Operações administrativas.

## Pronto quando
- As operações funcionam por script, ficam registradas e recusam contas comuns.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Log do script bloqueando uma loja e da recusa a uma conta comum.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- Como o administrador se autentica?
- Quais outras operações o piloto exige para não mexer no banco?

## Para esta sessão, de `be-account-recovery`
- `PasswordResetRequests.requestLink` manda o link de recuperação, com no máximo 3 válidos por conta. O link só vai por e-mail, e quem administra não o vê.

## Para esta sessão, de `be-store-profile`
- Bloquear a loja precisa valer também em `/storefront/stores/{slug}`. Os links dela continuam presos.
