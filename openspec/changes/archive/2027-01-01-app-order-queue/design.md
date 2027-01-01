# Design

## Context

- Ver `proposal.md` para a motivação. O design está em `docs/design/`, página "Fila de pedidos", situações "Pedido novo chegou", "Sem conexão", "Devolução pendente" e "No app".
- O app fecha o canal 5 segundos depois de sair da tela (ADR 14). Fora dela, ele não sabe se um pedido foi aceito por outra pessoa.
- O contrato não tem "visto". Ele tem a mudança de estado e, em `GET /stores/{id}`, a situação da loja. O BFF ainda não responde a nenhum dos dois.
- `/account` já entrega o nome de cada loja.

## Goals / Non-Goals

**Goals:**
- Nenhum pedido novo espera em silêncio com a fila na tela.
- O app nunca afirma o que não sabe: loja aberta, som que para, pedido visto.

**Non-Goals:**
- Avisar com o app fora da tela.
- Mostrar botões que o servidor ainda não atende.

## Decisions

### D1. O que é visto, e para quem

Visto é aberto por alguém, neste aparelho. Registrado no [ADR 24](../../../../docs/decisions/0024-ring-in-the-app-until-each-order-is-opened.md).

| Opção | Por que não |
|---|---|
| Apareceu na lista | O pedido aparece sozinho, e o som pararia sem ninguém por perto |
| Qualquer toque na tela | Cala um pedido que a pessoa não percebeu |
| Visto para todos | Pede mudança no contrato. E abrir em um aparelho não quer dizer que a loja cuidou do pedido |
| Só ao aceitar | O design promete que o toque no aviso para o som |

- O que vale para todos é a mudança de estado: aceitar em um aparelho cala os outros.
- Os vistos ficam na memória, em um ViewModel da sessão, acima da fila. Assim sobrevivem à troca de loja e somem com a sessão. Só os identificadores ficam.
- Não são gravados no aparelho. Se o app fecha, um pedido ainda Recebido toca de novo, o que é um lembrete e não um erro.

### D2. Como toca

| Pergunta | Resposta |
|---|---|
| Silencioso | Toca. O Android usa o volume do despertador (`USAGE_ALARM`) |
| Volume | O do despertador no Android, com os botões do aparelho; o do sistema no computador |
| Intervalo | Um toque de 1,5 segundo a cada 4 segundos |
| Limite | Nenhum. O PRD pede até o pedido ser visto |
| Vários pedidos | Um som só, enquanto restar um |
| Conexão cai | Continua pelo que já chegou. A queda em si só tem aviso na tela |
| Fora da tela | Para na hora, sem esperar os 5 segundos do canal |

- Descartado: volume de notificação, que o silencioso cala. O dono silencia o aparelho por causa das conversas, não dos pedidos.
- Descartado: aumentar o volume sozinho. A pessoa já tem o botão.
- O modo Não perturbe pode calar despertadores, se a pessoa escolheu assim. O app respeita.
- A tela fica acesa só enquanto toca. Fora disso, vale o tempo do aparelho, por causa da bateria (ADR 14).

### D3. Peças do som

- `AlertSound`, no domínio, toca uma vez e termina com o som. Cancelar a corrotina corta o toque.
- `OrdersViewModel` repete enquanto a fila está na tela e há pedido novo não visto. O tempo e as regras são testados com relógio virtual, sem áudio.
- Android: `AudioTrack`. Computador: `javax.sound.sampled`. O mesmo arquivo WAV serve aos dois, gerado por um script do projeto.
- Se o sistema não consegue tocar, `play` volta sem erro e a repetição tenta de novo.
- Descartado: som de notificação do sistema. Muda em cada aparelho e se confunde com o de outros apps.

### D4. Pedido aberto sem o detalhe completo

O alerta só termina com um pedido aberto, então a fila precisa abrir algum. O conteúdo é o do design para a coluna ao lado da lista, com o que a fila já recebe. `app-order-detail` acrescenta contato, endereço completo, registro e ações no mesmo lugar.

- Na tela larga, o design mostra sempre um pedido. O app mostra o primeiro, mas isso não o marca como visto. Um pedido novo não toma o lugar do que está na tela, para ninguém tocar no pedido errado quando houver ações.
- O pedido aberto é lido da fila a cada mudança, sem outra requisição.

### D5. Aceitar pela fila

Fica com `app-order-detail`, que tem todas as mudanças de estado. O botão do cartão usa a mesma ação. Hoje o servidor não a atende, e um botão que sempre falha é pior que nenhum.

### D6. Filtros

- Os do design, na ordem dele. O filtro vazio some, como nas situações "Loja pausada" e "Devolução pendente".
- Um estado desconhecido só aparece em Todos. Não toca, porque o app não sabe se ele pede ação.
- O filtro não muda sozinho quando chega um pedido. O aviso, fora da lista, cobre o que o filtro esconde.

### D7. Menu, nome e situação da loja

- **Nome:** de `/account`, pelo app que já o consulta. Enquanto falha, tenta de novo a cada 30 segundos com a fila na tela.
- **Situação:** `GET /stores/{id}` está no contrato, mas o BFF só responde em `bff-panel-operations`. Até `app-availability`, que também traz a pausa, o app não mostra o botão. "Loja aberta" fixo seria mentira em uma loja fechada.
- **Itens:** só Pedidos existe. No celular, a barra de baixo aparece a partir de dois itens. Descartado: abas que abrem uma tela vazia.
- **"Suas lojas"** continua no ícone do topo, em qualquer largura, como aprovado em `app-auth`.

### D8. Provas

| O que | Onde |
|---|---|
| Regras do alerta | `OrdersViewModel` com servidor simulado, som simulado e relógio virtual |
| Troca de loja e saída com o som tocando | App inteiro, contra a API simulada |
| Filtros, aviso e pedido aberto | Telas estreita e larga |
| Caminho inteiro | `OrderJourneyTest`, contra o BFF e o backend |
| Som de verdade | Vídeo com o áudio de cada sistema |

## Risks / Trade-offs

- [Com o app fora da tela ou a janela minimizada, nada toca] → `app-push` e `app-desktop`. O `CONTRIBUTING.md` diz isso.
- [Quem deixa seis pedidos sem abrir precisa abrir os seis] → cada um é uma venda. Aceitar também cala, em `app-order-detail`.
- [Ao voltar para a tela, o app pode tocar por um instante por um pedido já aceito em outro aparelho] → para assim que a mudança chega.
- [As próximas abas são outras telas, e o som para ao sair da fila] → anotado para `app-availability` e `app-history`, que precisam manter a fila viva fora dela.
- [O CI não ouve o som] → o CI confere o arquivo, e o entregável tem o áudio dos dois sistemas.
