# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Escrever o ADR 0023 e atualizar o índice; verificar os links e que nenhuma outra branch usa o número

## 1. Categorias e criação de produto (PR 2)

- [x] 1.1 Criar o módulo `:backend:catalog`, as tabelas e as linhas de exemplo; verificar que os ataques entre lojas cobrem `catalog.categories` e `catalog.products`
- [x] 1.2 Criar, renomear e apagar categorias, com testes antes; verificar 201, 204, 400, 404 e 409, e a corrida com a criação de produto
- [x] 1.3 Criar o produto e consultar o cardápio, com testes antes; verificar o produto completo, a ordem e a categoria de outra loja
- [x] 1.4 Recusar o produto incoerente, com testes antes; verificar cada campo e que nada muda
- [x] 1.5 Declarar a foto, com testes antes; verificar foto de outra loja
- [x] 1.6 Aplicar os limites, com testes antes; verificar criações simultâneas no limite, `npm run check` e `:bff:test` com o código novo
- [x] 1.7 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 1.8 Produzir o entregável: Swagger com um produto completo e um recusado; verificar que o CI passou

## 2. Edição e operação (PR 3)

- [x] 2.1 Editar e apagar o produto, com testes antes; verificar versão antiga, edições simultâneas, produto de outra loja e foto trocada
- [x] 2.2 Marcar como esgotado, com testes antes; verificar edição aberta, vários alvos e alvo inexistente
- [x] 2.3 Trocar o destaque, com testes antes; verificar destaques simultâneos e o editor aberto no anterior
- [x] 2.4 Reordenar e mover, com testes antes; verificar produto criado e apagado em outra tela e a perda do destaque
- [x] 2.5 Incluir o cardápio no teste de vazamento; verificar que o texto do produto não aparece em logs
- [x] 2.6 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 2.7 Produzir o entregável: Swagger com o cardápio alterado e a versão antiga recusada; verificar que o CI passou

## 3. Pedido e site (PR 4)

- [x] 3.1 Trocar `StoreMenus` e criar `StoreOrderRules`, com testes antes; verificar preço antigo, item esgotado, produto de outra loja e pedido antigo depois da exclusão
- [x] 3.2 Criar o cardápio das lojas de exemplo e apagar `TemporaryMenuConfig` do backend; verificar banco antigo, cardápio alterado e fora do ambiente local
- [x] 3.3 Abrir a consulta pública, com testes antes; verificar loja inexistente e ausência de sessão
- [x] 3.4 Comparar o cardápio do BFF com o do backend no teste do ambiente local; verificar com o ambiente no ar
- [x] 3.5 Provar os testes com erros propositais, atualizar CONTRIBUTING e os chunks que recebem trabalho; verificar que cada erro faz o build falhar
- [x] 3.6 Produzir o entregável: Swagger com um cardápio fictício completo; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
