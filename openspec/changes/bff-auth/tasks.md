# Tasks

## 1. Plano (PR 1)

- [x] 1.1 Escrever a proposta, as especificações, o design e os ADRs 0019 e 0020; verificar com `openspec validate bff-auth --strict` e que nenhuma outra branch usa os números

## 2. Sessão nos dois formatos (PR 2)

- [x] 2.1 Exigir o endereço do painel e separar os endereços, com testes antes; verificar a subida sem ele e uma página de loja no endereço do painel
- [x] 2.2 Entrar e criar conta nos dois formatos, com testes antes; verificar cada atributo do cookie, o corpo sem token e o formato trocado
- [x] 2.3 Renovar e sair, com testes antes; verificar rotação, 401, 5xx, cookie ilegível e saída repetida
- [x] 2.4 Recusar outra origem e outro tipo de conteúdo, com testes antes; verificar em todas as rotas de sessão
- [x] 2.5 Responder 503 na recuperação; verificar que o backend não é chamado
- [x] 2.6 Incluir as sessões no teste de vazamento; verificar logs, métricas e rastreamento
- [x] 2.7 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 2.8 Produzir o entregável: log do login e da renovação nos dois formatos; verificar que o CI passou

## 3. Identidade e conferência das lojas (PR 3)

- [ ] 3.1 Exigir e repassar o token nas rotas do painel, com testes antes; verificar todas as rotas sem token e que rota pública não o repassa
- [ ] 3.2 Consultar a conta e confirmar a senha, com testes antes; verificar contra o contrato
- [ ] 3.3 Retirar do backend a opção que desliga a conferência; verificar os testes do backend
- [ ] 3.4 Criar o programa local que entra pelo app e usá-lo no CI; verificar `OrderJourneyTest` e `test:local-order` com a fila protegida
- [ ] 3.5 Testar no ambiente real: dois formatos, loja de outra conta e saída com o canal aberto; verificar com `:bff:localEnvironmentTest`
- [ ] 3.6 Provar os testes com erros propositais e atualizar CONTRIBUTING; verificar que cada um faz o build falhar
- [ ] 3.7 Produzir o entregável: log da fila protegida e do canal que termina na saída; verificar que o CI passou

## 4. Limites (PR 4)

- [ ] 4.1 Criar a contagem, com testes antes; verificar tentativas simultâneas, volta aos poucos e tamanho máximo
- [ ] 4.2 Identificar a rede, com testes antes; verificar cabeçalhos forjados, proxy declarado e IPv6
- [ ] 4.3 Limitar login, cadastro e confirmação de senha, com testes antes; verificar outra pessoa na mesma rede e o dono em outra
- [ ] 4.4 Limitar pedidos e consulta de status, com testes antes; verificar outra loja e `OrderJourneyTest`
- [ ] 4.5 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 4.6 Produzir o entregável: log do bloqueio por excesso no ambiente real; verificar que o CI passou

## 5. Painel real (PR 5)

- [ ] 5.1 Testar o painel publicado contra o BFF e o backend locais, no Chrome; verificar entrar, recarregar e sair, e incluir no CI
- [ ] 5.2 Atualizar CONTRIBUTING e os chunks que recebem trabalho; verificar os comandos
- [ ] 5.3 Produzir o entregável: vídeo do painel real entrando, recarregando e saindo; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 6).
