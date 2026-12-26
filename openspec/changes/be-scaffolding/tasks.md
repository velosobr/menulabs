# Tasks

## 1. Build e fronteiras

- [ ] 1.1 Estender a verificação de fronteiras aos módulos do backend, com testes escritos antes; verificar pelos cenários de `backend-module-boundaries`
- [ ] 1.2 Criar os plugins `menulabs.spring.module` e `menulabs.spring.application`, com teste em TestKit escrito antes; verificar que um projeto de exemplo gera o jar executável com configuration cache

## 2. Aplicação, banco e erros

- [ ] 2.1 Criar `:backend:app` e `:backend:common`, com configuração e perfil local; verificar que `bootRun` sobe com o banco do compose e que, sem endereço do banco, a subida falha com mensagem clara
- [ ] 2.2 Criar a migração inicial, com testes em Postgres na versão do `compose.yaml`; verificar que um usuário novo não acessa o schema `public`
- [ ] 2.3 Configurar a saúde da aplicação; verificar que, com o banco parado, ela continua viva e deixa de estar pronta
- [ ] 2.4 Criar o contrato de erros, com testes escritos antes; verificar os cenários de `error-contract`
- [ ] 2.5 Habilitar o Swagger no ambiente local; verificar que abre nele e responde 404 fora dele
- [ ] 2.6 Fazer `compose.yaml` afetar `backend` no CI, com o caso de teste escrito antes; verificar que o teste passa

## 3. Observabilidade sem dados pessoais

- [ ] 3.1 Criar o log em JSON com máscara, com testes escritos antes; verificar e-mail, CPF, telefone, UUID e identificador de rastreamento
- [ ] 3.2 Retirar valores dos erros do banco e caminhos reais do rastreamento; verificar com um nome repetido e um caminho secreto
- [ ] 3.3 Configurar o rastreamento sem coletor; verificar que o identificador recebido aparece no log e que não há erro de envio
- [ ] 3.4 Criar o teste canário e a regra contra escrita direta; verificar que ligar o registro de requisições e usar `println` fazem o build falhar

## 4. Imagem e CI

- [ ] 4.1 Criar a imagem e o perfil `full`; verificar em um clone novo que um comando sobe tudo sem Java na máquina
- [ ] 4.2 Subir o perfil `full` no CI; verificar que o log mostra a prontidão e a migração e que um endereço errado do banco faz o comando falhar
- [ ] 4.3 Acrescentar Kotlin ao CodeQL e a imagem ao Dependabot; verificar a sintaxe e registrar a validação pendente até o repositório ser público
- [ ] 4.4 Atualizar `README.md` e `CONTRIBUTING.md`; verificar rodando os comandos como estão escritos

## 5. Entrega

- [ ] 5.1 Produzir o entregável: print do Swagger no navegador, health check respondendo, log da migração inicial e tempo de sync do backend; verificar que o CI passou
