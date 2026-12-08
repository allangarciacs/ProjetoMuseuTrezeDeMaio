USE museu_treze_maio;

-- CATEGORIAS
INSERT IGNORE INTO categoria (nome) VALUES
('Exposições'),
('Eventos'),
('Acervo'),
('Comunidade'),
('Oficinas');

-- NOTICIAS DE EXEMPLO

INSERT INTO noticia
(titulo, resumo, texto, imagem_capa, categoria_id, autor_id,
 data_publicacao, situacao, destaque)
VALUES
(
    'Nova exposicao no Museu Treze de Maio',
    'O museu apresenta uma nova exposicao sobre a historia e a cultura afro-brasileira.',
    'A nova exposicao do Museu Treze de Maio busca valorizar a historia, a memoria e a cultura afro-brasileira. A iniciativa apresenta elementos importantes da trajetoria da comunidade negra e sua contribuicao para a sociedade.',
    NULL,
    (SELECT id FROM categoria WHERE nome = 'Exposições'),
    (SELECT id FROM usuario WHERE email = 'admin@museu.com'),
    NOW(),
    'PUBLICADA',
    TRUE
),
(
    'Exposicao sobre memoria e cultura',
    'Uma exposicao dedicada a preservacao da memoria e da identidade cultural.',
    'A exposicao apresenta registros e elementos que representam a memoria e a identidade cultural da comunidade negra. A iniciativa procura promover o conhecimento historico e incentivar a valorizacao do patrimonio cultural.',
    NULL,
    (SELECT id FROM categoria WHERE nome = 'Exposições'),
    (SELECT id FROM usuario WHERE email = 'admin@museu.com'),
    NOW(),
    'PUBLICADA',
    FALSE
),
(
    'Evento aberto a comunidade',
    'O Museu Treze de Maio promove um evento cultural aberto ao publico.',
    'O evento conta com atividades culturais e educativas voltadas a comunidade. A programacao busca incentivar a participacao do publico e aproximar os visitantes da historia e das atividades desenvolvidas pelo museu.',
    NULL,
    (SELECT id FROM categoria WHERE nome = 'Eventos'),
    (SELECT id FROM usuario WHERE email = 'admin@museu.com'),
    NOW(),
    'PUBLICADA',
    FALSE
);
