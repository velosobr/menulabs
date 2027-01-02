# Spec Delta

## MODIFIED Requirements

### Requirement: Uso sem JavaScript
Ler a página, ir até uma categoria e seguir links MUST funcionar sem JavaScript. Enviar um pedido MAY exigir JavaScript, e a página SHALL avisar quando for o caso.

#### Scenario: Script bloqueado ou que não chegou
- **WHEN** o cliente abre a página sem JavaScript
- **THEN** ele vê a loja e todos os produtos, e as categorias levam à parte certa da página

#### Scenario: Script ativo
- **WHEN** o script roda e o cliente rola até outra categoria
- **THEN** a categoria visível fica marcada na navegação

#### Scenario: Envio de pedido sem JavaScript
- **WHEN** o cliente abre o checkout sem JavaScript
- **THEN** ele vê o aviso de que o envio precisa de JavaScript e o caminho para o cardápio, sem formulário

### Requirement: Dados digitados fora do armazenamento
O que o cliente digita MUST NOT ir para endereço, console ou armazenamento do navegador, com duas exceções: a observação do item, que SHALL ficar só na aba, e nome, celular e endereço, que SHALL ficar no aparelho só quando o cliente pede.

#### Scenario: Dados do cliente
- **WHEN** o cliente preenche nome, celular e endereço, sem pedir para lembrar
- **THEN** nenhum armazenamento do navegador os contém

## ADDED Requirements

### Requirement: Checkout com carga leve
O checkout SHALL ficar utilizável em até 3 segundos, com o carrinho cheio, em um celular intermediário com 4G.

#### Scenario: Carrinho cheio de uma loja grande
- **WHEN** o CI abre o checkout com itens, na primeira visita e em 4G simulado, em uma loja com 50 produtos ou mais
- **THEN** ele fica utilizável em até 3 segundos, ou o CI falha
