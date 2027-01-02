# Privacidade e exportação

| | |
|---|---|
| ID | `be-privacy` |
| Área | Backend |
| Tamanho | M |
| Onda | 12 |
| Depende de | `be-order-lifecycle` (mudanças de estado e registro de eventos), `be-payments` (pagamentos e código Pix) |
| Libera | `bff-panel-config` |
| Requisitos do PRD | LOJ-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Exportação da loja, exclusão de conta, exclusão de dados de um cliente e anonimização periódica.

## Dentro do escopo
- Exportação dos dados da loja
- Exclusão da conta
- Exclusão de dados de um cliente
- Anonimização periódica de pedidos antigos
- Remoção das imagens da loja excluída, sem esperar as 24 horas

## Fora do escopo
- Telas (`web-account-data`)
- Termos de uso (M2)

## Parte de
- `be-order-lifecycle`: mudanças de estado e registro de eventos.
- `be-payments`: pagamentos e código Pix.

## Entrega para os próximos
- Exportação, exclusão e anonimização.

## Pronto quando
- Após excluir ou anonimizar, nenhum dado pessoal resta no banco nem nas imagens.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Print do banco antes e depois da anonimização, com dados fictícios, e o arquivo exportado.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- Qual o prazo de retenção? Está aberto no PRD.
- Como localizar o cliente: só pelo telefone?
- Há prazo de arrependimento na exclusão da conta?

## Para esta sessão, de `be-store-profile`
- Decidir o que acontece com os links de uma loja excluída. Liberar um link entrega os clientes dele a outra loja ([ADR 0018](../../decisions/0018-keep-every-link-of-a-store.md)). A aplicação ainda não tem permissão de apagar em `stores`.

## Para esta sessão, de `be-admin`
- Uma loja bloqueada recusa toda rota com `{storeId}`, inclusive as de exportar e excluir. A dona continua com direito aos próprios dados: decidir quais rotas ficam abertas durante o bloqueio.
- O registro das operações guarda o identificador da conta e não pode ser apagado. Ele não tem dado pessoal, e sem a conta não aponta para ninguém.
- Uma troca de e-mail pendente guarda o endereço novo em `accounts.email_changes`, apagado junto com a conta.

## Para esta sessão, de `be-orders`
- Dados do cliente em `orders.orders`: `customer_name`, `customer_phone`, `address` e `request_hash`, que é calculado a partir deles. Em `orders.order_items`: `note`.
- `customer_name` ainda é obrigatório no banco. O telefone já pode faltar.
- O nome do bairro está dentro de `address`. Decidir se ele fica, porque serve às métricas.
- Apagar um pedido pede apagar também a linha dele em `orders.tracking_codes`, que a aplicação hoje só lê e cria.

## Para esta sessão, de `be-order-lifecycle`
- `orders.order_events.reason_text` é texto livre da loja e pode ter dado do cliente. Precisa ser apagado junto, e a aplicação hoje só lê e acrescenta registros: falta a permissão de alterar essa coluna.
- `orders.order_events.account_id` continua depois que a conta é apagada. Sem a conta, não aponta para ninguém, e o nome aparece vazio.
- Apagar um pedido pede apagar também os registros dele.
