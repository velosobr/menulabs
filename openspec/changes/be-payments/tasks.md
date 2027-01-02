# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Conferir nos manuais do Banco Central o formato do código, do txid e das chaves; verificar cada fato citado no design
- [x] 0.2 Escrever o ADR 0032 e atualizar os índices; verificar os links e que nenhuma outra branch usa o número

## 1. Ajustes de pagamento (PR 2)

- [ ] 1.1 Mudar o contrato para `0.4.0`, com `version`, `paymentVersion` e o 409; verificar os testes do contrato e a busca de quebras
- [ ] 1.2 Validar e normalizar a chave e o recebedor, com testes antes; verificar os cinco tipos, os dígitos e os limites
- [ ] 1.3 Criar a migração com as colunas e `stores.pix_changes`; verificar uma loja antiga e os ataques entre lojas
- [ ] 1.4 Guardar os meios e a conta, com versão, senha recente e registro; verificar recusas, corridas, outra loja e mudança desfeita
- [ ] 1.5 Usar os meios de cada loja no pedido e na consulta pública, apagar `TemporaryPaymentMethodsConfig` e manter as lojas de exemplo; verificar o pedido nos dois perfis
- [ ] 1.6 Incluir a conta Pix no teste de vazamento e atualizar CONTRIBUTING; verificar que nada sai em logs
- [ ] 1.7 Provar os testes com erros propositais; verificar que cada um faz o build falhar e que tudo passa sem ele
- [ ] 1.8 Produzir o entregável: Swagger com a troca da chave, a recusa sem senha e o registro; verificar que o CI passou

## 2. Código Pix (PR 3)

- [ ] 2.1 Gerar o código, com testes antes; verificar o exemplo do manual e um leitor que não usa o gerador
- [ ] 2.2 Trazer o código na consulta pública; verificar todos os estados, a troca da chave, a remoção e duas lojas
- [ ] 2.3 Incluir o código no teste de vazamento e atualizar CONTRIBUTING; verificar que nada sai em logs
- [ ] 2.4 Provar os testes com erros propositais; verificar que cada um faz o build falhar e que tudo passa sem ele
- [ ] 2.5 Produzir o entregável: Swagger com o código, um leitor independente com o valor certo e o QR code para o app do banco; verificar que o CI passou

## 3. Mudança do pagamento (PR 4)

- [ ] 3.1 Confirmar, corrigir e devolver, com testes antes; verificar todos os pares de estados, o registro, o canal e o acesso
- [ ] 3.2 Cobrir mudanças simultâneas, repetidas, desfeitas e a espera longa; verificar registro, versão e cursor
- [ ] 3.3 Trocar, nos testes, a confirmação do Pix feita no banco pela rota; verificar que nenhuma sobra
- [ ] 3.4 Anotar o que os próximos chunks recebem e atualizar CONTRIBUTING; verificar os links
- [ ] 3.5 Provar os testes com erros propositais; verificar que cada um faz o build falhar e que tudo passa sem ele
- [ ] 3.6 Conferir o ambiente completo, com o pedido simples do site; verificar `localEnvironmentTest` e `local-order.test.mjs`
- [ ] 3.7 Produzir o entregável: Swagger com a confirmação, a correção, a devolução e o registro; verificar que o CI passou

## Workflow follow-up

- Receber do mantenedor o print do app do banco e publicá-lo, sem dados pessoais.
- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
