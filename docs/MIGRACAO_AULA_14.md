# Migração para Spring Boot e Spring Data JPA — Aula 14

Validação local em 7 de dezembro de 2026, na branch `feature/spring-boot`, com Java 17, Spring Boot 3.5.16, Maven 3.10.2, JaCoCo 0.8.12 e MySQL 8.0.46.

## Objetivo

Migrar a persistência do e-commerce de JDBC para Spring Data JPA, usando o banco MySQL existente e preservando as regras de cadastro, pedido, estoque e pagamento já exercitadas pelo projeto.

A revisão de entrega retirou a reconstrução manual de pedidos usada pelos DAOs e os arquivos vazios ou de exemplo que ficaram obsoletos. O POM inclui `spring-boot-starter-web` e `spring-boot-starter-validation`, conforme o Guia de Mesclagem da Aula 14. A demonstração acadêmica de domínio, os diagramas e as evidências das aulas anteriores foram preservados.

| Aspecto | Implementação JDBC | Implementação Spring Data JPA |
|---|---|---|
| Conexão | `ConexaoFactory` abria conexões com `DriverManager` e lia `database.properties`. | Spring Boot configura o `DataSource` com HikariCP e recebe a configuração por variáveis de ambiente. |
| Mapeamento | DAOs preenchiam os objetos a partir de `ResultSet`. | `Pessoa` é uma `@MappedSuperclass`. Cliente, produto, pedido e item são entidades com IDs do MySQL. A situação do pedido usa `EnumType.STRING` em uma coluna `VARCHAR`. |
| Relacionamentos | Os DAOs consultavam as chaves estrangeiras e montavam o pedido com os itens. | O pedido referencia o cliente e contém os itens. Cada item referencia o pedido e o produto. O ciclo de vida dos itens acompanha o pedido. |
| Consultas e gravações | DAOs mantinham SQL de CRUD e o controle das conexões. | Quatro interfaces `JpaRepository` fazem a persistência. Os serviços recebem dependências pelo construtor e demarcam transações de escrita e de leitura. |
| Pagamento e estoque | O DAO usava `FOR UPDATE` e controlava `commit` e `rollback` pela conexão. | O serviço bloqueia o pedido e os produtos por ID em ordem crescente antes de chamar a regra de pagamento do domínio. Situação, comprovante e estoque são gravados na mesma transação. |
| Exclusão | O DAO e as restrições do MySQL protegiam os vínculos e o histórico. | O MySQL impede excluir clientes com pedidos. O serviço inativa produtos e impede excluir pedidos fora da situação aberta. A exclusão de um pedido aberto elimina seus itens. |
| Preço praticado | O DAO persistia o valor em `item_pedido.preco_praticado`. | O item mantém sua coluna de preço e calcula o subtotal a partir dela, inclusive após alterações do produto. |

## Comparação de linhas

Foram contadas as linhas físicas dos arquivos Java do pacote `persistencia`, incluindo comentários e linhas em branco. A versão JDBC foi lida do commit `db267d3` e a versão JPA foi contada nos arquivos da entrega.

| Arquivos no pacote `persistencia` | Linhas |
|---|---:|
| Quatro DAOs JDBC | 1.250 |
| `ConexaoFactory` | 38 |
| Quatro interfaces JDBC originais | 85 |
| **Total JDBC** | **1.373** |
| **Quatro interfaces Spring Data JPA** | **79** |

A comparação mede o pacote de persistência. Os mapeamentos das entidades e a coordenação das operações pelos serviços ficam em seus próprios pacotes.

## Responsabilidades

- **Spring Boot, Spring Data e Hibernate** configuram as conexões, implementam os repositórios, geram SQL, materializam as entidades e sincronizam as mudanças com o banco. O Spring abre e encerra as transações declaradas pelos serviços.
- **Serviços** coordenam consultas e gravações, localizam o pedido, aplicam as políticas de exclusão e definem a ordem dos bloqueios. Pagamento, situação e estoque são gravados em uma transação. Alterações de itens bloqueiam o pedido correspondente.
- **Domínio** mantém as validações de CPF, e-mail, preços e quantidades, as verificações de situação e estoque, o cálculo do total e o processamento polimórfico do pagamento. O item guarda o preço praticado na venda.

