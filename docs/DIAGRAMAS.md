# Diagramas do EletroShop

## Arquitetura

```mermaid
flowchart LR
    U["Cliente ou administrador"] --> UI["React · telas, sessão e carrinho"]
    UI -->|HTTP JSON e Bearer nas rotas protegidas| API["Spring MVC · controllers REST"]
    API -.-> AUTH["AdminInterceptor · sessão e perfil"]
    AUTH --> SESS["SessaoService · tokens em memória"]
    API --> SERV["Serviços · contas, catálogo, checkout e estoque"]
    SESS --> REPO["Repositórios Spring Data JPA"]
    SERV --> REPO
    REPO --> DB[("MySQL")]
```

## Classes de domínio

```mermaid
classDiagram
    class Pessoa {
        <<abstract>>
        -String nome
        -String documento
    }
    class Cliente
    class Funcionario
    class Produto
    class Pedido {
        +adicionarItem(Produto produto, int quantidade)
        +calcularValorTotal() BigDecimal
        +pagar(ProcessadorPagamento processador) boolean
    }
    class ItemPedido {
        -int quantidade
        -BigDecimal precoPraticado
    }
    class Movimento
    class FormaPagamento {
        <<abstract>>
    }
    class ProcessadorPagamento {
        <<interface>>
        +processar(BigDecimal valorCobrado) boolean
    }
    class Estornavel {
        <<interface>>
    }
    class Pix
    class Boleto
    class CartaoCredito
    class Dinheiro

    Pessoa <|-- Cliente
    Pessoa <|-- Funcionario
    Pedido "0..*" --> "1" Cliente : pertence a
    Pedido "1" *-- "0..*" ItemPedido : contém
    ItemPedido "0..*" --> "1" Produto : referencia
    Movimento "0..*" --> "1" Produto : registra
    Pedido ..> ProcessadorPagamento : delega
    FormaPagamento <|-- Pix
    FormaPagamento <|-- Boleto
    FormaPagamento <|-- CartaoCredito
    FormaPagamento <|-- Dinheiro
    ProcessadorPagamento <|.. Pix
    ProcessadorPagamento <|.. Boleto
    ProcessadorPagamento <|.. CartaoCredito
    ProcessadorPagamento <|.. Dinheiro
    Estornavel <|.. Pix
    Estornavel <|.. CartaoCredito
```

`Funcionario` e `Dinheiro` fazem parte do domínio acadêmico. O painel autentica contas `Cliente` com perfil `ADMIN`, e o checkout REST seleciona Pix, cartão ou boleto.

## Entidade-relacionamento

Atributos principais e chaves do [schema MySQL](../back/sql/schema.sql).

```mermaid
erDiagram
    CLIENTE ||..o{ PEDIDO : realiza
    PEDIDO ||..o{ ITEM_PEDIDO : contém
    PRODUTO ||..o{ ITEM_PEDIDO : compõe
    PRODUTO ||..o{ MOVIMENTO : recebe

    CLIENTE {
        bigint id PK
        varchar nome
        char cpf UK
        varchar email "Unicidade em LOWER TRIM"
        varchar senha_hash
        varchar perfil
    }
    PEDIDO {
        bigint id PK
        varchar numero UK
        bigint cliente_id FK
        date data
        varchar situacao
        decimal frete
        varchar descricao_pagamento
        text comprovante
    }
    ITEM_PEDIDO {
        bigint id PK
        bigint pedido_id FK
        bigint produto_id FK
        int quantidade
        decimal preco_praticado
    }
    PRODUTO {
        bigint id PK
        varchar codigo UK
        varchar nome
        decimal preco
        int quantidade_em_estoque
        boolean ativo
    }
    MOVIMENTO {
        bigint id PK
        bigint produto_id FK
        date data
        varchar tipo
        int quantidade
        decimal valor_unitario
        varchar motivo
        bigint pedido_ref "Referência opcional sem chave estrangeira"
    }
```

A combinação `pedido_id, produto_id` é única em `item_pedido`. O extrato reúne registros de `movimento` e vendas derivadas dos itens de pedidos pagos.

## Implantação com Docker Compose

```mermaid
flowchart LR
    U["Navegador"] -->|localhost:5173| FRONT
    C["Cliente HTTP local"] -->|localhost:8080| BACK
    SQL["Cliente MySQL local"] -->|127.0.0.1:3307| DB
    subgraph NET["Rede padrão do Docker Compose"]
        FRONT["front · Nginx :80 · build React"]
        BACK["back · Spring Boot :8080"]
        DB[("db · MySQL :3306")]
        FRONT -->|proxy de /api/ para back:8080| BACK
        BACK -->|JDBC para db:3306/ecommerce| DB
        DB -.->|healthcheck libera inicialização| BACK
    end
    INIT["schema.sql e dados.sql"] -->|primeira inicialização| DB
    DB --- VOL[("Volume dados-mysql")]
```

## Criação e pagamento de pedidos

```mermaid
flowchart TD
    A["React envia POST /pedidos com Bearer, itens e forma"] --> S{"Sessão válida?"}
    S -->|Não| U["401"]
    S -->|Sim| I{"DTO válido e clienteId compatível?"}
    I -->|Não| E["400 para dados inválidos · 403 para outro cliente"]
    I -->|Sim| Q["Agrupa quantidades por produto"]
    Q --> T["Abre transação e bloqueia produtos em ordem de ID"]
    T --> V{"Produtos existem, estão ativos e têm estoque?"}
    V -->|Não| F["Cancela operação · 404 ou 409"]
    V -->|Sim| P["Calcula total e frete · grava pedido ABERTO e preços dos itens"]
    P --> M{"Processamento simulado"}
    M -->|Pix ou cartão aprovado| G["Baixa estoque e muda para PAGO"]
    M -->|Boleto pendente| B["Mantém ABERTO e preserva estoque"]
    M -->|Falha durante a transação| R["Rollback"]
    G --> C["Confirma transação · 201 com Location e situação"]
    B --> C
```

O extrato administrativo passa a incluir as vendas dos pedidos pagos. O boleto permanece pendente até eventual compensação, que não faz parte da API atual.
