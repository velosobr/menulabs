# Design

## Context

- Motivação em `proposal.md`. HTML pronto no BFF, script sem texto nem regra própria (ADRs 0004 e 0011).
- `product.ts` dispara `item-ready`, com o `OrderRequestItem` do contrato e o preço unitário visto.
- `refresh.ts` relê a página a cada 60 s e troca só o que mudou.
- Todas as lojas ficam no mesmo endereço (`/{loja}`), então dividem o armazenamento do navegador.
- O checkout atual é o da fatia fina: vende sempre o primeiro produto, para retirada.

## Goals / Non-Goals

**Goals:**
- O carrinho nunca mostra um total que o servidor não cobraria, nem troca um preço sem avisar.
- Nada do que o cliente escolheu ou escreveu se perde em silêncio.
- `site-checkout` começa de um pedido válido.

**Non-Goals:**
- Garantir que nada mudou no instante do envio. O servidor decide.
- Levar o carrinho de um aparelho para outro.

## Decisions

### D1. O carrinho fica no `localStorage`, um por loja, por 7 dias

A chave leva o identificador da loja no link. Sete dias contam da última mudança e cobrem uma loja que só abre no fim de semana. Um carrinho vencido é apagado quando o cliente abre qualquer página do site.

| Alternativa | Por que não |
|---|---|
| `sessionStorage` | O navegador do WhatsApp fecha a aba ao voltar para a conversa, e o pedido some |
| 24 horas | Perde o pedido montado com a loja fechada, que o design promete guardar |
| Sem prazo | O cliente reencontra meses depois um pedido de que não lembra |
| No servidor | Pede identificação, e PED-01 é pedir sem conta |

**Várias lojas:** cada uma tem o seu, e um não aparece no outro. Descartado: um carrinho só, que obrigaria a apagar o anterior.

**Várias abas:** cada mudança lê, altera e grava de uma vez, sem cópia na memória, e as outras abas se atualizam. Assim uma aba não apaga o que a outra acrescentou.

**Loja que troca de link:** o carrinho feito no link antigo não vai para o novo. É raro, e o pior caso é montar de novo.

### D2. A observação fica só na aba

A observação vai para o `sessionStorage`. O carrinho guardado registra apenas que ela existe. Se a aba fechar, o item aparece com "A observação não ficou guardada", e o cliente escreve de novo.

| Alternativa | Por que não |
|---|---|
| Junto com o carrinho | Texto que pode ter nome ou problema de saúde ficaria 7 dias em um aparelho que pode ser de outra pessoa |
| Só na memória | Some ao trocar de página, antes de chegar ao pedido |
| Perder sem avisar | "Sem amendoim" que some é risco para a saúde |
| Perguntar no carrinho, e não na montagem | Muda o design aprovado |

É uma exceção à regra do CONTRIBUTING, que passa a dizê-la: só a observação, só na aba, nunca no console nem no endereço.

### D3. Nome, foto e preço vêm do cardápio

O servidor manda o cardápio da loja nos dados da página, como já faz com o produto. O navegador guarda só identificadores, quantidades, o preço visto e os nomes, estes para dizer o que sumiu.

| Alternativa | Por que não |
|---|---|
| Mostrar o que foi guardado | Mostra preço velho e item que acabou |
| Enviar o carrinho para o servidor montar a página | Mais uma ida à rede, e a observação sairia do aparelho antes do envio |
| Buscar o cardápio em JSON | Mais uma ida à rede antes de mostrar qualquer coisa |

A barra "Ver carrinho" soma os preços vistos, porque a página da loja não tem os dados das opções. Se um preço mudou, o carrinho avisa ao abrir.

### D4. O que muda com o carrinho cheio

| O que mudou | O que o cliente vê | O pedido |
|---|---|---|
| Produto esgotou ou sumiu | "Acabou agora" no item, aviso com o nome, só a lixeira | O item sai do total e do pedido, mas fica à vista. Se voltar, conta de novo |
| Tamanho ou opção acabou, ou o limite mudou | "Esta escolha não vale mais", com Editar | Sai do total e do pedido até ser editado |
| Preço mudou | "Antes: R$ 40,90" no item e aviso com a diferença | Vale o preço novo |
| Loja fechou ou pausou | Quando abre, e que o pedido fica guardado | "Continuar" fica desligado e diz por quê |

O preço antigo continua à vista, inclusive depois de recarregar, até o cliente tocar em "Continuar" ou editar o item. Descartado: aceitar o preço novo ao abrir a página, porque recarregar apagaria o aviso.

