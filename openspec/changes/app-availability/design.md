# Design

## Context

- Ver `proposal.md` para a motivação. O design está em `docs/design/`, páginas "Esgotado e pausa" (9 situações) e "Fila de pedidos" (pausada e fechada).
- O contrato já tem tudo: `GET /stores/{id}`, `PUT .../pause`, `GET .../menu` e `PUT .../menu/availability`. O BFF não atende nenhum deles.
- Hoje a conexão e o som vivem em `OrdersRoot`, e só duram com a fila na tela.

## Goals / Non-Goals

**Goals:**
- Parar de vender um item com um toque, e a loja com dois.
- Nunca afirmar o que o servidor não confirmou.
- Nenhum pedido deixa de chamar por causa da aba.

**Non-Goals:**
- Receber mudanças do cardápio ao vivo. O canal só leva pedidos.
- Guardar mudanças para enviar depois.

## Decisions

### D1. A pausa não termina sozinha

O contrato só tem `paused`, sem hora de início nem de fim, e as regras do domínio dizem "até a loja retomar". O app diz isso ao pausar e mantém um aviso fixo.

- O design mostra "pausada desde 19h30". O contrato não traz essa hora, e a do aparelho estaria errada quando a pausa vem de outro. O app usa o texto da fila, "A loja está pausada".
- Descartado: lembrete para retomar, que pede uma regra de tempo que ninguém definiu.

### D2. Conexão e som acima das abas

`StoreHome`, na raiz do app, tem o `OrdersViewModel` e o mantém observado em qualquer aba. Ele liga e desliga o som pelo ciclo de vida da loja, mostra os avisos rápidos e escolhe a aba.

| Opção | Por que não |
|---|---|
| Uma rota de navegação por aba | Cada troca destrói e refaz a observação, e a fila inteira é lida de novo |
| Um serviço para o app todo | O canal ficaria aberto fora da loja e depois da sessão |
| Dois ViewModels, um da conexão e outro da fila | Mudança maior, sem nada novo para quem usa |

### D3. Atualização da loja e do cardápio

Registrado no [ADR 31](../../../docs/decisions/0031-read-the-store-and-the-menu-again-every-minute.md). Leitura ao abrir, ao voltar a conexão e a cada minuto: a loja, enquanto está na tela; o cardápio, só com a aba aberta. O horário não é calculado no app.

Cada mudança numera o estado. Uma leitura que começou antes dela é descartada.

### D4. Qual é a "mesma" opção

Mesmos identificadores de grupo e de opção, como no [ADR 23](../../../docs/decisions/0023-keep-the-options-inside-each-product.md), e mesmo nome.

- **Por que também o nome:** os identificadores só são únicos dentro de um produto. Se alguém renomeou uma cópia, desligar "Ovo" não pode desligar "Ovo caipira".
- Descartado: juntar só pelo nome. "Banana" do milk-shake e da cobertura podem acabar em momentos diferentes.

### D5. O que vai no envio

Todas as cópias, no estado pedido. Assim, uma cópia que outra pessoa mudou também fica certa. Desfazer leva só as que mudaram, para devolver cada uma ao que era.

### D6. Resposta do servidor

Segue o [ADR 29](../../../docs/decisions/0029-ask-the-server-before-saying-that-a-change-failed.md).

| O que aconteceu | O que o app faz |
|---|---|
| 204 no esgotado, ou 200 na pausa | Muda a tela. Esgotado: aviso com Desfazer. Pausa: a situação da resposta |
| 404 no esgotado | Lê o cardápio e envia de novo, uma vez, com o que ainda existe. Nada existe: diz que saiu do cardápio |
| Sem resposta, ilegível ou 5xx | Lê o cardápio ou a loja. Mudou: feito. Igual: "não mudou", com "Tentar de novo". Sem resposta de novo: "não deu para saber" |
| Outra recusa | Aviso com o motivo |

### D7. Toque acidental

Esgotar não pergunta, porque Desfazer resolve. Depois de mudar, o item ignora toques por 1 segundo, para o segundo toque de um toque duplo não o reverter. Desfazer não espera. Pausar pergunta, porque para as vendas inteiras. Retomar não pergunta.

### D8. Filtros

O design mostra "Produtos" escolhido com as opções no fim da lista. O app faz igual: esse filtro é a lista inteira. "Opções" e "Esgotados" reduzem a lista.

### D9. Textos sem gênero

O design diz "Fritas da casa esgotada" e "Ovo esgotado". O app não sabe o gênero de um nome digitado pela loja, e diz "Fritas da casa: esgotado".

### D10. Fotos

Um carregador pequeno, com o cliente HTTP que o app já tem, sem sessão e só com memória, limitada. Descartado: uma biblioteca de imagens, que grava em disco por padrão e traz dependências para uma miniatura de 52 dp.

### D11. Chave de configuração

`menulabs.availability`, falsa por padrão, separada de `menulabs.order-actions` porque o BFF atende cada uma em um chunk. `app-integration` apaga as duas.

### D12. Peças

- `stores`: a loja, a pausa e o ViewModel da situação.
- `availability`: o cardápio, o envio e a aba. Não conhece `stores` nem `orders`.
- `StoreHome` junta os três. Avisos da loja entram na fila como conteúdo recebido, e a cidade, como valor do ambiente, igual ao que já existe para o mapa.

## Risks / Trade-offs

- [Só roda contra uma API simulada] → `app-integration` liga a chave e refaz o caminho contra o BFF.
- [A situação pode atrasar até um minuto] → o servidor recusa o pedido de qualquer forma; só o texto atrasa.
- [Uma opção digitada de novo em outro produto tem outro identificador e aparece separada] → o texto diz em qual produto ela está.
- [Esgotar um tamanho só pela web] → o design não tem essa tela. Perguntar ao usuário.
- [Uma loja sem retirada pode não ter cidade] → o mapa abre como hoje.
