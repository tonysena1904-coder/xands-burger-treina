CREATE DATABASE xands_burger_v2
CHARACTER SET utf8mb4;

USE xands_burger_v2;

CREATE TABLE pessoa (
    id_pessoa INT PRIMARY KEY,
    nome TEXT NOT NULL
);

DESCRIBE pessoa;

CREATE TABLE cliente (
    id_cliente INT PRIMARY KEY
);

ALTER TABLE cliente
ADD CONSTRAINT fk_cliente_pessoa
FOREIGN KEY (id_cliente)
REFERENCES pessoa (id_pessoa);

DESCRIBE cliente;

CREATE TABLE funcionario (
    id_funcionario INT PRIMARY KEY
);

ALTER TABLE funcionario
ADD CONSTRAINT fk_funcionario_pessoa
FOREIGN KEY (id_funcionario)
REFERENCES pessoa (id_pessoa);


CREATE TABLE categoria (
    id_categoria INT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL
);

ALTER TABLE categoria
ADD CONSTRAINT uq_categoria_nome 
UNIQUE (nome);

CREATE TABLE item_cardapio (
    id_item INT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    id_categoria INT NOT NULL
);

ALTER TABLE item_cardapio
ADD CONSTRAINT fk_item_categoria
FOREIGN KEY (id_categoria)
REFERENCES categoria (id_categoria);

ALTER TABLE item_cardapio
ADD CONSTRAINT ck_item_preco CHECK (preco >= 0);

CREATE TABLE hamburguer (
    id_item INT PRIMARY KEY
);

ALTER TABLE hamburguer
ADD CONSTRAINT fk_hamburguer_item
FOREIGN KEY (id_item)
REFERENCES item_cardapio (id_item);

CREATE TABLE bebida (
    id_item INT PRIMARY KEY
);

ALTER TABLE bebida
ADD CONSTRAINT fk_bebida_item
FOREIGN KEY (id_item)
REFERENCES item_cardapio (id_item);

CREATE TABLE pedido (
    id_pedido INT PRIMARY KEY,
    id_cliente INT NOT NULL,
    data_hora DATETIME NOT NULL,
    status VARCHAR(6) NOT NULL DEFAULT 'ABERTO'
);

ALTER TABLE pedido
ADD CONSTRAINT fk_pedido_cliente
FOREIGN KEY (id_cliente)
REFERENCES cliente (id_cliente);

ALTER TABLE pedido
ADD CONSTRAINT ck_pedido_status
CHECK (status IN ('ABERTO', 'PAGO'));

CREATE TABLE pedido_item (
    id_pedido INT NOT NULL,
    id_item INT NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_pedido, id_item)
);

ALTER TABLE pedido_item
ADD CONSTRAINT fk_pedido_item_pedido
FOREIGN KEY (id_pedido)
REFERENCES pedido (id_pedido)
ON DELETE CASCADE
ON UPDATE RESTRICT;

ALTER TABLE pedido_item
ADD CONSTRAINT fk_pedido_item_item
FOREIGN KEY (id_item)
REFERENCES item_cardapio (id_item);

ALTER TABLE pedido_item
ADD CONSTRAINT ck_pedido_item_quantidade
CHECK (quantidade > 0);

ALTER TABLE pedido_item
ADD CONSTRAINT ck_pedido_item_preco
CHECK (preco_unitario >= 0);

CREATE TABLE pagamento (
    id_pagamento INT PRIMARY KEY,
    id_pedido INT NOT NULL,
    valor DECIMAL(38,2) NOT NULL,
    forma TEXT NOT NULL,
    data_hora DATETIME NOT NULL
);

ALTER TABLE pagamento
ADD CONSTRAINT fk_pagamento_pedido
FOREIGN KEY (id_pedido)
REFERENCES pedido (id_pedido);

ALTER TABLE pagamento
ADD CONSTRAINT uq_pagamento_pedido
UNIQUE (id_pedido);

ALTER TABLE pagamento
ADD CONSTRAINT ck_pagamento_valor
CHECK (valor >= 0);

SHOW TABLES;

INSERT INTO categoria (id_categoria, nome)
VALUES (1, 'Lanches');

INSERT INTO categoria (id_categoria, nome)
VALUES
    (2, 'Bebidas'),
    (3, 'Sobremesas');
    
