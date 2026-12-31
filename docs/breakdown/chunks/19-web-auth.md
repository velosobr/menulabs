# Conta e acesso na web

| | |
|---|---|
| ID | `web-auth` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 4 |
| Depende de | `web-design-system` (tema e componentes React responsivos), `api-contract` (contratos, modelo de erros e dados de exemplo) |
| Libera | `web-config-integration`, `web-operations-integration` |
| Requisitos do PRD | LOJ-01 |

## Unidades do inventário
- Entrar e criar conta
- Recuperar acesso

## Objetivo
Entrar, criar conta e recuperar acesso, com sessão no navegador.

## Dentro do escopo
- Entrar e sair
- Criar conta
- Recuperar acesso

## Fora do escopo
- Criação da loja (`web-onboarding`)

## Parte de
- `web-design-system`: tema e componentes React responsivos.
- `api-contract`: contratos, modelo de erros e dados de exemplo.

## Entrega para os próximos
- Sessão do lojista na web.

## Pronto quando
- Os três fluxos passam com API simulada.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo dos três fluxos no celular.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.

## Perguntas respondidas
- **Senha simples:** um campo só, que pode ser mostrado e colado, com pelo menos 8 caracteres e sem regra de símbolos. A senha muito usada é recusada no campo, com uma sugestão.
- **Sessão:** acesso só na memória da aba e refresh token em cookie `HttpOnly` ([ADR 0017](../../decisions/0017-keep-the-web-session-in-memory-and-an-http-only-cookie.md)).
- **Várias abas:** renovam em fila, com o cadeado do navegador.
- **Sessão que termina com a página aberta:** a pessoa vai para Entrar, com um aviso, e volta para a mesma página. O que estava digitado se perde.
- **Depois de criar a conta:** uma página provisória diz que falta criar a loja.

## Para os próximos chunks
- `bff-auth`: a tabela do ADR 0017 diz o que o cookie precisa cumprir. O 429 precisa trazer `Retry-After`. O painel precisa de uma origem só dele.
- `be-account-recovery`: o link do e-mail é `/reset-password#token=...`, com o código depois do `#`.
- `web-onboarding`: entra no lugar de "Sua conta está pronta", em `StoresScreen`.
- `web-account-data`: leva o botão Sair (`SignOutButton`) para Conta e dados, e acrescenta à sessão a confirmação da senha antes de uma ação sensível.
- Telas do painel: a rota nasce em `src/app/routes/_dashboard`, e os dados vêm de `session.request`. Ver a seção Session do `CONTRIBUTING.md`.
- A situação "No app" do design é de `app-auth`.
