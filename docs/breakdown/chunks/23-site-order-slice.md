# Fatia do pedido no site

| | |
|---|---|
| ID | `site-order-slice` |
| Área | Site da loja |
| Tamanho | S |
| Onda | 6 |
| Depende de | `site-foundation` (HTML no servidor, base TypeScript e componentes do site), `bff-order-slice` (criação de pedido e tempo real para os clientes) |
| Libera | `m0-gate` |
| Requisitos do PRD | PED-01 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Página mínima que cria um pedido real pelo BFF.

## Dentro do escopo
- Página mínima com um açaí fixo
- Envio do pedido real

## Fora do escopo
- Cardápio, montagem e checkout reais

## Parte de
- `site-foundation`: HTML no servidor, base TypeScript e componentes do site.
- `bff-order-slice`: criação de pedido e tempo real para os clientes.

## Entrega para os próximos
- Página que cria um pedido real.

## Pronto quando
- O pedido feito no navegador aparece gravado no backend.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do pedido feito no celular e print do registro no banco.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- A montagem animada é opcional para cada loja (CAR-08). Opções, regras e preço são os mesmos com ou sem ela.

## Perguntas respondidas
- **A página fica?** Até `site-checkout` substituí-la, no mesmo endereço. Fora do ambiente local ela responde 404.
- **Produto:** o primeiro do cardápio, localmente o X-salada. O backend local não vende açaí.
- **Sem JavaScript:** a página pode ser lida, mas não envia. O botão nasce desligado, para nome e celular nunca irem para o endereço.
- **Depois do envio:** "Pedido recebido", com o número, na mesma página e sem link de acompanhamento.

## Para os próximos chunks
- `m0-gate`: abrir `/brasa-27/checkout` no ambiente local. `npm run test:local-order`, em `storefront/`, faz o pedido no Chrome e o procura no backend; o CI repete.
- `site-checkout`: reaproveitar campos, avisos e envio (`Forms.kt`, `OrderParts.kt`, `order.ts`). Faltam entrega, escolha do pagamento, resumo de erros, dados lembrados e os diálogos de total que mudou e loja fechada.
- `site-tracking`: a confirmação ainda não promete atualização nem mostra link.
- `be-orders`: quando repetir a chave não duplicar o pedido, trocar o aviso `MAY_BE_DUPLICATED`, em `StorefrontTexts.kt`, pelo texto aprovado.