INSERT INTO pessoa (id_pessoa, nome)
VALUES
    (1, 'Ana Silva'),
    (2, 'Bruno Costa'),
    (3, 'Carla Souza'),
    (4, 'Diego Lima'),
    (5, 'Elisa Santos'),
    (6, 'Fabio Rocha'),
    (7, 'Gabriela Alves'),
    (8, 'Henrique Melo');
    
INSERT INTO cliente (id_cliente)
VALUES (1), (2), (3), (4), (5), (6);

INSERT INTO funcionario (id_funcionario)
VALUES (7), (8);

INSERT INTO item_cardapio (id_item, nome, preco, id_categoria)
VALUES
    (1, 'Hambúrguer clássico', 15.90, 1),
    (2, 'X-Bacon', 22.90, 1),
    (3, 'Hambúrguer duplo', 28.90, 1),
    (4, 'Hambúrguer vegetariano', 25.00, 1),
    (5, 'Refrigerante lata', 6.00, 2),
    (6, 'Água mineral', 3.00, 2),
    (7, 'Suco de laranja', 8.00, 2),
    (8, 'Água com gás', 4.00, 2);
    
INSERT INTO hamburguer (id_item)
VALUES (1), (2), (3), (4);

INSERT INTO bebida (id_item)
VALUES (5), (6), (7), (8);

INSERT INTO pedido (id_pedido, id_cliente, data_hora)
VALUES (1, 1, '2026-11-25 18:00:00');

INSERT INTO pedido (id_pedido, id_cliente, data_hora)
VALUES (2, 2, '2026-11-26 19:00:00');

INSERT INTO pedido (id_pedido, id_cliente, data_hora)
VALUES (3, 3, '2026-11-27 19:30:00');

INSERT INTO pedido_item
    (id_pedido, id_item, quantidade, preco_unitario)
VALUES
    (1, 1, 2, 15.90),
    (1, 5, 2, 6.00);
    
INSERT INTO pedido_item
    (id_pedido, id_item, quantidade, preco_unitario)
VALUES
    (2, 2, 1, 22.90),
    (2, 6, 2, 3.00); 
    
    INSERT INTO pedido_item
    (id_pedido, id_item, quantidade, preco_unitario)
VALUES
    (3, 4, 2, 25.00),
    (3, 7, 1, 8.00);
    
    INSERT INTO pagamento
    (id_pagamento, id_pedido, valor, forma, data_hora)
SELECT 1, id_pedido, quantidade * preco_unitario,
       'Pix', '2026-11-25 18:15:00'
FROM pedido_item
WHERE id_pedido = 1 AND id_item = 1;

UPDATE pagamento
SET valor = 43.80
WHERE id_pagamento = 1;

SELECT *
FROM pagamento
WHERE id_pagamento = 1;

UPDATE pedido
SET status = 'PAGO'
WHERE id_pedido = 1;

SELECT id_pedido, id_cliente, status
FROM pedido;

CREATE SCHEMA IF NOT EXISTS xands_burger_v2;

USE xands_burger_v2;

CREATE TABLE treino_checklist (
    quantidade INT CHECK (quantidade > 0)
);

ALTER TABLE treino_checklist
ADD COLUMN observacao VARCHAR(50);

ALTER TABLE treino_checklist
RENAME COLUMN observacao TO anotacao;

INSERT INTO treino_checklist (quantidade, anotacao)
VALUES (1, 'Teste do checklist');

SELECT * FROM treino_checklist;

TRUNCATE TABLE treino_checklist;

SELECT * FROM treino_checklist;

DROP TABLE treino_checklist;

SELECT nome AS produto, preco AS valor
FROM item_cardapio;

SELECT DISTINCT id_categoria
FROM item_cardapio;

SELECT nome, preco
FROM item_cardapio
WHERE id_categoria = 1 AND preco > 20;

SELECT nome, preco
FROM item_cardapio
WHERE preco >= 25;

SELECT nome, preco
FROM item_cardapio
WHERE preco BETWEEN 6 AND 16;

SELECT nome, preco
FROM item_cardapio
WHERE id_item IN (1, 3, 5);

SELECT nome, preco
FROM item_cardapio
WHERE nome LIKE '%Água%';

SELECT nome, preco
FROM item_cardapio
WHERE LOWER(nome) LIKE '%água%';

SELECT id_pagamento, forma
FROM pagamento
WHERE forma IS NOT NULL;

USE xands_burger_v2;

SELECT nome, preco
FROM item_cardapio
ORDER BY preco DESC;

SELECT nome, preco
FROM item_cardapio
ORDER BY id_item
LIMIT 3;

