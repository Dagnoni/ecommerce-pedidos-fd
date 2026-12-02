# Mapa de Exceções — ecommerce_pedidos (Aula 09)

## 1. Critério da equipe

| Pergunta | Resposta |
|---|---|
| Checked quando? | Situações de negócio previstas que o chamador pode tratar, como estoque insuficiente. |
| Unchecked quando? | Argumentos inválidos ou operações incompatíveis com o estado do objeto. |
| Exceção-raiz do domínio | `ECommerceException`, que herda de `Exception`. |
| Quem trata? | A camada de apresentação é responsável pelo tratamento das exceções que consegue resolver. |
| Se não sabemos tratar? | A exceção é propagada para o chamador, sem utilizar blocos catch vazios. |

## 2. Hierarquia de exceções

| Exceção | Herda de | Checked? | Utilização |
|---|---|---|---|
| `ECommerceException` | `Exception` | Sim | Classe base das exceções personalizadas. |
| `EstoqueInsuficienteException` | `ECommerceException` | Sim | `Produto.baixarEstoque`, `Pedido.adicionarItem` e `Pedido.pagar`. |
| `PedidoInvalidoException` | `ECommerceException` | Sim | Disponível, sem lançamento no fluxo atual. |
| `PagamentoRecusadoException` | `ECommerceException` | Sim | Disponível, sem lançamento no fluxo atual. |
| `ClienteNaoEncontradoException` | `ECommerceException` | Sim | Disponível para futuras operações de consulta. |
| `IllegalArgumentException` | `RuntimeException` | Não | Argumentos inválidos. |
| `IllegalStateException` | `RuntimeException` | Não | Operações em estados incompatíveis. |

## 3. Regras de criação e alteração de pedidos

| Situação | Resultado |
|---|---|
| Cliente nulo | `IllegalArgumentException` |
| Número do pedido inválido | `IllegalArgumentException` |
| Produto nulo | `IllegalArgumentException` |
| Quantidade menor ou igual a zero | `IllegalArgumentException` |
| Produto inativo | `IllegalStateException` |
| Produto duplicado | `IllegalStateException` |
| Estoque insuficiente | `EstoqueInsuficienteException` |
| Tentativa de adicionar item em pedido pago | `IllegalStateException` |
| Tentativa de modificar diretamente a lista de itens | `UnsupportedOperationException` |

## 4. Fluxo de pagamento (`Pedido.pagar`)

| Situação | Resultado |
|---|---|
| Processador nulo | `IllegalArgumentException` |
| Pedido sem itens | `IllegalStateException` |
| Pedido já pago | `IllegalStateException` |
| Produto inativo | `IllegalStateException` |
| Estoque insuficiente antes do pagamento | `EstoqueInsuficienteException` |
| Valor divergente no Pix, boleto ou cartão | `IllegalArgumentException` |
| Boleto aguardando compensação | Retorna `false` e mantém o pedido ABERTO. |
| Boleto vencido | `IllegalStateException` |
| Dinheiro insuficiente | Retorna `false` e mantém o pedido ABERTO. |
| Cartão com parcelamento inválido | `IllegalArgumentException` na criação ou alteração. |
| Pagamento aprovado | Retorna `true`, reduz o estoque e altera a situação para PAGO. |

## 5. Regra de retorno e lançamento de exceções

- `true`: pagamento aprovado.
- `false`: pagamento não aprovado naquele momento.
- Exceção checked: situação de negócio que exige tratamento pelo chamador.
- Exceção unchecked: argumento inválido ou operação incompatível com o estado do objeto.

O estoque somente é reduzido após a aprovação do pagamento.

## 6. Encadeamento de exceções

As exceções personalizadas permitem preservar informações sobre a falha, utilizando:

- `getMessage()`: mensagem da exceção.
- `getMotivo()`: motivo da falha.
- `getCause()`: causa original, quando informada.

A preservação dessas informações facilita a identificação e o tratamento de erros.

## 7. Testes automatizados

| Classe de teste | Responsabilidade |
|---|---|
| `ExcecoesTest` | Validar mensagens, motivos, atributos e causas das exceções personalizadas. |
| `PedidoTest` | Validar as regras de negócio dos pedidos. |
| `PedidoFluxoIT` | Validar a integração entre pedido, produtos e estoque. |
| `PagamentoFluxoIT` | Validar os fluxos de pagamento e a integridade do estoque. |
| `RegrasDePagamentoTest` | Validar as regras específicas das formas de pagamento. |
| `RegrasDeCadastroTest` | Validar as regras de cadastro e integridade dos objetos. |
| `ClienteTest` | Validar os dados e documentos dos clientes. |

## 8. Decisões adotadas

1. A classe `Pedidos.java` foi removida, centralizando as regras de negócio em `Pedido.java`.
2. Pagamentos não aprovados continuam retornando `false`, sem lançar `PagamentoRecusadoException`.
3. A falta de estoque utiliza diretamente `EstoqueInsuficienteException`.
4. Produtos inativos são tratados separadamente da falta de estoque.
5. Pedidos pagos não permitem a inclusão de novos itens nem a alteração direta dos itens existentes.
6. As exceções personalizadas ainda não utilizadas foram mantidas para avaliação nas próximas etapas.
7. As mensagens das exceções foram organizadas para facilitar a identificação das falhas.

## 9. Melhorias futuras

- Tratamento de exceções na camada de persistência.
- Utilização de exceções em consultas de clientes.
- Tratamento centralizado de exceções na API REST.
- Controle transacional das operações de estoque.
- Confirmação posterior da compensação de boletos.
- Tratamento completo do estorno de pedidos.

Essas melhorias serão avaliadas durante as próximas etapas de desenvolvimento do projeto.