## Controle transacional

As consultas usam `@Transactional(readOnly = true)` e as gravações usam `@Transactional`. Na finalização, o bloqueio pessimista do pedido impede a segunda tentativa de chegar ao processador depois que a primeira confirma o pagamento. O bloqueio dos produtos, em ordem crescente de ID, protege o estoque compartilhado por pedidos diferentes. Uma falha de persistência ou a exceção verificada de estoque insuficiente provoca rollback. O teste de rollback após a sincronização verifica que o status e o estoque voltam aos valores anteriores.

## Relacionamentos

- `Pessoa` fornece nome e documento a `Cliente`. O documento é gravado em `cliente.cpf`.
- Muitos pedidos podem pertencer a um cliente, pelo `@ManyToOne` em `Pedido.cliente`.
- Um pedido contém vários itens pelo `@OneToMany` em `Pedido.itens`. Cada item aponta para seu pedido e para seu produto com `@ManyToOne`. A remoção do pedido remove os itens. A remoção de um item da coleção resulta na exclusão daquele item.
- Um produto pode aparecer em itens de pedidos diferentes. A exclusão lógica preserva esses vínculos. O cliente com pedidos é protegido pela chave estrangeira e somente pedidos abertos podem ser excluídos pelo serviço.

## MySQL local

O banco existente segue o [schema.sql](../back/sql/schema.sql). O Hibernate usa `ddl-auto=validate`, a inicialização automática de SQL está desativada e as consultas são exibidas com formatação conforme solicitado na aula.

Com Java 17, Maven e o MySQL local em execução, abra o PowerShell na raiz do projeto. Use uma conta MySQL com permissões de leitura e escrita no banco existente. A URL abaixo pode ser ajustada à instalação local.

```powershell
Set-Location back
$credencialMysql = Get-Credential -Message 'Informe o usuário e a senha do MySQL'
$env:DB_URL = 'jdbc:mysql://localhost:3306/ecommerce'
$env:DB_USER = $credencialMysql.UserName
$env:DB_PASSWORD = $credencialMysql.GetNetworkCredential().Password
mvn clean test
mvn clean verify
mvn spring-boot:run
```

O Spring Boot usa o Tomcat embarcado na porta padrão 8080. O Maven gera `back/target/ecommerce-pedidos-fd-1.0-SNAPSHOT.jar`, que também pode ser executado com `java -jar target/ecommerce-pedidos-fd-1.0-SNAPSHOT.jar` a partir de `back`, na mesma sessão. O arquivo local usado na etapa JDBC continua ignorado pelo Git e excluído dos recursos do JAR.

## Verificação

Os testes de domínio foram preservados. Os quatro arquivos de integração JDBC passaram a chamar os serviços JPA em um contexto Spring Boot conectado ao MySQL. O SQL nos testes cuida dos registros de teste e verifica restrições e estado gravado diretamente no banco. Foram acrescentados três cenários para concorrer pelo mesmo pedido, concorrer pelo mesmo estoque e forçar o rollback depois da gravação do status e do estoque.

| Verificação | Resultado local |
|---|---|
| `mvn clean test` | `BUILD SUCCESS` com 232 testes aprovados, incluindo 41 de persistência JPA. Houve zero falhas, erros ou testes ignorados. A referência da etapa JDBC era de 229 testes. |
| `mvn clean verify` | `BUILD SUCCESS` com os mesmos 232 testes e geração do JAR executável. O manifesto aponta para `EcommerceApplication`. O JAR contém referências às variáveis do ambiente e está livre do arquivo local de credenciais. |
| Relatório JaCoCo | 91,11% das linhas (646 de 709) e 86,82% das ramificações (191 de 220). Relatório gerado em `back/target/site/jacoco/index.html`. |
| `mvn spring-boot:run` | O Tomcat iniciou na porta 8080, o HikariCP conectou ao MySQL e o Hibernate inicializou após validar o schema. A conexão TCP em `127.0.0.1:8080` foi confirmada e o processo de verificação foi encerrado. |

Nesta sessão do Codex, os comandos Maven usaram o cache local do usuário indicado com `-Dmaven.repo.local`, pois o diretório padrão da sessão não estava gravável.
