# Design

## Context

- Ver `proposal.md` para a motivação.
- Só o BFF fica exposto à internet. O backend responde na rede interna.
- Contas não confirmam o e-mail (ADR 0012). Quem se cadastra pode usar o endereço de outra pessoa.
- O contrato já tem `NOT_FOUND` e `FORBIDDEN`, e o app encerra a conexão da fila com qualquer um dos dois.
- `be-store-settings` está mudando `backend/stores` em outra janela.

## Goals / Non-Goals

**Goals:**
- Ninguém precisa mexer direto no banco durante o piloto.
- Uma rota de loja que nascer depois já respeita o bloqueio.
- Nem o administrador toma a conta de alguém sem deixar registro e sem o dono ser avisado.

**Non-Goals:**
- Proteger o registro de quem administra o servidor do banco.
- Vários níveis de administrador.

## Decisions

### D1. Administrador é uma conta comum, listada na configuração

`MENULABS_ADMIN_ACCOUNT_IDS` traz os identificadores das contas. Para criar o primeiro: cadastrar a conta, ler o próprio identificador com o script, pôr na configuração e reiniciar. Para tirar: remover e reiniciar.

- **Por que o identificador, e não o e-mail:** o e-mail não é confirmado. Quem cadastrasse primeiro o endereço configurado viraria administrador.
- **Por que não uma tabela:** precisaria de uma rota ou de SQL para criar o primeiro, e uma falha que grave no banco daria a administração. Na configuração, só quem já controla o servidor pode.
- **Por que não um token fixo:** não diz quem agiu, não vence e não encerra.

Toda operação exige também a senha digitada nos últimos 5 minutos, com o `@SensitiveAction` que já existe. A recusa é 403, e não 404: o código é aberto, e não há o que esconder.

As rotas ficam em `/admin`, só no backend. O BFF não as repassa, então a senha do administrador sozinha não basta: é preciso alcançar a rede interna.

### D2. Loja bloqueada para por inteiro

| | Durante o bloqueio |
|---|---|
| Site, link e cardápio | 404, como uma loja que não existe |
| Pedido novo | 404 |
| Pedidos em andamento | Ficam guardados, sem mudança. A dona não os vê |
| Painel | 403 em toda rota da loja. A loja continua na lista da conta |
| Canal ao vivo | Termina em até 5 segundos |
| Imagens | Continuam abrindo por quem já tem o endereço |

O serviço é gratuito, então não há bloqueio por falta de pagamento. Os motivos são golpe, conteúdo ilegal e conta roubada. Em todos, deixar o painel aberto manteria nome e telefone dos clientes com quem não deveria vê-los.

Descartado: deixar concluir os pedidos em andamento. Ajuda a loja honesta, mas mantém o golpista falando com as vítimas. A loja honesta bloqueada por engano é liberada e encontra tudo como estava.

### D3. Bloqueio conferido em um só lugar

Um interceptador do módulo `admin` olha toda rota com `{storeId}`: pública ou não, atual ou futura. Quem tem sessão chega ali depois da conferência de vínculo, então 403 só aparece para quem é da loja. Sem sessão, 404.

Dois pontos ficam fora do alcance dele e perguntam a `StoreBlocks`, em `:common`: a consulta pelo link, que ainda não sabe qual é a loja, e o canal aberto, que confere o acesso antes de cada entrega.

Descartado: conferir em cada serviço. Quem criasse uma rota precisaria lembrar.

Um pedido que já estava sendo gravado no instante do bloqueio pode terminar. É igual a um pedido feito logo antes.

### D4. Módulo próprio

`:backend:admin`, com o schema `admin`:

- `store_blocks`: uma linha por loja bloqueada, com o isolamento por loja. Separada da pausa, que é da loja e fica em `stores`.
- `operations`: o registro. Não pertence a uma loja, então entra na lista de exceções.

Bloqueio e registro no mesmo módulo cabem na mesma transação. Os outros módulos entram por interfaces em `:common`: `StoreLinks` (link para loja), `StoreBlocks` e `AccountSupport` (ajuda à conta). O aviso aos donos é um evento, entregue depois da gravação.

