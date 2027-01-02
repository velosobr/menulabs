# Design

## Context

- Motivação em `proposal.md`. As regras do pagamento estão em `shared/Payment.kt`, com exemplos em `domain-examples/payment-next-states.json`.
- `OrderLifecycle` já trava o pedido, relê, registra e avisa. `orders.order_events` já aceita mudanças de pagamento.
- `stores.settings` tem uma linha por loja, com uma versão por formulário (ADR 0026). Um pedido lê as regras dessa linha, sem trava.
- Módulos do backend não se conhecem: pedidos não leem a chave, e lojas não conhecem a sessão.
- `@SensitiveAction` protege uma rota inteira, e aqui só parte do pedido é sensível.
- Fatos do *Manual de Padrões para Iniciação do Pix* 2.11.0 e do *Manual Operacional do DICT* 8.5, do Banco Central:
  - o app do pagador ignora o nome escrito no código e mostra o do cadastro da chave;
  - o txid do código estático tem até 25 letras e números, e volta intacto para quem recebe;
  - a chave aceita CNPJ com letras desde julho de 2026.

## Goals / Non-Goals

**Goals:**
- Ninguém desvia o dinheiro da loja só com uma sessão aberta, e toda troca deixa rastro.
- O código Pix sempre tem o valor do pedido e a conta que a loja usa agora.
- A chave inteira existe em um só lugar do banco.

**Non-Goals:**
- Saber se a chave existe ou de quem é. Só o banco do pagador sabe, e mostra antes de pagar.
- Confirmação automática.

## Decisions

### D1. Os ajustes de pagamento ficam em `stores.settings`

Duas colunas: `payment_version` e `payment`, em `jsonb`, como horários e entrega. `StorePaymentMethods` sai: com os meios na mesma linha, a loja os lê junto com o resto, e o pedido não corre o risco de juntar regras de dois momentos.

Descartado: um módulo `payments`. Ele teria uma tabela e responderia a rota com uma loja que não conhece. PAG-04 pode criá-lo quando houver credenciais de provedor.

### D2. `version` no contrato, com quebra

`PUT /payment` passa a receber `{ version, payment }`, e `Store` ganha `paymentVersion`, no mesmo desenho de horários e entrega. O contrato vai a `0.4.0`.

| Alternativa | Por que não |
|---|---|
| `version` opcional dentro de `PaymentSettings` | Não quebra, mas quem a esquece apaga a edição do outro sem aviso, e aqui a edição é o destino do dinheiro |
| Rota nova ao lado da antiga | Duas formas de trocar a chave, para proteger clientes que não existem |

Conferido: `web/`, `app/`, `storefront/` e `bff/` não usam a rota nem `PaymentSettings`.

### D3. Meios e Pix

| Situação | Resultado |
|---|---|
| Loja nova | Sem nenhum meio. Recusa pedidos até escolher |
| Salvar sem nenhum meio | 400. Para parar de vender existe a pausa, e o design já pede ao menos um |
| Pix sem conta | 400 |
| Pix desligado, conta guardada | Permitido. Pedidos novos recusam Pix, e os abertos continuam com o código |
| Conta removida com pedidos em aberto | Permitido. Os pedidos ficam sem código, e a loja combina pela conversa |

Descartado: recusar a remoção enquanto houver Pix em aberto. Prenderia a loja a uma chave comprometida, e o módulo de lojas teria de consultar pedidos.

### D4. Só a conta Pix pede a senha

A transação trava a linha dos ajustes, confere a versão, compara a conta nova com a guardada, já normalizada, e só então pede a senha recente. Mudar só os meios não pede: não muda o destino do dinheiro, e ligar o Pix usa uma conta que já passou pela senha. Nome e cidade pedem, porque fazem parte de `pix` no contrato.

`RecentPassword`, em `:common`, é atendida por `accounts`, e o interceptador de `@SensitiveAction` passa a usá-la. A anotação continua para rotas inteiras.

| Alternativa | Por que não |
|---|---|
| Senha em qualquer mudança | Atrito para ligar o cartão, e o contrato só promete para `pix` |
| Duas rotas, uma para meios e outra para a conta | Ligar o Pix pela primeira vez seriam dois pedidos, e o design tem um só botão |
| Comparar antes da transação | Outra edição poderia mudar a conta entre a comparação e a gravação |

### D5. Tipo e formato da chave

O tipo é deduzido do valor, e a chave é guardada no formato do DICT:

| Tipo | Aceita | Guarda |
|---|---|---|
| CPF | 11 dígitos, com ou sem pontuação | Dígitos, com os verificadores conferidos |
| CNPJ | 14 posições, letras ou números, com ou sem pontuação | Maiúsculas, com os verificadores conferidos |
| Celular | `+`, país e número, com ou sem espaços, traços e parênteses. Do Brasil, DDD e 8 ou 9 dígitos | `+5511900000000` |
| E-mail | Até 77 caracteres | Minúsculas |
| Aleatória | UUID | Minúsculas |

Onze dígitos são sempre CPF. Um celular sem `+55` é recusado, e não completado: uma chave adivinhada errada manda o dinheiro para outra pessoa.

**Recebedor e cidade:** guardados como foram digitados. No código, sem acentos. Os limites do padrão, 25 e 15, valem para o texto sem acentos, e um maior é recusado: cortar produziria um nome que a loja não escolheu. "São José do Rio Preto" precisa ser abreviada pela loja. Um caractere sem equivalente, como um emoji, também é recusado. Descartado: escrever acentos no código. O padrão permite, mas conta o tamanho de um jeito que nem todo banco segue.

### D6. O registro guarda uma parte da chave

