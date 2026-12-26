# Tasks

## 1. Aplicação

- [x] 1.1 Criar `:bff` com as fronteiras verificadas; verificar que `println` e dependência entre site e painel falham
- [x] 1.2 Consultar o backend na saúde; verificar que a prontidão não depende dele e que a subida falha sem o endereço
- [x] 1.3 Responder com os erros do contrato; verificar que os códigos são os de `openapi.yaml`
- [x] 1.4 Mascarar os logs, com os mesmos casos do backend

## 2. Backend e ambiente

- [ ] 2.1 Traduzir as falhas do backend; verificar tempo limite, resposta inválida e que nada é repetido
- [ ] 2.2 Cobrir logs, rastreamento e métricas com o teste de vazamento
- [ ] 2.3 Subir o BFF no ambiente local; verificar que um endereço errado faz o comando falhar
- [ ] 2.4 Atualizar CI, Dependabot, README, guia de contribuição e chunk

## 3. Entrega

- [ ] 3.1 Produzir o entregável: log de uma requisição com o mesmo rastreamento nas duas aplicações e respostas com o backend fora do ar; verificar que o CI passou
