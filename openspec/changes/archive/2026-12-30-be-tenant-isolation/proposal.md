# Proposal

Chunk: `be-tenant-isolation` (`docs/breakdown/chunks/10-be-tenant-isolation.md`).
Requisitos do PRD: SEG-01 e SEG-02.

## Why

Todas as lojas dividem o mesmo banco. Uma consulta que esquece o filtro de loja mostraria clientes e pedidos de outro negócio. A segunda barreira precisa existir antes da primeira tabela de negócio, porque depois exigiria migrar dados e rever cada consulta.

## What Changes

- **BREAKING** (só ambiente local): o banco passa a ter um usuário para as migrações e outro para a aplicação. Um banco local antigo precisa ser recriado.
- O backend não sobe com um usuário do banco capaz de contornar o isolamento.
- Cada transação de negócio declara a sua loja. Sem loja, o banco responde com erro.
- Toda tabela de negócio segue regras de isolamento, e o build recusa a que não seguir.
- Base de testes de invasão, que ataca toda tabela isolada sem precisar de teste novo.
- Um erro em migração deixa de mostrar os valores gravados.
- ADR 0008, que responde à decisão 3 da seção 10.2 do PRD.

São dois PRs empilhados: usuários do banco e, depois, isolamento.

As decisões partem de um protótipo de 26/12/2026, revisto e corrigido nesta mudança.

### Fora do escopo

| O que | Chunk |
|---|---|
| Identidade de quem chama e direito de usar a loja | `be-auth` |
| Tabela de lojas | `be-store-profile` |
| Primeiras tabelas de negócio e JPA | `be-order-slice` ou quem gravar dados primeiro |
| Isolamento de imagens | `be-media` |
| Operações que percorrem todas as lojas | `be-admin`, `be-privacy` |
| Usuário de backup | `backup` |
| Criação dos usuários em um banco gerenciado | `deploy` |

## Capabilities

### New Capabilities

- `store-isolation`: separação dos dados de cada loja no banco e regras que toda tabela de negócio cumpre.

### Modified Capabilities

- `backend-runtime`: usuários separados para migrar e operar, e subida recusada com usuário privilegiado.
- `log-privacy`: erro em migração também sem valores gravados.

## Impact

- `backend/app`, `backend/common` e o novo `backend/database/roles.sql`.
- `compose.yaml`, `README.md`, `CONTRIBUTING.md` e `docs/decisions/`.
- `spring-jdbc` em `:backend:common`, versão do Spring Boot já usado. Nenhuma dependência nova no projeto.
- Quem tem o banco local criado antes desta mudança precisa apagá-lo.
