# bff-sessions Specification

## Purpose

Entrega a sessão do lojista ao navegador e ao app, cada um no formato que consegue guardar com segurança, e impede que outra página da internet use a sessão dele.

## Requirements

### Requirement: Formato decidido por quem chama
O BFF SHALL reconhecer um navegador pelo cabeçalho `Origin`. O navegador SHALL receber o refresh token só no cookie, e quem não envia `Origin` SHALL recebê-lo só no corpo. Pedir o formato do outro SHALL ser recusado sem chamar o backend.

#### Scenario: Login no navegador
- **WHEN** o painel web entra com `COOKIE`
- **THEN** o refresh token vem só no cookie, e o campo do corpo é `null`

#### Scenario: Login no app
- **WHEN** o app entra com `BODY`
- **THEN** o refresh token vem no corpo, e a resposta não traz cookie

#### Scenario: Página que pede o token no corpo
- **WHEN** uma requisição do navegador pede `BODY`, ou envia um refresh token no corpo
- **THEN** a resposta é 400, e nenhum token é entregue

#### Scenario: Cookie fora do navegador
- **WHEN** uma requisição sem `Origin` traz o cookie da sessão
- **THEN** o cookie é ignorado

### Requirement: Cookie da sessão
O cookie SHALL seguir a tabela do ADR 17: prefixo `__Secure-`, `HttpOnly`, `Secure`, `SameSite=Strict`, `Path=/api/auth`, sem `Domain`, com 60 dias renovados a cada troca.

#### Scenario: Renovação
- **WHEN** o painel renova a sessão
- **THEN** o cookie passa a ter o refresh token novo, por mais 60 dias

### Requirement: Cookie apagado só quando a sessão acabou
O BFF SHALL apagar o cookie quando a saída é confirmada e quando a renovação recebe 401. Em qualquer outra falha, MUST NOT apagá-lo.

#### Scenario: Sessão encerrada
- **WHEN** a renovação recebe 401 do backend, ou o cookie não existe ou não pode ser um token
- **THEN** a resposta é 401 e apaga o cookie

#### Scenario: Backend fora do ar
- **WHEN** a renovação ou a saída falha com 5xx
- **THEN** o cookie continua, e a pessoa pode tentar de novo

#### Scenario: Saída repetida
- **WHEN** o painel pede para sair sem cookie
- **THEN** a resposta é 204

### Requirement: Só o painel usa as rotas de sessão no navegador
As rotas em `/api/auth` SHALL recusar com 403 um `Origin` diferente do endereço do painel e SHALL aceitar só `application/json`. Nenhuma resposta SHALL permitir leitura por outra origem.

#### Scenario: Página de uma loja
- **WHEN** uma página no endereço das lojas, ou com origem `null`, chama uma rota de sessão
- **THEN** a resposta é 403, e o backend não é chamado

#### Scenario: Formulário de outro site
- **WHEN** a requisição chega como formulário ou texto
- **THEN** a resposta é 415

#### Scenario: Consulta prévia do navegador
- **WHEN** outra origem pergunta se pode chamar a API
- **THEN** a resposta não traz autorização

### Requirement: Endereço só do painel
No endereço do painel, o BFF SHALL responder só à API. As páginas, os arquivos e as imagens das lojas SHALL receber 404 ali.

#### Scenario: Página de loja no endereço do painel
- **WHEN** alguém abre o link de uma loja no endereço do painel
- **THEN** a resposta é 404

#### Scenario: Endereço das lojas
- **WHEN** o mesmo link é aberto no endereço das lojas
- **THEN** a página abre

### Requirement: Respostas da API fora do cache
Toda resposta em `/api`, inclusive de erro, SHALL trazer `Cache-Control: no-store`.

#### Scenario: Login e recusa
- **WHEN** o login funciona ou é recusado
- **THEN** a resposta não pode ser guardada

### Requirement: Identidade repassada ao backend
Toda rota do painel SHALL exigir o token de acesso e repassá-lo ao backend, que decide. O BFF MUST NOT repassá-lo em rota pública. Sem token, a resposta SHALL ser 401, sem chamar o backend.

#### Scenario: Rota do painel sem token
- **WHEN** qualquer rota do painel é chamada sem token, ou com um cabeçalho que não é de token
- **THEN** a resposta é 401, igual para uma loja que existe e uma que não existe

#### Scenario: Pedido do cliente com um token
- **WHEN** a criação de pedido chega com um token
- **THEN** ele não é repassado

### Requirement: Conta de quem entrou
O BFF SHALL devolver a conta com o nome e o papel em cada loja, no formato do contrato.

#### Scenario: Painel que abre
- **WHEN** o painel consulta a conta com uma sessão
- **THEN** recebe nome, e-mail e lojas dessa conta

### Requirement: Recuperação ainda indisponível
Enquanto não há envio de e-mail, pedir e usar um código de recuperação SHALL responder 503 com `Retry-After`. O BFF MUST NOT dizer que um e-mail foi enviado.

#### Scenario: Pedido de recuperação
- **WHEN** a pessoa pede o e-mail de recuperação
- **THEN** a resposta é 503, e a tela explica que não é possível agora
