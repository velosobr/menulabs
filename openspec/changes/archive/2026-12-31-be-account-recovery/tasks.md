# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Escrever o ADR 0021 e incluí-lo no índice; verificar os links e `openspec validate --strict`

## 1. Pedido e e-mail (PR 2)

- [x] 1.1 Criar a tabela dos links, com a exceção e o motivo; verificar que as regras das tabelas passam
- [x] 1.2 Criar `EmailSender` por SMTP e a configuração obrigatória, com testes antes; verificar acentos, versão em texto, falta de cifra e variável ausente
- [x] 1.3 Criar o pedido do link depois da resposta, com testes antes; verificar resposta e tempo iguais, limite, pedidos simultâneos, falha no envio e nome fora do e-mail
- [x] 1.4 Incluir o pedido no teste de vazamento e mascarar o token; verificar a falha de envio que repete o endereço e o link
- [x] 1.5 Criar a caixa local no `compose.yaml` e documentar; verificar que os comandos funcionam como escritos
- [x] 1.6 Provar os testes com erros propositais, inclusive resposta que revela a conta, token sem resumo e e-mail no log; verificar que cada um faz o build falhar
- [x] 1.7 Produzir o entregável: print do e-mail na caixa local; verificar que o CI passou

## 2. Troca da senha (PR 3)

- [x] 2.1 Criar a troca da senha, com testes antes; verificar uso repetido, vencido, simultâneo, senha comum e valor lido do banco
- [x] 2.2 Encerrar as sessões, com testes antes; verificar os dois tokens, o canal aberto, a outra conta e o login em andamento
- [x] 2.3 Incluir a troca no teste de vazamento; verificar que registrar o corpo o faz falhar
- [x] 2.4 Provar os testes com erros propositais, inclusive link usado duas vezes, link vencido aceito, sessão antiga que continua e token no log; verificar que cada um faz o build falhar
- [x] 2.5 Produzir o entregável: redefinição no Swagger; verificar que o CI passou

## 3. Ligação no BFF (PR 4)

- [x] 3.1 Ligar as duas rotas, com limite por rede e a máscara do token, com testes antes; verificar o caminho completo no ambiente local
- [x] 3.2 Provar os testes com erros propositais, inclusive limite que não conta e token no log do BFF; verificar que cada um faz o build falhar
- [x] 3.3 Produzir o entregável: a recuperação pelo painel, contra o ambiente local; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
