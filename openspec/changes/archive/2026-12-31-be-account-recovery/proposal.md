# Proposal

Chunk: `be-account-recovery` (`docs/breakdown/chunks/20-be-account-recovery.md`).
Requisito do PRD: LOJ-01.

## Why

Quem esquece a senha perde a loja: o painel já tem as telas de recuperação, mas nenhum e-mail sai e nenhuma senha muda. Também não há como encerrar as sessões de um aparelho roubado sem trocar a senha.

## What Changes

- Pedido de recuperação por e-mail, com a mesma resposta e o mesmo tempo quando a conta não existe.
- Link que vale 1 hora e só funciona uma vez.
- Troca da senha com o link, que encerra todas as sessões da conta.
- Limite de e-mails por conta, no backend.
- Envio de e-mail atrás de uma interface, por SMTP. O provedor vira só configuração.
- Caixa de e-mail de teste no ambiente local.
- O login deixa de aceitar uma senha que foi trocada enquanto ela era conferida.
- ADR 0021.

O contrato dos clientes não muda.

- As duas rotas do BFF deixam de responder 503 e chegam ao backend, com limite por rede.

São cinco PRs empilhados: plano e ADR; pedido e e-mail; troca da senha; ligação no BFF; arquivamento.

### Fora do escopo

| O que | Onde fica |
|---|---|
| Escolher e contratar o provedor de e-mail | `deploy`. A recomendação está no design |
| Confirmar o e-mail no cadastro | Sem chunk. O ADR 0012 aceita a conta sem confirmação |
| Limite geral de tráfego | `deploy` |

## Capabilities

### New Capabilities

- `account-recovery`: pedido do link, validade, troca da senha e limite de e-mails.

### Modified Capabilities

- `sessions`: a troca da senha encerra as sessões, inclusive a de um login em andamento.
- `log-privacy`: token de recuperação e e-mail enviado também ficam fora dos registros.
- `request-limits`: pedidos de link e links inválidos por rede.
- `backend-runtime`: configuração obrigatória do envio de e-mail.
- `local-environment`: caixa de e-mail de teste.

## Impact

- `backend/accounts`, com uma tabela nova, e a configuração em `backend/app`.
- Dependência nova, gratuita: o módulo de e-mail do Spring Boot.
- `bff/`: as duas rotas, o limite e a máscara. Incluído com autorização do usuário em 2026-12-31.
- `compose.yaml`: um serviço, Mailpit, gratuito e só local.
