# Proposal

Chunk: `bff-auth` (`docs/breakdown/chunks/21-bff-auth.md`).
Requisito do PRD: SEG-05. Mantém SEG-01, NF-02, NF-03 e NF-09, e liga LOJ-01 ao servidor de verdade.

## Why

O backend já tem contas, e o painel já sabe entrar, mas o BFF, que fica entre os dois, não conhece sessão. Por isso o painel só abre com a API simulada, e o ambiente local mostra os pedidos de qualquer loja a quem pedir. Também não há limite para adivinhar senhas ou encher uma loja de pedidos falsos.

## What Changes

- **Sessão nos dois formatos** no BFF: cadastro, login, renovação, saída e confirmação da senha. O navegador só usa o cookie; o app só usa o corpo. Nenhum consegue pedir o formato do outro.
- **Regras do ADR 17** para o cookie, a origem, o `no-store` e o `Retry-After`.
- **Identidade repassada** ao backend em toda rota do painel, inclusive no canal ao vivo. Sem token, o BFF recusa sem chamar o backend.
- **Consulta da conta** (`GET /account`), que o painel usa para abrir.
- **Limite de requisições** em login, cadastro, confirmação de senha, criação de pedido e consulta de status, com a contagem na memória do BFF.
- **Endereço só do painel:** nele, o BFF não abre páginas das lojas.
- **BREAKING (ambiente local):** a conferência de quem acessa cada loja passa a valer sempre, e a opção de desligá-la sai do código. Um programa local entra com a conta de exemplo para o app e os testes que ainda não sabem entrar.
- **Recuperação de acesso** responde "indisponível no momento" até `be-account-recovery`.
- **Painel real no CI:** entrar, recarregar e sair, no Chrome, contra o BFF e o backend locais.
- ADRs 0019 e 0020.

São seis PRs empilhados: plano; sessão nos dois formatos; identidade e conferência das lojas; limites; painel real, vídeo e guia; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| E-mail, código de redefinição e o limite dessas rotas | `be-account-recovery` |
| Entrar no app | `app-auth` |
| Outras rotas do painel no BFF | `bff-panel-config`, `bff-panel-operations` |
| Rota de consulta do pedido (o limite dela já fica pronto) | `bff-storefront` |
| Recusar versão antiga do app | `bff-panel-operations` |
| Endereços publicados, HTTPS e proxy na frente | `deploy` |

## Capabilities

### New Capabilities

- `bff-sessions`: como o BFF entrega, renova e encerra a sessão no navegador e no app, e de quem aceita pedidos de sessão.
- `request-limits`: quantas tentativas o BFF aceita em cada rota exposta e como conta.

### Modified Capabilities

- `store-access`: a conferência das lojas não pode mais ser desligada.
- `sessions`: um cenário deixa de citar a conferência desligada.
- `bff-runtime`: o endereço do painel passa a ser obrigatório.
- `dashboard-order-feed`: fila, consulta e canal exigem sessão, e o canal termina com ela.
- `log-privacy`: a regra das credenciais passa a valer para o BFF inteiro.

## Impact

- `bff/`, `compose.yaml`, `.github/workflows/ci.yml`, `CONTRIBUTING.md`, `docs/` e, em `web/`, só um teste novo.
- `backend/`: só a retirada da opção que desligava a conferência, e os testes que dependiam dela.
- `api-contract/`, `app/`, `storefront/` e as páginas da loja não mudam.
- Quem usa o app de desenvolvimento com o ambiente local passa pelo programa que entra por ele, até `app-auth`.
- Nenhuma dependência nova.
