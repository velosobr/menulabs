# Design

## Context

- Ver `proposal.md` para a motivação. O ADR 0011 pede HTML completo no servidor e script sem texto.
- `POST /api/storefront/stores/{slug}/orders` já existe e exige `Idempotency-Key`. O backend ainda ignora a chave: repetir o envio cria outro pedido.
- O backend não tem consulta de um pedido só, e não pode mudar neste chunk.
- As telas aprovadas estão em `docs/design/`: checkout e acompanhamento.

## Goals / Non-Goals

**Goals:**
- Um pedido real, do navegador ao banco.
- Nome e celular só viajam no corpo do pedido.
- Nunca prometer ao cliente algo que o sistema ainda não faz.

**Non-Goals:**
- Antecipar o checkout. Só entram os componentes que esta página usa.

## Decisions

### D1. A página fica até `site-checkout` substituí-la

Ela usa o endereço que o checkout terá, e os campos, avisos e o envio serão reaproveitados. Apagá-la depois do `m0-gate` jogaria isso fora e deixaria o M1 sem prova do caminho completo por várias ondas. Não há risco de publicação: fora do ambiente local não existe loja nem cardápio, e a página responde 404. Nenhum link leva a ela, para não mudar a página da loja aprovada.

### D2. O produto é o primeiro do cardápio

No ambiente local, é o X-salada. O chunk cita um açaí, mas o backend local não vende açaí, e exemplos novos não seguem a loja do piloto. Usar o cardápio evita um segundo lugar com nome e preço. Um cardápio vazio responde 404.

### D3. O envio precisa de JavaScript

| | Só com script | Também com formulário comum |
|---|---|---|
| Queda de rede | A página continua, com tudo digitado | O navegador mostra a sua página de erro |
| Atualizar depois de enviar | Volta ao formulário vazio | Pode repetir o pedido, porque o backend ainda ignora a chave |
| Caminhos para manter | Um | Dois, com validação e erros também no servidor |

O carrinho e a montagem do M1 vivem no navegador, então um pedido sem script não existiria no produto final. Sem script, a página mostra tudo e avisa por que não envia.

O botão nasce desligado e o script o liga. O formulário declara `POST`. Sem isso, um toque antes de o script carregar poria nome e celular no endereço da página.

### D4. Uma chave por formulário, um envio por vez

A chave nasce no primeiro envio e vale até o pedido ser gravado, como o contrato pede. Um envio em andamento ignora outros toques e a tecla Enter. A chave não é guardada no aparelho: recarregar a página começa outro pedido.

### D5. O que o cliente vê quando algo falha

| Situação | O pedido pode existir? | Aviso |
|---|---|---|
| A conexão cai | Sim | "Você está sem internet" |
| Erro 5xx, ou 15 s sem resposta | Sim | "Não conseguimos confirmar o pedido" |
| Recusa 4xx de nome ou celular | Não | Erro no campo |
| Outra recusa 4xx | Não | "O pedido não foi enviado" |

O design aprovado diz "Tente de novo: ele não será duplicado". Hoje isso é falso. Até `be-orders`, o aviso diz que a loja pode receber dois pedidos, e nada é reenviado sozinho.

### D6. Depois do envio

A mesma página troca o formulário pelo "Pedido recebido" do acompanhamento aprovado, com número, item, total e endereço da loja. O foco vai para o título. Sai a frase "Esta página se atualiza sozinha", que ainda não é verdade. O `trackingUrl` da resposta não é mostrado, porque leva a uma página que não existe.

Descartado: outro endereço para a confirmação. O BFF não tem de onde reler o pedido, e o identificador atual não pode virar link público.

### D7. O script não tem texto nem calcula preço

Avisos, erros e confirmação já estão no HTML, escondidos. O servidor formata o total; se o preço mudar, o backend recusa o pedido. O script só escreve o número. Assim, `rules-ts/` continua sem motivo para existir.

### D8. Celular

O campo aceita o formato brasileiro, com ou sem `+55`, e envia no formato do contrato. É formato, não regra: quem valida é o backend.

### D9. Testes

- No BFF: HTML, marca, HTML malicioso, idioma falso e vazamento.
- No Chrome, com respostas simuladas a partir dos exemplos do contrato: envio, toque duplo, queda, recusa e dados pessoais fora do endereço e do aparelho.
- No Chrome, contra o ambiente completo: o pedido aparece na fila da loja. Roda no CI.

### D10. O que o design não previa

Só com componentes e cores aprovados: o aviso para quem está sem JavaScript, os avisos de falha sem confirmação e de recusa, e o texto trocado em D5.

## Risks / Trade-offs

- [Pedido duplicado depois de uma queda] → o aviso diz isso com clareza; `be-orders` resolve.
- [Quem bloqueia JavaScript não compra] → aceito em D3, com aviso na página.
- [`site-checkout` muda muito a página] → só componentes pequenos são reaproveitados; a página em si é descartável.

## Migration Plan

Só há acréscimos. Para voltar atrás, reverter os PRs.
