# Revisão de segurança da compra

| | |
|---|---|
| ID | `purchase-security-review` |
| Área | Infraestrutura e qualidade |
| Tamanho | M |
| Onda | 16 |
| Depende de | `release-e2e` (versão verificada em ambiente local) |
| Libera | `deploy` |
| Requisitos do PRD | SEG-01, SEG-02, SEG-05, SEG-08, PED-02, PED-04, PED-05, PAG-01, PAG-02 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Tentar quebrar a compra como um atacante faria, achar as falhas e corrigir cada uma antes de publicar.

## Dentro do escopo
- **Atacar:** roteiro de ataques contra o sistema completo, em ambiente local
- **Achar:** registro de cada falha, com gravidade e como repetir
- **Corrigir:** correção na parte de origem, com um teste automático que falha sem ela
- **Repetir:** novo ataque depois da correção

## Roteiro mínimo de ataques
- **Preço:** mudar preço, taxa, quantidade, opções inclusas e total enviado
- **Repetição:** reenviar o pedido, com a mesma chave e com outra, e em envios simultâneos
- **Acompanhamento:** adivinhar o link e ler dados de outro cliente
- **Pix:** trocar a chave sem confirmar a senha e alterar o código ou o valor
- **Pagamento:** confirmar ou devolver sem permissão, e pular estados do pedido
- **Loja:** ler ou mudar pedidos, cardápio e chave Pix de outra loja
- **Sessão:** reaproveitar sessão encerrada, forçar senha e contornar o limite de requisições
- **Conteúdo:** código malicioso em nome, observação, endereço e imagem
- **Privacidade:** nome, telefone, endereço e segredos em registros, erros e métricas

## Fora do escopo
- Ambiente publicado: a configuração dele é conferida em `deploy`
- Revisão geral de segurança e termos de uso (M2)
- Serviço pago de teste de invasão, que é um custo a aprovar

## Parte de
- `release-e2e`: versão verificada em ambiente local.

## Entrega para os próximos
- Compra atacada, corrigida e testada.

## Pronto quando
- Todo ataque do roteiro é recusado.
- Nenhuma falha crítica ou alta continua aberta. As demais têm decisão registrada.
- Cada correção tem um teste automático.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Tabela de ataques com o resultado antes e depois da correção, e log dos testes.
- Falha ainda aberta não é descrita em PR nem em issue pública: usa o canal privado do `SECURITY.md`.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- É obrigatória antes de `deploy`: nenhum pedido real acontece sem ela.
- Não substitui os testes de segurança de cada parte, que continuam valendo no próprio chunk.
- Quem ataca não é a mesma sessão que construiu, para não repetir os mesmos pontos cegos.
- Corrige em mais de uma aplicação, porque a falha é corrigida onde nasceu. Correção grande vira PR próprio.

## Perguntas em aberto para a sessão do chunk
- Quais ferramentas gratuitas entram no roteiro?
- Quais ataques passam a rodar em todo PR?
