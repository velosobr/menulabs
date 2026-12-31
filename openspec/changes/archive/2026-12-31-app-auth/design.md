# Design

## Context

- Ver `proposal.md` para a motivação. O design está em `docs/design/`, página "Entrar e conta", situação "No app".
- O backend aceita um refresh token já usado até o seguinte ser usado. Depois disso, usá-lo encerra a sessão (ADR 12). O BFF entrega o refresh token no corpo a quem não envia `Origin` (ADR 19).
- O canal ao vivo usa o token só para abrir e sobrevive aos 15 minutos dele (ADR 19).
- O módulo do app é compilado para Java 17, então a API nativa do Java 22 não está disponível.

## Goals / Non-Goals

**Goals:**
- Uma tela nova pede dados e não sabe que existem token, renovação ou fim de sessão.
- Nenhuma falha que passa sozinha pede a senha no meio do serviço.

**Non-Goals:**
- Proteger a sessão de quem já controla a conta do sistema operacional ou o aparelho com root.
- Usar a mesma conta em duas janelas do app no mesmo computador.

## Decisions

### D1. Onde guardar o refresh token

Registrado no [ADR 22](../../../../docs/decisions/0022-keep-the-app-session-in-the-protected-storage-of-each-system.md).

| Sistema | Onde |
|---|---|
| Android | Arquivo cifrado com AES-GCM, fora do backup, com a chave no Android Keystore |
| macOS | Keychain |
| Windows | Arquivo cifrado com DPAPI, na pasta local do usuário |
| Linux | Secret Service (GNOME Keyring, KWallet), pela `libsecret` |
| Linux sem Secret Service | Só na memória, até o app fechar |

- O registro leva o refresh token e a última loja aberta. Sair apaga os dois juntos.
- O nome do registro inclui o endereço da API. Assim, o app de desenvolvimento e o publicado não trocam sessões.
- Falha ao ler vira "sem sessão", sem apagar o registro: pode ser uma recusa passageira do sistema.
- No desktop, JNA chama as bibliotecas do sistema. Descartado: os comandos `security` e `secret-tool`, porque o primeiro expõe o segredo na lista de processos e o segundo pode não estar instalado.
- Descartado: `EncryptedSharedPreferences`, abandonada pelo Google.

### D2. Renovar uma vez por vez

`Session`, na camada de domínio, é a única dona dos tokens. As requisições pedem o acesso a ela.

| Situação | O que acontece |
|---|---|
| Várias requisições recebem 401 | Esperam a mesma renovação |
| 401 atrasado, do token antigo | Repete com o atual, sem renovar |
| A tela que esperava fecha | A renovação continua, porque roda no escopo do app |
| Resposta perdida, 5xx, 429, resposta ilegível | A espera termina com falha, e a próxima tentativa usa o mesmo refresh token |
| 401 com `UNAUTHORIZED` na renovação | A sessão termina |

- O token novo é guardado antes de ser usado. Se o app parar no meio, o anterior ainda vale, porque o seguinte nunca foi usado.
- Um plugin do cliente HTTP acrescenta o token e trata o 401, também na abertura do canal. Uma rota nova já nasce com ele.
- Repetir depois de um 401 não quebra a regra de enviar escritas uma vez: o servidor recusou a primeira sem executá-la.
- O cliente não segue redirecionamentos. A API não os usa, e um Wi-Fi com página de login não recebe o token.
- Descartado: renovar antes de vencer. O relógio do aparelho erra e para quando ele dorme, e o 401 precisaria ser tratado do mesmo jeito.
- Descartado: o plugin `Auth` do Ktor. Ele não separa "a sessão acabou" de "a rede caiu" nem prende a requisição à sessão em que nasceu.

### D3. Dois apps abertos no computador

Dois processos com o mesmo refresh token encerrariam a sessão, por parecerem uma cópia. O primeiro segura um cadeado de arquivo, e o segundo fecha ao abrir. Trazer a janela existente para a frente é de `app-desktop`.

Descartado: dividir a sessão entre processos. Sair ou trocar de conta em um deles teria de valer no outro.

### D4. O que acontece com a fila quando a sessão termina

- Cada sessão tem o próprio conjunto de telas e ViewModels. Quando ela termina, tudo é descartado: o canal fecha na hora, e os pedidos saem da memória. Uma conta nova começa do zero.
- As telas trocam sem animação, para a fila anterior sair na hora.
- A pessoa vê Entrar. Com aviso, se o servidor encerrou; sem aviso, se ela saiu.
- Descartado: manter a lista na tela com um pedido de senha por cima. A sessão só termina por saída, troca de senha ou 60 dias sem uso, e nesses casos os dados do cliente não devem continuar à vista.

### D5. Sair

O aparelho esquece a sessão primeiro e avisa o servidor depois. Na web, sair falha sem internet, porque a página não consegue apagar o cookie. No app, o token está no aparelho, então a saída sempre funciona. Se o aviso não chegar, a sessão fica no servidor até vencer, sem ninguém com o token.

O aviso espera a renovação em andamento, para encerrar a sessão com o token mais novo. Ele roda no escopo do app, porque a tela que pediu a saída é descartada antes.

### D6. Qual loja abrir

| Conta | Primeira vez | Depois |
|---|---|---|
| Uma loja | Direto na fila | Direto na fila |
| Várias | "Suas lojas" | A última aberta |
| Nenhuma | Explicação, com o endereço da web | Igual, até criar uma |

- A última loja é lembrada para o balcão voltar sozinho depois de uma queda de energia, mesmo com a internet ainda fora.
- O ícone de loja na fila abre "Suas lojas", onde fica Sair.
- Se a loja lembrada não existir mais, a fila explica, e o ícone leva à lista.

### D7. Criar conta e recuperar a senha

Duas frases em Entrar, com o endereço do painel em negrito. O toque abre `/sign-up` ou `/recover-password` no navegador. O e-mail digitado não vai no endereço. O endereço vem do build: `http://localhost:5173` no desenvolvimento, e um inválido no publicado até `deploy`.

### D8. Formulário

- A senha fica só na memória da tela, e nunca no estado salvo pelo Android. Girar o aparelho a mantém; o sistema encerrar o app a apaga.
- Os campos dizem ao sistema o que são, para o gerenciador de senhas da pessoa preencher.
- As mensagens partem de uma lista permitida, como na web. Qualquer outra resposta vira a falha comum.

### D9. Provas

| O que | Onde |
|---|---|
| Regras da sessão | Servidor simulado com as regras do ADR 12, inclusive encerrar por reutilização |
| Área protegida do desktop | CI em macOS, Windows e Linux, com o sistema de verdade |
| Android Keystore | Teste no emulador, rodado neste Mac |
| Caminho inteiro | `OrderJourneyTest`, contra o BFF e o backend |

## Risks / Trade-offs

- [Um programa da mesma conta do sistema pode ler a sessão no Windows e no Linux] → é o limite dessas áreas. Sair encerra a sessão no servidor.
- [No macOS, um app sem assinatura pede a senha do Keychain depois de cada atualização] → `app-desktop` assina o app.
- [O teste do Android Keystore não roda no CI, que não tem emulador] → o comando fica no `CONTRIBUTING.md`, e o CI recusa quem grava por outro caminho.
- [Linux sem Secret Service pede a senha a cada abertura] → documentado; é melhor que gravar sem proteção.
- [Remover a loja fixa muda o dia a dia do desenvolvimento] → a conta de exemplo entra uma vez, e o app lembra.
