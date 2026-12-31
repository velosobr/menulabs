# Design

## Context

- Motivação em `proposal.md`. A base das páginas é dos ADRs 0004 e 0011: HTML pronto no BFF, e script sem texto nem regra própria.
- O preço vem de `priceProduct`, igual em `:shared` e em `rules-ts/`, com a tabela de `domain-examples/`.
- `followChanges`, de `site-menu`, já relê a página e troca só o que mudou.
- O contrato tem tudo: `Product`, `groupOverrides` e, no pedido, `OrderRequestItem` com quantidade e `note` de até 200 caracteres.

## Goals / Non-Goals

**Goals:**
- Qualquer produto que o contrato descreve pode ser montado.
- A página nunca oferece o que o servidor recusaria, nem mostra um preço que ele não cobraria.
- `site-cart` começa de um item pronto, sem mexer na montagem.

**Non-Goals:**
- Garantir que nada mudou no instante do toque. O servidor decide ao receber o pedido.

## Decisions

### D1. Começa escolhido o primeiro tamanho que pode ser pedido

O contrato ordena os tamanhos do menor para o maior. O primeiro disponível também é o do "a partir de" no cardápio, então o preço não salta ao abrir a página. Se ele esgotou, vale o próximo. Um tamanho cujo grupo obrigatório não pode mais ser preenchido conta como esgotado.

| Alternativa | Por que não |
|---|---|
| Nenhum escolhido | Mais um toque para todos, e nenhum preço na chegada |
| O do meio, como no desenho | Mostra um preço maior que o do cardápio |
| O mais vendido | O dado não existe |

Grupo obrigatório que não é tamanho começa vazio: ponto da carne escolhido pela página viraria pedido errado.

### D2. O texto de cada tamanho já vem no HTML

O servidor escreve regra, contador e erros uma vez para cada tamanho, e o script mostra só os do tamanho escolhido. Sem script, a página mostra todos, com o nome do tamanho. Um grupo que não muda com o tamanho tem um texto só.

| Limites | Texto |
|---|---|
| 0 a 6 | Até 6 |
| 1 a 1, 2 a 2 | Escolha 1, Escolha 2 |
| 1 a 3 | Escolha de 1 a 3 |
| Com inclusos | … Os 3 mais caros são por nossa conta. |
| Tudo incluso | … Já no preço. |

Descartado: o script montar a frase. Ele teria textos, e cada idioma precisaria de um script.

### D3. Escolhas que passam do novo limite ficam, e o cliente decide o que tirar

Ao trocar para um tamanho menor, nada é desmarcado. O grupo mostra "Agora o limite é 4. Retire 2.", as opções não escolhidas ficam desligadas, e "Adicionar" leva até ele.

| Alternativa | Por que não |
|---|---|
| Tirar as últimas escolhidas | Some com uma escolha, e a página não sabe qual importa menos |
| Desligar o tamanho menor | O cliente não entende por que não pode trocar |
| Perguntar em um diálogo | Interrompe quem só está comparando preços |

### D4. Preço durante a montagem

O botão mostra o preço do que está escolhido, mesmo com algo faltando ou sobrando, como no design ("Falta escolher" mostra R$ 36,90). É a mesma `priceProduct`, sem os limites do grupo, então um item aceito tem sempre o preço do servidor. Se o preço ainda é zero e falta uma escolha, o botão fica sem preço, porque "R$ 0,00" enganaria.

### D5. Controle de cada grupo

| Grupo | Controle |
|---|---|
| Exatamente 1, em todo tamanho | Escolha única |
| Aceita repetição e mais de 1 | Botão "+", que vira contador |
| Os demais | Caixa de seleção; no máximo, as outras ficam desligadas |

O design desenha a borda opcional da pizza ("Até 1") como escolha única. Uma escolha única não pode ser desfeita, então aqui ela é uma caixa de seleção. O mantenedor aprovou a diferença em 2026-12-31.

A marca "Obrigatório" some quando o mínimo é atingido e dá lugar ao contador. Em escolha única, fica, como no design.

### D6. Mudança com a montagem pela metade

