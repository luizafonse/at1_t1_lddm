CREATE TABLE consoles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    manufacturer VARCHAR(255) NOT NULL,
    release_year INTEGER NOT NULL,
    description TEXT
);

CREATE TABLE games (
    id BIGSERIAL PRIMARY KEY,
    console_id BIGINT NOT NULL REFERENCES consoles (id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    genre VARCHAR(100) NOT NULL,
    release_year INTEGER NOT NULL,
    description TEXT
);

CREATE INDEX idx_games_console_id ON games (console_id);
