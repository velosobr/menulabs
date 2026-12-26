# Design

## Context

- Regras do PRD já decididas: servidor recalcula, dinheiro em inteiros, estados propostos na seção 7.3.
- Kotlin (backend, BFF, app) e TypeScript (site, painel) vão implementar as mesmas regras.
- O cardápio real do Açaí do Brunão não está nos documentos.
- O mantenedor delegou as decisões a um agente Opus em 26/12/2026.

## Goals / Non-Goals

**Goals:**
- Uma regra, um exemplo executável, nenhuma interpretação.
- Regras simples para quem atende sozinho no celular.

**Non-Goals:**
- Definir formato de API, telas ou tabelas.
- Desconto, cupom, gorjeta, fiado, item avulso e agendamento.

## Decisions

### D1. As unidades mais caras são as inclusas

Assim, acrescentar uma opção nunca aumenta o total além do preço dela. Incluir as mais baratas quebra isso: com 2 inclusas e duas opções de R$ 5, somar uma de R$ 1 cobraria R$ 5. A ordem de escolha faria o mesmo açaí ter preços diferentes. Quem não quer dar um item caro o coloca em outro grupo.

### D2. Tamanho é uma variação do produto

Preço e ajustes de limites ficam no tamanho. Um grupo de opções não conseguiria alterar outro grupo, e produtos separados repetiriam a edição e o "esgotado".

### D3. Pizza meio a meio sem campo novo

O valor de cada grupo é calculado isoladamente, o preço base pode ser 0 e o pedido grava o valor cobrado por opção. No M2, uma regra de preço por grupo (soma, maior, média) entra sem mudar o que existe.

### D4. Só a loja muda o pedido

Cancelamento pelo cliente criaria corrida com o preparo e devoluções inesperadas. A transição pode ser acrescentada depois.

### D5. Pedido e pagamento não se alteram um ao outro

A plataforma não movimenta dinheiro, então marcar "devolvido" sozinha seria falso. "Devolução pendente" é calculada, não um estado a mais.

### D6. Regra por momento do pagamento

`UPFRONT` (Pix) e `ON_HANDOVER` (dinheiro e cartão). Mantém o domínio livre do nome do meio (NF-06).

### D7. Total esperado pelo cliente

O cliente envia o total que viu, só para comparação. Aceitar com novo total prejudica Pix e troco, que dependem do valor exato. O campo precisa nascer no `api-contract`.

### D8. Exemplos em pasta própria

`domain-examples/`, sob Apache-2.0, porque `shared` e `app` não podem depender de AGPL. Em `docs/`, mudar um exemplo não rodaria os testes; em `shared/`, não acionaria site e painel. Os casos usam um cardápio ilustrativo comum.

### D9. Erros sem efeito cascata

Produto indisponível encerra a avaliação do item. Sem tamanho válido, os limites dos grupos são desconhecidos e não são avaliados. Com erro em algum item, não se avaliam mínimo, total nem troco.

### D10. Código em inglês

Estados, motivos e erros em inglês, com glossário em `docs/domain/rules.md`. Mudar depois de `api-contract` custa caro.

## Risks / Trade-offs

- [Regras decididas sem o mantenedor] → Hipóteses abaixo, confirmadas antes de `api-contract` se possível. São reversíveis enquanto não houver dados.
- [Valores ilustrativos tomados por reais] → Rótulo no JSON, na documentação e no PR.
- [Exemplos com erro virariam regra] → Resultados esperados escritos à mão e conferidos por um cálculo independente.
- [Pix pendente trava o preparo de cliente conhecido] → A loja confirma manualmente; observar no piloto.

## Open Questions

Hipóteses adotadas, a confirmar com o mantenedor. Nenhuma muda o formato das regras, só valores ou condições:

| Hipótese | Se for diferente |
|---|---|
| O lojista aceita que as opções mais caras sejam as inclusas | Rever D1 |
| Não preparar com Pix pendente é aceitável | Remover a condição |
| O piloto não precisa de fiado, desconto nem item avulso | Nova mudança |
| Cancelamento só pela loja é suficiente | Acrescentar a transição |
| O Açaí do Brunão tem inclusos, tamanhos que mudam preço e limites, e porções repetidas | Só muda o cadastro |
| O Açaí do Brunão faz entrega e retirada | Só muda o cadastro |
