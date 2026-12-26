# Design

## Context

- O repositório está privado em plano gratuito. Nessa condição, a API do GitHub recusa proteção de branch e rulesets.
- Não há código de aplicação. As áreas Gradle nascem na onda 2, em chunks que podem andar em paralelo.
- O script do site é TypeScript (ADR 0004). `storefront/` e `web/` ficam fora do Gradle.
- As skills do projeto pressupõem um repositório por aplicação: `spring` usa `:app` e `:common` na raiz, com JDK 25; `kmp` gera código para Java 17.
- Um mantenedor. O GitHub não permite aprovar o próprio pull request.

Motivação e escopo em `proposal.md`. Requisitos em `specs/`.

## Goals / Non-Goals

**Goals:**
- Deixar um lugar previsível para cada chunk da onda 2 acrescentar sua área.
- Manter sync e build rápidos conforme o número de módulos cresce.
- Manter barata a saída do build único.

**Non-Goals:**
- Criar pastas vazias ou plugins para áreas que ainda não existem.
- Verificar camadas dentro de cada módulo ou dependências entre módulos de negócio do backend (`be-scaffolding`).
- Verificar dependências entre `storefront/` e `web/`, que são projetos npm.

## Decisions

### D1. Estrutura do monorepo

```
menulabs/
+-- backend/        AGPL     :backend:app, :backend:common, módulos
+-- bff/            AGPL     :bff, com o HTML do site
+-- storefront/     AGPL     TypeScript do site, npm
+-- web/            AGPL     painel React, npm
+-- app/            Apache   :app:composeApp, :app:androidApp, ...
+-- shared/         Apache   :shared, KMP
+-- api-contract/   Apache   contrato da API
+-- build-logic/             convention plugins
+-- gradle/                  wrapper e catálogo de versões
+-- .githooks/  .github/  docs/  openspec/
```

Esta mudança cria só `build-logic/`, `gradle/`, `.githooks/` e `.github/`. O pacote raiz é `io.github.velosobr.menulabs`, um espaço já controlado pelo mantenedor. `com.menulabs` foi descartado porque nome e domínio só serão verificados em `deploy`.

### D2. Build Gradle único

Um `settings.gradle.kts` e um catálogo de versões para todas as áreas Gradle. O `shared` é usado por backend, BFF e app, e uma versão só de Kotlin evita incompatibilidade.

**Alternativa:** um build por área, ligados como *composite build*. Isola versões e sync, mas repete configuração e torna mais delicado consumir um módulo KMP. É a melhor opção com equipes independentes, o que não é o caso.

**Proteções contra lentidão:**
- Configuration cache ligado, com problemas tratados como erro. Build cache e execução paralela ligados.
- Configuração só por convention plugins e catálogo. Um projeto não configura outro.
- `settings.gradle.kts` agrupado por área, para que `app-scaffolding` permita abrir só parte delas na IDE.

**Rever quando** (números iniciais, a calibrar com medições):
- o sync de uma área passar de 1 minuto com cache;
- uma área precisar de outra versão de Kotlin;
- equipes diferentes passarem a se bloquear.

A decisão vira o ADR 0005. Cada chunk `*-scaffolding` registra o tempo de sync no seu PR.

### D3. Convention plugin básico

`build-logic` começa com um plugin, `menulabs.kotlin.jvm`: Kotlin/JVM, toolchain Java 25 e JUnit. Backend e BFF começam em paralelo e precisariam criá-lo ao mesmo tempo. Os demais plugins nascem com quem os usa. O Gradle baixa o JDK que faltar.

### D4. Fronteiras verificadas por um settings plugin

Um plugin aplicado em `settings.gradle.kts` registra em cada módulo a tarefa `checkModuleBoundaries`, ligada ao `check`. Ela compara as dependências de projeto declaradas com esta tabela:

| Origem | Pode depender de |
|---|---|
| `backend` | `backend`, `shared`, `api-contract` |
| `bff` | `bff`, `shared`, `api-contract` |
| `app` | `app`, `shared`, `api-contract` |
| `shared` | `shared` |
| `api-contract` | `api-contract` |

A área é o primeiro segmento do caminho do módulo. Área fora da tabela é erro. Basta olhar dependências diretas, porque todo módulo é verificado. Os testes usam builds de exemplo com Gradle TestKit, já que ainda não há módulos reais.

**Alternativas:** um convention plugin, que cada módulo poderia esquecer de aplicar; ou revisão manual, que não escala.

### D5. Licenças

- `LICENSE` na raiz com o texto da AGPL-3.0, que vale para tudo que não indicar outra licença.
- `LICENSES/Apache-2.0.txt` com o texto da Apache-2.0. Cada área Apache recebe o próprio `LICENSE` quando nascer.
- `LICENSING.md` com a tabela por área e a regra de dependência, incluindo que as skills do OpenSpec em `.agents/` são MIT.

AGPL como padrão é a escolha conservadora: um arquivo sem indicação não fica mais permissivo por engano.

**Alternativa:** Apache-2.0 em tudo. Mais simples, mas permite um concorrente fechado com o mesmo código.

### D6. Ambiente local

Um `compose.yaml` na raiz. Sem perfil, sobe a infraestrutura; o perfil `full` acrescentará as aplicações e nasce com a primeira delas. O comando é `docker compose up --wait`.

