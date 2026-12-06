-- Configuracao do banco de dados do Catalogo de Filmes
-- Cria o usuario responsavel pelo catalogo.
CREATE ROLE catalogo_user LOGIN;

-- Cria o banco de dados pertencente ao usuario.
CREATE DATABASE cinema_catalogo OWNER catalogo_user;

-- Impede o acesso de usuarios sem permissao.
REVOKE CONNECT ON DATABASE cinema_catalogo FROM PUBLIC;


-- Configuracao do banco de dados de Sessoes e Ingressos
-- Cria o usuario responsavel pelas sessoes e ingressos.
CREATE ROLE sessoes_user LOGIN;

-- Cria o banco de dados pertencente ao usuario.
CREATE DATABASE cinema_sessoes OWNER sessoes_user;

-- Impede o acesso de usuarios sem permissao.
REVOKE CONNECT ON DATABASE cinema_sessoes FROM PUBLIC;