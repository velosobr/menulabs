# Regras e modelos do domínio

| | |
|---|---|
| ID | `domain-rules` |
| Área | Domínio |
| Tamanho | M |
| Onda | 1 |
| Depende de | nenhum |
| Libera | `shared-kernel`, `api-contract` |
| Requisitos do PRD | PED-02, PED-03, CAR-02, LOJ-04, NF-06 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Glossário, entidades, estados do pedido e do pagamento, dinheiro, grupos de opções, cálculo do total e regras de entrega.

## Dentro do escopo
- Glossário e entidades da seção 10.1 do PRD
- Máquina de estados do pedido e do pagamento
- Cálculo do total: itens, adicionais, taxa e pedido mínimo
- Regras de grupos de opções e de loja aberta
- Exemplos de entrada e saída em formato que testes em Kotlin e TypeScript consigam ler, com o cardápio do Açaí do Brunão como caso principal

## Fora do escopo
- Código Kotlin (`shared-kernel`)
- Formato da API (`api-contract`)

## Parte de
- `PRD.md` e `docs/breakdown/OVERVIEW.md`. Não há código anterior.

## Entrega para os próximos
- Regras, modelos e exemplos de cálculo.

## Pronto quando
- Regras documentadas com exemplos de entrada e saída que servem de casos de teste.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Documento de regras com diagrama de estados e uma tabela de cálculos de pedidos reais de açaí.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- O servidor sempre recalcula o total. A prévia no cliente é só conveniência.
- Dinheiro em inteiros na menor unidade da moeda, para evitar erro de arredondamento.

## Perguntas em aberto para a sessão do chunk
- O Açaí do Brunão tem acompanhamentos grátis até um limite? O CAR-02 não prevê isso.
- O tamanho do copo muda o preço base, os limites ou os dois?
- Como deixar espaço para pizza meio a meio sem construí-la agora?
- O cliente pode cancelar o próprio pedido ou só a loja?
- O que acontece com o pagamento confirmado de um pedido cancelado?
