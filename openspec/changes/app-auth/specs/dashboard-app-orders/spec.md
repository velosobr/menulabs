# Spec Delta

## MODIFIED Requirements

### Requirement: Falta de conexão visível
Sem conexão por mais de 3 segundos, o app SHALL manter a lista e avisar que pedidos novos não vão aparecer, com o horário do último contato com o servidor. O aviso MUST sair quando a conexão voltar.

#### Scenario: Rede caiu
- **WHEN** a rede fica fora por mais de 3 segundos
- **THEN** o aviso aparece acima da lista, com o horário

#### Scenario: Queda curta
- **WHEN** a conexão volta em menos de 3 segundos
- **THEN** nenhum aviso aparece

#### Scenario: Primeira abertura sem conexão
- **WHEN** a fila nunca foi carregada e o servidor não responde
- **THEN** o app explica que não conseguiu abrir a fila, continua tentando e oferece tentar na hora

#### Scenario: Erro que não passa sozinho
- **WHEN** a versão não é mais aceita ou a loja não existe
- **THEN** o app explica o motivo e só tenta de novo quando a pessoa pedir

#### Scenario: Renovação que não funciona
- **WHEN** a rede cai enquanto o app renova a sessão
- **THEN** a lista continua na tela, com o mesmo aviso de falta de conexão

## ADDED Requirements

### Requirement: Fila só durante a sessão
A fila SHALL existir só enquanto a sessão existe. Quando ela termina, o app SHALL fechar o canal ao vivo e apagar os pedidos da memória.

#### Scenario: Saída ou fim da sessão
- **WHEN** a sessão termina com a fila aberta
- **THEN** o canal fecha na hora, sem esperar o tempo do segundo plano

#### Scenario: Outra conta no mesmo aparelho
- **WHEN** outra conta entra
- **THEN** nenhum pedido da conta anterior aparece, nem por um instante
