# store-access Specification

## Purpose

Garante que só quem tem vínculo com uma loja leia e opere os dados dela, antes de a loja ser declarada ao banco.

## Requirements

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

### Requirement: Loja de outra conta não revelada
Quem não tem vínculo com a loja SHALL receber 404, igual ao de uma loja que não existe.

#### Scenario: Token de outra loja
- **WHEN** o dono de uma loja pede a fila, as mudanças ou o canal de outra
- **THEN** a resposta é 404, sem nenhum dado, igual à de um identificador inexistente

#### Scenario: Sem sessão
- **WHEN** a requisição não traz token
- **THEN** a resposta é 401

### Requirement: Canal aberto só enquanto há acesso
O canal de tempo real SHALL terminar em até 5 segundos depois que a sessão termina ou o vínculo acaba, e SHALL continuar quando só o token de acesso vence.

#### Scenario: Saída com o canal aberto
- **WHEN** a pessoa sai da conta com o canal aberto
- **THEN** o canal termina, e um pedido feito depois não chega por ele

#### Scenario: Token vencido com o canal aberto
- **WHEN** o token de acesso vence e a sessão continua
- **THEN** o canal continua entregando pedidos

### Requirement: Conferência sempre ligada
A conferência das rotas de loja SHALL valer em todos os ambientes, sem opção para desligá-la.

#### Scenario: Ambiente local
- **WHEN** o ambiente local sobe sem configuração e alguém pede a fila de uma loja sem sessão
- **THEN** a resposta é 401, tanto no backend quanto no BFF

#### Scenario: Conta de exemplo
- **WHEN** a conta de exemplo entra no ambiente local
- **THEN** ela acessa as lojas de exemplo

### Requirement: Ajustes só de quem tem vínculo
Horários, pausa e entrega SHALL ser mudados só por quem tem vínculo com a loja.

#### Scenario: Ajustes de outra loja
- **WHEN** o dono de uma loja tenta mudar os horários, a pausa ou a entrega de outra
- **THEN** a resposta é 404, e nada muda
