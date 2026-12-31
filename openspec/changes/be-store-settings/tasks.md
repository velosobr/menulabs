# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Escrever o ADR 0026 e atualizar os índices; verificar os links e que nenhuma outra branch usa o número

## 1. Horários e pausa (PR 2)

- [ ] 1.1 Pedir as versões no contrato `0.3.0`; verificar com `npm run check`, `:bff:test` e as verificações do painel
- [ ] 1.2 Calcular abertura, próxima abertura e sobreposição, com testes antes; verificar os exemplos do domínio, a mudança de relógio e o fuso
- [ ] 1.3 Criar `stores.settings`, com a migração das lojas existentes e a linha de exemplo; verificar os ataques entre lojas e um banco que já tinha lojas
- [ ] 1.4 Salvar horários com versão, com testes antes; verificar edições simultâneas, versão antiga e cada recusa
- [ ] 1.5 Pausar e retomar, com testes antes; verificar a pausa durante uma edição e o corpo vazio
- [ ] 1.6 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 1.7 Produzir o entregável: Swagger com a loja fictícia aberta, pausada e fechada; verificar que o CI passou

## 2. Entrega e retirada (PR 3)

- [ ] 2.1 Salvar entrega, retirada, mínimo e endereço com versão, com testes antes; verificar cada recusa e a retirada sem endereço
- [ ] 2.2 Trazer abertura, horários e entrega na consulta pública, com testes antes; verificar que o endereço só aparece com a retirada
- [ ] 2.3 Incluir os ajustes no teste de vazamento; verificar que o endereço não aparece em logs, métricas nem rastreamento
- [ ] 2.4 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 2.5 Produzir o entregável: Swagger com a taxa de bairros diferentes; verificar que o CI passou

## 3. Pedido e lojas de exemplo (PR 4)

- [ ] 3.1 Responder `StoreOrderRules` com os ajustes da loja e apagar `TemporaryOrderRulesConfig`, com testes antes; verificar loja fechada, pausada, taxa antiga, bairro apagado e bairro de outra loja
- [ ] 3.2 Criar os ajustes das lojas de exemplo, com testes antes; verificar banco antigo e ajuste alterado
- [ ] 3.3 Comparar endereço e abertura no teste do ambiente local; verificar com o ambiente no ar
- [ ] 3.4 Provar os testes com erros propositais, atualizar CONTRIBUTING, regras do domínio e os chunks que recebem trabalho; verificar que cada erro faz o build falhar
- [ ] 3.5 Produzir o entregável: Swagger com o pedido aceito e o recusado com a loja fechada; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
