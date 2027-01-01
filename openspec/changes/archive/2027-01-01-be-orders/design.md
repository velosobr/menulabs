# Design

## Context

- Motivação em `proposal.md`. `shared/` já calcula o preço com tamanhos, opções, bairro e troco. `StoreMenus` e `StoreOrderRules` já trazem os dados.
- O contrato dos clientes já tem `Idempotency-Key`, `trackingCode`, `address`, `source` e os erros `REQUEST_IN_PROGRESS` e `IDEMPOTENCY_KEY_REUSED`.
- Toda tabela de loja é isolada (ADR 0008). Um código público vira loja por uma tabela pequena, sem política.
- O BFF espera o backend por até 5 segundos.

## Goals / Non-Goals

**Goals:**
- Repetir um envio nunca cria outro pedido, nem quando os dois chegam juntos.
- Mudar o cardápio, a taxa ou o bairro não muda nada em um pedido feito.
- Nenhum dado do cliente sai pela consulta pública nem pelos logs.

**Non-Goals:**
- Reconhecer como repetidos dois pedidos iguais com chaves diferentes.
- Dizer qual item mudou de preço. A página relê o cardápio.

## Decisions

### D1. A cópia fica no pedido: colunas para o que é simples, documento para as opções

| Dado | Onde |
|---|---|
| Tamanho e observação | colunas em `order_items` |
| Grupos e opções, com preço, unidades inclusas e valor cobrado | `groups`, em `jsonb`, em `order_items` |
| Endereço, com o nome do bairro | `address`, em `jsonb`, em `orders` |
| Taxa | a coluna que já existe |

Grupos e endereço são sempre lidos inteiros, como as opções do produto (ADR 0023). O endereço em uma coluna só também deixa `be-privacy` apagá-lo de uma vez.

Descartado: tabelas de grupos e opções, que trariam mais duas consultas por página da fila, sem ninguém que filtre por elas. Guardar só os identificadores também foi descartado, porque o produto pode ser apagado.

Com taxa por bairro, o servidor copia o nome da área e ignora o bairro digitado. Com taxa fixa, vale o que o cliente digitou. Em retirada, um endereço enviado não é guardado. Texto em branco vira ausência.

### D2. A chave de repetição fica na linha do pedido, enquanto o pedido existir

`orders` ganha `idempotency_key` e `request_hash`, com a chave única por loja. A consulta pela chave vem antes de qualquer regra: uma loja que fechou depois do primeiro envio ainda devolve o pedido feito.

| Alternativa | Por que não |
|---|---|
| Tabela de chaves com prazo | Pede uma limpeza loja a loja, e depois do prazo a repetição duplica |
| Memória ou Redis | Um reinício esquece, justamente quando o cliente repete |
| Reconhecer pelo conteúdo | Duas pessoas da mesma casa podem pedir o mesmo |

- **Pedido recusado não gasta a chave.** Nada foi gravado, então o cliente corrige e envia com a mesma.
- **Mesma chave, outro conteúdo:** 422 com `IDEMPOTENCY_KEY_REUSED`. O conteúdo é comparado por um SHA-256 do pedido já lido, sem os campos ausentes. Ordem dos campos e espaços não contam.
- **Mesma chave em outra loja:** são pedidos diferentes. A resposta nunca conta que a chave existe em outro lugar.
- **Origem:** entra no resumo, então a chave de um pedido do site não serve para um manual.
- **A resposta da repetição** é o pedido como está agora, que a loja pode já ter aceitado.

O resumo vem de nome e telefone, então é dado pessoal: `be-privacy` o apaga junto.

### D3. Dois envios ao mesmo tempo esperam um pelo outro

Uma trava do Postgres, feita da loja e da chave, dura até o fim da transação. O segundo espera, encontra o pedido do primeiro e o devolve. Depois de 3 segundos, responde 409 com `REQUEST_IN_PROGRESS`, antes que o BFF desista.

Descartado: responder 409 na hora, porque um toque duplo mostraria um erro ao cliente que acertou. Descartado também deixar só a regra única do banco decidir: o segundo envio passaria pelas regras antes, e poderia receber `STORE_CLOSED` de um pedido que entrou. A regra única continua como segunda barreira.