O design diz "O Duplo bacon subiu". O artigo depende do nome, então fica "Duplo bacon subiu", como em `site-assembly`.

### D5. Itens iguais viram uma linha

São iguais produto, tamanho, opções, em qualquer ordem, e observação. As quantidades se somam até 50; o que passa disso vira outra linha. Uma linha com observação perdida nunca é somada, porque não dá para comparar. Se os preços vistos são diferentes, fica o da linha antiga, para o aviso aparecer.

Descartado: sempre uma linha nova, que esconde um toque repetido e gasta o limite de 50 linhas.

### D6. Editar troca a linha no lugar

"Editar" abre a página do produto com `?item=` e um identificador aleatório da linha. O script devolve as escolhas, e o botão vira "Salvar". A linha é trocada na mesma posição. Se ficou igual a outra, as duas se juntam. Se foi removida em outra aba, "Salvar" a acrescenta.

Escolha que acabou aparece no aviso que `site-assembly` já tem.

### D7. Total

`rules-ts/order-price.ts` tem `priceOrder`, igual ao Kotlin e testada com todos os casos de `order-total.json`, inclusive os que o carrinho não usa. Ao lado, os valores do pedido mesmo quando ele quebra uma regra, para mostrar o total abaixo do mínimo.

| Loja | Linha do meio | Total |
|---|---|---|
| Entrega com taxa única | Entrega, com o valor | Com a taxa, como no design |
| Taxa por bairro | Entrega, "A partir de" | "A partir de", com a menor taxa |
| Só retirada | Retirada, grátis | Sem taxa |

O bairro é escolhido no checkout. Descartado: perguntá-lo aqui, que o design não faz.

### D8. Pedido mínimo

Abaixo do mínimo, o aviso diz quanto falta. Se a loja também tem retirada, "Continuar" funciona, como no design, porque a retirada não tem mínimo. Se ela só entrega, o botão fica desligado: nenhum pedido abaixo do mínimo pode ser aceito.

`Fulfillment`, das páginas, ganha `pickupEnabled`, que o contrato já tem.

### D9. Onde este chunk termina

"Continuar" aceita os preços mostrados e dispara `order-ready`:

```ts
{ items: OrderRequestItem[], subtotal }
```

`items` traz só o que pode ser pedido, com as observações. O evento só sai com um pedido que o servidor poderia aceitar em entrega ou em retirada. **Até `site-checkout`, o toque não mostra nada.** Descartado: abrir o checkout atual, que mostraria outro produto.

`site-checkout` abre a página, lê o mesmo carrinho com `cart.ts` e o esvazia depois do envio.

### D10. A lista é desenhada a partir de modelos do servidor

O HTML traz um `<template>` da linha e de cada aviso, com os textos e lugares marcados como `{name}`. O script preenche e usa a comparação de `refresh.ts` para trocar só o que mudou, sem perder o foco. Nome e observação entram sempre como texto.

Sem JavaScript, a página diz que precisa dele e oferece o cardápio.

### D11. Desfazer

Remover grava na hora. O aviso com "Desfazer" fica 10 segundos, e mais enquanto tem o foco do teclado ou o ponteiro. Desfazer devolve o item à posição dele, com a observação.

### D12. Situações fora do design

Ficam juntas no último PR, com os componentes aprovados. O mantenedor as aprovou em 2026-12-31: escolha que acabou, observação perdida, taxa por bairro, loja que só entrega abaixo do mínimo, loja pausada, mais de 50 linhas, navegador que não guarda e página sem JavaScript.

### D13. Sem ADR

Nada aqui muda a arquitetura do ADR 0011. O número 0021 já é de `be-account-recovery`.

## Risks / Trade-offs

- [Página maior, com o cardápio inteiro nos dados] → comprime bem, não vai para a página da loja, e o CI mede com 52 produtos.
- [Quem usa o mesmo aparelho vê o que foi escolhido] → só nomes de produtos, por 7 dias, sem a observação.
- [Algo muda entre a última releitura e "Continuar"] → o servidor recusa com o erro certo, e `site-checkout` o mostra.
- [Dado guardado por uma versão antiga ou alterado à mão] → o formato tem versão e é conferido na leitura; o que não serve é descartado.

## Migration Plan

Só há acréscimos. Para voltar atrás, reverter os PRs. O que ficou guardado nos navegadores é ignorado.
