# Design

## Context

- Ver `proposal.md` para a motivação. O design está em `docs/design/`, página "Entrar e conta".
- O contrato entrega o refresh token no cookie ou no corpo (`refreshTokenDelivery`) e deixa o transporte para `bff-auth`.
- O backend aceita um refresh token já usado até o seguinte ser usado. Depois disso, usá-lo encerra a sessão (ADR 12). Duas abas renovando juntas podem cair nesse caso: a aba A usa o token 1 e o 2, e a requisição atrasada da aba B chega com o 1.
- O painel publicado tem 133 dos 160 KB de scripts, e o código não pode usar `localStorage`.

## Goals / Non-Goals

**Goals:**
- Um chunk de tela chama uma função para pedir dados e não sabe que existe renovação.
- As regras da sessão são provadas em um Chrome de verdade, com cookie, abas e o painel publicado.

**Non-Goals:**
- Guardar o que foi digitado quando a sessão termina no meio de um formulário.
- Esconder o e-mail em uso no cadastro. O contrato responde 409, e o ADR 12 aceitou isso.

## Decisions

### D1. Onde fica a sessão

Registrado no [ADR 17](../../../../docs/decisions/0017-keep-the-web-session-in-memory-and-an-http-only-cookie.md): acesso só na memória da aba, refresh token em cookie `HttpOnly` escrito pelo BFF. O ADR lista o que o `bff-auth` precisa cumprir.

### D2. Uma renovação por vez, com o cadeado do navegador

| Situação | O que acontece |
|---|---|
| Várias requisições na mesma aba recebem 401 | Esperam a mesma renovação |
| Uma requisição atrasada recebe 401 depois da renovação | Repete com o acesso novo, sem renovar de novo |
| Várias abas | Cada uma renova na sua vez, com `navigator.locks` |
| Entrar, criar conta e sair | Usam o mesmo cadeado, porque também mudam o cookie |

- A espera pelo cadeado tem limite. Passou dele, vira falha de conexão, que pode ser repetida.
- Cada aba renova o próprio acesso. Descartado: passar o token entre abas, que o espalha para economizar uma requisição a cada 15 minutos.
- Descartado: renovar antes de vencer. O relógio do aparelho erra e para quando ele dorme, então o 401 precisaria ser tratado do mesmo jeito.
- Descartado: confiar só na tolerância do backend. Ela cobre a resposta perdida, e não a requisição atrasada.

### D3. Estados da sessão e abas

A sessão está `desconhecida` (ao abrir), `ativa` ou `encerrada`. As abas se avisam por `BroadcastChannel`, só com o tipo da mudança, sem dado nenhum:

| Aviso | O que as outras abas fazem |
|---|---|
| Saiu | Vão para Entrar, sem aviso |
| Terminou | Vão para Entrar, com o aviso |
| Entrou | Esquecem o acesso e os dados, e conferem a sessão de novo |

Uma página restaurada pelo botão Voltar do navegador também confere a sessão, porque ela pode ter perdido um aviso.

### D4. O que acontece com a página aberta

- A guarda fica em uma rota-mãe sem endereço, `_dashboard`. Toda tela do painel nasce dentro dela e, portanto, protegida.
- Quando a sessão muda, o roteador confere a guarda de novo. É o único caminho para ir para Entrar e para voltar, então nenhuma tela trata isso.
- O destino da volta fica no estado do histórico, e não no endereço. Um link não consegue forjá-lo. Mesmo assim, só vale um caminho do próprio painel.
- O que estava digitado se perde. A sessão só termina depois de 60 dias sem uso, por troca de senha ou por saída, e um diálogo de senha por cima da página não está no design aprovado.
- Na abertura, "nunca entrou" e "a sessão venceu" recebem a mesma resposta do servidor. O aviso "Entre de novo" só aparece quando a sessão termina com a página aberta.

### D5. Senha

- Um campo só, com o botão de mostrar no lugar de "repita a senha". A regra é o tamanho e aparece antes do envio.
- `autocomplete` correto e sem bloquear colar, para o celular sugerir e guardar a senha.
- A lista de senhas comuns fica no servidor. A recusa ensina o que fazer.
- Descartado: exigir símbolos e números. Leva a senhas previsíveis, e o ADR 12 já decidiu contra.
- Descartado: medidor de força. Não está no design, e a biblioteca comum é maior que o espaço que resta.

### D6. Depois de criar a conta

A página inicial, que já é provisória, diz que a conta está pronta e que falta criar a loja. `web-onboarding` troca essa parte pelo assistente. Usa os componentes aprovados.

### D7. Link do e-mail

- `/reset-password#token=...`. A parte depois do `#` não vai para o servidor, para registros nem para o site de origem do próximo clique. `be-account-recovery` precisa montar o link assim.
- O painel tira o código do endereço ao abrir e o guarda só na memória. Se a página for recarregada, a pessoa abre o link do e-mail de novo.
- Depois de trocar a senha, a pessoa entra com ela. O contrato encerra todas as sessões e não devolve uma nova.

### D8. Formulários sem o cache do React Query

As senhas passam por uma função simples de envio. O cache de mutações guardaria a senha digitada por alguns minutos.

As mensagens de entrar e recuperar partem de uma lista permitida: sem resposta, fora do ar, muitas tentativas. Qualquer outra resposta vira a falha comum, para um erro do servidor não revelar uma conta.

### D9. API simulada

Um simulador só, em `src/mocks/`, com contas, sessões e as regras do ADR 12, inclusive encerrar a sessão por reutilização. Ele responde a três usos:

| Uso | Como |
|---|---|
| Testes de componente | MSW no Node |
| `npm run dev:stub` | No servidor do Vite, com o cookie de verdade |
| Painel publicado no Chrome | O mesmo servidor, com o cookie de verdade |

Só os dois últimos provam `HttpOnly`, abas e recarga. O MSW sai do navegador: ele não guardaria a sessão em uma recarga.

## Risks / Trade-offs

- [Código malicioso na página pode usar a sessão enquanto ela está aberta] → a política de segurança só aceita script da própria origem, e nada pode ser levado para usar depois.
- [Se o site da loja usar a mesma origem do painel, uma falha nele alcança a sessão] → o ADR 17 pede uma origem só para o painel.
- [O simulador pode divergir do backend] → segue as regras do ADR 12, e a ligação real é provada em `web-config-integration`.
- [Fechar ou recarregar a aba durante a renovação libera o cadeado com a requisição ainda na rede] → a tolerância do backend cobre a resposta perdida. A sessão só terminaria se essa requisição chegasse depois de duas renovações de outras abas.
- [Navegador sem `navigator.locks`] → continua com uma renovação por aba. Todos os navegadores atuais têm.
- [Painel contra o BFF local não abre até `bff-auth`] → `dev:stub`, com aviso no `CONTRIBUTING.md`.
