# Fundação do monorepo

| | |
|---|---|
| ID | `repo-foundation` |
| Área | Infraestrutura e qualidade |
| Tamanho | M |
| Onda | 1 |
| Depende de | nenhum |
| Libera | `shared-kernel`, `be-scaffolding`, `bff-scaffolding`, `app-scaffolding`, `web-scaffolding` |
| Requisitos do PRD | NF-08, SEG-03, SEG-04, SEG-07 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Estrutura do monorepo, ambiente local com um comando, CI com varredura de segredos, dependências e código, SECURITY.md e licenças.

## Dentro do escopo
- Estrutura de pastas do monorepo e build Gradle raiz
- Ambiente local em contêineres com um comando
- CI com testes, varredura de segredos, dependências e código
- Verificação de segredos antes do commit
- README em inglês, `SECURITY.md` e licenças

## Fora do escopo
- Bases de cada aplicação (chunks `*-scaffolding`)
- Publicação (`deploy`)

## Parte de
- `PRD.md` e `docs/breakdown/OVERVIEW.md`. Não há código anterior.

## Entrega para os próximos
- Monorepo, ambiente local e CI.

## Pronto quando
- Um comando sobe o ambiente local vazio e o CI passa, bloqueando um segredo de teste.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Log do ambiente subindo com um comando e print do CI barrando um segredo de teste.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Desenvolvimento local primeiro. A publicação é uma etapa própria no fim.
- Monorepo com código, commits e README principal em inglês.

## Perguntas em aberto para a sessão do chunk
- O modelo de licenças da seção 9.2 do PRD está aprovado?
- Como o CI evita rodar tudo quando só uma área muda?
