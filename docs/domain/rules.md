# Regras do domínio

Valem para backend, BFF, app, site e painel web. Os casos de teste estão em [`domain-examples/`](../../domain-examples/README.md), e uma regra só muda junto com eles.

Situação: decididas por delegação em 26/12/2026. As hipóteses a confirmar com o mantenedor estão na última seção.

## Glossário

| Português | Código | O que é |
|---|---|---|
| Loja | `Store` | Negócio que vende |
| Usuário | `User` | Pessoa com conta no painel |
| Vínculo | `Membership` | Papel de um usuário em uma loja |
| Categoria | `Category` | Seção do cardápio |
| Produto | `Product` | Item à venda |
| Tamanho | `ProductVariant` | Versão do produto, com preço e limites próprios |
| Grupo de opções | `OptionGroup` | Conjunto de escolhas com limites |
| Opção | `Option` | Uma escolha, com preço adicional |
| Modelo visual | `AssemblyTemplate` | Desenho da montagem animada, adiada para o M3. O contrato já tem `ACAI_CUP` |
| Pedido | `Order` | Compra feita em uma loja |
| Item do pedido | `OrderItem` | Linha do pedido |
| Opção escolhida | `SelectedOption` | Opção e quantidade em um item |
| Evento do pedido | `OrderEvent` | Registro de uma mudança |
| Pagamento | `Payment` | Situação do dinheiro, separada do pedido |
| Área de entrega | `DeliveryArea` | Bairro atendido e sua taxa |
| Entregador | `Courier` | Quem entrega (M2) |

| Tipo | Valores no código |
|---|---|
| Entrega ou retirada | `DELIVERY`, `PICKUP` |
| Meio de pagamento | `PIX`, `CASH`, `CARD` |
| Momento do pagamento | `UPFRONT` (Pix), `ON_HANDOVER` (dinheiro e cartão) |
| Motivo de recusa ou cancelamento | `CUSTOMER_REQUEST`, `ITEM_UNAVAILABLE`, `STORE_OVERLOADED`, `OUT_OF_DELIVERY_AREA`, `NOT_PAID`, `OTHER` (exige texto) |

## Dinheiro

- Inteiros na menor unidade da moeda: `1500` é R$ 15,00.
- Cada loja tem uma moeda (ISO 4217). Um pedido nunca mistura moedas.
- Não há percentuais no M1, então não há arredondamento.

## Preço do produto

`preço unitário = preço do tamanho ou do produto + soma dos grupos`

- Produto com tamanhos exige exatamente um. O tamanho pode trocar o mínimo, o máximo e os inclusos de cada grupo.
- As quantidades escolhidas em um grupo, somadas, ficam entre o mínimo e o máximo.
- A mesma opção só se repete em grupos que permitem.
- **Inclusos:** com N unidades inclusas, as N mais caras saem de graça e as demais são cobradas.
- Item esgotado ou inexistente é recusado. Um grupo obrigatório que não pode mais ser preenchido torna o produto indisponível.
- Nenhuma forma de montagem muda estas regras.

**Exemplo:** copo de R$ 20 com 3 inclusos e opções de R$ 2, R$ 2, R$ 3 e R$ 5. Ficam inclusas a de R$ 5, a de R$ 3 e uma de R$ 2. O copo sai por R$ 22.

**Por que as mais caras:** acrescentar uma opção nunca aumenta o total além do preço dela. Quem não quer dar um item caro o coloca em outro grupo.

## Produto em destaque

- A loja pode destacar um produto por categoria. Destacar outro substitui o anterior.
- O destaque aparece primeiro na categoria, com a foto grande. Sem foto, aparece primeiro, no tamanho comum.
- Esgotado, aparece como os outros e volta ao destaque quando ficar disponível.
- Sem destaque escolhido, todos os produtos têm o mesmo tamanho. O sistema nunca escolhe pela loja.
- Mudar o produto de categoria ou excluí-lo remove o destaque.
- O destaque não muda preço nem regra do pedido.

## Total do pedido

`total = soma dos itens + taxa de entrega`

- O servidor sempre recalcula. O cliente envia o total que viu só para comparação; se for diferente, para mais ou para menos, o pedido volta para revisão.
- **Pedido mínimo:** compara com o subtotal, sem a taxa, e só vale para entrega.
- **Taxa:** valor fixo ou por bairro, escolhido de uma lista. Zero é válido. Retirada não tem taxa.
- **Troco:** só em dinheiro, opcional, nunca menor que o total.

### Cálculos de pedidos de açaí

Cardápio e preços **ilustrativos**, não os do Açaí do Brunão.

