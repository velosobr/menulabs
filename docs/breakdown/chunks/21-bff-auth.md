# Sessão e proteção no BFF

| | |
|---|---|
| ID | `bff-auth` |
| Área | BFF |
| Tamanho | M |
| Onda | 5 |
| Depende de | `bff-scaffolding` (aplicação do BFF e cliente do backend), `be-auth` (contas, identidade e reautenticação) |
| Libera | `bff-panel-config`, `bff-panel-operations` |
| Requisitos do PRD | SEG-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Sessão para web e app, repasse de identidade ao backend e limite de requisições.

## Dentro do escopo
- Sessão para a web e para o app
- Repasse de identidade ao backend
- Limite de requisições em login, criação de pedido e consulta de status
- Teste do pedido do site ao app (`OrderJourneyTest`) passando com a fila protegida e com o limite de pedidos

## Fora do escopo
- Contas e senhas (`be-auth`)

## Parte de
- `bff-scaffolding`: aplicação do BFF e cliente do backend.
- `be-auth`: contas, identidade e reautenticação.

## Entrega para os próximos
- Sessão dos clientes e limite de requisições.

## Pronto quando
- Login e renovação funcionam para web e app, e o excesso de requisições é bloqueado.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Log do login funcionando nos dois formatos e da resposta de bloqueio por excesso.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Uma aplicação Spring separada e única para site e painel, na frente do monólito.
- O BFF não tem regra de negócio nem banco próprio: agrega, adapta e protege.

## Perguntas respondidas
- **Cookie ou token:** cookie na web e corpo no app. O cabeçalho `Origin` decide, e nenhum consegue pedir o formato do outro ([ADR 0019](../../decisions/0019-let-the-origin-header-choose-how-a-session-travels.md)).
- **Identidade:** o BFF repassa o token de acesso sem lê-lo. O canal ao vivo o usa só para abrir, e o backend continua conferindo a sessão.
- **Limite na mesma rede móvel:** as senhas erradas contam por e-mail e rede juntos, então o vizinho e o dono não são bloqueados. A contagem fica na memória do BFF ([ADR 0020](../../decisions/0020-count-requests-in-the-memory-of-the-bff.md)).
- **Endereços:** o painel tem um só dele, em `MENULABS_DASHBOARD_URL`. Ali o BFF só responde a `/api`.
- **Recuperar acesso:** 503 até `be-account-recovery`.

## Para os próximos chunks
- `app-auth`: entrar com `refreshTokenDelivery: BODY` e apagar `bff/local/signed-in.mjs`, com os passos dele no CI e no CONTRIBUTING.
- `be-account-recovery`: trocar o 503 de `SessionController.recoverAccess` pelo repasse ao backend, com limite por rede e por conta em `PasswordLimits`. O cookie desse navegador não é apagado pela redefinição; a renovação seguinte recebe 401 e o apaga.
- `bff-panel-config` e `bff-panel-operations`: toda rota do painel recebe `AccessToken` e o repassa. `DashboardIdentityTest` ataca a rota nova sozinho.
- `bff-storefront`: a consulta do pedido em `/api/storefront/orders/{trackingCode}` já tem limite. Apagar `SampleOrderStatusController`, dos testes, quando a rota existir.
- `web-order-queue`: abrir o canal com `fetch` e o cabeçalho `Authorization`. `EventSource` não envia cabeçalhos, e o token não pode ir no endereço.
- `deploy`: endereços diferentes para o painel e as lojas, `MENULABS_DASHBOARD_URL` e `MENULABS_TRUSTED_PROXIES`. Sem a lista de proxies, todos os clientes contam como um só e se bloqueiam. Uma instância do BFF; com duas, rever o ADR 0020.
