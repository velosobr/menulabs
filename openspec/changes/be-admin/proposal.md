# Proposal

Chunk: `be-admin` (`docs/breakdown/chunks/51-be-admin.md`).
Requisito do PRD: nenhum direto. Segue a mesma regra do SEG-08: ação sensível com nova autenticação e registro.

## Why

Hoje, bloquear uma loja usada em um golpe ou ajudar quem perdeu o acesso exige mexer direto no banco, sem registro e sem conferência. O piloto terá lojas de verdade, então essas operações precisam existir antes dele.

## What Changes

- Administrador da plataforma: uma conta comum, autorizada pela configuração do servidor, com a senha digitada nos últimos 5 minutos.
- Bloqueio e desbloqueio de loja, separado da pausa que o lojista controla. A loja bloqueada para por inteiro, e nada é apagado.
- E-mail aos donos quando a loja é bloqueada ou liberada.
- Envio do link de recuperação a pedido de alguém, sem mostrar o link.
- Troca do e-mail de quem perdeu a caixa de entrada, com aviso ao endereço antigo e espera de 3 dias.
- Consulta de uma loja pelo link e das últimas operações.
- Registro de cada operação, na mesma transação, sem dado pessoal, que a aplicação não consegue alterar.
- Script de linha de comando para tudo isso.
- ADR 0025.

O contrato dos clientes e o BFF não mudam.

São cinco PRs empilhados: plano e ADR; administrador, registro e link de recuperação; bloqueio; troca de e-mail; arquivamento.

### Fora do escopo

| O que | Onde fica |
|---|---|
| Tela administrativa | Fora do M1 |
| Página do site da loja bloqueada | `bff-storefront`, que troca as lojas temporárias do BFF pela consulta do backend. Até lá, a página abre, mas o pedido é recusado |
| Texto próprio no painel para loja bloqueada | Precisa de um código novo no contrato. Fica para decisão do usuário |
| Exportar ou excluir os dados de uma loja bloqueada | `be-privacy` |
| Pausa e horários do lojista | `be-store-settings` |

## Capabilities

### New Capabilities

- `platform-administration`: quem é administrador, registro das operações, script e ajuda a quem perdeu o acesso.
- `store-blocking`: o que para quando a plataforma bloqueia uma loja, e o que volta depois.

### Modified Capabilities

- `store-profile`: a consulta pública não encontra uma loja bloqueada.
- `log-privacy`: as operações administrativas também ficam fora dos registros.

## Impact

- Módulo novo, `backend/admin`, com schema próprio, e três interfaces pequenas em `backend/common`.
- `backend/accounts`: acesso do administrador, envio de e-mail compartilhado e troca de e-mail.
- `backend/stores`: a consulta pelo link confere o bloqueio. Nada mais muda ali.
- `settings.gradle.kts`, `compose.yaml` e a configuração do backend.
- Nenhuma dependência nova no backend. O script usa `curl` e `jq`.
