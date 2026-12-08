CREATE DATABASE IF NOT EXISTS museu_treze_maio;

USE museu_treze_maio;

-- Tabela de usuários
CREATE TABLE usuario (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         nome VARCHAR(100) NOT NULL,
                         email VARCHAR(150) NOT NULL UNIQUE,
                         senha_hash VARCHAR(255) NOT NULL,
                         perfil VARCHAR(20) NOT NULL,
                         ativo BOOLEAN NOT NULL DEFAULT TRUE,

                         CONSTRAINT chk_usuario_perfil
                             CHECK (perfil IN ('ADMINISTRADOR', 'EDITOR', 'LEITOR'))
);

-- Tabela de categorias
CREATE TABLE categoria (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           nome VARCHAR(100) NOT NULL UNIQUE
);

-- Tabela de notícias
CREATE TABLE noticia (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         titulo VARCHAR(200) NOT NULL,
                         resumo VARCHAR(500) NOT NULL,
                         texto TEXT NOT NULL,
                         imagem_capa VARCHAR(500),

                         categoria_id INT NOT NULL,
                         autor_id INT NOT NULL,

                         data_publicacao DATETIME,
                         situacao VARCHAR(20) NOT NULL DEFAULT 'RASCUNHO',
                         destaque BOOLEAN NOT NULL DEFAULT FALSE,

                         CONSTRAINT fk_noticia_categoria
                             FOREIGN KEY (categoria_id)
                                 REFERENCES categoria(id),

                         CONSTRAINT fk_noticia_autor
                             FOREIGN KEY (autor_id)
                                 REFERENCES usuario(id),

                         CONSTRAINT chk_noticia_situacao
                             CHECK (situacao IN ('RASCUNHO', 'PUBLICADA', 'ARQUIVADA'))
);
