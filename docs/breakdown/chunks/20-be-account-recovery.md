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

## Perguntas respondidas
- **Validade do link:** 1 hora e um único uso. Pedir outro não cancela o anterior; usar um cancela todos ([ADR 0021](../../decisions/0021-recover-access-with-links-sent-in-the-background.md)).
- **Conta que não existe:** a resposta sai antes de o backend procurar a conta, então é igual e leva o mesmo tempo.
- **Envio:** depois da resposta, em três tentativas. Se todas falharem, o link é apagado e a pessoa pede outro.
- **Pedidos seguidos:** até 3 links válidos por conta, no backend, e 20 pedidos por rede, no BFF.
- **Sessões:** a troca encerra todas, inclusive a de quem trocou.
- **Provedor de e-mail:** fica para `deploy`. A recomendação é o Brevo, por SMTP, com os valores a conferir.

## Para os próximos chunks
- `deploy`: `MENULABS_SMTP_HOST`, `MENULABS_SMTP_PORT`, `MENULABS_SMTP_USERNAME`, `MENULABS_SMTP_PASSWORD`, `MENULABS_EMAIL_FROM` e `MENULABS_DASHBOARD_URL` no backend, que não sobe sem servidor, remetente e painel. O servidor precisa aceitar STARTTLS, e o domínio, ter SPF, DKIM e DMARC.
- `be-admin`: para ajudar uma pessoa, chamar `PasswordResetRequests.requestLink` com o e-mail da conta. Ele respeita o limite e não mostra o link.
- `be-privacy`: apagar a conta já apaga os links dela.
- Outro módulo que envie e-mail: mover `EmailSender` para `:backend:common`.
