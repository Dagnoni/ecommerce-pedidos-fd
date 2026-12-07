# Sistema de Gestão de Pedidos — E-commerce

> Atividade desafiadora da Unidade Curricular **Desenvolvimento Back-end**.
>
> Curso Superior de Tecnologia em Análise e Desenvolvimento de Sistemas — Turma CSTADS601.

## Equipe / Squad

| Nome | Função |
|---|---|
| Daniel Dagnoni | Processamento de pagamentos |
| Felipe Fernandes Macari | Gerenciamento de produtos, clientes e pedidos |
| João Guilherme Araujo Nunes | Funcionalidades de cadastro |

## Descrição do desafio

O projeto tem como objetivo desenvolver um sistema de gestão de pedidos para um e-commerce, contemplando o cadastro e gerenciamento de produtos e clientes, a criação de pedidos, o controle de estoque e o processamento de diferentes formas de pagamento.

O desenvolvimento é realizado de forma incremental, aplicando os conceitos e as tecnologias apresentados durante as aulas da Unidade Curricular de Desenvolvimento Back-end.

## Funcionalidades

- [x] Cadastro e gerenciamento de produtos.
- [x] Cadastro e gerenciamento de clientes.
- [x] Criação e gerenciamento de pedidos.
- [x] Geração automática do número do pedido.
- [x] Cálculo do subtotal, frete e desconto.
- [x] Formatação de recibos.
- [x] Processamento simulado de pagamentos via Pix, boleto, cartão de crédito e dinheiro.
- [x] Controle de estoque.
- [x] Validação de dados.
- [x] Tratamento de exceções personalizadas.
- [x] Testes unitários.
- [x] Testes de integração.
- [x] Relatório de cobertura de testes.
- [x] Persistência em MySQL.
- [x] Repositórios Spring Data JPA.
- [x] Migração para Spring Boot.
- [ ] API REST.
- [ ] Integração entre front-end e back-end.
- [ ] Pipeline de CI/CD.

## Tecnologias utilizadas

| Tecnologia | Finalidade |
|---|---|
| Java 17 | Desenvolvimento do back-end |
| Maven | Gerenciamento de dependências e compilação |
| Spring Boot 3.5.16 | Inicialização e configuração do back-end |
| Spring Data JPA e MySQL | Persistência e transações |
| JUnit 5 | Testes automatizados |
| Mockito | Simulação de dependências nos testes |
| JaCoCo | Cobertura de código |
| Git | Controle de versionamento |
| GitHub | Armazenamento e colaboração |

## Conceitos aplicados

- Programação orientada a objetos.
- Encapsulamento.
- Abstração.
- Herança.
- Polimorfismo.
- Sobrecarga e sobrescrita de métodos.
- Interfaces.

## Execução com Docker

Para subir banco, back-end e front-end com um comando, siga o [guia do Docker](docs/DOCKER.md).

## Execução do back-end

Consulte o [registro da Aula 14](docs/MIGRACAO_AULA_14.md) para configurar o MySQL local, executar o projeto e reproduzir os testes.
