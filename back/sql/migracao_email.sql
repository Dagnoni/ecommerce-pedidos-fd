USE ecommerce;

-- Se a consulta retornar linhas, interrompa e revise as contas indicadas pelos IDs.
-- O ALTER também falha se houver duplicidades, inclusive as criadas após a consulta.
SELECT GROUP_CONCAT(id ORDER BY id) AS clientes_em_conflito, COUNT(*) AS quantidade
FROM cliente
GROUP BY LOWER(TRIM(email))
HAVING COUNT(*) > 1;

ALTER TABLE cliente ADD UNIQUE INDEX uk_cliente_email_normalizado ((LOWER(TRIM(email))));