O Postgres tem versão fixa, health check, volume nomeado e porta ligada a `127.0.0.1`, trocável por variável de ambiente. A senha local tem valor padrão no arquivo, para não exigir um `.env`. Os testes de integração de `be-scaffolding` devem usar a mesma versão.

**Alternativa:** `Makefile` ou script. É mais uma camada para manter, e o `make` não vem no Windows.

### D7. Segredos

Gitleaks nos dois pontos, com o mesmo `.gitleaks.toml`.

- **Hook:** `.githooks/pre-commit`, ativado com `git config core.hooksPath .githooks`. Usa o Gitleaks instalado; sem ele, o contêiner na versão do CI; sem nenhum dos dois, barra o commit. Se a versão instalada for diferente da do CI, avisa e continua.
- **CI:** verifica todos os commits do pull request, não só o estado final.
- **GitHub:** bloqueio de push com segredo, como camada extra.

O hook copia os arquivos preparados para uma pasta temporária e verifica essa cópia, do mesmo jeito nos dois modos. Montar a pasta do projeto no contêiner falharia em worktrees, onde `.git` aponta para fora dela, e ler da entrada padrão perderia o arquivo e a linha exigidos pela spec. Consequência: o arquivo alterado é verificado inteiro, não só as linhas novas. O contêiner roda sem rede e só com leitura.

A versão do Gitleaks fica em `.githooks/gitleaks-version`, lida pelo hook e pelo CI.

**Alternativas:** Lefthook, que exige instalar mais uma ferramenta; pre-commit, que exige Python.

### D8. CI

```
pull request
   +--> secrets, dependency-review -------+
   +--> changes --+--> gradle-build ------+--> ci-ok (obrigatória)
                  +--> local-environment -+

codeql.yml --> regra própria no ruleset
```

- `changes` calcula as áreas afetadas; os demais jobs usam o resultado em `if`. O filtro `paths:` no workflow foi descartado porque, sem execução, uma verificação obrigatória fica pendente para sempre.
- `ci-ok` roda sempre e falha se algum job falhou ou foi cancelado.
- Na `main`, `changes` marca tudo como alterado.
- O mapa de áreas já conhece as dependências de D4. Uma mudança em `storefront/` também afeta o `bff`, que serve o site.
- Actions fixadas por SHA e permissões mínimas por job.
- O CodeQL roda em todo pull request, inclusive de documentação, porque a regra do ruleset espera o resultado dele. Começa pela linguagem dos workflows; cada `*-scaffolding` liga a sua.
- O Dependabot cobre Gradle, GitHub Actions e Docker. Cada área npm se acrescenta quando nascer.
- O Gradle envia o grafo de dependências ao GitHub, para que o Dependency Review enxergue também as transitivas.

### D9. Regras da `main`

Ruleset sem exceções: pull request obrigatório, zero aprovações, `ci-ok` obrigatória, CodeQL sem falhas altas ou críticas, sem force push e sem exclusão da branch.

### D10. Prova do segredo barrado

O segredo falso precisa ser reconhecido por uma regra padrão do Gitleaks e não pelo bloqueio de push do GitHub, ou não chegaria ao CI. Usa-se uma chave genérica aleatória, sem formato de provedor, em uma branch descartável cujo pull request é fechado sem merge. O valor não aparece nestes documentos.

## Risks / Trade-offs

- [Tornar o repositório público é irreversível na prática] → Varredura do histórico antes e confirmação explícita do mantenedor no momento.
- [Uma atualização de Kotlin afeta todas as áreas Gradle] → Verificação completa em mudanças do catálogo e critérios de revisão em D2.
- [O mapa do CI esquece uma dependência entre áreas] → Verificação completa na `main`.
- [O hook não é ativado ou é pulado com `--no-verify`] → Bloqueio de push do GitHub e CI. Um segredo que chegue ao GitHub deve ser revogado, mesmo removido depois.
- [O CodeQL pode não suportar a versão de Kotlin escolhida] → Conferir ao fixar a versão no catálogo e registrar o resultado no PR.
- [Sem exceção para administrador, uma falha do CI pode travar a `main`] → O mantenedor pode desligar a regra de forma consciente e temporária.
- [Fronteiras não veem código copiado nem regra de negócio no BFF] → Continua na revisão de código, como diz o ADR 0002.
- [Licenças definidas sem validação jurídica] → Contribuições externas fechadas até a validação e o CLA.

## Migration Plan

1. **PR 1, documentos e proteção local.** Entra com o repositório ainda privado.
2. **PR 2, build e ambiente local.**
3. **Abertura.** Varredura do histórico completo, confirmação do mantenedor, mudança de visibilidade e ativação dos recursos de segurança do GitHub.
4. **PR 3, CI.** Depois do merge, ativa-se o ruleset e faz-se a prova do segredo.

A abertura vem depois do PR 2 para que o repositório público já tenha licença, README e comando funcionando. O ruleset vem por último porque exige que `ci-ok` já tenha rodado.

**Reversão:** os PRs podem ser revertidos, e o ruleset, desligado. A visibilidade pode voltar a privada, mas cópias feitas nesse intervalo permanecem.
