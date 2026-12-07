-- Produtos de exemplo. Pode rodar mais de uma vez: códigos repetidos são ignorados.
SET NAMES utf8mb4;
USE ecommerce;

INSERT IGNORE INTO produto
    (codigo, nome, descricao, preco, quantidade_em_estoque, ativo, categoria, descricao_curta, cores, armazenamentos)
VALUES
('PROD-001', 'iPhone 15 Pro', 'iPhone 15 Pro na configuração de 128 GB e acabamento preto.', 7499.00, 20, TRUE, 'Celulares', '128 GB · Preto', 'Preto,Prata', '128 GB,256 GB'),
('PROD-002', 'MacBook Air M3', 'Notebook leve com chip M3.', 14990.00, 20, TRUE, 'Notebooks', '13 polegadas · Prata', 'Prata', '256 GB,512 GB'),
('PROD-003', 'AirPods Pro 2', 'Fones com cancelamento de ruído.', 1999.00, 20, TRUE, 'Fones', 'Branco · Carregador USB-C', 'Branco', ''),
('PROD-004', 'Apple Watch Series 9', 'Relógio inteligente com monitoramento de saúde e atividades.', 3499.00, 20, TRUE, 'Acessórios', '41 mm · Pulseira esportiva', 'Meia-noite,Estelar', ''),
('PROD-005', 'Magic Mouse 3', 'Mouse sem fio com superfície multitoque.', 899.00, 20, TRUE, 'Acessórios', 'Bluetooth · Branco', 'Branco,Preto', ''),
('PROD-006', 'iPad 11 Pro', 'Tablet com tela de alta resolução para trabalho e estudo.', 9499.00, 20, TRUE, 'Tablets', 'Wi-Fi · 256 GB', 'Prata,Preto', '256 GB,512 GB'),
('PROD-007', 'Samsung Galaxy S24', 'Smartphone com câmera avançada e tela de 120 Hz.', 5999.00, 20, TRUE, 'Celulares', '256 GB · Preto', 'Preto,Cinza', '128 GB,256 GB'),
('PROD-008', 'Monitor Dell 27"', 'Monitor 4K de 27 polegadas com conexão USB-C.', 2499.00, 20, TRUE, 'Acessórios', '4K · USB-C', 'Preto', '');