A página do produto usa a mesma releitura do cardápio: a cada 60 s, enquanto visível, e ao voltar depois de 30 s. O script guarda as escolhas antes da troca e as devolve depois.

| O que mudou | O que o cliente vê | As escolhas |
|---|---|---|
| Produto esgotou | "Este produto acabou", com o link do cardápio, e "Adicionar" desligado | Ficam. Se ele voltar, a montagem continua |
| Opção escolhida esgotou | "Parte da sua escolha acabou", com os nomes | Só ela sai. Se faltar algo, vale o erro do grupo |
| Tamanho escolhido esgotou | O mesmo aviso, com o nome do tamanho | O tamanho sai, e o cliente escolhe outro. O resto fica |
| Opção não escolhida esgotou | A marca "Esgotado" na linha | Ficam |
| Loja fechou ou pausou | O aviso do cardápio, com a hora em que abre | Ficam, e "Adicionar" continua |
| Preço mudou | O preço novo na linha e no botão | Ficam |

| Alternativa | Por que não |
|---|---|
| Manter a opção esgotada marcada, com erro | Obriga a desmarcar algo que já não pode ser pedido |
| Trocar o tamanho sozinho pelo próximo | Muda o preço sem o cliente pedir |
| Conferir só ao tocar em "Adicionar" | Ele monta tudo antes de saber que acabou, e o toque espera a rede |

Os avisos de produto esgotado e de escolha perdida ficam presos abaixo do topo, porque o cliente costuma estar no meio da página. O de escolha perdida sai com "Entendi" ou ao tocar em "Adicionar".

Os avisos de escolha perdida e de loja fechada usam o componente aprovado, mas o design não os tem nesta página. O mantenedor aprovou os dois em 2026-12-31. O título "O Duplo bacon acabou agora" virou "Este produto acabou", porque o artigo depende do nome e quem abre um link antigo não viu acabar.

### D7. A montagem termina em um evento

"Adicionar" confere a escolha e, se ela é válida, dispara `item-ready` no formulário:

```ts
{ item: { productId, variantId?, options, quantity, note? }, unitPrice }
```

`item` é o `OrderRequestItem` do contrato, sem tradução. `unitPrice` é o que o cliente viu, para o carrinho perceber que o preço mudou. O evento só sai com uma escolha válida.

`site-cart` escuta o evento, guarda o item e abre o carrinho. **Até lá, o toque com a escolha completa não mostra nada.** Descartado: um aviso provisório de "adicionado", que seria mentira.

Editar um item, com o botão "Salvar" do design, é de `site-cart`, que sabe qual item é.

### D8. Todo produto vem do cardápio

`StoreProducts` sai, e a página do produto procura em `StoreMenus`. Assim, `bff-storefront` troca uma origem só, e o cardápio e a montagem não divergem.

### D9. Foto

Uma foto, com prioridade alta e espaço reservado: 240 px de altura no celular e 520 px no computador, ao lado das opções. Em tela de densidade 3, é pedida como em densidade 2, como a capa em `site-menu`. Produto sem foto não ganha espaço vazio: as opções começam no topo.

### D10. O preço da página contra a tabela de exemplos

Além de `rules-ts/`, um teste no Chrome abre os produtos do contrato e faz na página cada escolha de `product-price.json`. O preço do botão tem de ser o da tabela, que o Kotlin também cumpre. As escolhas inválidas não podem gerar um item.

### D11. Sem ADR

Nada aqui muda a arquitetura do ADR 0011.

## Risks / Trade-offs

- [Entre duas releituras, algo pode esgotar e ir para o carrinho] → o carrinho tem o aviso "Item esgotou" no design, e o servidor recusa o pedido.
- [Produto apagado responde 404, e a página aberta continua como estava] → o servidor recusa o pedido. Rever em `site-integration`.
- [A observação é texto do cliente e pode ter dado pessoal] → a página não a guarda nem a registra. `site-cart` decide como guardá-la no navegador.
- [HTML maior quando há muitos tamanhos] → só grupos que mudam repetem o texto, e ele comprime bem.

## Migration Plan

Só há acréscimos. Para voltar atrás, reverter os PRs.
