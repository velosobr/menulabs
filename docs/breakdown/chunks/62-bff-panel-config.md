# BFF da configuração

| | |
|---|---|
| ID | `bff-panel-config` |
| Área | BFF |
| Tamanho | M |
| Onda | 13 |
| Depende de | `bff-auth` (sessão dos clientes e limite de requisições), `be-privacy` (exportação, exclusão e anonimização), `be-account-recovery` (redefinição de senha e envio de e-mail) |
| Libera | `web-config-integration` |
| Requisitos do PRD | LOJ-01, LOJ-02, LOJ-03, LOJ-04, LOJ-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Loja, cardápio, horários, entrega, pagamento, imagens, conta e dados.

## Dentro do escopo
- Loja, cardápio, horários e entrega
- Pagamento e imagens
- Conta e dados
- Envio de até 15 MB, com tempo limite maior que os 5 s atuais: uma foto grande leva até 2 s para processar, e a espera pode somar 3 s

## Fora do escopo
- Operação (`bff-panel-operations`)

## Parte de
- `bff-auth`: sessão dos clientes e limite de requisições.
- `be-privacy`: exportação, exclusão e anonimização.
- `be-account-recovery`: redefinição de senha e envio de e-mail.

## Entrega para os próximos
- API real da configuração para a web.

## Pronto quando
- Os testes de contrato da configuração passam contra o backend real.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger do BFF montando uma loja do zero.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Uma aplicação Spring separada e única para site e painel, na frente do monólito.
- O BFF não tem regra de negócio nem banco próprio: agrega, adapta e protege.

## Perguntas em aberto para a sessão do chunk
- O envio de imagem passa pelo BFF ou vai direto ao armazenamento?

## Para esta sessão, de `be-store-profile`
- O backend devolve identificador, perfil e `profileVersion`. O BFF junta o resto da loja e responde `assemblyAnimationEnabled` como `false`.
- `version` é obrigatório ao salvar o perfil, e uma versão antiga recebe `EDIT_CONFLICT`.

## Para esta sessão, de `be-catalog`
- As rotas do cardápio no backend têm os mesmos caminhos e formatos do contrato, sem `assemblyTemplate`, `assemblyRole` e `drawing`. O BFF responde `null`.

## Para esta sessão, de `be-store-settings`
- As rotas `hours`, `pause` e `fulfillment` do backend têm os caminhos e formatos do contrato. A resposta traz a loja sem `payment` e `assemblyAnimationEnabled`.
- Horários e entrega pedem `version`. A pausa não.
