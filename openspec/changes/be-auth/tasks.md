# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Escrever o ADR 0012; verificar os links

## 1. Contas e login (PR 2)

- [ ] 1.1 Criar o módulo `:backend:accounts`, a migração e as exceções com motivo; verificar que as regras das tabelas passam e que SQL no schema de outro módulo falha
- [ ] 1.2 Criar o resumo e a regra da senha, com testes antes; verificar senha longa, senha comum e limite de cálculos simultâneos
- [ ] 1.3 Criar o cadastro e o login, com testes antes; verificar e-mail repetido, cadastros simultâneos e resposta igual para e-mail sem conta
- [ ] 1.4 Criar o token de acesso, a chave obrigatória e a consulta da conta, com testes antes; verificar token vencido, alterado e sem assinatura
- [ ] 1.5 Incluir contas no teste de vazamento e mascarar tokens no backend e no BFF; verificar que registrar o corpo o faz falhar
- [ ] 1.6 Provar os testes com erros propositais, inclusive resposta que revela o e-mail e senha no log; verificar que cada um faz o build falhar
- [ ] 1.7 Produzir o entregável: Swagger com cadastro e login, e print da recusa com token vencido; verificar que o CI passou

## 2. Renovação e nova autenticação (PR 3)

- [ ] 2.1 Criar a renovação com troca do token, com testes antes; verificar resposta perdida, duas ao mesmo tempo, reutilização e 60 dias
- [ ] 2.2 Criar a saída, com testes antes; verificar que o token de acesso cai na hora e que repetir responde 204
- [ ] 2.3 Criar a nova autenticação e a marca de ação sensível, com testes antes; verificar 403, 422 e que renovar não conta
- [ ] 2.4 Incluir os novos caminhos no teste de vazamento e provar os testes com erros propositais, inclusive refresh token reutilizado; verificar que cada um faz o build falhar
- [ ] 2.5 Produzir o entregável: Swagger com a renovação e registro da sessão encerrada por reutilização; verificar que o CI passou

## 3. Acesso às lojas (PR 4)

- [ ] 3.1 Fechar as rotas de loja para quem não tem vínculo, com testes antes; verificar 401, 404 igual ao de loja inexistente e pedido do cliente sem conta
- [ ] 3.2 Encerrar o canal quando o acesso acaba, com testes antes; verificar saída, vínculo removido e token vencido
- [ ] 3.3 Criar a chave que desliga a conferência só no perfil `local` e os donos das lojas de exemplo; verificar a recusa fora dele
- [ ] 3.4 Acrescentar `PASSWORD_TOO_COMMON` e os textos ao contrato; verificar com `npm run check` e com os testes do BFF
- [ ] 3.5 Provar os testes com erros propositais, inclusive token de outra loja; verificar que cada um faz o build falhar
- [ ] 3.6 Atualizar README, CONTRIBUTING e breakdown, com o modo de ligar; verificar que os comandos funcionam como escritos
- [ ] 3.7 Produzir o entregável: ambiente completo com a conferência desligada, com pedido pelo BFF, e ligada, com 401, 404 e 200; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
