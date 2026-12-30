# Impressão do pedido (M2)

| | |
|---|---|
| ID | `app-order-printing` |
| Área | App do painel (Compose) |
| Tamanho | M |
| Onda | 20 |
| Depende de | `pilot-readiness` (piloto pronto para começar) |
| Libera | nenhum |
| Requisitos do PRD | PAI-07 |

## Unidades do inventário
- Pedido impresso
- Configuração da impressora

## Objetivo
Imprimir o pedido na impressora térmica da cozinha, pelo app no computador.

## Dentro do escopo
- Impressão direta pelo app no computador, sem janela de confirmação
- Escolha da impressora e impressão de teste
- Reimpressão e aviso de falha

## Fora do escopo
- Impressão pelo app no Android e pelo painel web

## Parte de
- `app-desktop`: app instalado no desktop.
- `app-order-detail`: atendimento do pedido no app.

## Entrega para os próximos
- Pedido impresso na cozinha.

## Pronto quando
- Um pedido sai impresso em uma impressora térmica real, pelo app no computador.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do pedido saindo na impressora e foto do papel.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Fica para o M2. O piloto não depende da impressão.
- Sai do app no computador, porque o navegador sempre abre a janela de impressão.
- A sessão deste chunk começa por uma entrevista e registra um ADR antes de construir.

## Perguntas em aberto para a sessão do chunk
- Imprime ao aceitar, ao receber ou só pelo botão?
- Quais ligações: USB, rede ou Bluetooth?
- O que sai no papel, e quais dados do cliente a cozinha precisa ver?
- Uma via só, ou uma para a cozinha e outra para a entrega?
- Como evitar impressão repetida com dois computadores abertos?
- Qual impressora real será usada no teste? A compra é um custo a aprovar.
