# Design

## Context

- Ver `proposal.md` para a motivação. O design está em `docs/design/`, páginas "Detalhe do pedido" (14 situações) e "Fila de pedidos".
- O contrato já tem tudo: `nextStatuses` no pedido e no pagamento, `PUT .../status`, `PUT .../payment-status` e `GET .../orders/{id}`. O BFF só atende à fila e ao canal ao vivo, e já envia endereço, opções e observações.
- Pedir o estado atual tem sucesso e não muda nada, então repetir um envio é seguro.

## Goals / Non-Goals

**Goals:**
- Atender um pedido inteiro com um toque por passo.
- Nunca afirmar o que o servidor não confirmou.
- Nenhum toque acidental que não tenha volta.

**Non-Goals:**
- Guardar ações para enviar depois. Um aceite de dez minutos atrás pode estar errado.

## Decisions

### D1. Ações desligadas até o servidor atendê-las

Uma propriedade do build, `menulabs.order-actions`, falsa por padrão. `app-integration` a apaga quando o BFF estiver pronto.

| Opção | Por que não |
|---|---|
| O BFF mandar `nextStatuses` vazio | O app usa essa lista para saber se o pedido está em aberto, e o BFF está fora deste chunk |
| Esconder depois do primeiro 404 | Alguém sempre vê o botão falhar |
| Perguntar ao servidor o que ele atende | Muda o contrato por causa de uma fase que passa |
| Só nos testes | Ninguém conseguiria usar as telas antes da integração |

### D2. Quem decide as ações

O servidor diz o que é possível, em `nextStatuses`. O app escolhe uma delas como próximo passo e aplica uma regra a mais, a do pagamento, porque o contrato avisa que `nextStatuses` não a considera. Uma função pura, no domínio, serve ao detalhe e ao cartão, e é testada com `domain-examples/`.

| Situação | Próximo passo | Saída |
|---|---|---|
| Recebido | Aceitar | Recusar |
| Aceito, Pix a conferir | Confirmar o Pix | Cancelar |
| Aceito, pago ou a pagar na entrega | Começar o preparo | Cancelar |
| Em preparo | Marcar como pronto | Cancelar |
| Pronto, entrega | Saiu para entrega | Cancelar |
| Pronto na retirada ou em entrega, a receber | Receber e concluir, em um toque | Cancelar |
| Pronto na retirada ou em entrega, já pago | Concluir | Cancelar |
| Recusado ou cancelado, a devolver | Marcar a devolução | — |
| Encerrado | — | — |

- Descartado: usar só as regras de `shared/`. Um app antigo ofereceria o que o servidor deixou de permitir.

### D3. Toque acidental

| Ação | Proteção |
|---|---|
| Aceitar, começar, pronto, saiu, concluir | Um toque, mais a pausa de 1 segundo |
| Confirmar o Pix | Diálogo com o valor e a orientação, como no design |
| Marcar a devolução | Diálogo com o valor. O pedido sai da fila e não há volta. Fora do design, aprovado pelo mantenedor em 2027-01-02 |
| Recusar e cancelar | Botão de texto, longe do principal; folha com motivo; nenhum motivo escolhido; botão desligado até escolher |

- **Por que nenhum motivo escolhido:** o design mostra um já marcado. Assim, dois toques no mesmo lugar recusariam um pedido, e o cliente leria um motivo que ninguém escolheu.
- **Por que a pausa:** o botão de "Começar preparo" aparece onde estava o de "Aceitar". Com uma resposta rápida, o segundo toque de um toque duplo cairia nele.
- Descartado: segurar o botão, que ninguém descobre e que o leitor de tela dificulta; desfazer, que o domínio não tem.

### D4. Conflito, resposta perdida e queda

Registrado no [ADR 29](../../../../docs/decisions/0029-ask-the-server-before-saying-that-a-change-failed.md).

| O que aconteceu | O que o app faz |
|---|---|
| 200 | Guarda o pedido da resposta, pela versão |
| 409 | Busca o pedido. Se está no estado pedido, sucesso. Senão, aviso fixo com quem mudou |
| Sem resposta, ilegível ou 5xx | Busca o pedido. Mudou: sucesso. Igual: "não foi aceito", com "Tentar de novo". Sem resposta de novo: "não deu para saber", com "Tentar de novo" |
| Outra recusa | Aviso rápido com o motivo |
| O canal traz o estado pedido durante o envio | Sucesso, sem esperar a resposta |
| A conexão cai com uma confirmação aberta | O botão dela desliga |

### D5. Botão do cartão

O mesmo próximo passo do detalhe, com o mesmo texto, exceto a devolução ("Marcar como devolvido", como no design). Enviando: o giro, no lugar do texto. Falha: aviso rápido, e o botão volta. Sem conexão: desligado. Recusar e cancelar ficam só no detalhe.

### D6. Avisos por situação

| Situação | Pagamento, no detalhe |
|---|---|
| Pix a conferir | Conferir no extrato, não no comprovante. Aceito: o preparo começa depois |
| Dinheiro com troco | Quanto levar, ou separar na retirada |
| Cartão | Levar a maquininha, ou cobrar na da loja |
| Devolução pendente | Devolver pelo banco. A MenuLabs não movimenta o dinheiro |
| Estado desconhecido | Aviso fixo: atualizar o app para mudar o pedido |

### D7. WhatsApp e mapa

- **WhatsApp:** `https://wa.me/<número>?text=<mensagem>` nos dois sistemas. Com o aplicativo, abre nele; sem, no navegador. Descartado: `whatsapp://`, que falha sem o aplicativo.
- **Mapa:** no Android, `geo:0,0?q=<endereço>`, que respeita o aplicativo escolhido pela pessoa; sem nenhum, a página do Google Maps. No computador, direto a página. Descartado: só a página, que no Android ignora Waze e outros.
- **Busca:** rua, número e bairro. Complemento e referência ficam de fora, porque atrapalham. A cidade falta: o contrato a tem na loja, que o BFF ainda não entrega ao app. `app-availability` a acrescenta.
- **Mensagem:** sem nome, endereço nem itens. O link de acompanhamento mostra o resto.

### D8. Dados pessoais

- A fila guarda o pedido completo só enquanto ele está em aberto. Encerrado, fica a versão, para recusar uma mudança antiga.
- Um pedido encerrado pela própria pessoa fica na tela até ela sair dele, para poder avisar o cliente. Depois, some.
- O motivo escrito vive até o envio dar certo ou a folha fechar.
- Cliente, endereço e item não mostram o conteúdo ao virar texto.

### D9. Peças

- `OrderAction` e `Order.nextAction`/`Order.wayOut`, no domínio: o que pode ser feito.
- `OrderChanger`, no domínio: envia, busca e diz o que aconteceu. Sem tela e sem tempo.
- `OrdersViewModel`: um envio por pedido, confirmação aberta e conflito, no estado. A falha é um evento, mostrado uma vez.

## Risks / Trade-offs

- [As ações só rodam contra uma API simulada] → `app-integration` liga a chave e refaz o caminho contra o BFF.
- [Sem a cidade, o mapa pode achar a rua em outra] → o aplicativo usa a posição do aparelho. Anotado para `app-availability`.
- [Uma confirmação errada do Pix não se desfaz pelo app] → o diálogo pede o extrato. Perguntar ao usuário.
- [O link da mensagem abre uma página que ainda não existe] → `site-tracking`, antes do piloto.
- [Quem rejeita no cartão precisa abrir o pedido] → de propósito: recusar pede ver o pedido.
