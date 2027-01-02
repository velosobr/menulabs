# Tasks

## 1. Plano (PR 1)

- [x] 1.1 Escrever a proposta, as especificações, o design e o ADR 29; verificar com `openspec validate app-order-detail --strict`

## 2. Detalhe completo (PR 2)

- [x] 2.1 Ler todos os campos do pedido, com os opcionais ausentes; verificar com os exemplos do contrato e uma entrega sem bairro
- [x] 2.2 Guardar só a versão dos pedidos encerrados, e não mostrar dados do cliente em texto; verificar na fila e no texto do pedido
- [x] 2.3 Mostrar contato, endereço, itens, valores, pagamento e registro; verificar cada situação do design
- [x] 2.4 Produzir o entregável: telas ao lado do design, em claro e escuro, e a lista de erros propositais

## 3. WhatsApp e mapa (PR 3)

- [x] 3.1 Escrever a mensagem de cada estado; verificar acentos, motivo escrito e pedido sem telefone
- [x] 3.2 Abrir a conversa e o mapa; verificar Android sem aplicativo de mapas, computador e aparelho sem navegador
- [x] 3.3 Produzir o entregável: telas e a lista de erros propositais

## 4. Ações (PRs 4 e 5)

- [x] 4.1 Decidir o próximo passo e a saída de cada pedido; verificar com `domain-examples/`, Pix pendente e valores desconhecidos
- [x] 4.2 Enviar a mudança e tratar conflito e resposta perdida; verificar cada linha da tabela D4
- [x] 4.3 Mostrar a barra de ações, o diálogo do Pix, os avisos e a chave de configuração; verificar toque duplo, falta de conexão e chave desligada
- [x] 4.4 Produzir o entregável: telas de cada estado e a lista de erros propositais

## 5. Cartão (PR 6), recusa e cancelamento (PR 7)

- [x] 5.1 Pedir o motivo para recusar e cancelar; verificar sem motivo, texto vazio, pedido pago e pedido que muda com a folha aberta
- [x] 5.2 Pôr o próximo passo no cartão da fila; verificar envio, falha, falta de conexão e o som depois do aceite
- [ ] 5.3 Produzir o entregável: telas e a lista de erros propositais

## 6. Fora do design, vídeo e documentação (PR 7)

- [ ] 6.1 Acrescentar a confirmação da devolução, o texto de pedido já pago e o aviso de estado desconhecido; verificar nos testes e com a aprovação do usuário
- [ ] 6.2 Explicar as ações e a API simulada no `CONTRIBUTING.md`, e anotar o que fica para os próximos chunks
- [ ] 6.3 Produzir o entregável: cada estado com suas ações, ao lado do design, no Android e no desktop, e vídeo do aceite à conclusão com a API simulada

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`.
