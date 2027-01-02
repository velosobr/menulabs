# Design

## Context

- Motivação em `proposal.md`. HTML pronto no BFF, script sem texto nem regra própria (ADRs 0004 e 0011).
- O carrinho fica no `localStorage`, um por loja, com a observação só na aba. `refresh.ts` relê a página a cada 60 s.
- O backend guarda a chave de repetição com o pedido, sem prazo, e confere a chave antes de qualquer regra (ADR 0027). Mesma chave e mesmo conteúdo: o mesmo pedido. Outro conteúdo: `IDEMPOTENCY_KEY_REUSED`. Um pedido recusado não gasta a chave.
- As lojas de exemplo do ambiente local só têm retirada, com dinheiro e cartão. Entrega e Pix são testados com a API simulada.

## Goals / Non-Goals

**Goals:**
- Nenhum pedido sai por um valor que o cliente não viu.
- Nenhuma falha perde o carrinho ou cria um segundo pedido.
- Nada do que o cliente digita fica no aparelho sem ele pedir.

**Non-Goals:**
- Garantir que nada mudou no instante do envio. O servidor decide.
- Mostrar o andamento do pedido.

## Decisions

### D1. Bairro em lista, sem CEP

Com taxa por bairro, o cliente escolhe na lista da loja, que já decide a taxa. Com taxa única, digita o bairro, obrigatório, porque quem entrega precisa dele e porque hoje o app não lê uma entrega sem bairro.

| Alternativa | Por que não |
|---|---|
| Busca por CEP em um serviço | Chama terceiros com o endereço do cliente, e um CEP não diz se a loja atende |
| CEP só como texto | Mais um campo que não decide nada |

### D2. Lembrar os dados, só com consentimento

| | |
|---|---|
| O quê | Nome, celular e endereço. Nunca o pagamento, o troco ou a observação |
| Quando | Só depois de um pedido recebido, com a opção marcada |
| Onde | `localStorage`, separado por loja |
| Por quanto tempo | 90 dias desde o último pedido |
| Como apagar | "Apagar deste aparelho", ou desmarcar a opção. Vale na hora. Vencido, some quando o cliente abre qualquer página do site |

| Alternativa | Por que não |
|---|---|
| Não guardar | O design aprovado tem a opção, e quem compra toda semana digita tudo de novo |
| Um registro para todas as lojas | O cliente se surpreende ao ver o endereço em uma loja em que nunca comprou, e o bairro é de cada loja |
| Guardar enquanto digita | Guarda os dados de quem desistiu |
| Deixar com o navegador (`autocomplete`) | Continua ligado, mas não cobre bairro e complemento, e falha no navegador do WhatsApp |
| Sem prazo | O aparelho pode mudar de dono |

"Apagar" também limpa os campos, para quem pegou o aparelho emprestado.

### D3. A chave fica no aparelho até a resposta

A chave nasce no primeiro envio e vai para o `localStorage` da loja **antes** da requisição. É um número aleatório, sem dado do cliente.

| Situação | O que acontece |
|---|---|
| Recarregar ou voltar depois de uma falha | Mesma chave: o servidor devolve o pedido que já tinha |
| Pedido recusado | A chave continua, porque o servidor não a gastou |
| Pedido recebido | A chave some, junto com o carrinho |
| Carrinho ou dados alterados depois de uma falha | Mesma chave. Se o primeiro envio chegou, o servidor responde `IDEMPOTENCY_KEY_REUSED`, e a página diz que o pedido anterior já está com a loja |
| O cliente pede outro mesmo assim | Chave nova |
| Passaram 2 horas da falha | Chave nova |

| Alternativa | Por que não |
|---|---|
| Uma chave por abertura da página, como hoje | Recarregar depois de uma queda cria outro pedido |
| `sessionStorage` | Duas abas têm duas chaves, e o navegador do WhatsApp fecha a aba |
| Chave nova quando o carrinho muda | Se o primeiro envio chegou, a loja recebe dois pedidos em silêncio |
| Sem prazo | Repetir o almoço de ontem devolveria o pedido de ontem como se fosse novo |

**Mesmo envio, mesmo conteúdo.** Se nada foi editado, a nova tentativa repete o corpo anterior sem conferir preço ou horário de novo: quem já teve o pedido gravado nunca o vê recusado. O corpo fica só na memória da página.

