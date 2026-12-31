# Spec Delta

## MODIFIED Requirements

### Requirement: Rotas fechadas por padrão
Toda rota do backend SHALL exigir sessão, e toda rota de uma loja SHALL exigir também vínculo com ela. As exceções SHALL estar em uma lista única: cadastro, login, renovação, saída, saúde, documentação local, pedido do cliente, leitura de imagem e consulta pública de uma loja pelo link.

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

### Requirement: Conferência desligada só no ambiente local
A conferência das rotas de loja SHALL estar ligada por padrão e só MUST poder ser desligada no ambiente local. Uma variável documentada SHALL ligá-la ali.

#### Scenario: Desligada fora do ambiente local
- **WHEN** o backend sobe com a conferência desligada fora do ambiente local
- **THEN** a subida falha com uma mensagem que explica o motivo

#### Scenario: BFF sem token
- **WHEN** o ambiente local sobe sem configuração
- **THEN** as rotas de pedido funcionam sem token

#### Scenario: Ligada no ambiente local
- **WHEN** o ambiente local sobe com a variável
- **THEN** as rotas de pedido exigem vínculo, a conta de exemplo é dona das lojas de exemplo, e uma conta nova não tem loja
