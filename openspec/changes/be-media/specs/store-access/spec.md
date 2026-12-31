# Spec Delta

## MODIFIED Requirements

### Requirement: Rotas fechadas por padrão
Toda rota do backend SHALL exigir sessão, e toda rota de uma loja SHALL exigir também vínculo com ela. As exceções SHALL estar em uma lista única: cadastro, login, renovação, saída, saúde, documentação local, pedido do cliente e leitura de imagem.

#### Scenario: Rota nova
- **WHEN** um módulo acrescenta uma rota sem declarar nada sobre acesso
- **THEN** ela recusa quem não tem sessão e, se for de uma loja, quem não tem vínculo

#### Scenario: Pedido do cliente
- **WHEN** um cliente sem conta envia um pedido para uma loja
- **THEN** o pedido é aceito

#### Scenario: Envio de imagem para outra loja
- **WHEN** o dono de uma loja envia uma imagem para outra
- **THEN** a resposta é 404, e nada é guardado
