USE ecommerce;

CREATE TABLE IF NOT EXISTS cliente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    cpf CHAR(11) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL,
    telefone VARCHAR(20),
    rua VARCHAR(150),
    bairro VARCHAR(100),
    numero_casa INT,
    cidade VARCHAR(100),
    estado VARCHAR(50),
    pais_nacao VARCHAR(100),
    senha_hash VARCHAR(100),
    perfil VARCHAR(20) NOT NULL DEFAULT 'CLIENTE',
    UNIQUE INDEX uk_cliente_email_normalizado ((LOWER(TRIM(email))))
);

CREATE TABLE IF NOT EXISTS produto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nome VARCHAR(150) NOT NULL,
    descricao TEXT,
    preco DECIMAL(12,2) NOT NULL,
    quantidade_em_estoque INT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    categoria VARCHAR(50),
    descricao_curta VARCHAR(150),
    imagem MEDIUMTEXT,
    cores VARCHAR(255),
    armazenamentos VARCHAR(255),

    CHECK (preco >= 0),
    CHECK (quantidade_em_estoque >= 0)
);
CREATE TABLE IF NOT EXISTS pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(50) NOT NULL UNIQUE,
    data DATE NOT NULL,
    cliente_id BIGINT NOT NULL,
    situacao VARCHAR(30) NOT NULL,
    descricao_pagamento VARCHAR(150),
    comprovante TEXT,
    frete DECIMAL(12,2) NOT NULL DEFAULT 0,

    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (cliente_id)
        REFERENCES cliente(id)
        ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS item_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    produto_id BIGINT NOT NULL,
    quantidade INT NOT NULL,
    preco_praticado DECIMAL(12,2) NOT NULL,

    CHECK (quantidade > 0),
    CHECK (preco_praticado >= 0),

    CONSTRAINT uk_pedido_produto
        UNIQUE (pedido_id, produto_id),

    CONSTRAINT fk_item_pedido
        FOREIGN KEY (pedido_id)
        REFERENCES pedido(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_item_produto
        FOREIGN KEY (produto_id)
        REFERENCES produto(id)
        ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS movimento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    produto_id BIGINT NOT NULL,
    data DATE NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    quantidade INT NOT NULL,
    valor_unitario DECIMAL(12,2) NOT NULL,
    motivo VARCHAR(255),
    pedido_ref BIGINT,

    CHECK (quantidade > 0),

    CONSTRAINT fk_movimento_produto
        FOREIGN KEY (produto_id)
        REFERENCES produto(id)
        ON DELETE CASCADE
);
