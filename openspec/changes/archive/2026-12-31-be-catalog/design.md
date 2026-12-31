# Design

## Context

- Ver `proposal.md` para a motivação. O contrato já descreve todas as operações do cardápio, com `version` no produto e grupos dentro dele.
- `shared/` já tem `Product`, `OptionGroup` e `priceProduct`. As classes recusam, com exceção, limites contraditórios.
- `StoreMenus`, em `:common`, devolve hoje produtos, moeda e configurações da loja de uma vez. Só os produtos pertencem a este chunk.
- O design aprovado mostra "Em Adicionais, usado em 2 produtos" na tela de esgotados.
- Site e testes do ambiente local pedem produtos pelo identificador legível, como `x-salada`.

## Goals / Non-Goals

**Goals:**
- Uma mudança em uma tela nunca apaga em silêncio a de outra.
- O pedido nunca vê metade de uma edição.
- As regras que o banco consegue garantir ficam nele.

**Non-Goals:**
- Biblioteca de grupos compartilhados.
- Histórico do cardápio ou desfazer uma exclusão.

## Decisions

### D1. O grupo de opções pertence a um produto

Mudar "Adicionais" no hambúrguer não muda nada na batata. Um grupo compartilhado economiza digitação, mas uma edição mudaria produtos que a tela não mostra, e cada um precisaria de exceções de limite e preço. O contrato já foi escrito assim.

Repetir trabalho se resolve na tela: copiar um grupo de outro produto, com os mesmos identificadores, que só precisam ser únicos dentro do produto. É assim que a tela de esgotados junta "Ovo, usado em 2 produtos", e uma só chamada esgota nos dois.

### D2. Tamanhos e grupos como documento, na linha do produto

`catalog.products` guarda tamanhos e grupos em duas colunas `jsonb`. Eles sempre são lidos e gravados inteiros, e ninguém os consulta por fora.

Com quatro tabelas, o pedido leria produto, grupos e opções em consultas separadas, e uma edição no meio daria o nome antigo com as opções novas. Uma linha é lida inteira. O preço é o banco não conferir o conteúdo do documento, que só entra depois de validado.

O formato gravado tem classes próprias, para uma mudança em `shared/` não mudar o que está no banco.

### D3. Uma trava por loja para mudar o cardápio

Toda mudança espera a anterior da mesma loja, com `pg_advisory_xact_lock`, como em `accounts`. Ler não espera. Limites, posição, ordem e "categoria vazia" dependem de várias linhas, e uma trava só evita analisar cada par de operações. Uma loja tem poucas pessoas editando, e cada mudança dura milissegundos.

### D4. Destaque: índice único no banco e troca na mesma transação

Um índice único parcial em `(store_id, category_id)`, só para os destacados, torna dois destaques impossíveis mesmo com um erro no código. Com a trava, edições simultâneas de produtos diferentes são todas aceitas, e a última fica com o destaque.

Quem perde o destaque muda de versão. Sem isso, um editor aberto nele, com o destaque ainda marcado, o tomaria de volta em silêncio.

### D5. A versão protege só o que o editor envia

| Mudança | Versão do produto |
|---|---|
| Edição, perda do destaque | cresce |
| Esgotado, ordem, troca de categoria sem destaque | não muda |

Esgotar é a ação mais comum no movimento. Se mudasse a versão, um toque no balcão derrubaria a edição aberta no escritório. Não há o que proteger: a edição não envia disponibilidade, e a do banco é mantida, por identificador.

### D6. Reordenar confere se o cardápio é o mesmo

A tela envia todas as categorias e produtos. Se o conjunto não for exatamente o atual, a resposta é `EDIT_CONFLICT`, e a tela recarrega. Encaixar o que falta no fim esconderia um produto novo em um lugar que ninguém escolheu.

Duas ordens com o mesmo conjunto são aceitas, e vale a última. Uma versão do cardápio inteiro evitaria isso, mas pediria mudança no contrato para proteger algo que se vê e se refaz em segundos.

### D7. Produto apagado some do banco

O pedido guarda uma cópia de nome e preço, sem chave estrangeira. Marcar como apagado deixaria um filtro para esquecer em cada consulta, e a foto presa. O identificador continua no pedido, para as métricas.

### D8. Limites

| O que | Limite | Motivo |
|---|---|---|
| Categorias por loja | 50 | Navegação do site |
| Produtos por loja | 250 | Deixa 50 das 300 imagens para logo, capa e trocas que esperam a remoção |
| Tamanhos e grupos por produto | 20 | Já no contrato |
| Opções por grupo | 60 | Já no contrato |
| Opções por produto | 200 | Sem isso, 20 grupos de 60 fariam um produto pesar mais que a página |

Loja no limite recebe `MENU_LIMIT_REACHED` (422). Os limites do produto são do formato: 400, com o campo.

### D9. Erros do produto como `INVALID_FIELD`

Preço junto com tamanhos, mínimo acima do máximo e identificador repetido voltam como 400, com todos os campos, como a foto desconhecida no perfil. Códigos novos para cada caso não ajudariam: a tela impede a combinação antes de enviar e só precisa saber onde está o erro.

A validação também recusa um grupo obrigatório impossível de cumprir. Ele seria aceito e nunca poderia ser vendido.

### D10. Interfaces em `:common`

- `StoreMenus.findProducts(storeId, productIds)`: o pedido lê só o que vai cobrar, em uma consulta.
- `StoreOrderRules`: moeda e configurações da loja. Uma implementação temporária em `backend/app` responde retirada, com dinheiro ou cartão, no ambiente local, e nada fora dele. Sem isso, qualquer loja com cardápio passaria a aceitar pedidos sem horário. `be-store-settings` a substitui.

### D11. Consulta pública

`GET /storefront/stores/{storeId}/menu` devolve o mesmo que a loja vê. Tudo ali já aparece no site, e o contrato usa o mesmo formato nos dois. O BFF já tem o identificador, da consulta pelo link.

`assemblyTemplate`, `assemblyRole` e `drawing` não são guardados nem devolvidos. O BFF responde `null`, como já faz com `assemblyAnimationEnabled`.

### D12. Identificadores em texto

O servidor cria UUIDs. As lojas de exemplo usam nomes legíveis, os mesmos do site, e por isso a coluna é texto, como já é no item do pedido. O identificador só é único dentro da loja, e as duas lojas de exemplo vendem os mesmos produtos.

O cardápio de exemplo é criado pelo código de verdade, na subida, quando a loja não tem nenhuma categoria. Assim um banco antigo também o recebe. O teste do ambiente local compara os dois lados.

## Risks / Trade-offs

- [Reordenar a partir de uma tela antiga desfaz a ordem de outra] → Aceito. Nada se perde além da posição e do destaque de quem mudou de categoria.
- [A resposta da criação se perde, e repetir cria o produto duas vezes] → Os dois aparecem na lista, e um pode ser apagado.
- [Um alvo apagado faz o toque de esgotado falhar por inteiro] → A tela recarrega e repete. Ignorar o alvo diria que deu certo sem ter dado.
- [Quem apaga todo o cardápio de uma loja de exemplo o recebe de volta na próxima subida] → Só no ambiente local.
- [Um pedido que chega no mesmo instante do toque de esgotado pode passar] → O pedido foi lido antes. A loja o recusa.
