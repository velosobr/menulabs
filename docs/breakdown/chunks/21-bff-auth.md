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

## Perguntas em aberto para a sessão do chunk
- Cookie seguro na web e token no app, ou o mesmo nos dois?
- Qual limite não atrapalha vários clientes na mesma rede móvel?
