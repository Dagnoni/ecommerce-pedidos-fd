-- Rode uma vez, depois do migracao_api.sql, em bancos criados antes do painel.
-- Bancos novos já recebem tudo pelo schema.sql.
SET NAMES utf8mb4;
USE ecommerce;

ALTER TABLE produto MODIFY imagem MEDIUMTEXT;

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