| Caso | Itens | Subtotal | Taxa | Total | Troco |
|---|---|---:|---:|---:|---:|
| `delivery-with-fixed-fee` | 2 × Copo de açaí 500 ml (Granola, Banana, Morango, Creme de avelã) a R$ 22,00 | R$ 44,00 | R$ 5,00 | R$ 49,00 | — |
| `pickup-has-no-fee` | 2 × Copo de açaí 500 ml (Granola, Banana, Morango, Creme de avelã) a R$ 22,00 | R$ 44,00 | R$ 0,00 | R$ 44,00 | — |
| `several-lines` | 1 × Copo de açaí 500 ml (Granola, Banana, Morango, Creme de avelã) a R$ 22,00<br>1 × Vitamina (Manga) a R$ 13,00<br>3 × Água a R$ 4,00 | R$ 47,00 | R$ 5,00 | R$ 52,00 | — |
| `fee-by-neighborhood` | 1 × Copo de açaí 500 ml (Granola, Banana, Morango, Creme de avelã) a R$ 22,00 | R$ 22,00 | R$ 4,00 | R$ 26,00 | — |
| `equal-to-minimum` | 5 × Água a R$ 4,00 | R$ 20,00 | R$ 5,00 | R$ 25,00 | — |
| `cash-with-change` | 2 × Copo de açaí 500 ml (Granola, Banana, Morango, Creme de avelã) a R$ 22,00 | R$ 44,00 | R$ 5,00 | R$ 49,00 | R$ 51,00 |

## Estados do pedido

```mermaid
stateDiagram-v2
    [*] --> RECEIVED
    RECEIVED --> ACCEPTED
    RECEIVED --> REJECTED: motivo
    ACCEPTED --> PREPARING: Pix confirmado
    PREPARING --> READY
    READY --> OUT_FOR_DELIVERY: entrega
    READY --> COMPLETED: retirada paga
    OUT_FOR_DELIVERY --> COMPLETED: pagamento confirmado
    ACCEPTED --> CANCELLED: motivo
    PREPARING --> CANCELLED: motivo
    READY --> CANCELLED: motivo
    OUT_FOR_DELIVERY --> CANCELLED: motivo
    REJECTED --> [*]
    CANCELLED --> [*]
    COMPLETED --> [*]
```

| Português | Código |
|---|---|
| Recebido | `RECEIVED` |
| Aceito | `ACCEPTED` |
| Em preparo | `PREPARING` |
| Pronto | `READY` |
| Saiu para entrega | `OUT_FOR_DELIVERY` |
| Concluído | `COMPLETED` |
| Recusado | `REJECTED` |
| Cancelado | `CANCELLED` |

- Só a loja muda o estado. O cliente pede o cancelamento pela conversa.
- O sistema não muda nem expira pedidos sozinho no M1.
- Pedir o estado atual tem sucesso e não cria registro.
- Cada mudança registra quem, quando, de, para e motivo.
- Dinheiro e cartão são confirmados quando a loja declara que recebeu, o que pode acontecer junto com a conclusão.

## Estados do pagamento

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> CONFIRMED: loja confirma
    CONFIRMED --> PENDING: correção
    CONFIRMED --> REFUNDED: loja devolveu
    REFUNDED --> [*]
```

| Mudança | Estados do pedido em que é permitida |
|---|---|
| `PENDING` para `CONFIRMED` | Todos |
| `CONFIRMED` para `PENDING` | `RECEIVED`, `ACCEPTED`, `REJECTED`, `CANCELLED` |
| `CONFIRMED` para `REFUNDED` | `REJECTED`, `CANCELLED`, `COMPLETED` |

Cancelar não muda o pagamento. Um pedido recusado ou cancelado com pagamento `CONFIRMED` tem **devolução pendente**, um valor calculado. A loja devolve por fora e marca `REFUNDED`, sempre pelo valor integral.

## Loja aberta

- Aberta quando não está pausada e a hora local da loja está em um dos intervalos semanais. O início conta, o fim não.
- Fim menor ou igual ao início termina no dia seguinte. `00:00` a `00:00` são 24 horas.
- Intervalos podem se encostar, mas não se sobrepor.
- No dia em que o relógio muda, um horário que não existe vale no instante da mudança, e um que se repete vale na primeira vez.
- Sem horários, fica fechada. A pausa prevalece sobre o horário e dura até a loja retomar.
- Vale o instante em que o servidor recebe o pedido, sem tolerância. O carrinho é preservado.

## Limites

| Campo | Limite |
|---|---|
| Linhas do pedido e unidades por linha | 1 a 50 |
| Grupos por produto | até 20 |
| Máximo de um grupo | 1 a 30 |
| Inclusos de um grupo | de 0 até o máximo |
| Preço ou taxa | 0 a 9.999.999 na menor unidade |
| Subtotal | maior que 0 |
| Observação do item | até 200 caracteres |
| Intervalos na semana da loja | até 50 |
| Bairros da loja | 1 a 200, com nomes diferentes |

## Contato e endereço da loja

- **WhatsApp:** opcional, no formato internacional. Sem ele, o site não mostra a conversa.
- **Endereço:** obrigatório para oferecer retirada. O cliente o vê no site.
- **Recebedor do Pix:** nome e cidade, obrigatórios com a chave, porque fazem parte do código Pix.

## Marca da loja

A loja informa um nome, uma cor em `#RRGGBB` e, se tiver, um logo e uma foto de capa. Sem capa, o topo da página usa a cor da loja. Sem cor, vale `#17202A`.

