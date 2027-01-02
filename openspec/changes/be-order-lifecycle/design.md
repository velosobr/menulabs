# Design

## Context

- Motivação em `proposal.md`. `shared/OrderStatus.kt` já decide cada transição, com exemplos em `domain-examples/`.
- O contrato já tem `PUT .../orders/{orderId}/status`, `GET .../orders/{orderId}`, `cancellation` e `events`. O pedido tem a mesma forma na fila, no detalhe e no canal.
- Cada linha de `orders.order_changes` avança o cursor da loja, e o contador fica preso até o fim da transação (ADR 0009).
- O app busca o pedido depois de um 409 ou de uma resposta perdida (ADR 0029). O BFF espera o backend por até 5 segundos.
- Módulos do backend não se conhecem: o nome da pessoa está em `accounts`.
- Nenhuma loja aceita Pix até `be-payments`.

## Goals / Non-Goals

**Goals:**
- Estado, registro e aviso mudam juntos ou não mudam.
- Dois aparelhos nunca fazem o mesmo passo duas vezes.
- O texto do motivo só é lido por quem é da loja.

**Non-Goals:**
- Receber a versão que a pessoa estava vendo. Ver D2.
- Impedir que quem administra o banco altere o registro.

## Decisions

### D1. Pedido sem resposta não expira, e toque errado não se desfaz

**Expirar:** não no M1, como nas regras do domínio. O app toca até alguém abrir o pedido (ADR 0024), e uma recusa automática diria "não" a um cliente cuja loja só demorou.

**Desfazer:** não. O caminho de volta já existe, com registro:

| Toque errado | O que fazer |
|---|---|
| Aceitou, começou ou marcou pronto | Seguir, ou cancelar com motivo |
| Recusou ou cancelou | Lançar um pedido manual |
| Concluiu | Nada a fazer no estado. A devolução é de `be-payments` |

Descartado: uma janela de alguns segundos para desfazer. O outro aparelho e o cliente já teriam visto o estado, a cozinha poderia já ter começado, e as regras de `shared/` precisariam de transições para trás. O app evita o erro antes, com pausa entre toques e folha de motivo.

### D2. Mudança simultânea e repetida

A transação trava a linha do pedido, relê o estado e só então aplica a regra. O segundo aparelho é avaliado contra o que o primeiro deixou.

| Situação | Resposta |
|---|---|
| Pede o estado em que o pedido já está | 200 com o pedido como está, sem registro, sem versão nova e sem aviso |
| Cancelamento repetido com outro motivo | O mesmo: fica o primeiro motivo |
| Transição que não vale mais | 409, `ORDER_CONFLICT`, com `INVALID_ORDER_TRANSITION` em `status` |
| Falta confirmar o pagamento | 409, `ORDER_CONFLICT`, com `PAYMENT_NOT_CONFIRMED` |
| Falta o motivo | 422, `RULE_VIOLATION`, com `REASON_REQUIRED` em `reason` ou `reasonText` |
| Espera de mais de 3 segundos pela trava | 409, `REQUEST_IN_PROGRESS`, como no envio do pedido |
| Pedido de outra loja ou inexistente | 404, iguais |

Descartados:
- **Exigir a versão.** Dois aparelhos que aceitam juntos receberiam um erro sem nada de errado, e o contrato mudaria. O estado pedido já diz a intenção.
- **Chave de repetição.** O estado pedido já torna a repetição segura.
- **Só um `UPDATE ... WHERE status = ?`.** Evita a corrida, mas não diz qual regra falhou sem uma segunda leitura.

A trava é `FOR NO KEY UPDATE`: não bloqueia quem só lê nem as chaves estrangeiras. A ordem é sempre pedido e depois contador da loja, então não há espera cruzada.

### D3. O registro guarda a conta, e não o nome

`orders.order_events` tem uma linha por mudança: posição, instante, autor, de e para do pedido ou do pagamento, motivo e texto. Concluir recebendo o dinheiro grava duas linhas, primeiro o pagamento, com uma versão nova do pedido.

| Autor | Quando | Conta |
|---|---|---|
| `CUSTOMER` | pedido feito pelo site | sem conta |
| `MEMBER` | pessoa da loja | obrigatória, garantida pelo banco |
| `UNKNOWN` | pedidos manuais anteriores a esta mudança | sem conta |

O nome é lido na hora, por uma interface em `:common` que `accounts` implementa.

