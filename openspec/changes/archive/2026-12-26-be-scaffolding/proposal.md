# Proposal

Chunk: `be-scaffolding` (`docs/breakdown/chunks/06-be-scaffolding.md`).
Requisito do PRD: NF-09. Também avança NF-08.

## Why

Todo o backend parte de uma aplicação que suba, migre o banco, responda erros de um jeito só e não escreva dados pessoais em log. Essas bases são baratas agora e caras depois que houver pedidos, clientes e vários módulos.

## What Changes

- Aplicação Spring Boot em `:backend:app` e base comum em `:backend:common`.
- Build recusa dependência entre módulos de negócio do backend.
- Banco migrado pela própria aplicação na subida, com testes em Postgres real.
- Formato único de erro, com código estável e vários erros de uma vez.
- Health check, rastreamento e logs estruturados, com dados pessoais mascarados e um teste que falha se algum vazar.
- Swagger no ambiente local.
- Ambiente local completo com um comando: `docker compose --profile full up --build --wait`.
- CI sobe a aplicação e confere o health check.

As decisões foram tomadas por um agente, a pedido do mantenedor.

### Fora do escopo

| O que | Chunk |
|---|---|
| Isolamento entre lojas, usuário do banco sem posse das tabelas | `be-tenant-isolation` |
| Autenticação | `be-auth` |
| Códigos de erro de negócio, seus status e a documentação dos erros no Swagger | `api-contract` |
| Tipos sensíveis com texto mascarado | `be-auth` (e-mail), `be-order-slice` (nome, telefone, endereço) |
| JPA e tabelas de negócio | Primeiro chunk que gravar dados |
| Coletor de métricas, porta separada e perfil de produção | `deploy` |
| Aplicação do BFF | `bff-scaffolding` |

## Capabilities

### New Capabilities

- `backend-module-boundaries`: dependências permitidas entre os módulos do backend.
- `backend-runtime`: subida, migração, saúde, documentação e ambiente completo do backend.
- `error-contract`: formato das respostas de erro.
- `log-privacy`: proteção contra dados pessoais em logs, métricas e rastreamento.

### Modified Capabilities

Nenhuma.

## Impact

- Novos `backend/app`, `backend/common`, `backend/Dockerfile`, `.dockerignore`.
- `build-logic`, `gradle/libs.versions.toml`, `settings.gradle.kts`, `compose.yaml`.
- `.github/`: mapa de áreas, `ci.yml`, `codeql.yml`, `dependabot.yml`.
- `README.md` e `CONTRIBUTING.md`.
- Novas dependências: Spring Boot 4.2.1, springdoc 3.3.1 e ArchUnit 1.5.1, este só em testes.