### D4. Código de acompanhamento com 128 bits, e um resumo dele fora do isolamento

O código tem 16 bytes aleatórios, em 22 caracteres que cabem em um link. Fica no pedido, isolado, porque o painel mostra o link. Fora do isolamento, `orders.tracking_codes` tem só o SHA-256 do código e a loja. Quem lesse essa tabela inteira não abriria nenhum pedido.

A consulta acha a loja pelo resumo e, dentro dela, o pedido pelo código. Uma loja bloqueada responde 404, como nas outras rotas públicas.

Descartado: usar o ID do pedido, que aparece no painel e em outras rotas; pôr a loja dentro do código, que a revelaria; e um usuário do banco sem isolamento só para essa busca.

O código não vence. `site-tracking` decide se a página deixa de mostrar o pedido.

### D5. A consulta pública não mostra a observação

Mostra número, estado, itens, valores e pagamento. Não mostra nome, telefone, endereço nem a observação: ela é texto livre, que pode ter um nome ou um problema de saúde, e links são encaminhados. No contrato, `note` vai como `null`, e a resposta do envio segue a mesma regra.

Descartado: mostrar a observação para o cliente conferir. Ele a confere antes de enviar.

### D6. Preço que mudou com o carrinho aberto

Continua 422 com `TOTAL_CHANGED` e os dois totais, para mais ou para menos, junto com os outros problemas. Preço de item enviado pelo cliente não existe no contrato e é ignorado.

### D7. Pedido manual

| | Site | Manual |
|---|---|---|
| Rota do backend | `POST /stores/{storeId}/orders`, pública | `POST /stores/{storeId}/manual-orders`, com sessão |
| Quem | qualquer pessoa | quem tem vínculo com a loja |
| Loja fechada ou pausada | recusa | aceita |
| Abaixo do mínimo | recusa | aceita; o painel, que tem o mínimo, avisa |
| Item fora do cardápio ou esgotado, bairro não atendido, pagamento não aceito | recusa | recusa |
| Telefone | obrigatório | opcional |
| Começa | `RECEIVED`, versão 1 | `ACCEPTED`, versão 2 |

Item fora do cardápio não entra, como nas regras do domínio: o preço viria de quem digita, e a cópia não teria de onde sair. A loja pode criar o produto.

A rota é outra porque a do site é pública. Uma rota só, que mudasse com a sessão, esconderia do dono uma sessão vencida: o pedido dele entraria como se fosse do site.

Quem lançou é gravado em `be-order-lifecycle`, com o registro das mudanças.

### D8. Pedidos antigos

A migração dá a cada um um código aleatório, a origem `STOREFRONT`, nenhum grupo e nenhum endereço, porque todos eram de retirada. Ficam sem chave de repetição.

### D9. O que muda no BFF

Agora: repassar o pedido completo, usar o código no link, e entregar ao painel origem, endereço e itens completos. Fica para `bff-storefront` a consulta pública, e para `bff-panel-operations` o pedido manual.

## Risks / Trade-offs

- [Muitos envios com a mesma chave ocupam conexões] → a espera acaba em 3 segundos, e o BFF limita os pedidos por rede e loja.
- [Um campo novo no pedido mudaria o resumo] → campos ausentes não entram nele. Só uma repetição que atravessa uma publicação que muda um campo presente receberia 422.
- [O site ainda avisa que repetir pode duplicar] → o texto é de `site-checkout`, e o resumo do projeto registra quando trocar.
- [O pedido manual abaixo do mínimo não avisa pela API] → o painel recebe o mínimo nos ajustes da loja.

## Migration Plan

As migrações só acrescentam e completam linhas. O backend novo atende ao BFF atual, que já envia a chave e ignora campos que não conhece. O BFF novo precisa do backend novo. Voltar atrás pede só as versões anteriores dos programas, desde que nenhum pedido manual sem telefone exista e que as colunas novas obrigatórias ganhem um valor padrão.