### D5. Registro só de acréscimo

Colunas: identificador, momento, administrador, operação, loja ou conta e motivo. O motivo vem de uma lista: `FRAUD`, `ILLEGAL_CONTENT`, `STOLEN_ACCESS`, `OWNER_REQUEST`, `OTHER`. Texto livre viraria dado pessoal.

- O usuário da aplicação só lê e acrescenta.
- Um gatilho recusa alterar, apagar e esvaziar, também para o dono das tabelas, que o mesmo processo usa nas migrações.
- Cada operação também vai para o log, com os mesmos identificadores. É uma cópia fora do banco.

O administrador do servidor do banco ainda consegue remover o gatilho. Uma cadeia de resumos só revelaria isso com uma cópia externa, que o log já é.

Gravar o registro exige uma transação aberta. Assim, não dá para registrar em separado por engano.

### D6. Quem perdeu a caixa de entrada

O link de recuperação resolve quem esqueceu a senha. Quem perdeu o e-mail precisa trocar o endereço, e é aí que cabe o golpe: alguém se passa pela dona.

1. O administrador confere a pessoa por um canal que já conhecia, como o WhatsApp da loja, nunca pelo contato que ela trouxe. Isso fica escrito na documentação.
2. A primeira etapa grava o pedido e avisa o endereço atual.
3. Quem ainda lê esse endereço cria uma senha nova por "Esqueci minha senha", e isso cancela a troca. Não precisa de tela nova.
4. Depois de 3 dias, o administrador conclui. Sessões e links antigos acabam, e um link vai ao endereço novo.

Três dias cobrem um fim de semana. Enquanto espera, quem ainda está com o aparelho conectado continua trabalhando.

O aviso não mostra o endereço novo, porque quem pediu o escolheu. O script pede o endereço novo duas vezes, porque um erro de digitação entregaria a loja a um desconhecido. O endereço novo fica guardado só até concluir ou cancelar.

Descartado: não oferecer a troca. A pessoa perderia a loja, ou alguém mexeria no banco.

### D7. Operações do piloto

`store`, `block`, `unblock`, `recovery-link`, `change-email`, `finish-email-change`, `cancel-email-change`, `operations` e `whoami`. A loja é indicada pelo link, atual ou antigo, que é o que chega em uma reclamação.

Ficam de fora, por ora: encerrar sessões de uma conta (a troca da senha já faz), bloquear uma conta (quem é bloqueado cria outra) e transferir uma loja.

### D8. Script

`backend/scripts/admin.sh`, com `curl` e `jq`. Lê e-mail e senha do terminal, nunca de argumentos, que ficam no histórico e na lista de processos. Entra, faz uma operação e sai. Só aceita HTTP sem cifra para a própria máquina.

### D9. E-mail compartilhado

A fila e as tentativas de `PasswordResetRequests` viram um componente do módulo de contas, usado também pelos avisos. Os textos novos seguem o visual do e-mail aprovado e ficam para o usuário conferir.

## Risks / Trade-offs

- [A dona não entende o 403 do painel] → o e-mail explica. Um texto próprio pede um código novo no contrato.
- [Bloquear a loja errada] → `store` mostra o nome antes, e liberar devolve tudo.
- [Quem é bloqueado cria outra loja] → o limite de cadastros do BFF atrasa; bloquear de novo resolve.
- [Dona que não lê o e-mail por 3 dias] → a conferência por um canal conhecido é a primeira barreira.
- [Cada requisição de loja faz mais uma leitura curta] → aceito, como as do ADR 0012.
- [A lei dá à dona bloqueada acesso aos próprios dados] → `be-privacy` decide quais rotas continuam abertas.

## Migration Plan

Só acrescenta um schema e uma tabela. Sem a variável, ninguém é administrador, e o resto funciona. Voltar à versão anterior reabre as lojas bloqueadas, porque ela não conhece o bloqueio.
