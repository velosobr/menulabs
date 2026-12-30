# Tasks

## 1. Leitura da fila e do canal (PR 1)

- [x] 1.1 Ler a fila e o canal, com testes; verificar exemplos do contrato, campos e estados novos, evento cortado, silêncio e respostas de erro
- [x] 1.2 Garantir que um pedido ilegível não chega à saída do app; verificar com um teste
- [x] 1.3 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 1.4 Produzir o entregável: log do canal real lido pelo app; verificar que o CI passou

## 2. Recuperação (PR 2)

- [x] 2.1 Seguir as mudanças a partir da fila, com testes; verificar os cenários de pedido perdido, repetido, versão antiga e cursor vencido
- [x] 2.2 Voltar com espera crescente, com testes; verificar 503 com `Retry-After`, teto de 30 s e contagem que zera
- [x] 2.3 Informar a falta de conexão, com testes; verificar a queda curta e o horário do último contato
- [x] 2.4 Provar os testes com erros propositais, inclusive pedido perdido na reconexão, pedido repetido e cursor vencido; verificar que cada um faz o build falhar
- [x] 2.5 Escrever o ADR 0014; verificar o índice e os links
- [x] 2.6 Produzir o entregável: log do cliente no ambiente completo, com queda e volta; verificar que o CI passou

## 3. Tema escuro e lista de pedidos (PRs 3 a 5)

- [x] 3.1 Acrescentar o tema escuro; verificar com prints
- [x] 3.2 Abrir a loja configurada no build de desenvolvimento; verificar que a versão publicada não tem loja
- [x] 3.3 Criar a tela, com testes; verificar os cenários de lista, vazio, erro e aviso
- [x] 3.4 Fechar e retomar a conexão fora da tela, com testes; verificar também em um emulador
- [x] 3.5 Comparar a tela com o design, em claro e escuro, no celular e no computador; verificar com prints lado a lado
- [x] 3.6 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 3.7 Atualizar `CONTRIBUTING.md` e o arquivo do chunk; verificar os comandos
- [x] 3.8 Produzir o entregável: vídeo do pedido aparecendo em Android e no desktop, com queda e volta da rede; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, sem escolher o próximo (PR 6).
