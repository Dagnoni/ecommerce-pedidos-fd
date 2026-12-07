-- Rode UMA vez, apenas em bancos criados antes da API REST.
-- Bancos novos já recebem estas colunas pelo schema.sql.
SET NAMES utf8mb4;
USE ecommerce;

ALTER TABLE cliente
    ADD COLUMN senha_hash VARCHAR(100),
    ADD COLUMN perfil VARCHAR(20) NOT NULL DEFAULT 'CLIENTE';

ALTER TABLE produto
    ADD COLUMN categoria VARCHAR(50),
    ADD COLUMN descricao_curta VARCHAR(150),
    ADD COLUMN imagem VARCHAR(255),
    ADD COLUMN cores VARCHAR(255),
    ADD COLUMN armazenamentos VARCHAR(255);

ALTER TABLE pedido
    ADD COLUMN frete DECIMAL(12,2) NOT NULL DEFAULT 0;
