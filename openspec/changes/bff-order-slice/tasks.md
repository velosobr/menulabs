# Tasks

## 1. Criação do pedido (PR 1)

- [x] 1.1 Criar a conferência de respostas com o contrato, com testes antes; verificar que ela acusa campo ausente, a mais e de tipo errado
- [x] 1.2 Criar as lojas provisórias; verificar que fora do perfil `local` toda loja responde 404
- [x] 1.3 Criar o pedido pelo endereço da loja, com testes antes; verificar os cenários de `storefront-ordering`
- [x] 1.4 Incluir o pedido no teste de vazamento do BFF; verificar que registrar a requisição o faz falhar
- [x] 1.5 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 1.6 Produzir o entregável: pedido criado pelo BFF no ambiente completo, com horários; verificar que o CI passou

## 2. Fila e mudanças (PR 2)

- [x] 2.1 Informar os próximos estados no backend, com teste antes; verificar na fila e no canal
- [x] 2.2 Criar a fila e a consulta de mudanças no BFF, com testes antes; verificar contrato, 410 e loja certa
- [x] 2.3 Incluir a fila no teste de vazamento e provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 2.4 Produzir o entregável: pedido enviado e visto na consulta, com horários; verificar que o CI passou

## 3. Tempo real (PR 3)

- [ ] 3.1 Acrescentar o canal ao contrato, com exemplo conferido; verificar com `npm run check` e com o painel web
- [ ] 3.2 Criar o canal no BFF, com testes antes; verificar os cenários de queda, silêncio, loja e desligamento
- [ ] 3.3 Incluir o canal no teste de vazamento; verificar que ele passa
- [ ] 3.4 Criar o teste do ambiente completo e rodá-lo no CI; verificar os 5 s e as respostas contra o contrato
- [ ] 3.5 Provar os testes com erros propositais, inclusive as duas quedas e pedido de outra loja; verificar que cada um faz o build falhar
- [ ] 3.6 Escrever o ADR 0010 e atualizar README, CONTRIBUTING e breakdown; verificar os links
- [ ] 3.7 Produzir o entregável: log com os horários de envio e de chegada, em até 5 s; verificar que o CI passou

## Workflow follow-up

- Arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, com o próximo como `next` (PR 4).
