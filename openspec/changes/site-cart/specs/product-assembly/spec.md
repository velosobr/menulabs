# product-assembly Specification

## MODIFIED Requirements

### Requirement: Item pronto para o carrinho
Ao adicionar uma escolha válida, a página SHALL guardar no carrinho um item no formato do pedido do contrato, com o preço unitário visto pelo cliente, e abrir o carrinho. Uma escolha inválida MUST NOT gerar item.

#### Scenario: Escolha válida
- **WHEN** o cliente toca em "Adicionar" com a escolha completa
- **THEN** um item é entregue, com produto, tamanho, opções, quantidade e observação
- **AND** o carrinho abre com ele

#### Scenario: Mesmo preço do servidor
- **WHEN** a página recebe cada escolha da tabela de exemplos do domínio
- **THEN** o preço é o da tabela, e as escolhas recusadas por ela não geram item

#### Scenario: Navegador que não guarda
- **WHEN** o navegador impede guardar o item
- **THEN** a página diz isso, e as escolhas continuam à vista

## ADDED Requirements

### Requirement: Edição de um item do carrinho
Aberta a partir de um item do carrinho, a página SHALL trazer as escolhas, a quantidade e a observação dele, e o botão MUST ser "Salvar".

#### Scenario: Item aberto para edição
- **WHEN** o cliente toca em "Editar" no carrinho
- **THEN** a página do produto abre com o que ele tinha escolhido, e o preço corresponde

#### Scenario: Parte da escolha acabou
- **WHEN** uma opção do item não existe mais ou esgotou
- **THEN** a página diz o nome dela e traz o resto

#### Scenario: Item que não existe mais
- **WHEN** o item foi removido antes da edição
- **THEN** a página abre como a de um item novo
