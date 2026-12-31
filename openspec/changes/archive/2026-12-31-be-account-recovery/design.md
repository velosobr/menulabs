# Design

## Context

- Ver `proposal.md` para a motivação. O contrato já define `POST /auth/password-reset-requests`, com 202 sempre igual, e `POST /auth/password-resets`, com 204 ou 422 `RESET_TOKEN_INVALID`. As telas do `web-auth` já usam os dois, com o link `/reset-password#token=...`.
- O `bff-auth` já foi entregue e conta tentativas por rede (ADR 0020). O backend não conhece a rede de quem chama.
- Contas, sessões e tokens ficam no módulo `accounts`, com SHA-256 para valores aleatórios (ADR 0012).

## Goals / Non-Goals

**Goals:**
- Ninguém descobre quem tem conta, nem pela resposta nem pelo tempo.
- Ninguém impede o dono de recuperar a conta.

**Non-Goals:**
- Garantir a entrega. A pessoa pode pedir de novo.

## Decisions

### D1. Link de 1 hora, e o anterior continua valendo

O e-mail pode atrasar, e a pessoa pode ler em outro aparelho. 15 minutos venceria antes; 24 horas deixaria uma porta aberta na caixa de entrada.

Invalidar o anterior a cada pedido parece mais seguro, mas permite que qualquer um, sabendo o e-mail, derrube o link do dono sem parar. Também falha quando dois e-mails chegam fora de ordem. Três links de 256 bits não são mais fáceis de adivinhar do que um. Usar um deles invalida todos.

### D2. Limite de 3 links válidos por conta, no banco

O limite conta os links que ainda valem, e o prazo do limite é o do link. Então, quando um pedido é recusado, há sempre um link válido na caixa do dono: quem insiste não o deixa de fora.

- A linha da conta fica travada durante a contagem, para pedidos simultâneos não passarem.
- E-mail sem conta não envia nada, então não precisa de limite aqui.
- O limite por rede é do BFF.

Descartado: intervalo mínimo entre e-mails, que não limita o total e atrasa quem não recebeu o primeiro.

### D3. Tudo depois da resposta

A requisição só confere o formato e põe o e-mail em uma fila na memória. Procurar a conta, criar o link e enviar acontece depois. O tempo é igual porque o caminho é o mesmo, e não por uma espera artificial.

- Quatro envios ao mesmo tempo e fila de 1000. Fila cheia descarta e registra um aviso, sem mudar a resposta.
- Ao desligar, o backend espera até 20 segundos pelos envios em andamento.
- Se o processo cair, os pedidos da fila se perdem, e a pessoa pede de novo. Uma tabela de envios evitaria isso, mas guardaria o token ou exigiria uma tarefa periódica, para um caso raro e fácil de repetir.

### D4. Falha no envio

São três tentativas, com 2 e 10 segundos de intervalo. Se todas falharem, o link é apagado, para não contar no limite, e o log registra o erro sem o endereço. A pessoa não é avisada, porque isso revelaria a conta.

Se o servidor aceitou e a resposta se perdeu, a nova tentativa manda o mesmo link outra vez.

### D5. Token

256 bits aleatórios, com o prefixo `mlp_`, que permite mascarar no log. O banco guarda só o SHA-256, como no refresh token. O token vai depois do `#`, que o navegador não envia ao servidor.

Tabela `accounts.password_reset_tokens`, na lista de exceções do isolamento: pertence à conta. Os vencidos de uma conta saem no pedido seguinte.

### D6. Troca da senha

1. Procurar o link válido. Sem ele, 422, sem calcular a senha: um token inventado custa uma leitura.
2. Conferir a regra da senha com o e-mail da conta. Recusada, o link continua valendo.
3. Calcular o Argon2id fora da transação.
4. Em uma transação: travar a conta, conferir de novo o link, gravar a senha, apagar todos os links e todas as sessões.

**Encerra todas as sessões, inclusive a de quem trocou.** Quem chega por esse caminho não está com a sessão em uso, e o motivo pode ser um aparelho roubado. O contrato e a tela já dizem isso. A pessoa entra com a senha nova.

**Login em andamento.** Hoje o login confere a senha e depois abre a sessão. Uma troca entre os dois deixaria viva uma sessão aberta com a senha antiga. O login passa a travar a conta e a conferir que a senha guardada ainda é a mesma antes de abrir a sessão.

### D7. SMTP atrás de `EmailSender`

Todo provedor aceita SMTP, então trocar de provedor é mudar variáveis. Uma API própria de um provedor seria outra implementação de `EmailSender`.

- A interface fica no módulo de contas, o único que envia. Vai para `:backend:common` quando houver um segundo.
- Fora do ambiente local, STARTTLS é obrigatório. Sem isso, o link iria aberto pela rede.
- Cada etapa do SMTP tem 10 segundos. O padrão é esperar para sempre.
- O indicador de saúde do e-mail fica desligado: e-mail fora do ar não pode tirar do ar quem recebe pedidos.
- Variáveis: `MENULABS_DASHBOARD_URL`, `MENULABS_EMAIL_FROM`, `MENULABS_SMTP_HOST`, `MENULABS_SMTP_PORT`, `MENULABS_SMTP_USERNAME`, `MENULABS_SMTP_PASSWORD`.

### D8. Conteúdo do e-mail

Texto simples e HTML com as cores do design, sem imagem nem endereço de terceiros. Não mostra o nome da conta: quem se cadastra com o e-mail de outra pessoa poderia escrever ali um golpe, enviado por nós.

O design aprovado não tem este e-mail. O visual fica para o usuário conferir.

### D9. Caixa local: Mailpit

Um serviço pequeno, gratuito, que recebe SMTP e mostra a mensagem no navegador. O teste do envio usa a mesma imagem, então cobre acentos e cabeçalhos de verdade. Os outros testes usam uma caixa na memória.

### D10. Limites por rede no BFF

O limite do backend protege a caixa de entrada de cada conta. O do BFF impede que uma rede encha a fila com muitos e-mails.

- 20 pedidos de link por rede e depois um a cada 3 minutos, como no cadastro. E-mail inválido e falha do backend não contam.
- 20 links inválidos por rede e depois um a cada 3 minutos. Senha recusada não conta.
- O bloqueio não depende do e-mail, então não revela a conta.

## Recomendação para `deploy`

Nada foi contratado. Os valores vêm de comparações de terceiros, lidas em 2026-12-31, e precisam ser conferidos nas páginas oficiais.

| Provedor | Gratuito | Observação |
|---|---|---|
| Brevo | 300 por dia | Recomendado: maior limite diário, SMTP |
| Resend | 3000 por mês, 100 por dia | Alternativa, com mais volume por mês |
| Amazon SES | Só por um período | Mais barato em volume; exige conta na AWS |

Qualquer um exige domínio próprio, com SPF, DKIM e DMARC.

## Risks / Trade-offs

- [Muitos e-mails sem conta enchem a fila] → cada um custa só uma leitura, e o limite por rede é do BFF.
- [Reiniciar perde pedidos na fila] → espera de 20 segundos e novo pedido.
- [Quem lê a caixa de entrada do dono troca a senha] → vale para qualquer recuperação por e-mail; prazo curto e uso único.

## Migration Plan

Só acrescenta uma tabela e a permissão de mudar a senha. Voltar à versão anterior funciona com a tabela presente. Uma publicação passa a exigir as variáveis de D7.

## Open Questions

Nenhuma.
