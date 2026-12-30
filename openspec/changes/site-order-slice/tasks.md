# Tasks

## 1. Página do pedido (PR 1)

- [x] 1.1 Criar a página `/{loja}/checkout` com campos, resumo e avisos, com testes antes; verificar HTML malicioso, idioma falso, loja sem produto e botão desligado
- [x] 1.2 Aplicar o estilo do design aprovado; verificar no Chrome acessibilidade, política de segurança, fonte em 200% e página sem JavaScript, no celular e no computador
- [x] 1.3 Incluir a página no teste de vazamento; verificar que ele acusa o endereço no log
- [x] 1.4 Provar os testes com erros propositais; verificar que cada um faz a verificação falhar
- [x] 1.5 Produzir o entregável: prints comparados com o design; verificar que o CI passou

## 2. Envio do pedido (PR 2)

- [ ] 2.1 Enviar o pedido e mostrar a confirmação, com testes no Chrome antes; verificar o corpo e a chave enviados
- [ ] 2.2 Tratar toque duplo, queda de rede, demora, erro do servidor e recusa, com testes antes; verificar que a chave se repete e que nada digitado se perde
- [ ] 2.3 Verificar no Chrome que nome e celular só saem no corpo do pedido
- [ ] 2.4 Fazer um pedido no Chrome contra o ambiente completo, também no CI; verificar que ele aparece na fila da loja
- [ ] 2.5 Medir a página em 4G simulado; verificar o limite de 3 s
- [ ] 2.6 Provar os testes com erros propositais, inclusive envio duplo, queda de rede e dados pessoais no log; verificar que cada um faz a verificação falhar
- [ ] 2.7 Atualizar o `CONTRIBUTING.md`; verificar os comandos descritos
- [ ] 2.8 Produzir o entregável: vídeo do pedido no tamanho de celular e print do registro no banco; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json`, sem escolher o próximo (PR 3).
