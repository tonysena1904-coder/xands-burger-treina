-- =============================================================
--  Dá ao site (Java) permissão para usar o banco xands_burger_v2.
--  NÃO cria nem altera tabelas nem dados: só a permissão de acesso.
--  Rode UMA vez no MySQL Workbench (raio ⚡).
-- =============================================================

CREATE USER IF NOT EXISTS 'xands'@'localhost' IDENTIFIED BY 'xands123';

GRANT SELECT, INSERT, UPDATE, DELETE
ON xands_burger_v2.*
TO 'xands'@'localhost';

SHOW GRANTS FOR 'xands'@'localhost';
