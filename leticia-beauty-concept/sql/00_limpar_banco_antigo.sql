-- =============================================================
-- Use SOMENTE se o banco PostgreSQL "bellagestao" foi criado por uma
-- versão anterior (tabelas cliente/profissional separadas).
-- Apaga TODAS as tabelas do banco. Execute conectado ao "bellagestao"
-- e depois rode 02_criar_tabelas.sql e 03_dados_iniciais.sql.
-- =============================================================
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