SELECT nome, preco
FROM item_cardapio
ORDER BY id_item
LIMIT 3 OFFSET 3;

SELECT COUNT(*) AS quantidade_produtos
FROM item_cardapio;
SELECT * FROM PAGAMENTO;
SELECT SUM(valor) AS total_recebido
FROM pagamento;


SELECT AVG(preco) AS preco_medio
FROM item_cardapio;

SELECT MIN(preco) AS menor_preco
FROM item_cardapio;

SELECT MAX(preco) AS maior_preco
FROM item_cardapio;

SELECT id_categoria, COUNT(*) AS quantidade
FROM item_cardapio
GROUP BY id_categoria;

SELECT id_categoria, COUNT(*) AS quantidade
FROM item_cardapio
GROUP BY id_categoria
HAVING COUNT(*) >= 2;

SELECT i.nome, c.nome AS categoria
FROM item_cardapio AS i
INNER JOIN categoria AS c
ON i.id_categoria = c.id_categoria;

SELECT c.nome AS categoria, i.nome AS produto
FROM categoria AS c
LEFT JOIN item_cardapio AS i
ON c.id_categoria = i.id_categoria;

SELECT c.nome AS categoria, i.nome AS produto
FROM item_cardapio AS i
RIGHT JOIN categoria AS c
ON i.id_categoria = c.id_categoria;

SELECT c.nome AS categoria, i.nome AS produto
FROM categoria AS c
LEFT JOIN item_cardapio AS i
ON c.id_categoria = i.id_categoria
UNION ALL
SELECT c.nome AS categoria, i.nome AS produto
FROM categoria AS c
RIGHT JOIN item_cardapio AS i
ON c.id_categoria = i.id_categoria
WHERE c.id_categoria IS NULL;

SELECT c.nome AS categoria, b.nome AS bebida
FROM categoria AS c
CROSS JOIN item_cardapio AS b
WHERE b.id_categoria = 2;

SELECT a.nome AS produto, b.nome AS outro_produto
FROM item_cardapio AS a
INNER JOIN item_cardapio AS b
ON a.id_categoria = b.id_categoria
AND a.id_item < b.id_item;

SELECT p.id_pedido, pe.nome AS cliente, p.status
FROM pedido AS p
INNER JOIN cliente AS c
ON p.id_cliente = c.id_cliente
INNER JOIN pessoa AS pe
ON c.id_cliente = pe.id_pessoa;

SELECT nome FROM pessoa
UNION
SELECT nome FROM item_cardapio;

SELECT nome FROM pessoa
UNION ALL
SELECT nome FROM item_cardapio;

SELECT id_pessoa FROM pessoa
INTERSECT
SELECT id_cliente FROM cliente;

SELECT id_pessoa FROM pessoa
EXCEPT
SELECT id_cliente FROM cliente;

SELECT nome, preco
FROM item_cardapio
WHERE preco > (
    SELECT AVG(preco)
    FROM item_cardapio
);

SELECT nome
FROM pessoa
WHERE id_pessoa IN (
    SELECT id_cliente
    FROM pedido
);

SELECT p.nome
FROM pessoa AS p
WHERE EXISTS (
    SELECT 1
    FROM cliente AS c
    WHERE c.id_cliente = p.id_pessoa
);

SELECT nome, preco
FROM item_cardapio
WHERE preco > ALL (
    SELECT preco
    FROM item_cardapio
    WHERE id_categoria = 2
);

SELECT resumo.id_categoria, resumo.quantidade
FROM (
    SELECT id_categoria, COUNT(*) AS quantidade
    FROM item_cardapio
    GROUP BY id_categoria
) AS resumo;

SELECT i.nome, i.preco
FROM item_cardapio AS i
WHERE i.preco > (
    SELECT AVG(outro.preco)
    FROM item_cardapio AS outro
    WHERE outro.id_categoria = i.id_categoria
);

WITH produtos_caros AS (
    SELECT nome, preco
    FROM item_cardapio
    WHERE preco > 20
)
SELECT nome, preco
FROM produtos_caros;

SELECT UPPER(nome) AS maiusculas,
       LOWER(nome) AS minusculas
FROM item_cardapio;

SELECT CONCAT(nome, ' - R$ ', preco) AS produto_preco
FROM item_cardapio;

SELECT nome, SUBSTRING(nome, 1, 5) AS inicio_nome
FROM item_cardapio;

