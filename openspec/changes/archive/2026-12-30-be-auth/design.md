# Design

## Context

- Ver `proposal.md` para a motivação. O contrato dos clientes já define cadastro, login, renovação, saída, nova autenticação e conta, com 401 só para sessão encerrada e 404 para loja de outra conta.
- Só o BFF chama o backend, e ele ainda não envia token. `site-order-slice` e `app-order-slice` andam em paralelo e dependem disso.
- O breakdown já escolheu e-mail, senha, JWT e refresh token. Faltavam os detalhes.
- As requisições rodam em virtual threads, sem limite de quantas ao mesmo tempo.

## Goals / Non-Goals

**Goals:**
- Esquecer de proteger uma rota nova deixa a rota fechada, não aberta.
- Não desconectar o balcão no meio do serviço por causa de rede ruim.

**Non-Goals:**
- Limite de tentativas. É do BFF (SEG-05), que conhece o endereço de quem chama.
- Autenticar o próprio BFF diante do backend. Fica para `deploy`, com a rede definida.

## Decisions

### D1. E-mail sem confirmação no M1

Não há envio de e-mail, e travar a loja por isso impediria o uso. O e-mail só serve para entrar e recuperar o acesso.

- Quem cadastrar o e-mail de outra pessoa perde a conta quando a dona redefinir a senha, porque isso encerra as sessões.
- Quem errar o próprio e-mail não consegue recuperar a senha. As telas devem mostrar o e-mail digitado.
- `be-account-recovery` pode acrescentar a confirmação sem mudar o que existe.

O cadastro responde 409 para e-mail em uso, como o contrato já prevê. Isso revela que a conta existe. Sem e-mail para avisar o dono, a alternativa seria fingir sucesso e deixar a pessoa sem entender por que não entra. Login e recuperação não revelam. O limite do BFF reduz a varredura.

### D2. Várias lojas por conta

O vínculo é uma tabela de conta, loja e papel, e o contrato já devolve uma lista. Não há limite no backend. As telas do M1 podem tratar só a primeira.

O token não lista as lojas. O vínculo é lido a cada requisição, então perder o acesso vale na hora.

### D3. Sessão de 60 dias sem uso, sem prazo máximo

Um prazo máximo derrubaria o balcão em uma sexta à noite, e o pedido deixaria de aparecer. O risco de um celular perdido é tratado por: saída, redefinição de senha que encerra tudo, detecção de cópia e senha para ações sensíveis.

30 dias foi descartado por não cobrir férias coletivas. O token de acesso dura 15 minutos, como nos exemplos do contrato.

### D4. Refresh token: valor aleatório, guardado como resumo

São 256 bits aleatórios, com o prefixo `mlr_`, que permite mascarar no log. O banco guarda só o SHA-256. Resumo lento não ajuda aqui, porque não há como adivinhar 256 bits.

### D5. Token antigo vale até o seguinte ser usado

Trocar a cada uso e punir qualquer repetição desconecta quem perdeu a resposta por falta de sinal ou renovou em duas abas. A regra:

| Token apresentado | Resultado |
|---|---|
| Nunca usado, criado pelo último usado | Vale, e passa a ser o último usado |
| O último usado | Vale de novo. A resposta anterior se perdeu |
| Qualquer outro da sessão | Cópia em uso: a sessão termina |

Cada token guarda o resumo do que o criou, e a sessão guarda o do último usado. Com cópia, dono e ladrão seguem caminhos diferentes, e o segundo a usar o seu encerra os dois.

Descartado: aceitar a repetição por alguns segundos. Resolve as abas, mas não um celular que ficou minutos sem sinal.

A linha da sessão fica travada durante a renovação. O encerramento é gravado antes da resposta de erro, porque uma exceção dentro da transação o desfaria.

Terminar uma sessão apaga a linha e, com ela, os tokens. Os tokens com mais de 60 dias saem na renovação, e as sessões vencidas de uma conta saem no login. Não há tarefa periódica.

### D6. JWT assinado com HMAC

Só o backend cria e confere o token. Uma chave só, HS256, basta. Par de chaves (RS256, ES256) serviria se o BFF conferisse sozinho, mas ele só repassa.

- **Conteúdo:** conta (`sub`), sessão (`sid`), emissão, validade e momento da senha (`auth_time`). Nenhum dado pessoal.
- **Chave:** `MENULABS_AUTH_SIGNING_KEY`, com ao menos 32 bytes. Fora do ambiente local, sem ela o backend não sobe. No ambiente local, ela é criada a cada subida, então não há chave no repositório para alguém copiar.
- **Troca:** mudar a variável e reiniciar. Os tokens de acesso caem, e os clientes renovam sozinhos.
- **Sessão conferida a cada requisição**, com uma leitura pela chave primária. Sair ou reutilizar um token vale na hora, e não depois de 15 minutos.

