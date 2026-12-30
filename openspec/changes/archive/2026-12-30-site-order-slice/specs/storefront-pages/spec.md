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
- **WHEN** o cliente abre a página do pedido sem JavaScript
- **THEN** ele lê o item, o total e o endereço, vê o aviso de que o envio precisa de JavaScript, e o botão fica desligado
