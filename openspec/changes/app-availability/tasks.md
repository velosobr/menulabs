# Tasks

## 1. Plano (PR 1)

- [x] 1.1 Escrever a proposta, as especificações, o design e o ADR 31; verificar com `openspec validate app-availability --strict`

## 2. Situação da loja (PR 2)

- [ ] 2.1 Ler a loja e decidir se está aberta, pausada ou fechada; verificar com os exemplos do contrato, motivo desconhecido e loja sem endereço
- [ ] 2.2 Atualizar a cada minuto e na volta da conexão; verificar com relógio virtual que a loja fecha sem ninguém tocar
- [ ] 2.3 Mostrar a situação no menu e os avisos de pausada e fechada na fila; verificar fuso da loja, hoje, amanhã e outro dia
- [ ] 2.4 Pôr a cidade na busca do mapa e criar `menulabs.availability`; verificar que nada é chamado com a chave desligada
- [ ] 2.5 Produzir o entregável: telas ao lado do design, em claro e escuro, e a lista de erros propositais

## 3. Pausar e retomar (PR 3)

- [ ] 3.1 Enviar a pausa e tratar resposta perdida; verificar cada linha da tabela D6
- [ ] 3.2 Mostrar a pergunta e o botão de retomar; verificar 0, 1 e vários pedidos, queda com a pergunta aberta e retomada fora do horário
- [ ] 3.3 Produzir o entregável: telas ao lado do design e a lista de erros propositais

## 4. Regras e envio do esgotado (PR 4)

- [ ] 4.1 Ler o cardápio e juntar as cópias de cada opção; verificar identificadores e nomes iguais e diferentes
- [ ] 4.2 Enviar a mudança e o Desfazer; verificar cada linha da tabela D6 e a cópia que já estava esgotada
- [ ] 4.3 Decidir o estado da aba, com busca e filtros; verificar acentos, leitura atrasada, toque duplo e falta de conexão
- [ ] 4.4 Produzir o entregável: chamadas enviadas à API simulada e a lista de erros propositais

## 5. Aba Esgotados e som em qualquer aba (PR 5)

- [ ] 5.1 Levar a conexão, o som e os avisos rápidos para `StoreHome`; verificar que o som não recomeça e que a fila não é lida de novo ao trocar de aba
- [ ] 5.2 Mostrar a aba; verificar as 9 situações do design, fonte ampliada e leitor de tela
- [ ] 5.3 Esconder a barra de baixo com um pedido aberto; verificar no celular, na tela larga e com o voltar do sistema
- [ ] 5.4 Produzir o entregável: telas ao lado do design, no Android e no desktop, e a lista de erros propositais

## 6. Fotos (PR 6)

- [ ] 6.1 Carregar a foto sem sessão e com memória limitada; verificar falha, lista rolada e ausência do token
- [ ] 6.2 Produzir o entregável: a lista com fotos, ao lado do design

## 7. Fora do design, vídeo e documentação (PR 7)

- [ ] 7.1 Acrescentar nada esgotado, item que saiu do cardápio, retomada fora do horário e loja sem horários; verificar nos testes e com a aprovação do usuário
- [ ] 7.2 Explicar a aba, a pausa e a API simulada no `CONTRIBUTING.md`, e anotar o que fica para os próximos chunks
- [ ] 7.3 Produzir o entregável: vídeo esgotando um topping e pausando a loja, e cada situação ao lado do design, em claro e escuro, no Android e no desktop

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`.
