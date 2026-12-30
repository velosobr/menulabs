# Proposal

Chunk: `be-auth` (`docs/breakdown/chunks/14-be-auth.md`).
Requisitos do PRD: LOJ-01 e SEG-08.

## Why

Qualquer um que alcance o backend lê os pedidos de qualquer loja, porque nada confere quem chama. O isolamento no banco confia na loja que recebe (ADR 0008), então falta a outra metade: saber quem é a pessoa e se ela pode usar aquela loja.

## What Changes

- Cadastro e login por e-mail e senha.
- Sessão com token de acesso curto e refresh token que muda a cada uso, com detecção de cópia.
- Nova confirmação da senha para ações sensíveis, pronta para os módulos que tiverem uma.
- Vínculo entre conta e loja, com o papel de dono.
- Rotas de loja fechadas por padrão: só passa quem tem vínculo com a loja, também enquanto um canal de tempo real fica aberto.
- No ambiente local, a conferência das rotas de loja começa desligada, porque o BFF ainda não envia token. Uma variável a liga, e fora do ambiente local ela não desliga.
- Código `PASSWORD_TOO_COMMON` no contrato dos clientes. É só acréscimo.
- ADR 0012, que responde à decisão 4 da seção 10.2 do PRD.

São cinco PRs empilhados: plano e ADR; contas e login; renovação e nova autenticação; acesso às lojas; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Redefinir senha e enviar e-mail | `be-account-recovery` |
| Cookie, repasse do token e limite de tentativas | `bff-auth` |
| Criar a loja e gravar o primeiro vínculo de verdade | `be-store-profile` |
| Chave Pix e registro da troca | `be-payments` |
| Apagar a conta | `be-privacy` |
| Funcionários com permissões | LOJ-06, M2 |

## Capabilities

### New Capabilities

- `accounts`: cadastro, senha e consulta da própria conta.
- `sessions`: login, renovação, encerramento e nova autenticação.
- `store-access`: quem pode usar cada loja, e como a conferência é ligada.

### Modified Capabilities

- `backend-runtime`: chave de assinatura obrigatória na subida.
- `error-contract`: rota inexistente chamada sem sessão.
- `log-privacy`: senha e tokens também ficam fora de logs, métricas e rastreamento.

## Impact

- Novo módulo `:backend:accounts`; `backend/app`, `backend/common` e `backend/orders`.
- Dependências novas, gratuitas: Spring Security e Bouncy Castle, que calcula o Argon2id.
- `api-contract/`: um código de erro e textos. No BFF, o mesmo código e a máscara de tokens no log.
- `compose.yaml`: uma variável.
