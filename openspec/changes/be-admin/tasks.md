# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Escrever o ADR 0025 e incluí-lo no índice e no OVERVIEW; verificar os links e `openspec validate --strict`

## 1. Administrador, registro e link de recuperação (PR 2)

- [ ] 1.1 Criar o módulo `admin` e a tabela do registro, com testes antes; verificar que o usuário da aplicação e o dono das tabelas não alteram, apagam nem esvaziam
- [ ] 1.2 Abrir `/admin` só para as contas da configuração, com senha recente, com testes antes; verificar em toda rota: sem sessão, conta comum e senha antiga
- [ ] 1.3 Criar o envio do link de recuperação e a consulta das operações, com testes antes; verificar registro na mesma transação, e-mail sem conta e link fora da resposta
- [ ] 1.4 Criar o script, com `whoami`, `recovery-link` e `operations`, testado contra o backend de teste; verificar sucesso, conta comum e senha fora da saída
- [ ] 1.5 Incluir as operações no teste de vazamento e documentar a criação do administrador; verificar que os comandos funcionam como escritos
- [ ] 1.6 Provar os testes com erros propositais, inclusive conta comum aceita, operação sem registro, registro que pode ser alterado e dado pessoal no log; verificar que cada um faz o build falhar
- [ ] 1.7 Produzir o entregável: log do script com o link enviado, a operação registrada e a recusa a uma conta comum; verificar que o CI passou

## 2. Bloqueio (PR 3)

- [ ] 2.1 Criar o bloqueio e o desbloqueio, com testes antes; verificar repetição, simultaneidade, motivo e registro
- [ ] 2.2 Recusar a loja bloqueada em toda rota, com testes antes; verificar cada rota de loja, o link antigo, a outra loja da conta e a volta de tudo depois da liberação
- [ ] 2.3 Encerrar o canal aberto, com testes antes; verificar o prazo de 5 segundos e a reconexão recusada
- [ ] 2.4 Avisar os donos por e-mail, com testes antes; verificar os dois textos e a falha no envio
- [ ] 2.5 Acrescentar `store`, `block` e `unblock` ao script e à documentação; verificar pelo teste do script
- [ ] 2.6 Provar os testes com erros propositais, inclusive loja bloqueada que ainda vende e bloqueio que não encerra o canal; verificar que cada um faz o build falhar
- [ ] 2.7 Produzir o entregável: log do script bloqueando uma loja, da recusa a uma conta comum e do pedido recusado pelo BFF; verificar que o CI passou

## 3. Troca de e-mail (PR 4)

- [ ] 3.1 Criar as duas etapas e o cancelamento, com testes antes; verificar prazo, endereço em uso, sessões, links e aviso ao endereço atual
- [ ] 3.2 Cancelar a troca quando a senha muda pelo link, com testes antes; verificar que concluir depois responde 404
- [ ] 3.3 Acrescentar as operações ao script, à documentação e ao teste de vazamento; verificar que o endereço novo é pedido duas vezes
- [ ] 3.4 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 3.5 Produzir o entregável: log do script com o pedido, a recusa antes do prazo e a conclusão; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, conferir o número do ADR, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
