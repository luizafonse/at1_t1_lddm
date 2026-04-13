-- Consoles e jogos retro (dados fictícios de demonstração).
INSERT INTO consoles (name, manufacturer, release_year, description)
VALUES ('Nintendo Entertainment System', 'Nintendo', 1985, 'O console que revolucionou os jogos domésticos.'),
       ('Sega Genesis', 'Sega', 1988, 'O rival do NES com jogos icônicos.');

INSERT INTO games (console_id, title, genre, release_year, description)
VALUES (1, 'Super Mario Bros.', 'Platform', 1985, 'O jogo que definiu o gênero plataforma.'),
       (1, 'The Legend of Zelda', 'Adventure', 1986, 'Uma aventura épica em um mundo de fantasia.'),
       (2, 'Sonic the Hedgehog', 'Platform', 1991, 'O ouriço azul mais rápido do mundo.'),
       (2, 'Streets of Rage', 'Beat em up', 1991, 'Jogo de luta de rua com scroll lateral.');
