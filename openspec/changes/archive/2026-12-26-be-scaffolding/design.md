# Design

## Context

- Monólito modular (ADR 0001), atrás de um BFF (ADR 0002), em um build único (ADR 0005).
- `repo-foundation` deixou a este chunk as dependências entre módulos do backend e o perfil `full`.
- Spring Boot 4.2.1 traz Kotlin 2.4.21 e JUnit 6.1.3, as versões já usadas.
- Decisões de um agente Opus, por delegação de 26/12/2026. Os pontos marcados com * foram testados por ele em um projeto descartável.

## Goals / Non-Goals

**Goals:**
- Só o que este chunk usa. Cada peça nasce com o primeiro uso.
- Regras que falham no build, não na revisão.

**Non-Goals:**
- Definir camadas dentro dos módulos, que ainda não existem.
- Preparar tabelas, usuários do banco ou autenticação.

## Decisions

### D1. Dois módulos

`:backend:app` monta a aplicação. `:backend:common` tem só o contrato de erros. IDs, eventos, exceções base e interfaces entre módulos nascem com quem os usa.

### D2. Fronteiras no plugin que já existe

`checkModuleBoundaries` passa a conhecer os módulos dentro de `backend`: `app` depende de todos, `common` de nenhum, os demais só de `common`. Spring Modulith seria redundante com módulos Gradle. ArchUnit entra só para barrar escrita na saída padrão.

### D3. Dois convention plugins

`menulabs.spring.module` e `menulabs.spring.application`. O primeiro não acrescenta `:backend:common`, porque o BFF usará os mesmos plugins e não pode depender dele. O plugin de JPA nasce com a primeira entidade.

### D4. Migração

- Flyway na subida, com histórico no schema `flyway` e versões por data e hora.
- Cada módulo terá o próprio schema, criado por sua migração em `db/migration/<modulo>`.
- A primeira migração só restringe o schema `public`: tem efeito real, sem tabela de exemplo.
- JDBC sem JPA até existir uma entidade.

### D5. Contrato de erros

Classe própria `Problem`, em `application/problem+json`, com `status`, `title`, `code` e, quando houver, `errors` com `code`, `path` e `params`. Sem `detail`: o texto fica nos clientes, e o texto do Spring pode repetir o que foi enviado. O `ProblemDetail` do Spring foi descartado porque repete o caminho da requisição em `instance`. O guia da skill prevê uma exceção por erro, o que devolveria só um por vez. O formato é provisório até `api-contract`.

### D6. Dados pessoais

Quatro barreiras:
1. Log em JSON (ECS) em todos os perfis, com máscara na saída.* Um formato de texto para o ambiente local passaria por fora dela.
2. Fontes conhecidas fechadas: detalhe do erro do Postgres* e caminho real nos spans.*
3. Teste canário com valores falsos, inclusive um nome, que nenhum padrão reconhece.
4. ArchUnit contra `println` e `printStackTrace`.*

**Limite:** `logger.info` com um nome em uma `String` comum não é barrado até existirem os tipos sensíveis.

**Alternativa:** regra de detekt por nome de variável, que é adivinhação.

### D7. Observabilidade

- Uma porta. Só `health` exposto; `metrics` também no ambiente local.
- Prontidão inclui o banco, o que não é o padrão.*
- OpenTelemetry sem coletor, com o envio de métricas desligado, porque o padrão tenta um coletor local e registra erros.*
- `traceparent` (W3C) liga BFF e backend.*

### D8. Configuração

A conexão usa as variáveis nativas do Spring, sem valor no `application.yml`. O perfil `local` traz os valores do `compose.yaml` e só é ativado por `bootRun` e pelo compose.

### D9. Imagem

`Dockerfile` em etapas, com contexto na raiz e usuário sem privilégio, para que o ambiente completo só exija Docker. `bootBuildImage` exigiria Java e um segundo comando.

### D10. CI

- O job do ambiente local sobe o perfil `full` e passa a rodar também quando `backend` é afetado.
- `compose.yaml` passa a afetar `backend`: os testes leem dele a versão do Postgres.
- CodeQL ganha Kotlin com compilação manual e sem cache, porque só analisa o que é compilado na hora.

### D11. Testes só com JUnit

O projeto já usa JUnit. AssertK não tem versão nova desde 2024 e criaria um segundo estilo.

## Risks / Trade-offs

- [Máscara por padrão não reconhece nomes e endereços] → Tipos sensíveis nos chunks que criam esses dados, cada um com seu caso no canário.
- [JSON é menos legível no terminal] → Aceito, para não abrir um caminho sem máscara.
- [Backend sem autenticação] → Não há endpoint de negócio, e a porta só escuta em `127.0.0.1`.
- [Imagem no CI aumenta o tempo do PR] → Só roda quando o backend ou o ambiente local é afetado.
- [Usuário local do Postgres é superusuário e ignora RLS] → Tratado em `be-tenant-isolation`.

## Migration Plan

Quatro entregas em sequência: build e fronteiras; aplicação, banco e erros; observabilidade; imagem e CI. Cada uma compila e pode ser revertida sozinha.
