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
- [x] API REST.
- [x] Integração entre front-end e back-end.
- [x] Pipeline de integração contínua.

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

Use Java 17, Maven, MySQL 8.0 e Node 24. Em um banco novo, crie o banco `ecommerce` e execute `back/sql/schema.sql`. Para incluir os produtos de exemplo, execute também `back/sql/dados.sql`. Use um banco isolado para os testes.

Configure `DB_URL` (padrão `jdbc:mysql://localhost:3306/ecommerce`), `DB_USER` e `DB_PASSWORD` no ambiente. O Spring valida o schema na inicialização. A variável `CORS_ORIGENS` aceita origens separadas por vírgula e tem como padrão `http://localhost:5173`.

```sh
mvn -f back/pom.xml spring-boot:run
```

Em outro terminal, configure `VITE_API_URL` se a API estiver em outro endereço (padrão `http://localhost:8080`).

```sh
cd front/ecommerce-front
npm ci
npm run dev
```

## Migrações em bancos existentes

Faça um backup antes de migrar. Execute apenas as migrações ainda pendentes, nesta ordem.

1. `back/sql/migracao_api.sql` em bancos anteriores à API REST.
2. `back/sql/migracao_admin.sql` em bancos anteriores ao painel.
3. `back/sql/migracao_email.sql` em bancos que ainda não têm o índice `uk_cliente_email_normalizado`. Rode primeiro o `SELECT` do script. Se aparecerem IDs em conflito, revise as contas antes de executar o `ALTER TABLE`. O MySQL também bloqueia a criação do índice se encontrar duplicidades. O script não altera os registros existentes.

Execute `dados_demo.sql` apenas em uma base isolada de demonstração.

## API REST

Envie o token retornado pelo login no cabeçalho `Authorization: Bearer <token>`. O token dura oito horas, é revogado no logout e deixa de valer ao reiniciar a API. Recursos criados retornam `201` e o cabeçalho `Location`.

| Método e rota | Acesso |
|---|---|
| `POST /clientes`, `POST /login` | Público |
| `POST /logout` | Conta autenticada |
| `GET /clientes`, `DELETE /clientes/{id}` | Administrador. Exclusão bloqueada para contas vinculadas a pedidos. |
| `GET /clientes/{id}`, `PUT /clientes/{id}` | Titular ou administrador. CPF, senha e perfil não são alterados pelo PUT. |
| `GET /produtos`, `GET /produtos/{id}` | Público. Produtos ativos. |
| `GET /admin/produtos` | Administrador. Inclui os inativos. |
| `POST /produtos`, `PUT /produtos/{id}`, `DELETE /produtos/{id}`, `POST /produtos/{id}/reativar` | Administrador. O PUT altera o catálogo. Ajustes de estoque passam por movimentos. |
| `POST /pedidos` | Conta autenticada. O pedido pertence à conta do token. `clienteId` é opcional e, se enviado, deve coincidir com a conta. |
| `GET /pedidos`, `GET /pedidos/{id}`, `GET /clientes/{id}/pedidos` | Cliente vê os próprios pedidos. Administrador pode consultar todos. |
| `GET /movimentos`, `GET /movimentos/{id}`, `POST /movimentos` | Administrador. Inclui vendas de pedidos pagos. |

O checkout usa preços do banco e guarda o preço praticado de cada item. O frete é R$ 15 para subtotais abaixo de R$ 300 e grátis a partir desse valor. Pix e cartão são aprovados na simulação. Boleto fica em `ABERTO`, sem reserva ou baixa de estoque. A aplicação não recebe números de cartão nem envia cobranças, boletos ou e-mails. O endereço digitado no checkout é exibido na confirmação local.

Importe a [coleção Postman](docs/EletroShop.postman_collection.json) e preencha as variáveis de demonstração. Para chamar a API pelo Nginx do Compose, use `http://localhost:5173/api` como `baseUrl`.

## Testes e cobertura

Com um MySQL isolado inicializado pelo `schema.sql` e as variáveis `DB_*` apontando para ele, execute `mvn -f back/pom.xml clean verify`. Abra `back/target/site/jacoco/index.html` para consultar o relatório. No front-end, execute `npm run lint` e `npm run build` em `front/ecommerce-front`. O GitHub Actions executa esses testes e publica o relatório como o artefato `jacoco`.
