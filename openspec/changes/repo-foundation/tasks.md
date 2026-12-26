# Tasks

## 1. PR 1: documentos e proteção local

- [x] 1.1 Criar `LICENSE` (AGPL-3.0), `LICENSES/Apache-2.0.txt` e `LICENSING.md` com a tabela por área; verificar os textos contra as fontes oficiais
- [x] 1.2 Criar `.gitleaks.toml` e varrer o histórico atual; verificar que o relatório sai sem segredos ou tratar cada achado
- [x] 1.3 Criar um teste do hook para os cenários de `secret-protection`: segredo barrado com valor oculto, conteúdo limpo aceito e verificação indisponível; verificar que ele falha antes de o hook existir
- [x] 1.4 Criar `.githooks/pre-commit` com Gitleaks instalado ou em contêiner; verificar que o teste de 1.3 passa nos dois modos e em um worktree
- [x] 1.5 Criar `SECURITY.md` com o relato privado do GitHub e `CONTRIBUTING.md` só com issues; verificar que nenhum expõe e-mail pessoal
- [x] 1.6 Criar o `README.md` em inglês com projeto, estado atual, ativação do hook, licenças e decisões; verificar que os links funcionam e que o comando ativa o hook em um clone novo
- [x] 1.7 Abrir o PR 1 com o log do hook barrando um segredo falso; verificar que o log está na descrição, com o valor oculto

## 2. PR 2: build e ambiente local

- [x] 2.1 Escolher as versões estáveis de Gradle, Kotlin e Postgres e conferir na documentação oficial se são compatíveis entre si e com Java 25 e se o CodeQL suporta o Kotlin escolhido; verificar que as fontes estão na descrição do PR
- [x] 2.2 Criar wrapper, `settings.gradle.kts`, `gradle.properties` e `gradle/libs.versions.toml`; verificar que `./gradlew build` passa e que a segunda execução reutiliza o configuration cache
- [x] 2.3 Criar em `build-logic` o plugin `menulabs.kotlin.jvm`, com teste em TestKit escrito antes; verificar que um projeto de exemplo compila e roda um teste com Java 25
- [x] 2.4 Criar o settings plugin de fronteiras, com testes em TestKit escritos antes para cada cenário de `module-boundaries`; verificar que todos passam, com configuration cache ligado
- [x] 2.5 Criar `compose.yaml` com o Postgres; verificar que `docker compose up --wait` termina com sucesso em um clone novo, que a porta pode ser trocada, que ela só escuta em `127.0.0.1` e que os dados sobrevivem a um reinício
- [x] 2.6 Registrar o ADR 0005, sobre o build Gradle único, em `docs/decisions/` e no índice; verificar que ele traz alternativas, consequências e critérios de revisão
- [x] 2.7 Documentar no README o ambiente local, a troca de porta, a limpeza dos dados e o build; verificar rodando cada comando como está escrito
- [x] 2.8 Abrir o PR 2 com o log do ambiente subindo com um comando e o tempo do build com e sem cache; verificar que ambos estão na descrição

## 3. Abertura do repositório

- [x] 3.1 Varrer o histórico completo de todas as branches e revisar o que ficará público; verificar que o relatório sai sem segredos
- [x] 3.2 Pedir a confirmação explícita do mantenedor e tornar o repositório público; verificar a visibilidade pela API do GitHub
- [x] 3.3 Ativar varredura de segredos, bloqueio de push, relato privado de vulnerabilidades, grafo de dependências e alertas do Dependabot; verificar cada um pela API ou nas configurações do repositório

## 4. PR 3: CI e regras da main

- [x] 4.1 Criar o workflow com `changes`, `secrets`, `dependency-review`, `gradle-build`, `local-environment` e `ci-ok`, com actions fixadas por SHA e permissões mínimas; verificar que ele passa no próprio PR com todos os jobs executados
- [x] 4.2 Testar o mapa de áreas para documentação, área única, código compartilhado, build comum, definição do CI e `main`; verificar que cada caso resulta nos jobs esperados
- [ ] 4.3 Enviar o grafo de dependências do Gradle ao GitHub; verificar que as dependências aparecem no repositório e que o Dependency Review as compara
- [x] 4.4 Criar `codeql.yml` com a linguagem dos workflows; verificar que a análise aparece na aba de segurança
- [x] 4.5 Criar `.github/dependabot.yml` para Gradle, GitHub Actions e Docker; verificar que o GitHub aceita a configuração
- [x] 4.6 Documentar no `CONTRIBUTING.md` o que bloqueia o merge e como uma área nova entra no CI; verificar que o texto bate com o workflow
- [x] 4.7 Abrir o PR 3 com o link da execução do CI; verificar que `ci-ok` passou

## 5. Regras ativas e entregável do chunk

- [x] 5.1 Depois do merge do PR 3, ativar o ruleset da `main` conforme o design; verificar pela API que as regras estão ativas, sem exceções
- [x] 5.2 Verificar que um push direto na `main` é recusado, usando um commit vazio
- [ ] 5.3 Abrir um PR só de documentação; verificar que os builds são dispensados, `ci-ok` passa e o merge é permitido
- [ ] 5.4 Abrir um PR descartável com uma dependência de vulnerabilidade alta conhecida; verificar que o merge é bloqueado e fechar sem merge
- [ ] 5.5 Abrir um PR descartável com um segredo falso adicionado em um commit e removido em outro; verificar que `ci-ok` falha, que o merge é bloqueado e fechar sem merge
- [ ] 5.6 Produzir o entregável do chunk: log do ambiente subindo com um comando e print do CI barrando o segredo de teste; verificar que os dois estão anexados ao PR 3

## Workflow follow-up

- Arquivar a mudança com `openspec archive` por um PR próprio, depois de todas as tarefas concluídas.
