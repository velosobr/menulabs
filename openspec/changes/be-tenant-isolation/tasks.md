# Tasks

## 1. Usuários do banco (PR 1)

- [ ] 1.1 Criar os dois usuários em `backend/database/roles.sql`, usados pelo compose, pelo perfil local e pelos testes; verificar que a aplicação sobe e que o banco nega a ela mudanças de estrutura
- [ ] 1.2 Exigir usuário próprio nas migrações e retirar valores dos erros delas, com testes escritos antes; verificar com um nome repetido e com o usuário ausente
- [ ] 1.3 Recusar a subida com usuário privilegiado, com testes escritos antes; verificar os cenários de administrador, dono, participação, posse de tabela e loja padrão
- [ ] 1.4 Atualizar o `README.md`; verificar subindo o perfil `full` do zero, em um projeto Compose separado
- [ ] 1.5 Produzir o entregável: log da subida recusada com o administrador e da subida aceita; verificar que o CI passou

## 2. Isolamento entre lojas (PR 2)

- [ ] 2.1 Criar as tabelas de teste e `StoreTransactions`, com testes escritos antes; verificar pool, rollback, aninhamento, falta de loja e concorrência
- [ ] 2.2 Criar as regras das tabelas; verificar que cada migração errada é acusada pela regra certa
- [ ] 2.3 Criar os ataques sobre todas as tabelas; verificar os cenários de `store-isolation`
- [ ] 2.4 Acrescentar a gravação recusada pelo isolamento ao teste de vazamento; verificar que ligar o detalhe dos erros o faz falhar
- [ ] 2.5 Provar os testes com erros propositais: RLS desligada, política aberta, sem `FORCE` e loja trocada; verificar que cada um faz o build falhar
- [ ] 2.6 Escrever o ADR 0008 e as regras no `CONTRIBUTING.md`, e atualizar o arquivo do chunk; verificar que o SQL documentado passa nas regras
- [ ] 2.7 Produzir o entregável: log da loja A barrada ao ler e gravar dados da loja B; verificar que o CI passou

## Workflow follow-up

- Arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`.