| Alternativa | Por que não |
|---|---|
| Copiar o nome no registro | Seria mais um lugar com dado pessoal para `be-privacy` apagar, e o nome corrigido não apareceria |
| Conta e cópia do nome | O mesmo problema, com duas verdades |

**Conta apagada:** o registro continua, com o identificador, que sem a conta não aponta para ninguém. O nome passa a `null`. O backend informa o autor à parte, então isso não se confunde com o cliente. Quem sai da loja, mas mantém a conta, continua com o nome.

A aplicação só lê e acrescenta registros. Ela não tem permissão de alterar nem de apagar.

O registro fica separado de `order_changes`, que é uma fila com limpeza futura, e não um histórico.

### D4. `confirmPayment` entra aqui

Sem ele nenhum pedido a pagar na entrega chegaria a `COMPLETED`, e receber e concluir precisa ser um ato só. Vale quando o novo estado é `COMPLETED` e o pagamento é em dinheiro ou cartão. Com Pix pendente, a resposta é `PAYMENT_NOT_CONFIRMED`: o Pix é conferido antes do preparo. Com outro estado, 400 em `confirmPayment`, para a loja não achar que registrou um recebimento.

A rota `payment-status` continua em `be-payments`, que reaproveita a trava, o registro e o aviso daqui. Até lá, os testes de Pix confirmam o pagamento no banco.

### D5. Pedidos que já existem

A migração cria o que se sabe: recebido no instante do pedido, pelo cliente, ou pela pessoa desconhecida se for manual. O manual ganha também o aceite, no mesmo instante. Descartado: deixar o registro vazio, porque o contrato espera ao menos o recebimento. Descartado também atribuir ao dono, que seria inventar.

### D6. Loja bloqueada

Quem acompanha o pedido continua vendo 404, confirmando `be-orders`. O bloqueio existe para fraude: manter a página daria aparência de loja em funcionamento. O pedido volta a aparecer quando a loja é liberada. Mudar o estado recebe 403, pela conferência única das rotas de loja.

### D7. Texto do motivo

Até 200 caracteres, e pode ter o nome ou o telefone do cliente.

- **Quem lê:** só quem é da loja, no pedido. A consulta pública traz só o motivo da lista.
- **Logs, métricas e rastreamento:** nunca. O pedido recusado por formato também não o mostra. O teste de vazamento passa por isso.
- **Onde fica:** só no registro. Motivo ou texto enviado em outra mudança não é guardado, como o endereço em uma retirada.
- **Apagar:** `be-privacy`, que vai precisar da permissão de alterar essa coluna.

### D8. Índice da fila

Medido em Postgres 18 com uma loja fictícia de 50 mil pedidos, 15 em aberto, ao lado de outras duas iguais:

| | Tempo | Páginas lidas |
|---|---:|---:|
| Sem índice | 9,0 ms | 1.393 |
| Índice parcial, estados como parâmetros e plano genérico | 12,5 ms | 1.393 |
| Índice parcial, estados escritos no SQL | 0,03 ms | 3 |

Vale criar: `(store_id, number)` só dos pedidos em aberto, com 16 kB contra 32 MB da tabela. Os estados passam a ser escritos na consulta, porque com parâmetros o Postgres deixa de usar o índice. Cada aparelho que abre ou reconecta faz essa consulta. Descartado: índice comum em `(store_id, status)`, que cresce com o histórico e não ordena.

### D9. BFF

Agora: repassar o registro e o motivo na fila, na consulta e no canal, e o motivo na resposta do envio repetido. As rotas de mudar o estado e de abrir um pedido ficam para `bff-panel-operations`, onde estão a sessão, o limite e o contrato delas.

## Risks / Trade-offs

- [Cada página da fila faz mais duas consultas, registro e nomes] → ambas por chave, para a página inteira de uma vez.
- [Um pedido já em preparo pode ser cancelado por uma tela atrasada] → a transição vale do estado atual, e o registro mostra quem foi.
- [Quem concluiu errado não volta atrás] → aceito em D1, e o app pede um toque próprio.
- [Um 409 por espera parece conflito ao app] → o app relê o pedido nos dois casos.

## Migration Plan

A migração cria a tabela, completa os pedidos existentes e cria o índice. O backend novo atende ao BFF atual, que ignora campos que não conhece. O BFF novo, com um backend antigo, mostra o pedido sem registro. Voltar ao backend anterior funciona, mas os pedidos feitos nesse período ficam sem registro.