Com essa leitura, um token opaco também serviria. O JWT continua porque recusa token vencido ou falso sem ir ao banco e já traz `auth_time`.

### D7. Senha com Argon2id

19 MiB, 2 passagens e 1 linha, o mínimo que a OWASP recomenda. O valor guardado traz os parâmetros, então aumentar depois não invalida nada.

| Opção | Por que não |
|---|---|
| bcrypt | Ignora o que passa de 72 bytes, e o contrato aceita 128 caracteres |
| PBKDF2 | Já vem no Java, mas é o mais barato de atacar com placa de vídeo |

- Exige Bouncy Castle, gratuito.
- Como cada cálculo ocupa 19 MiB, no máximo um por processador roda ao mesmo tempo. Sem isso, uma rajada de logins derrubaria o processo que recebe os pedidos.
- No login de e-mail sem conta, calcula-se contra um valor fixo, para o tempo ser o mesmo.

A regra é tamanho mais uma lista curta das senhas mais usadas, como o NIST orienta. Exigir símbolo e maiúscula leva a `Senha@123`.

### D8. Tabelas que não são de uma loja

Schema `accounts`, todas na lista de exceções do teste, com o motivo:

| Tabela | Por que não tem loja |
|---|---|
| `users` | A pessoa existe antes da loja e pode ter várias |
| `sessions`, `refresh_tokens` | São da conta, lidas antes de saber a loja |
| `store_members` | Responde quais lojas a conta usa, antes de declarar a loja |

- Só o módulo de contas lê esse schema. Um teste recusa SQL de um módulo no schema de outro.
- O usuário da aplicação recebe só as permissões de que o código precisa: não apaga contas nem muda vínculos.
- Uma política por conta foi descartada: o login procura pelo e-mail antes de haver conta declarada, então a tabela mais sensível ficaria de fora de qualquer jeito.

### D9. Acesso decidido pelo caminho, em um lugar só

Uma configuração do Spring Security em `:backend:accounts` lista as rotas públicas. O resto exige sessão, e `/stores/{storeId}/**` exige vínculo. Os módulos não escrevem nada.

Descartado: anotação em cada rota. Esquecê-la abriria a rota.

- Sem vínculo, a resposta é 404, como o contrato pede.
- `POST /stores/{storeId}/orders` é público: quem compra não tem conta. O pedido manual do painel terá rota própria em `be-orders`.
- As rotas públicas ignoram o cabeçalho `Authorization`. Sem isso, a renovação falharia por causa do token vencido que ela vem trocar.
- Rota inexistente sem sessão passa a responder 401.

Duas peças ficam em `:backend:common`, porque outros módulos precisam delas:
- `StoreAccess`: o canal de tempo real pergunta, a cada leitura, se quem o abriu ainda tem acesso.
- `@SensitiveAction`: marca uma rota que exige senha recente. Os primeiros usos são de `be-payments` e `be-privacy`.

### D10. Conferência das lojas ligada por padrão

`menulabs.auth.store-access-check` vale `true`. O perfil `local` a desliga, e `MENULABS_STORE_ACCESS_CHECK=true` liga. Desligada fora do perfil `local`, o backend não sobe.

Ligada no ambiente local, falta uma loja para testar. Até `be-store-profile`, uma configuração provisória do perfil `local` torna cada conta nova dona das duas lojas de exemplo do BFF.

`bff-auth` liga de vez: envia o token e apaga a linha do perfil `local`.

## Risks / Trade-offs

- [O cadastro revela se um e-mail tem conta] → D1. `bff-auth` limita as tentativas.
- [Sem limite de tentativas até `bff-auth`] → o backend só escuta em 127.0.0.1, e nada é publicado antes.
- [Ladrão com token copiado de um aparelho que nunca mais renova] → a cópia vale até 60 dias sem uso. Redefinir a senha encerra.
- [Duas leituras a mais por requisição de loja] → as duas são por chave primária.
- [Uma leitura a mais a cada 3 s por canal aberto] → o mesmo custo já aceito no ADR 0009.
- [A lista de senhas comuns é curta] → cobre as mais tentadas; o limite de tentativas cobre o resto.

## Migration Plan

Uma migração com schema novo. As rotas de pedido só mudam no PR 4 e continuam abertas no ambiente local. Para voltar atrás, reverter o PR e recriar o banco local.
