# Políticas de Exclusão — E-commerce Pedidos

## 1. Objetivo

Documentar as políticas de exclusão adotadas na camada de persistência do projeto, conforme os requisitos da Aula 13 de Desenvolvimento Back-end.

## 2. Políticas adotadas

| Situação | Política | Justificativa |
|---|---|---|
| Excluir cliente com pedidos | RESTRICT | Preservar o histórico dos pedidos. |
| Excluir pedido aberto com itens | CASCADE | Os itens dependem do pedido para existir. |
| Excluir produto vinculado a pedidos | Soft Delete | Preservar as informações das vendas anteriores. |
| Excluir produto nunca vendido | Soft Delete | Manter uma política de exclusão padronizada. |
| Excluir pedido pago | Bloqueio pela regra de negócio | Preservar o histórico de pagamentos. |

## 3. Exclusão lógica de produtos

A exclusão de produtos é realizada através do atributo `ativo`.

- `TRUE`: produto ativo.
- `FALSE`: produto inativo.

O método `listarAtivos()` retorna somente produtos ativos, enquanto as consultas administrativas permitem localizar produtos inativos.

## 4. Controle de transações

A finalização do pedido utiliza uma única conexão com o banco de dados, garantindo a consistência das operações.

- `setAutoCommit(false)`: inicia o controle da transação.
- `commit()`: confirma as alterações.
- `rollback()`: desfaz as alterações em caso de falha.

Dessa forma, uma falha durante a finalização não deixa alterações parciais no estoque ou no pedido.

## 5. Tratamento de exceções

As violações de integridade referencial são tratadas através de `RepositorioException`, preservando a causa original e apresentando mensagens compreensíveis.

## 6. Referência

Material didático da Aula 13 — CRUD e Transações — Desenvolvimento Back-end.