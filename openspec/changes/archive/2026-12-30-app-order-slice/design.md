# Design

## Context

- Ver `proposal.md` para a motivação. O contrato já diz como voltar: último cursor, espera crescente até 30 s, 10 s de silêncio, 410 recarrega a fila (ADR 0009).
- `ApiClient` limita a chamada a 10 s e repete um GET uma vez. As duas coisas são erradas para um canal aberto.
- A direção visual está aprovada, mas `app-design-system` ainda não foi feito.

## Goals / Non-Goals

**Goals:**
- Uma só rotina para abrir, cair, voltar da rede e voltar do segundo plano.
- Testar toda a recuperação com tempo virtual, sem rede nem tela.

**Non-Goals:**
- Avisar com o app fora da tela.
- Guardar pedidos no aparelho.

## Decisions

### D1. O app só mantém a conexão com a tela visível (ADR 0014)

| | Fechar e retomar pelo cursor | Serviço em primeiro plano | Recarregar a fila ao voltar |
|---|---|---|---|
| Bateria | Não gasta fora da tela | Gasta o dia todo, com notificação fixa | Não gasta |
| Pedido perdido | Não: o cursor traz o que faltou | Não | Não |
| Código | O mesmo da queda de rede | Só Android, com permissões | Um segundo caminho |

O Android corta a rede de um app em segundo plano de qualquer forma. O aviso fora da tela é do push. A conexão espera 5 s antes de fechar, para sobreviver a uma rotação.

No desktop, a janela minimizada segue a mesma regra. Quando houver som (`app-order-queue`), isso precisa ser revisto.

### D2. Uma rotina de acompanhamento, no domínio

`OrderFeed` guarda pedidos, cursor e último contato, e tem uma função que roda enquanto alguém olha:

1. Sem cursor, carrega a fila. Com cursor, abre o canal.
2. Aplica cada mudança: maior `version` por pedido, e depois avança o cursor.
3. Quando termina, decide pelo motivo, espera e recomeça.

| Motivo | O que faz |
|---|---|
| Fim do canal, rede, silêncio, 5xx, 429 | Volta com o mesmo cursor |
| `CURSOR_EXPIRED` ou mudança ilegível | Esquece o cursor e carrega a fila |
| `APP_UPDATE_REQUIRED`, 401, 403, 404 | Para e explica. Só volta com um toque |

As versões de pedidos encerrados ficam na memória até a próxima carga da fila. Sem isso, uma repetição antiga traria o pedido de volta.

Um pedido está encerrado quando não tem próximos estados nem devolução a fazer. Os dois vêm do servidor, então o app não repete a regra e aceita estados novos.

### D3. Espera entre tentativas

Começa no `retry` do canal (1 s) e dobra a cada falha: 1, 2, 4, 8 e 16 s. Soma até 25% ao acaso, para os painéis não voltarem todos juntos quando o servidor reinicia. `Retry-After` vale quando é maior. O teto é 30 s, inclusive com o acaso.

16 s, e não 30, porque o lojista espera a rede voltar olhando para a tela. A contagem zera quando o canal ficou aberto por 10 s ou trouxe uma mudança. Só abrir não basta: um canal que abre e cai em seguida seria chamado a cada segundo.

Descartado por enquanto: ouvir a volta da rede pelo sistema. Exige permissão e código por plataforma, para ganhar no máximo 20 s.

### D4. O que aparece sem conexão

O design já define o aviso "Sem conexão desde 19h52", acima da lista. O horário é o do último sinal do servidor, e não o da falha, porque é até ali que a lista está certa. O aviso espera 3 s, para uma queda curta não piscar na tela. Sem fila carregada, vale a tela inteira de erro do design.

### D5. Leitura do canal

O app lê o corpo da resposta linha a linha e interpreta os eventos, sem o plugin de SSE do Ktor. Com o motor OkHttp, o plugin esconde os comentários, e sem eles não há como medir o silêncio. São poucas linhas, iguais nas três plataformas.

O silêncio é medido na chegada das linhas, desde a abertura. O tempo limite e a repetição do cliente comum são desligados só nesta chamada.

### D6. Loja antes do login

O id da loja entra na abertura do app, pelo build de desenvolvimento: `BuildConfig` no Android e propriedade no desktop. O padrão é a Brasa 27, e `-Pmenulabs.store-id` troca. Na versão publicada fica vazio, e o app abre "Suas lojas", como hoje.

Descartado: tornar "Suas lojas" clicável. O BFF ainda não responde `account`, e essa tela não faz parte do design aprovado.

### D7. Quanto do design entra

Entram o cartão do celular, a linha do computador, o aviso, o vazio, o carregando e o erro. A largura escolhe entre cartão e linha.

Ficam de fora, por serem de outros chunks: pagamento, botões, filtros, abas, situação da loja, painel do detalhe e as fontes da marca. No texto do vazio sai "com aviso sonoro", que ainda não existe. Nada foi acrescentado ao design.

## Risks / Trade-offs

- [Rede que bloqueia conexões longas] → cada volta já traz tudo o que faltou. A consulta `order-changes` fica para quando aparecer um caso real.
- [Relógio do aparelho errado muda "há 2 min"] → nunca mostra tempo negativo. A ordem usa o número do pedido.
- [Até 20 s para voltar depois de uma queda longa] → sair e voltar ao app tenta na hora.
- [Muitas versões na memória] → só números e pedidos do turno; some ao fechar o app.
