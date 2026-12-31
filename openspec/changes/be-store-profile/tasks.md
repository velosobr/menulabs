# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Escrever o ADR 0018 e atualizar o índice; verificar os links e que nenhuma outra branch usa o número

## 1. Criação da loja e lojas de exemplo (PR 2)

- [ ] 1.1 Criar o módulo `:backend:stores`, as tabelas e as linhas de exemplo; verificar que os ataques entre lojas cobrem `stores.profiles`
- [ ] 1.2 Criar a lista de links reservados em `shared/`, com testes antes; verificar que toda rota do BFF está nela
- [ ] 1.3 Reunir o endereço público em `StorefrontAddress`; verificar a subida sem ele
- [ ] 1.4 Criar a loja com o dono e consultá-la, com testes antes; verificar 201, 400, 401, 404 e 409
- [ ] 1.5 Verificar cadastros simultâneos do mesmo link e o limite de lojas com criações simultâneas
- [ ] 1.6 Trazer o nome das lojas em `GET /account`, com testes antes; verificar que nenhuma loja de outra conta aparece
- [ ] 1.7 Criar a conta e as lojas de exemplo no perfil `local` e apagar `TemporaryStoreOwners`, com testes antes; verificar segunda subida, banco já usado e perfil diferente
- [ ] 1.8 Acrescentar os códigos ao contrato e ao BFF; verificar com `npm run check` e `:bff:test`
- [ ] 1.9 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 1.10 Produzir o entregável: Swagger criando uma loja fictícia e recusando um link repetido; verificar que o CI passou

## 2. Perfil (PR 3)

- [ ] 2.1 Pedir a versão no contrato `0.2.0`; verificar com `npm run check` e com o painel e o app
- [ ] 2.2 Salvar o perfil, com testes antes; verificar cor, WhatsApp, campos removidos e que uma recusa não muda nada
- [ ] 2.3 Recusar a edição sobre versão antiga, com testes antes; verificar edições simultâneas
- [ ] 2.4 Declarar logo e capa, com testes antes; verificar imagem de outra loja e troca do logo
- [ ] 2.5 Trocar o link e manter os antigos, com testes antes; verificar disputa, volta ao antigo e o sexto link
- [ ] 2.6 Incluir a loja no teste de vazamento; verificar que nome e WhatsApp não aparecem
- [ ] 2.7 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 2.8 Produzir o entregável: Swagger com a marca alterada, a imagem de outra loja e a versão antiga recusadas; verificar que o CI passou

## 3. Consulta pública (PR 4)

- [ ] 3.1 Consultar a loja pelo link, com testes antes; verificar link atual, antigo e inexistente, sem sessão
- [ ] 3.2 Comparar as lojas do BFF com as do backend no teste do ambiente local; verificar com o ambiente no ar
- [ ] 3.3 Provar os testes com erros propositais, atualizar CONTRIBUTING e os chunks que recebem trabalho; verificar que cada erro faz o build falhar
- [ ] 3.4 Produzir o entregável: Swagger com o link antigo levando à loja e a conta de exemplo com as duas lojas; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
