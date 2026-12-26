# Proposal

Chunk: `repo-foundation` (`docs/breakdown/chunks/03-repo-foundation.md`).
Requisitos do PRD: NF-08, SEG-03, SEG-04 e SEG-07.

## Why

O repositório só tem documentos, e cinco chunks da onda 2 dependem de uma base comum para começar em paralelo. Como o código será público, a proteção contra segredos e as regras de merge precisam existir antes do primeiro código de aplicação.

## What Changes

- Repositório passa de privado para público, depois de uma varredura de segredos em todo o histórico.
- Licenças definidas por área: AGPL-3.0 para backend, BFF, site e painel web; Apache-2.0 para app, módulo compartilhado e contrato da API.
- README em inglês, `SECURITY.md` com canal privado e `CONTRIBUTING.md`, que por enquanto aceita só issues.
- Verificação de segredos antes do commit e no CI.
- Build Gradle único na raiz, com catálogo de versões, convention plugin básico e verificação das dependências entre áreas.
- Ambiente local com um comando, que nesta mudança sobe só o Postgres.
- CI que roda apenas o que a mudança afeta, com uma verificação final obrigatória.
- Regras da `main`: toda mudança entra por PR e só depois das verificações.
- ADR 0005, sobre o build Gradle único.

### Fora do escopo

| O que | Chunk |
|---|---|
| Aplicações, seus jobs de CI e o perfil `full` do ambiente local | `be-scaffolding`, `bff-scaffolding`, `app-scaffolding`, `web-scaffolding` |
| Código TypeScript do site | `site-foundation` |
| Módulo compartilhado e contrato da API | `shared-kernel`, `api-contract` |
| Usuário do banco sem posse das tabelas e Row Level Security | `be-tenant-isolation` |
| `applicationId` do Android, a definir antes de publicar na loja de aplicativos | `app-scaffolding` em diante |
| Publicação, segredos de produção e domínio | `deploy` |
| Acordo de contribuição (CLA) e validação jurídica das licenças | Antes da primeira contribuição externa |

## Capabilities

### New Capabilities

- `local-environment`: como o projeto sobe na máquina de quem desenvolve ou avalia.
- `secret-protection`: como segredos são barrados antes do commit e antes do merge.
- `change-gate`: o que uma mudança precisa cumprir para entrar na `main`.
- `module-boundaries`: quais áreas do monorepo podem depender de quais.
- `project-governance`: licenças, contribuições e relato de vulnerabilidades.

### Modified Capabilities

Nenhuma.

## Impact

- **Repositório:** arquivos novos na raiz, `build-logic/`, `gradle/`, `.githooks/` e `.github/`. Nenhum código de aplicação.
- **GitHub:** visibilidade, regras da `main`, bloqueio de push com segredo, relato privado de vulnerabilidades e Dependabot.
- **Exposição:** PRD, breakdown, decisões e e-mail dos commits ficam públicos. Na prática, isso é irreversível.
- **Quem desenvolve:** precisa de Git, Docker e um Java para iniciar o Gradle, e ativa o hook uma vez por clone.
- **Fluxo:** documentação e artefatos do OpenSpec também passam por PR.
- **Próximos chunks:** usam o pacote raiz `io.github.velosobr.menulabs` e acrescentam sua área ao build, ao CI e ao ambiente local.