**Duas abas.** Um envio espera o da outra aba (`navigator.locks`). Depois da espera, relê o carrinho; se ele esvaziou, não envia.

### D4. O que muda durante o checkout

A página guarda em memória o que o cliente viu: itens, preços e taxa. Ao tocar em enviar, compara com o cardápio atual. Quando o servidor recusa, relê a página antes de comparar.

| O que mudou | O que o cliente vê |
|---|---|
| Preço, taxa ou item que acabou | Diálogo com o total novo, o anterior e o motivo. Ele envia ou revê o pedido |
| Loja fechou ou pausou | Diálogo. O pedido fica no carrinho |
| Bairro saiu da lista | Aviso e erro no campo, com "Retirar na loja" se a loja tem retirada |
| Entrega abaixo do mínimo | O aviso do carrinho, e a entrega não é enviada |
| Muitas tentativas | Aviso com a espera |
| Recusa que a página não sabe explicar | "O pedido não foi enviado", com o caminho para o carrinho |

Descartado: enviar com o total novo sem perguntar, e abrir o diálogo enquanto o cliente digita. O resumo muda na hora; a pergunta vem no envio.

### D5. Abrir sem um pedido válido

| Ao abrir | O que acontece |
|---|---|
| Carrinho vazio | "Seu pedido começa no cardápio", como no carrinho |
| Nada que possa ser pedido: tudo acabou, loja fechada, linhas demais | Volta ao carrinho, que já explica cada caso |
| Parte dos itens acabou | O aviso do carrinho, e o resumo sem eles |
| Observação perdida | O item leva o aviso "A observação não ficou guardada", com o caminho para editar |
| Entrega abaixo do mínimo, com retirada | Retirada já escolhida |

### D6. Depois do envio

A confirmação fica no mesmo endereço, com número, itens, total, e onde e como pagar. `site-tracking` a troca pela página do pedido.

Um resumo dela, sem dado do cliente nem observação, fica na aba. Recarregar mostra o pedido, e não um carrinho vazio que levaria a pedir de novo. Some quando o cliente põe outro item no carrinho.

Com Pix, diz que a loja ainda não confirmou o pagamento. Nenhuma loja real aceita Pix antes de `be-payments`.

### D7. Regras

`priceOrder`, de `rules-ts/`, valida o pedido antes do envio, e cada código vira o erro de um campo. Nenhuma regra nova no script. O troco é digitado como texto, com ou sem centavos.

### D8. Elementos nativos

Entrega e pagamento são `radio`, o bairro é `select` e os diálogos são `dialog`. Teclado, foco e leitor de tela vêm do navegador. O design desenha a escolha da entrega como dois botões; a aparência é a mesma.

### D9. Formas de pagamento nas páginas

`StoreMenu` ganha `paymentMethods`, que o contrato já tem. A primeira aceita vem marcada. Sem nenhuma, não há envio.

### D10. Situações fora do design

O mantenedor as aprovou em 2027-01-02. Ficam no último PR, com os componentes aprovados: bairro ainda não escolhido, entrega abaixo do mínimo, item que acabou, observação perdida, pedido anterior que já chegou, recusa sem explicação e loja sem pagamento. O campo de bairro digitado entra com a entrega, porque usa o mesmo campo do design, e também vai para a aprovação.

### D11. Sem ADR

Nada aqui muda a arquitetura dos ADRs 0011 e 0027. O número 0028 fica livre.

## Risks / Trade-offs

- [A loja fecha depois de uma falha, e o cliente recarrega] → a página não sabe se o primeiro envio chegou e mostra a loja fechada. O pedido, se gravado, está com a loja.
- [Navegador que bloqueia o armazenamento] → não há carrinho, então não há checkout.
- [Aparelho compartilhado com os dados lembrados] → só com a opção marcada, por loja, e apagar está à vista.
- [Cardápio das páginas diferente do backend até `bff-storefront`] → o servidor recusa com o total dele, e nada é cobrado.

## Migration Plan

Só páginas e scripts. Para voltar atrás, reverter os PRs. O que ficou guardado nos navegadores é ignorado.
