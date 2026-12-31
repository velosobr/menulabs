# Design

## Context

- Ver `proposal.md` para a motivação. O contrato já descreve as rotas e não muda.
- O ADR 17 traz a tabela do que o BFF precisa cumprir. O ADR 2 diz que ele não tem banco nem regra de negócio.
- O backend confere a sessão no banco em toda requisição. No canal ao vivo, confere de novo antes de cada entrega e a cada 3 segundos, sem olhar o vencimento do token.
- `OrderJourneyTest` (em `app/`) e `test:local-order` (em `storefront/`) leem a fila sem token, e estas pastas não podem mudar aqui.
- `be-store-profile`, em outra janela, vai criar no ambiente local a conta `dono@example.com`, dona das duas lojas de exemplo, e trazer o nome das lojas na conta.

## Goals / Non-Goals

**Goals:**
- Cada linha da tabela do ADR 17 tem um teste.
- Esquecer o token em uma rota nova fecha a rota, em vez de abri-la.

**Non-Goals:**
- Proteger contra um ataque de volume. Isso é da rede, em `deploy`.
- Contar a mesma tentativa em mais de uma instância do BFF.

## Decisions

### D1. O cabeçalho `Origin` decide o formato

Registrado no ADR 0019. Todo navegador envia `Origin` em um POST, e uma página não consegue tirá-lo nem trocá-lo.

| Quem chama | Entrar e criar conta | Renovar e sair |
|---|---|---|
| `Origin` do painel | Só `COOKIE`. `BODY` é 400 | Lê só o cookie. Token no corpo é 400 |
| Outro `Origin`, inclusive `null` | 403 | 403 |
| Sem `Origin` (app) | Só `BODY`. `COOKIE` é 400 | Lê só o corpo. O cookie é ignorado |

A resposta sai sempre pelo canal da pergunta. Assim, um script na página do painel não consegue trocar o cookie por um token legível, e um token do corpo nunca vira cookie, o que permitiria plantar a sessão de outra pessoa.

Descartado: confiar só no campo `refreshTokenDelivery`, porque a página o escolhe. Descartado: reconhecer o app por `Client-Version`, porque uma página também pode enviá-lo.

### D2. O BFF repassa o token e não o lê

Cada rota do painel recebe um `AccessToken` como parâmetro. Sem ele, a resposta é 401 antes de procurar a loja. O cliente HTTP do backend exige o cabeçalho em cada método, então esquecer de passá-lo não compila ou resulta em 401.

- Descartado: conferir a assinatura no BFF. Duplicaria a chave e não saberia de uma saída.
- Descartado: um interceptador que copia o cabeçalho em toda chamada. Enviaria o token também às rotas públicas, e o canal abre em outra thread.

### D3. Canal mais longo que o token

O token serve para abrir o canal. Depois disso, quem confere é o backend, pela sessão, a cada entrega. O BFF não guarda nem renova token. Quando o backend encerra, o BFF encerra o do painel (ADR 10). Se o painel reconecta com o token vencido, recebe 401, renova e volta com o último cursor.

Descartado: encerrar o canal quando o token vence. Todo painel aberto reconectaria a cada 15 minutos, sem ganho.

### D4. Limites

Registrado no ADR 0020. Os valores estão em `specs/request-limits`.

