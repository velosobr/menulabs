# Design

## Context

- Ver `proposal.md` para a motivação. O isolamento por loja já existe (ADR 0008): `inStore` declara a loja da transação, e depois do commit não há loja.
- O contrato dos clientes (ADR 0006) já define `getOrderQueue`, com `cursor`, e `getOrderChanges`, com `after`, `hasMore` e 410 para cursor vencido. Ele deixa em aberto só o canal, que deve enviar o mesmo `OrderChange`.
- Só o BFF chama o backend. As requisições rodam em virtual threads, e há uma só instância.
- O PRD pede a opção mais simples que chegue em até 5 s (NF-02) e se recupere de quedas.

## Goals / Non-Goals

**Goals:**
- Nenhum caminho em que um pedido gravado deixa de chegar: o canal lê do banco, e o aviso em memória só acelera.
- Uma única regra de recuperação para o canal e para a consulta.

**Non-Goals:**
- Entregar exatamente uma vez. O cliente fica com a maior `version`.
- Autorização. `be-auth` confere o acesso antes de abrir o canal.

## Decisions

### D1. SSE, com a consulta do contrato como alternativa

| | SSE | WebSocket | Consulta periódica |
|---|---|---|---|
| Atraso | Menor que 1 s | Menor que 1 s | O intervalo, 3 s ou mais |
| Direção | Só do servidor, que é o necessário | As duas | — |
| Reconexão | No padrão, com `Last-Event-ID` | Feita à mão | Não precisa |
| Infraestrutura | HTTP comum | Protocolo próprio no BFF e nos proxies | HTTP comum |

A consulta periódica pura atende NF-02 e é a mais simples, mas soma o intervalo ao resto do caminho e gasta rede e bateria do aparelho com a fila parada. Ela continua disponível em `order-changes`, com o mesmo cursor, para redes que cortam conexões longas.

### D2. O canal lê do banco

Cada conexão é um laço em uma virtual thread: lê as mudanças depois do cursor, envia, espera um aviso ou 3 s, e repete. A leitura abre a própria transação com `inStore`, então não há trabalho com o banco depois do commit.

- O aviso sai de um evento do Spring recebido depois do commit. Pedido desfeito não avisa.
- A conexão se inscreve antes da primeira leitura. Um pedido entre as duas coisas gera, no máximo, uma leitura a mais.
- Os 3 s cobrem aviso perdido e uma segunda instância, dentro dos 5 s. A cada espera vazia sai um comentário, que descobre conexões mortas.

Descartados:
- **Enviar o pedido direto do evento:** a queda entre o commit e o envio perderia o pedido.
- **`LISTEN/NOTIFY`:** só ajuda com mais de uma instância e ocupa uma conexão. Pode substituir o aviso sem mudar o resto.
- **Broker ou tabela de saída com tarefa de envio:** mais uma peça para operar, sem ganho aqui.

### D3. Cursor por loja, em ordem de commit

`orders.order_changes` guarda uma linha por mudança, gravada na transação do pedido. A sequência vem de um contador da loja, atualizado na mesma transação. A atualização trava a linha do contador até o commit, então a sequência não tem buracos e segue a ordem dos commits dentro da loja.

Com uma sequência comum do Postgres, a mudança 11 poderia ser gravada antes da 10. Quem lesse nesse intervalo guardaria 11 e nunca veria a 10.

- Sem buracos, a perda é detectável: se a primeira mudança depois do cursor não for a seguinte, ou se o cursor passar do contador, a resposta é 410.
- O custo é um pedido por vez em cada loja, por alguns milissegundos.
- O mesmo contador dá o número curto do pedido.

### D4. A mudança aponta para o pedido

A linha guarda só a loja, a sequência e o pedido. O conteúdo é lido na hora do envio. Assim, dados pessoais ficam em um lugar só, e apagar os dados de um cliente vale também para mudanças antigas. O cliente pode receber um estado mais novo que o da mudança, o que a regra da maior `version` já resolve.

### D5. Fila

Lê primeiro o cursor e depois os pedidos. Um pedido entre as duas leituras aparece duas vezes, nunca nenhuma.

### D6. Preços por uma interface em `:backend:common`

`StoreMenus.findMenu(storeId)` devolve as regras de venda e os produtos, nos tipos de `:shared`, e `priceOrder` faz a conta. Até `be-catalog`, há duas implementações em `:backend:app`: um cardápio fictício no perfil `local` e um vazio fora dele, que recusa todo pedido.

Gravar produtos agora criaria tabelas que `be-catalog` refaria.

### D7. JDBC, sem JPA

São poucas consultas, e o contador precisa de `INSERT ... ON CONFLICT ... RETURNING`. Os cuidados do ADR 0008 continuam para quem trouxer JPA.

### D8. Erros

Uma exceção comum, `ProblemException`, leva status, código e lista de erros até o tratador já existente. Pedidos e cursor usam a mesma.

### D9. Caminhos

`POST /stores/{storeId}/orders`, `GET /stores/{storeId}/queue`, `GET /stores/{storeId}/order-changes` e `GET /stores/{storeId}/order-changes/stream`. Os nomes seguem o contrato. O canal aceita o cursor em `after` ou em `Last-Event-ID`, e o cabeçalho prevalece.

## Risks / Trade-offs

- [Sem autenticação, quem alcança o backend lê pedidos de qualquer loja] → só o BFF alcança, e o ambiente local escuta em 127.0.0.1. `be-auth` vem antes de qualquer publicação.
- [Uma consulta a cada 3 s por conexão aberta] → é curta e usa índice. Rever com centenas de painéis.
- [Conexões abertas atrasam o desligamento] → o backend as encerra ao começar a desligar.
- [Banco restaurado e já com pedidos novos além do cursor antigo] → o cursor parece válido. `backup` decide como invalidar os cursores.
- [A tabela de mudanças cresce sem limite] → uma linha pequena por mudança. A limpeza fica para `be-privacy`, e o 410 já existe.
- [Resposta do backend sem `trackingUrl`, `source` e `events` do contrato] → `be-orders` completa; `bff-order-slice` decide o que preencher na fatia.

## Migration Plan

Duas migrações, uma por PR, só com tabelas novas e uma coluna nova. Para voltar atrás, reverter o PR e recriar o banco local.
