# Design

## Context

- Ver `proposal.md` para a motivação. O canal do backend já retoma por cursor, lê do banco e manda um sinal de vida a cada 3 s (ADR 0009).
- O BFF não tem regra de negócio nem banco (ADR 0002) e não repete chamadas. O contrato só cresce (ADR 0006).
- O cliente comum do backend limita a chamada a 5 s, incluindo o corpo. Isso não serve para um canal.

## Goals / Non-Goals

**Goals:**
- Uma só regra de recuperação, do banco ao painel: o cursor.
- Nenhum estado no BFF que precise sobreviver a uma queda.

**Non-Goals:**
- Esconder a queda do backend. O painel percebe e volta sozinho.
- Impedir pedido repetido. É de `be-orders`.

## Decisions

### D1. Uma conexão com o backend por painel (ADR 0010)

| | Uma por painel | Compartilhada por loja |
|---|---|---|
| Retomada | Repassa o cursor do painel | Precisa juntar passado e presente por painel |
| Painel lento | Só atrasa a si mesmo | Exige fila e descarte por painel |
| Cursor vencido | O 410 do backend chega direto | O BFF teria de decidir |
| Acesso (`be-auth`) | O backend confere cada painel | O BFF teria de conferir |
| Custo | Uma conexão e uma consulta a cada 3 s por painel | Uma por loja |

Uma loja tem poucos painéis abertos, então o custo é pequeno. Rever com centenas deles.

### D2. O BFF encerra o canal quando perde o backend

Reconectar por dentro esconderia a queda, mas criaria uma segunda lógica de retomada. O painel já precisa voltar com o último cursor quando perde o BFF, e a mesma volta serve aqui. O contrato avisa que o painel tenta de novo também após um 503, porque o `EventSource` do navegador desiste nesse caso.

### D3. Leitura do canal

Uma virtual thread lê o backend e entrega a uma fila curta; outra envia ao painel. Quem envia espera até 10 s por algo, três vezes o intervalo do sinal de vida, e desiste. A abertura espera até 5 s, e um erro nela vira a resposta HTTP normal, inclusive o 410.

O sinal de vida é repassado: é ele que revela um painel que saiu.

Descartados: tempo limite do `JdkClientHttpRequestFactory`, que conta a resposta inteira; `HttpURLConnection`, que tem limite por leitura, mas repete sozinho um GET; Apache HttpClient, que seria mais uma dependência e mudaria o cliente comum.

### D4. Campos que o backend não tinha

| Campo | Nesta fatia | Por quê |
|---|---|---|
| `nextStatuses`, `payment.nextStatuses`, `payment.refundDue` | O backend calcula, com `:shared` | São regras do domínio, e o BFF não as calcula |
| `source` | `STOREFRONT` | Só o site cria pedidos |
| `events` | O recebimento, em `placedAt`, sem autor | É o único fato que existe |
| `cancellation`, `address` | `null` | Só há pedido recebido e de retirada |
| `variantName`, `note`, `groups` | `null` e lista vazia | Pedido com eles é recusado (D6) |
| `trackingUrl`, `trackingCode` | Link da loja com o ID do pedido | Ver abaixo |

O contrato pede um código com 128 bits aleatórios. O ID tem 122, é aleatório, já está gravado e dá o mesmo link ao cliente e ao painel. Um código criado no BFF não seria gravado e seria diferente em cada resposta. A consulta por esse código ainda não existe, então ele não dá acesso a nada. `be-orders` cria o definitivo.

### D5. Lojas

`Stores` encontra a loja pelo endereço ou pelo ID. Até `be-store-profile`, há duas lojas fictícias no perfil `local` e nenhuma fora dele, como o cardápio do backend. O painel também passa por ela, porque o link do pedido usa o endereço da loja. Criar a tabela agora anteciparia outro chunk.

### D6. O que ainda não é gravado é recusado

O backend ignora campos que não conhece. Repassar "sem cebola" criaria um pedido errado, sem ninguém perceber. O BFF responde 400 com `INVALID_FIELD` em cada `variantId`, `options` e `note` preenchido. Entrega e Pix seguem adiante, porque o próprio backend os recusa com o código certo. O endereço de entrega não é repassado.

### D7. Chave de repetição

O BFF a exige em UUID e a repassa em `Idempotency-Key`. `be-orders` só precisa mudar o backend. Guardar chaves na memória do BFF pareceria uma proteção, mas falharia ao reiniciar.

### D8. Conferência com o contrato

Os testes validam cada resposta com os esquemas de `openapi.yaml`, com campos a mais proibidos. O OpenAPI 3.1 usa JSON Schema, então o validador `com.networknt:json-schema-validator` lê os esquemas direto. Escrever um validador seria mais código para manter.

Um teste separado, `localEnvironmentTest`, roda contra o ambiente completo: confere as mesmas respostas, agora com o backend real, e imprime os horários de envio e chegada. Ele não entra no `build`, porque precisa do ambiente no ar. O job `local-environment` o executa.

## Risks / Trade-offs

- [Repetir o envio cria outro pedido] → nenhum cliente real até `be-orders`, e o PR avisa.
- [Sem sessão, quem alcança o BFF lê os pedidos] → só existem lojas no ambiente local, que escuta em 127.0.0.1. `bff-auth` vem antes de publicar.
- [Conexões abertas sem limite] → `bff-auth` cuida do limite de requisições.
- [Painéis voltam juntos quando o backend reinicia] → poucos painéis no piloto. O contrato pede espera crescente.
- [O CI fica mais lento] → o teste do ambiente reaproveita o cache do Gradle.

## Migration Plan

Só há acréscimos. Para voltar atrás, reverter os PRs. Nenhuma migração de banco.