`stores.pix_changes` tem versão, instante, conta de quem mudou, tipo e parte da chave anterior e da nova, e se a chave mudou. O nome de quem mudou vem de `AccountNames`, como nos pedidos (ADR 0030). A aplicação só lê e acrescenta.

| Tipo | Parte guardada |
|---|---|
| CPF | `***.456.789-**` |
| CNPJ | `**.222.333/0001-**` |
| Celular | `+*********0000` |
| E-mail | `m***@example.com` |
| Aleatória | últimos 4 caracteres |

Basta para a loja reconhecer a chave, e para o suporte responder "quem trocou e quando". Descartados: a chave inteira, que deixaria CPFs antigos em uma tabela que ninguém pode apagar; e um resumo SHA-256, que se desfaz testando todos os CPFs.

Quem é da loja lê as 50 mudanças mais recentes em `GET /stores/{storeId}/pix-changes`, no backend. O contrato não ganha essa rota, porque nenhuma tela a mostra.

**Onde a chave aparece:** inteira, para quem é da loja, que precisa conferi-la, e dentro do código, para quem vai pagar. Nunca na consulta pública da loja, no registro ou em logs. As classes que a carregam não são `data class`, para o texto delas não a mostrar.

### D7. Código gerado na leitura, com a chave atual

Nada é guardado no pedido. A consulta pública pergunta o código a `PixCodes`, em `:common`, que lojas atende.

| | Chave atual | Chave do momento do pedido |
|---|---|---|
| Chave digitada errada | Corrigir conserta os pedidos abertos | Continuam pagando a conta errada |
| Chave perdida ou conta fechada | O código novo funciona | O pagamento falha |
| Cópias da chave, que pode ser um CPF | Uma | Uma por pedido |
| Quem já copiou o código | Paga a chave anterior | Paga a chave anterior |

Nos dois casos, quem já copiou paga a chave anterior, e o identificador mostra qual é o pedido. Por isso a chave atual.

O design diz "Vale para os próximos pedidos". Passa a valer também para os que ainda não foram pagos, e `web-payment-settings` precisa ajustar a frase.

### D8. Quando o código aparece

Meio Pix, pagamento `PENDING` e pedido nem recusado nem cancelado. Vale desde `RECEIVED`, como no design e no exemplo do contrato. Se a loja recusar depois de paga, existe a devolução. Com o pedido encerrado o código some, mas confirmar continua permitido, para quem pagou na última hora.

### D9. Identificador `PEDIDO128`

É o que a loja lê no extrato e compara com a tela. Só letras e números, até 16 caracteres. Descartados: o identificador interno, que ninguém reconhece; o código de acompanhamento, que abriria o pedido para quem lê o extrato; `***`, que não identifica nada. O identificador não prova o pagamento: o cliente pode mudá-lo. A loja confere também o valor.

### D10. Quem desenha o QR code

O cliente, a partir do copia e cola, como o contrato já diz. O servidor devolve só o texto.

| Alternativa | Por que não |
|---|---|
| Imagem pelo backend ou BFF | Mais uma rota pública com dado de pagamento, sem cache possível, e uma biblioteca de imagem. Quem compra pelo celular usa o copia e cola |
| Serviço de terceiros | Entregaria a chave e os pedidos a outra empresa |

### D11. Mudança do pagamento

`PUT .../payment-status` usa `OrderLifecycle`: trava, relê, aplica `nextStatuses` de `shared/`, grava, registra e avisa.

| Situação | Resposta |
|---|---|
| Estado em que o pagamento já está | 200, sem registro, versão nova nem aviso |
| Duas confirmações juntas | 200 nas duas, com um registro |
| Mudança que não vale | 409, `ORDER_CONFLICT`, com `INVALID_PAYMENT_TRANSITION` em `status` |
| Espera de mais de 3 segundos | 409, `REQUEST_IN_PROGRESS` |
| Outra loja ou inexistente | 404 |

Não pede a senha: acontece a cada pedido, e a loja pode corrigir. Dinheiro e cartão também podem ser confirmados aqui, como dizem as regras do domínio.

### D12. O mínimo para um provedor

Só `PixCodes`: dado um pedido, qual código o paga. No PAG-04, outra implementação devolve o código do provedor, e o aviso dele chama `OrderLifecycle`. Não há campo de provedor, identificador externo, configuração nem rota de aviso: nada disso teria uso hoje. O registro também só aceita pessoas. O PAG-04 acrescenta o autor que precisar.

### D13. BFF

Nada muda agora. Os ajustes de pagamento são de `bff-panel-config`; `payment-status`, de `bff-panel-operations`; o código, os meios aceitos e o acompanhamento, de `bff-storefront`. Até lá, o site só oferece dinheiro e cartão, que as lojas de exemplo continuam aceitando.

## Risks / Trade-offs

- [Quem souber a senha troca a chave] → o registro mostra quem e quando. Um aviso por e-mail ajudaria, e fica como sugestão.
- [Sessão roubada nos 5 minutos depois do login troca a chave] → limite aceito em ADR 0012.
- [Chave válida, mas de outra pessoa] → o banco mostra o dono antes de pagar, e o design pede um pedido de teste.
- [Loja esquece de atualizar a cidade comprida] → recusa com o campo.
- [Banco de quem recebe não mostra o identificador] → a loja confere valor e hora, como hoje.
- [Pedido fica sem código quando a conta é removida] → o site precisa dizer isso. Anotado em `site-tracking`.

## Migration Plan

A migração acrescenta as colunas com a loja sem nenhum meio e cria a tabela. Não há loja real. No ambiente local, as lojas de exemplo recebem dinheiro e cartão na primeira partida. Voltar ao backend anterior funciona: ele ignora as colunas.
