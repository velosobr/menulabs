# Design

## Context

- Ver `proposal.md` para a motivação. As regras de abertura, preço e pedido mínimo já estão decididas em `docs/domain/rules.md` e nas especificações `store-availability` e `order-pricing`. O pedido mínimo só vale para entrega, e esta mudança não altera isso.
- `shared/` já calcula taxa, mínimo e total. Falta quem diga os ajustes da loja.
- O contrato devolve a loja inteira em cada edição, e o perfil já tem versão (ADR 0018).
- O BFF repassa os erros do backend e só entende números em `params`.

## Goals / Non-Goals

**Goals:**
- Pausar com um toque, sempre, mesmo com alguém editando os ajustes.
- O pedido lê todos os ajustes de uma vez, sem misturar duas edições.
- O endereço, que pode ser a casa do dono, só aparece para quem precisa dele.

**Non-Goals:**
- Feriados, horário especial em uma data e pausa com hora para acabar.
- Interpretar nomes de bairro ou calcular distância.

## Decisions

### D1. Uma versão por formulário, e nenhuma para a pausa

Horários e entrega são formulários separados, então cada um tem a sua versão: `hoursVersion` e `fulfillmentVersion`. Editar sobre uma versão antiga é `EDIT_CONFLICT`, como no perfil.

A pausa é um botão, e o pedido diz o estado desejado. Repetir dá no mesmo, e o último toque vale. Com versão, a loja lotada poderia receber uma recusa justamente quando precisa parar. Pausar também não muda as outras versões.

Uma versão única para os três ajustes foi descartada: salvar a taxa derrubaria a edição do horário.

`version` é obrigatório. É uma quebra, permitida em `0.x` com versão nova (ADR 0006), e nenhum cliente salva esses ajustes.

### D2. Uma linha por loja, com horários e entrega em documentos

`stores.settings` tem uma linha por loja: a pausa, as duas versões, e horários e entrega em `jsonb`. Cada ajuste é salvo e lido inteiro, como as opções do produto (ADR 0023). O pedido faz uma leitura e nunca vê metade de uma edição. Cada comando grava só as suas colunas.

Fica fora de `stores.profiles` para a pausa não esperar uma edição da marca, que trava a linha do perfil. A migração cria a linha das lojas que já existem.

Tabelas de horários e de bairros foram descartadas: trariam a conferência do banco, ao custo de várias leituras por pedido e de apagar e gravar tudo a cada edição.

### D3. Regras de horário em `:backend:stores`

Só o backend decide se a loja está aberta. Site, painel e app recebem a resposta pronta. Em `shared/`, o cálculo exigiria uma biblioteca de fusos no app, sem ninguém que a usasse. No backend, `java.time` basta. Os exemplos de `domain-examples/` rodam lá como testes.

### D4. Intervalos viram instantes

Para cada dia, de ontem a 14 dias adiante, o início e o fim do intervalo viram instantes no fuso da loja. A loja está aberta se agora está entre os dois.

- **Meia-noite:** fim até o início cai no dia seguinte. Por isso a conta começa em ontem.
- **Relógio que adianta:** um horário que não existe naquele dia passa a ser o instante da mudança.
- **Relógio que atrasa:** vale a primeira vez que o horário aparece. Comparar só a hora local reabriria a loja depois de fechar.
- **Duas semanas:** um intervalo inteiro dentro da hora que não existe some, e a próxima abertura é na semana seguinte.
- **Mudança de fuso:** os horários são locais. Se o fuso da loja mudar, valem os mesmos horários no fuso novo.

### D5. O que é recusado ao salvar

| Ajuste | Recusa |
|---|---|
| Horários | mais de 50 intervalos, hora fora de `HH:mm`, sobreposição, inclusive com o dia seguinte e na virada da semana |
| Entrega | taxa ou mínimo fora de 0 a 9.999.999, mais de 200 bairros, nenhum bairro, identificador ou nome repetido |
| Retirada | ligada sem endereço |

Todos são 400 com o caminho do campo, sem código novo. Um campo ausente também: sem isso, um corpo vazio retomaria a loja.

Nomes de bairro são comparados sem espaços nas pontas e sem diferença de maiúsculas. Dois "Centro" com taxas diferentes confundiriam o cliente.

Uma loja sem entrega nem retirada é válida. É assim que ela nasce, e ela não recebe pedidos.

### D6. Bairro identificado pelo painel

O contrato já diz que o painel cria o identificador. Ele só vale dentro da loja, então o bairro de outra loja é um bairro que não existe. Mudar o nome mantém o identificador.

Apagar um bairro não mexe em pedidos: `be-orders` copia o nome e a taxa. Um carrinho com o bairro apagado recebe `NEIGHBORHOOD_NOT_SERVED`, e o cliente escolhe outro.

### D7. O pedido e a loja que mudou

O pedido usa os ajustes do momento em que chega ao servidor, sem tolerância:

| O que mudou com o carrinho aberto | Resposta |
|---|---|
| Fechou | `STORE_CLOSED`, com a próxima abertura |
| Pausou | `STORE_PAUSED` |
| Taxa | `TOTAL_CHANGED`, com os dois totais |
| Mínimo | `BELOW_MINIMUM_ORDER` |
| Bairro apagado | `NEIGHBORHOOD_NOT_SERVED` |

Vêm juntos com os outros problemas do pedido. Um pedido já aceito não muda quando a loja pausa ou fecha.

`params` só aceita números, no contrato e no BFF. A próxima abertura vai em segundos desde 1970. Um campo de texto novo faria o BFF atual responder 500.

### D8. Entrega só depois do endereço

O pedido ainda não guarda endereço nem bairro. Aceitar uma entrega assim cobraria por algo que a loja não consegue entregar. Até `be-orders`, a rota de pedido trata toda loja como só retirada. As regras com taxa ficam prontas em `StoreOrderRules`, e os testes calculam com elas.

### D9. Meios de pagamento atrás de uma interface

`StorePaymentMethods`, em `:common`, diz o que a loja aceita. Até `be-payments`, a resposta é temporária: dinheiro e cartão no ambiente local, nada fora dele. Nunca Pix, que precisa da chave.

Aceitar dinheiro e cartão em toda loja foi descartado: a loja não disse que tem máquina de cartão. Esquecida, a configuração temporária recusa pedidos, em vez de aceitar o que não devia.

### D10. Endereço da loja

O dono sempre vê o endereço. A consulta pública só o traz com a retirada ligada. Ele não vai para logs nem rastreamento, e o teste de vazamento passa a conferir.

### D11. Lojas de exemplo

Abertas todos os dias, de `00:00` a `00:00`, com retirada no endereço que o BFF já mostra. Assim o ambiente local e o CI aceitam pedidos a qualquer hora. Só um ajuste na versão 1, nunca editado, recebe o exemplo. Isso cobre um banco antigo e preserva o que alguém mudou.

## Risks / Trade-offs

- [Um pedido em andamento quando a loja pausa ainda pode entrar] → Vale o instante em que chegou. A loja recusa pelo painel.
- [O banco não confere o conteúdo dos documentos] → Só entra o que a validação aceitou.
- [Dois toques opostos na pausa, em telas diferentes] → Vale o último, e a resposta mostra o estado.
- [Regras de fuso mudam por lei] → Vêm do Java. Atualizar a imagem basta.
- [Sem entrega na rota de pedido até `be-orders`] → Nada foi publicado, e o chunk é o próximo no caminho crítico.

## Migration Plan

A migração só acrescenta uma tabela e a preenche para as lojas existentes. Voltar à versão anterior do código funciona com a tabela no lugar.
