# Spec Delta

## MODIFIED Requirements

### Requirement: Rotas fechadas por padrão
Toda rota do backend SHALL exigir sessão, e toda rota de uma loja SHALL exigir também vínculo com ela. As exceções SHALL estar em uma lista única: cadastro, login, renovação, saída, saúde, documentação local, pedido do cliente, leitura de imagem, consulta pública de uma loja pelo link e consulta pública do cardápio.

#### Scenario: Rota nova
- **WHEN** um módulo acrescenta uma rota sem declarar nada sobre acesso
- **THEN** ela recusa quem não tem sessão e, se for de uma loja, quem não tem vínculo

#### Scenario: Pedido do cliente
- **WHEN** um cliente sem conta envia um pedido para uma loja
- **THEN** o pedido é aceito

#### Scenario: Envio de imagem para outra loja
- **WHEN** o dono de uma loja envia uma imagem para outra
- **THEN** a resposta é 404, e nada é guardado

#### Scenario: Perfil de outra loja
- **WHEN** o dono de uma loja consulta ou edita o perfil de outra
- **THEN** a resposta é 404, e nada muda

#### Scenario: Cardápio de outra loja
- **WHEN** o dono de uma loja tenta criar, mudar, reordenar ou apagar algo no cardápio de outra
- **THEN** a resposta é 404, e nada muda