- **Rede móvel dividida:** o limite apertado é por e-mail e rede juntos. Só o erro conta. Quem divide o endereço com um atacante não percebe.
- **Dono bloqueado por um atacante:** o limite por e-mail, somando as redes, é dez vezes maior, e não afeta quem já está dentro.
- **Tentativas simultâneas:** a tentativa é gasta antes de chamar o backend e devolvida se a senha estava certa ou se o backend falhou.
- **Formato:** cada chave guarda um instante, e as tentativas voltam aos poucos. Uma janela fixa permitiria o dobro na virada.
- **Onde:** memória do BFF, até 100 mil chaves por limite, com resumo no lugar do e-mail e do endereço. Reiniciar zera a contagem.
- **Confirmação da senha:** o BFF consulta a conta com o token e conta por ela. Contar por token permitiria recomeçar a cada renovação, e ler o token no BFF aceitaria um forjado.
- **Endereço:** vem da conexão. `MENULABS_TRUSTED_PROXIES` lista os proxies cujo `X-Forwarded-For` vale, lido da direita para a esquerda até o primeiro endereço que não é de um proxy. O tratamento automático do Spring fica desligado, porque confia em toda rede privada, e no Docker todo cliente chega por uma.
- Descartado: Redis, mais um serviço para operar. Descartado: biblioteca de limite. A conta são poucas linhas, e o que é difícil, a escolha da chave, ela não resolve.

### D5. Endereço só do painel

`MENULABS_DASHBOARD_URL` diz a origem do painel. O BFF a usa para conferir `Origin` e, quando o `Host` é o do painel, responde só a `/api`.

| | Painel | Lojas |
|---|---|---|
| Local | `http://localhost:5173` (Vite, que repassa `/api`) | `http://localhost:8081` (BFF) |
| Publicado | Um endereço só dele. O proxy serve os arquivos do painel e repassa `/api` | Outro endereço, todo do BFF |

No ambiente local, o navegador envia o cookie de `localhost` a qualquer porta, então a página de uma loja o enviaria. A conferência de `Origin` a recusa, e isso torna o ambiente local um bom teste. O BFF não serve os arquivos do painel: a publicação decide em `deploy`.

### D6. Recuperação de acesso

As duas rotas respondem 503 com `Retry-After` de uma hora. A tela já trata esse caso.

- Descartado: 202. A pessoa esperaria um e-mail que não vem.
- Descartado: 404. A tela o trata como falha inesperada, e o contrato diz que a rota existe.
- Descartado: repassar ao backend. Rota desconhecida sem sessão recebe 401, que o painel lê como fim da sessão.

### D7. Conferência das lojas ligada, sem mexer no app

A opção de desligar sai do código. Para o que ainda não sabe entrar, `bff/local/signed-in.mjs` abre uma porta na própria máquina, entra com `dono@example.com` e acrescenta o token às rotas de loja. No CI, `OrderJourneyTest` e `test:local-order` passam por ele, com a variável `MENULABS_BFF_URL` que já aceitam. A fila continua protegida, e `app-auth` apaga o programa.

Ele entra e, se a conta não existe, a cria. Assim funciona antes e depois de `be-store-profile`. Só aceita um BFF em `localhost`.

Descartado: manter a conferência desligada no ambiente local. O CI nunca provaria a fila protegida.

### D8. Painel real no CI

Um teste em `web/` abre o painel publicado no Chrome, com `/api` repassada ao BFF do ambiente local. Ele entra, recarrega, sai e confere o cookie. O vídeo do entregável sai do mesmo roteiro.

## Risks / Trade-offs

- [Reiniciar o BFF zera a contagem] → Só quem opera reinicia, e o limite volta em seguida.
- [Mais de uma instância multiplica os limites] → O ADR 0020 pede para rever nesse caso.
- [Muitas redes juntas podem bloquear novos logins de uma conta] → Quem está dentro continua, e volta uma tentativa por minuto.
- [Atrás de um proxy não declarado, todos dividem um endereço] → `deploy` precisa preencher `MENULABS_TRUSTED_PROXIES`. O erro bloqueia gente demais, em vez de abrir a proteção.
- [Um navegador sem `Origin` no POST não entraria] → Todos os atuais enviam.
- [`be-store-profile` mexe nos mesmos testes do backend] → Quem mergear depois ajusta; o CI acusa.

## Migration Plan

Nada foi publicado. No ambiente local, apagar `MENULABS_STORE_ACCESS_CHECK` de quem a usava.
