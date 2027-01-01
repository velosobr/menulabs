# Finalização do desktop

| | |
|---|---|
| ID | `app-desktop` |
| Área | App do painel (Compose) |
| Tamanho | S |
| Onda | 9 |
| Depende de | `app-order-queue` (fila, alerta e aviso de conexão do app) |
| Libera | `app-integration` |
| Requisitos do PRD | PAI-02 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Instalador, janela, alerta sonoro e notificação do sistema.

## Dentro do escopo
- Instalador
- Janela e bandeja do sistema
- Som e notificação com a janela minimizada

## Fora do escopo
- iOS (M2)

## Parte de
- `app-order-queue`: fila, alerta e aviso de conexão do app.

## Entrega para os próximos
- App instalado no desktop.

## Pronto quando
- O app instalado alerta sobre um pedido novo com a janela minimizada.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do app instalado alertando com a janela minimizada.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Ler "Para os próximos chunks" em [`app-order-queue`](38-app-order-queue.md).
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.

## Perguntas em aberto para a sessão do chunk
- Quais sistemas: Windows, macOS, Linux?
- Como o app se atualiza?