O fundo do botão principal é sempre a cor da loja. O resto se adapta a ela, com o contraste do WCAG 2.2:

| Saída | Regra |
|---|---|
| Texto do botão | Branco se o contraste for de pelo menos 4,5; senão, preto |
| Botão pressionado | 12% de preto quando o texto é branco; 12% de branco quando é preto |
| Contorno do botão | Só quando a cor tem contraste menor que 3 com algum fundo da página: a mistura com menos preto que atinge 3 em todos |
| Texto e link | A mistura com menos preto que atinge 4,5 em todos os fundos. Sem preto, se a cor já atinge |
| Fundo selecionado | 8% da cor sobre branco |

- Em fundo escuro, a mistura é com branco. O M1 não tem tema escuro.
- A mistura vai de 0% a 100%, em passos de 1%. Cada canal é `floor((cor × (100 − n) + alvo × n + 50) / 100)`.
- O contraste é comparado sem arredondar.
- **Monograma**, para loja sem logo: a primeira letra ou o primeiro número da primeira e da última palavra, em maiúsculas. Palavra sem letra nem número é ignorada.

## Erros

O domínio devolve código, campo e parâmetros. O texto fica nos clientes. Os erros voltam juntos, com três exceções: produto indisponível encerra a avaliação do item; sem tamanho válido, os grupos não são avaliados; e com erro em algum item, mínimo, total e troco não são avaliados.

| Assunto | Códigos |
|---|---|
| Loja e entrega | `STORE_CLOSED`, `STORE_PAUSED`, `FULFILLMENT_NOT_AVAILABLE`, `NEIGHBORHOOD_NOT_SERVED`, `BELOW_MINIMUM_ORDER` |
| Itens | `EMPTY_ORDER`, `TOO_MANY_ITEMS`, `INVALID_QUANTITY`, `INVALID_SUBTOTAL`, `PRODUCT_UNAVAILABLE`, `VARIANT_REQUIRED`, `VARIANT_UNAVAILABLE`, `OPTION_UNAVAILABLE`, `OPTION_NOT_REPEATABLE`, `GROUP_BELOW_MIN`, `GROUP_ABOVE_MAX` |
| Total e pagamento | `TOTAL_CHANGED`, `PAYMENT_METHOD_NOT_AVAILABLE`, `CHANGE_BELOW_TOTAL`, `CHANGE_NOT_APPLICABLE` |
| Marca | `BRAND_COLOR_INVALID` |
| Mudanças de estado | `INVALID_ORDER_TRANSITION`, `INVALID_PAYMENT_TRANSITION`, `PAYMENT_NOT_CONFIRMED`, `REASON_REQUIRED` |

## O que o pedido guarda

Do momento da compra: nomes do produto, do tamanho, dos grupos e das opções; preço unitário, quantidade, unidades inclusas e valor cobrado; subtotal, taxa, total, moeda e nome do bairro. Mudar o cardápio não muda pedidos antigos.

Do cliente: nome, telefone, observação dos itens e, na entrega, o endereço. Quem acompanha o pedido pelo link não vê nenhum deles.

## Pedido manual

- Ignora loja fechada e pausa. Abaixo do mínimo, só avisa.
- Mantém preços, limites, itens esgotados e bairros atendidos. Só aceita itens do cardápio.
- Nasce `RECEIVED` e já passa a `ACCEPTED`, sem alerta sonoro. O telefone é opcional.
- Qualquer pessoa com vínculo com a loja pode lançar.

## Fora do M1

Desconto, cupom, gorjeta, fiado, item avulso, agendamento e cancelamento pelo cliente. Pizza meio a meio entra no M2 como uma regra de preço por grupo.

## Hipóteses a confirmar

**Regras**
- O lojista aceita que as opções mais caras sejam as inclusas.
- Não preparar com Pix pendente é aceitável, inclusive para cliente conhecido.
- O piloto não precisa de fiado, desconto nem item avulso.
- Cancelamento só pela loja é suficiente.

**Açaí do Brunão**
- Tem acompanhamentos inclusos, tamanhos que mudam preço e limites, e porções repetidas.
- Faz entrega e retirada. Falta saber se a taxa é fixa ou por bairro, o pedido mínimo e os horários.
- Faltam cardápio, preços e pedidos reais para substituir os valores ilustrativos.
