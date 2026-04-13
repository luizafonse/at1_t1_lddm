# Retro API - Ktor + KMP por Afonso Luiz Soares Batista

API de tema livre para catálogo de consoles e jogos retrô.

## Visão geral

Este projeto é um serviço Ktor em Kotlin JVM com:
- 2 grupos de rotas (`/api/games` e `/api/consoles`)
- cada rota de recurso expõe 4 métodos HTTP: `GET`, `POST`, `PUT`, `DELETE`
- documentação Swagger disponível em `/swagger`
- modelos e repositórios compartilhados em `shared`
- banco de dados PostgreSQL rodando via Docker Compose
- migrações Flyway com criação de tabelas e seed data
- Gradle com toolchain JVM 21 (JetBrains Runtime compatível)

## Funcionalidades principais

- `GET /api/games` - lista todos os jogos
- `POST /api/games` - cria um jogo
- `PUT /api/games/{id}` - atualiza um jogo
- `DELETE /api/games/{id}` - remove um jogo

- `GET /api/consoles` - lista todos os consoles
- `POST /api/consoles` - cria um console
- `PUT /api/consoles/{id}` - atualiza um console
- `DELETE /api/consoles/{id}` - remove um console

- Swagger UI: `http://localhost:8080/swagger`
- Health check: `http://localhost:8080/api/health`

## Estrutura relevante

- `server/src/main/kotlin/com/example/at1_t1_lddm/routes/GameRoutes.kt`
- `server/src/main/kotlin/com/example/at1_t1_lddm/routes/ConsoleRoutes.kt`
- `shared/src/commonMain/kotlin/com/example/at1_t1_lddm/model`
- `shared/src/commonMain/kotlin/com/example/at1_t1_lddm/repository`
- `server/src/main/resources/db/migration/V1__create_retro_game_tables.sql`
- `server/src/main/resources/db/migration/V2__seed_retro_game_data.sql`
- `server/src/main/resources/openapi/documentation.json`

## Pré-requisitos

- JDK 21 / JetBrains Runtime 21
- Docker e Docker Compose
- Gradle Wrapper (`./gradlew` / `gradlew.bat`)

## Configuração

1. Copie o exemplo de ambiente:

   ```bash
   cp .env.example .env
   ```

2. Inicie o PostgreSQL via Docker Compose:

   ```bash
   docker compose up -d
   ```

3. Verifique se o contêiner PostgreSQL está rodando:

   ```bash
   docker compose ps
   ```

## Variáveis de ambiente

O servidor lê as variáveis abaixo, além dos valores padrão que estão definidos em `server/src/main/kotlin/com/example/at1_t1_lddm/config/AppConfig.kt`.

- `DATABASE_URL` - URL JDBC para o PostgreSQL
- `DATABASE_USER` - usuário do banco
- `DATABASE_PASSWORD` - senha do banco
- `PORT` - porta do servidor Ktor

O Docker Compose também usa:
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `POSTGRES_DB`
- `POSTGRES_PORT`

## Rodando o projeto

Na raiz do repositório:

```bash
./gradlew :server:run
```

Se quiser executar em modo de desenvolvimento:

```bash
./gradlew :server:run -Pdevelopment
```

## Acesso à API

- Home: `http://localhost:8080/`
- Health: `http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger`

### Endpoints de jogos

- `GET /api/games`
- `POST /api/games`
- `PUT /api/games/{id}`
- `DELETE /api/games/{id}`

### Endpoints de consoles

- `GET /api/consoles`
- `POST /api/consoles`
- `PUT /api/consoles/{id}`
- `DELETE /api/consoles/{id}`

## Migrações e seed data

O Flyway roda automaticamente na inicialização do servidor e aplica as migrações encontradas em `classpath:db/migration`.

- `V1__create_retro_game_tables.sql` cria as tabelas `consoles` e `games`
- `V2__seed_retro_game_data.sql` insere dados iniciais de consoles e jogos retrô

## Configuração do banco

O arquivo `docker-compose.yml` provisiona um serviço `postgres` com:

- imagem `postgres:16-alpine`
- volume persistente `retro_games_pg_data`
- mapeamento de porta padrão `5432`

## Observações

- As rotas usam `shared` models e repositórios para manter o domínio compartilhado entre camadas.
- O servidor usa HikariCP + Flyway + PostgreSQL.
- A documentação Swagger é fornecida pelo plugin Ktor Swagger.

## Testes

Execute o build completo com:

```bash
./gradlew build
```
