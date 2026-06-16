-- =====================================================================
-- Projeto Integrador II-A  -  Agenda Telefonica
-- PUC Goias - Analise e Desenvolvimento de Sistemas EaD
-- Dump do banco de dados (PostgreSQL)
-- =====================================================================
--
-- Este arquivo cria o banco, a tabela "contatos" e insere registros de
-- exemplo (banco devidamente populado), conforme exigido no entregavel.
--
-- COMO RESTAURAR / EXECUTAR:
--   1) No terminal, crie o banco (caso ainda nao exista):
--        psql -U postgres -c "CREATE DATABASE agenda;"
--   2) Importe este arquivo para dentro do banco "agenda":
--        psql -U postgres -d agenda -f agenda.sql
--
--   Obs.: a primeira linha "CREATE DATABASE" abaixo so funciona se voce
--   executar este script conectado a OUTRO banco (ex.: postgres). Se voce
--   ja criou o banco no passo 1, pode ignorar/remover essa linha.
-- =====================================================================

-- (Opcional) Criacao do banco de dados.
-- CREATE DATABASE agenda;

-- Garante um estado limpo ao reimportar.
DROP TABLE IF EXISTS contatos;

-- ---------------------------------------------------------------------
-- Estrutura da tabela: contatos
-- ---------------------------------------------------------------------
CREATE TABLE contatos (
    id       SERIAL PRIMARY KEY,        -- identificador unico (auto incremento)
    nome     VARCHAR(100) NOT NULL,     -- nome do contato (obrigatorio)
    telefone VARCHAR(20),               -- numero de telefone
    email    VARCHAR(100)               -- e-mail
);

-- ---------------------------------------------------------------------
-- Dados (banco populado)
-- ---------------------------------------------------------------------
INSERT INTO contatos (nome, telefone, email) VALUES
    ('Ana Carolina Souza',   '(62) 99876-5432', 'ana.souza@email.com'),
    ('Bruno Henrique Lima',  '(62) 98123-4567', 'bruno.lima@email.com'),
    ('Carla Mendes Ribeiro', '(11) 97654-3210', 'carla.mendes@email.com'),
    ('Daniel Oliveira Cruz', '(21) 96543-2109', 'daniel.cruz@email.com'),
    ('Eduarda Ferreira',     '(62) 99000-1122', 'eduarda.ferreira@email.com'),
    ('Felipe Augusto Dias',  '(62) 98888-7766', 'felipe.dias@email.com'),
    ('Gabriela Nunes Alves', '(31) 95555-4433', 'gabriela.alves@email.com'),
    ('Henrique Costa Pereira','(62) 97777-2211', 'henrique.pereira@email.com');

-- ---------------------------------------------------------------------
-- Conferencia rapida (opcional)
-- ---------------------------------------------------------------------
-- SELECT * FROM contatos ORDER BY nome;