SELECT nome, CHAR_LENGTH(nome) AS quantidade_caracteres
FROM item_cardapio;

SELECT TRIM('   Xands Burger   ') AS nome_sem_espacos;

SELECT ROUND(AVG(preco), 2) AS preco_medio
FROM item_cardapio;

SELECT id_pedido, id_item,
       quantidade * preco_unitario AS subtotal
FROM pedido_item;

SELECT COALESCE(NULL, 'Sem informação') AS resultado;

SELECT id_pedido,
       CASE
           WHEN status = 'PAGO' THEN 'Pagamento recebido'
           ELSE 'Aguardando pagamento'
       END AS situacao
FROM pedido;

SELECT CAST('25.90' AS DECIMAL(10,2)) AS valor_convertido;

SELECT CURRENT_DATE() AS data_atual,
       NOW() AS data_hora_atual;

SELECT id_pedido,
       EXTRACT(YEAR FROM data_hora) AS ano,
       EXTRACT(MONTH FROM data_hora) AS mes
FROM pedido;

SELECT id_pedido,
       TIMESTAMPDIFF(DAY, data_hora, NOW()) AS dias_desde_pedido
FROM pedido;

SELECT nome, preco,
       AVG(preco) OVER () AS media_geral
FROM item_cardapio;

SELECT nome, preco,
       ROW_NUMBER() OVER (ORDER BY preco DESC, id_item) AS numero_linha,
       RANK() OVER (ORDER BY preco DESC) AS posicao_preco
FROM item_cardapio;

CREATE VIEW vw_cardapio_precos AS
SELECT nome, preco
FROM item_cardapio;

SELECT * FROM vw_cardapio_precos;

CREATE INDEX idx_item_nome
ON item_cardapio (nome);

SHOW INDEX FROM item_cardapio;

EXPLAIN
SELECT nome, preco
FROM item_cardapio
WHERE nome = 'X-Bacon';

START TRANSACTION;

UPDATE item_cardapio
SET preco = 23.90
WHERE id_item = 2;

SELECT nome, preco
FROM item_cardapio
WHERE id_item = 2;

ROLLBACK;

SELECT nome, preco
FROM item_cardapio
WHERE id_item = 2;

START TRANSACTION;

UPDATE item_cardapio
SET preco = 22.90
WHERE id_item = 2;

COMMIT;

CREATE TABLE treino_comandos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL
);

INSERT INTO treino_comandos (nome)
VALUES ('Primeiro teste');

SELECT LAST_INSERT_ID() AS codigo_criado;

SELECT *
FROM treino_comandos
WHERE id = LAST_INSERT_ID();

INSERT INTO treino_comandos (id, nome)
VALUES (1, 'Teste atualizado')
ON DUPLICATE KEY UPDATE nome = 'Teste atualizado';

SELECT * FROM treino_comandos;

DELETE FROM treino_comandos
WHERE id = 1;

SELECT * FROM treino_comandos;

DROP TABLE treino_comandos;

CREATE FUNCTION calcular_subtotal(
    quantidade INT,
    preco DECIMAL(10,2)
)
RETURNS DECIMAL(20,2)
DETERMINISTIC
NO SQL
RETURN quantidade * preco;

SELECT calcular_subtotal(2, 15.90) AS subtotal;

CREATE PROCEDURE listar_cardapio()
SELECT nome, preco
FROM item_cardapio
ORDER BY nome;

CALL listar_cardapio();

CREATE TABLE treino_trigger (
    id INT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL
);

CREATE TRIGGER limpar_nome_treino
BEFORE INSERT ON treino_trigger
FOR EACH ROW
SET NEW.nome = TRIM(NEW.nome);

INSERT INTO treino_trigger (id, nome)
VALUES (1, '   Xands Burger   ');

SELECT id, nome, CHAR_LENGTH(nome) AS quantidade_caracteres
FROM treino_trigger;

DROP TABLE treino_trigger;

CREATE USER 'estudo_xands'@'localhost'
IDENTIFIED BY 'Estudo_Xands#2026!';

GRANT SELECT
ON xands_burger_v2.item_cardapio
TO 'estudo_xands'@'localhost';

SHOW GRANTS FOR 'estudo_xands'@'localhost';

REVOKE SELECT
ON xands_burger_v2.item_cardapio
FROM 'estudo_xands'@'localhost';

SHOW GRANTS FOR 'estudo_xands'@'localhost';

DROP USER 'estudo_xands'@'localhost';