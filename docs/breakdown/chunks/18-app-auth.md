# Entrada no app

| | |
|---|---|
| ID | `app-auth` |
| Área | App do painel (Compose) |
| Tamanho | S |
| Onda | 4 |
| Depende de | `app-design-system` (tema e componentes Compose), `api-contract` (contratos, modelo de erros e dados de exemplo) |
| Libera | `app-integration` |
| Requisitos do PRD | LOJ-01 |

## Unidades do inventário
- Entrar

## Objetivo
Tela de login, sessão guardada com segurança e renovação.

## Dentro do escopo
- Login e saída
- Sessão guardada com segurança
- Renovação automática
- Entrada no teste do pedido do site ao app (`OrderJourneyTest`)
- Retirada de `bff/local/signed-in.mjs`, que entrava no lugar do app no ambiente local e no CI

## Fora do escopo
- Criar conta e recuperar acesso (`web-auth`)

## Parte de
- `app-design-system`: tema e componentes Compose.
- `api-contract`: contratos, modelo de erros e dados de exemplo.

## Entrega para os próximos
- Sessão do lojista no app.

## Pronto quando
- Login, renovação e saída funcionam com API simulada em Android e desktop.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do login em Android e desktop.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.

## Perguntas respondidas
- **Criar conta e recuperar a senha:** duas frases em Entrar abrem `/sign-up` e `/recover-password` do painel web. O e-mail digitado não vai no endereço.
- **Onde fica a sessão:** Android Keystore, Keychain, DPAPI ou Secret Service ([ADR 0022](../../decisions/0022-keep-the-app-session-in-the-protected-storage-of-each-system.md)). Sem eles, só na memória.
- **Renovação:** uma por vez. Só um 401 do contrato encerra a sessão.
- **Fila aberta quando a sessão termina:** o canal fecha na hora, e os pedidos saem da memória.
- **Loja:** uma abre direto; várias, a pessoa escolhe uma vez; nenhuma, o app leva à web.

## Para os próximos chunks
- Telas do app: os dados vêm do cliente de `signedInWith`, e a rota entra em `SignedInApp`, em `DashboardApp.kt`. Ver a seção Session do `CONTRIBUTING.md`.
- `app-order-queue`: o ícone de loja no topo da fila abre "Suas lojas", onde fica Sair. Ao usar o `DashboardShell`, manter esse caminho. O nome da loja vem de `/account`, e só o identificador fica guardado.
- `app-push`: ao sair, retirar o aparelho dos avisos antes de `Session.signOut`, que esquece o token.
- `app-desktop`: um segundo processo fecha sem aviso; trazer a janela aberta para a frente. No macOS, um app sem assinatura pede a senha do Keychain depois de cada atualização. O pacote precisa das bibliotecas da JNA.
- `deploy`: `API_URL` e `DASHBOARD_URL` em `app/android/build.gradle.kts`, e os mesmos endereços no pacote do desktop.
- iOS, no M2: falta só um `SecretStore` com o Keychain.
