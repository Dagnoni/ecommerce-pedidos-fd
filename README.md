# EletroShop

> Atividade desafiadora da Unidade Curricular **Desenvolvimento Back-end**.
>
> Curso Superior de Tecnologia em Análise e Desenvolvimento de Sistemas — Turma CSTADS601.

## Equipe

| Nome | Função |
|---|---|
| Daniel Dagnoni | Processamento de pagamentos |
| Felipe Fernandes Macari | Gerenciamento de produtos, clientes e pedidos |
| João Guilherme Araujo Nunes | Funcionalidades de cadastro |

## Objetivo

O EletroShop é um e-commerce acadêmico do SENAI. O sistema demonstra o percurso de uma compra, do catálogo ao pedido, e permite administrar produtos, estoque e vendas.

O desenvolvimento é realizado de forma incremental, aplicando os conceitos e as tecnologias apresentados durante as aulas da Unidade Curricular de Desenvolvimento Back-end.

## Funcionalidades

- [x] Cadastro e gerenciamento de produtos.
- [x] Cadastro e gerenciamento de clientes.
- [x] Criação e gerenciamento de pedidos.
- [x] Geração automática do número do pedido.
- [x] Cálculo do subtotal e do frete no checkout.
- [x] Checkout com pagamentos simulados via Pix, boleto e cartão de crédito.
- [x] Catálogo, carrinho e confirmação de pedidos.
- [x] Painel administrativo com indicadores de vendas e movimentações.
- [x] Cadastro com BCrypt, login, logout e autorização por conta e perfil.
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
| Spring Data JPA, Hibernate e MySQL 8.0 | Persistência e transações |
| React, React Router e Vite | Interface web, rotas e build |
| Docker Compose e Nginx | Execução integrada e proxy reverso |
| GitHub Actions | Integração contínua |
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

## Arquitetura e estrutura

O React consome a API REST do Spring Boot. Os controllers validam as entradas e delegam as operações aos serviços. Os repositórios Spring Data JPA persistem as entidades no MySQL. Um interceptor verifica a sessão e o perfil nas rotas protegidas. No Docker, o Nginx serve o build do React e encaminha `/api/` ao back-end.

| Caminho | Conteúdo |
|---|---|
| `back/src/main/java/com/ecommerce_pedidos/` | Controllers (`api`), serviços, domínio (`modelo`), repositórios (`persistencia`) e exceções |
| `back/src/main/resources/` | Configuração do Spring Boot |
| `back/src/test/java/` | Testes unitários e de integração |
| `back/sql/` | Schema, migrações e dados de demonstração |
| `front/ecommerce-front/` | Aplicação React, Vite e configuração do Nginx |
| `.github/workflows/` | Integração contínua |
| `docs/` | Diagramas, guias, registros acadêmicos e coleção Postman |

Veja os [diagramas Mermaid](docs/DIAGRAMAS.md) de arquitetura, classes, banco, implantação e checkout.

## Execução com Docker

Na raiz, execute `docker compose up -d --build` e abra `http://localhost:5173`. A API também responde em `http://localhost:8080`, e o MySQL é publicado em `127.0.0.1:3307`. Em um volume novo, o Compose cria as tabelas e carrega oito produtos de exemplo. Consulte o [guia do Docker](docs/DOCKER.md).

## Execução local

Use Java 17, Maven, MySQL 8.0 e Node 24. Use um banco isolado para os testes.

No cliente MySQL aberto na raiz do projeto, execute `CREATE DATABASE ecommerce CHARACTER SET utf8mb4;` e `source back/sql/schema.sql`. Para carregar produtos de exemplo, execute `source back/sql/dados.sql`. Use uma conta com acesso ao banco. O Spring valida o schema na inicialização com `ddl-auto=validate`.

| Variável | Uso e valor padrão |
|---|---|
| `DB_URL` | JDBC. Localmente, `jdbc:mysql://localhost:3306/ecommerce`. No Compose, o back usa `db:3306`. |
| `DB_USER`, `DB_PASSWORD` | Credenciais do MySQL. Configure no ambiente do back-end. O Compose fornece valores de demonstração. |
| `CORS_ORIGENS` | Origens separadas por vírgula. Localmente, `http://localhost:5173`. No Compose, o padrão acompanha `FRONT_PORTA`. |
| `VITE_API_URL` | URL da API no React. Localmente, `http://localhost:8080`. O build do Docker usa `/api`. |
| `VITE_USAR_MOCK` | Com `true`, o catálogo usa dados locais de demonstração. Mantenha desativada para testar a integração. |
| `DB_ROOT_PASSWORD` | Senha de administração do MySQL na primeira inicialização do volume pelo Compose. |
| `DB_PORTA`, `BACK_PORTA`, `FRONT_PORTA` | Portas publicadas pelo Compose. Padrões `3307`, `8080` e `5173`. |

Defina as variáveis do back-end no terminal que inicia o Maven. Para personalizar o Compose, use um arquivo local `.env` a partir de `.env.example`.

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

Exemplo de corpo para `POST /pedidos` com um produto ativo do catálogo.

```json
{
  "itens": [{"produtoId": 1, "quantidade": 1}],
  "formaPagamento": "PIX"
}
```

Entre com `POST /login` usando `email` e `senha`, e use o token da resposta para enviar o pedido. Sessão inválida retorna `401`, acesso proibido retorna `403` e estoque insuficiente retorna `409`.

O checkout usa preços do banco e guarda o preço praticado de cada item. O frete é R$ 15 para subtotais abaixo de R$ 300 e grátis a partir desse valor. Pix e cartão são aprovados na simulação. Boleto fica em `ABERTO`, sem reserva ou baixa de estoque. A aplicação não recebe números de cartão nem envia cobranças, boletos ou e-mails. O endereço digitado no checkout é exibido na confirmação local.

Importe a [coleção Postman](docs/EletroShop.postman_collection.json) e preencha as variáveis de demonstração. Para chamar a API pelo Nginx do Compose, use `http://localhost:5173/api` como `baseUrl`.

## Testes, JaCoCo e GitHub Actions

Com um MySQL isolado inicializado pelo `schema.sql` e as variáveis `DB_*` apontando para ele, execute `mvn -f back/pom.xml clean verify`. Abra `back/target/site/jacoco/index.html` para consultar o relatório. No front-end, execute `npm run lint` e `npm run build` em `front/ecommerce-front`. O GitHub Actions executa esses testes e publica o relatório como o artefato `jacoco`.

O workflow `CI` roda em pull requests para a `main`, pushes na `main` e em `feat/api-rest`, além do acionamento manual. Ele executa testes Java com MySQL, lint e build do React, e verificações HTTP via Nginx no Compose, incluindo autenticação e persistência após reinício.

Na [CI #8 da main](https://github.com/Dagnoni/ecommerce-pedidos-fd/actions/runs/47955757135), commit `d3d583a`, os três jobs foram aprovados. O log registra **249 testes, 0 falhas, 0 erros e 0 ignorados**. O artefato JaCoCo registra **89,29% de linhas** (975 de 1.092) e **78,04% de ramificações** (263 de 337).

## Limitações conhecidas

- O checkout aceita `PIX`, `CARTAO_CREDITO` e `BOLETO`. São simulações acadêmicas sem integração com bancos ou adquirentes. Boleto permanece em `ABERTO` sem rota de compensação.
- O endereço do checkout e as variantes de cor e armazenamento ficam na interface. Os itens do pedido persistem produto, quantidade e preço praticado.
- Os tokens ficam na memória do back-end e são invalidados quando ele reinicia. O catálogo de demonstração e as senhas padrão do Compose destinam-se ao ambiente local.
