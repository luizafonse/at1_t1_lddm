package com.example.at1_t1_lddm.repository

import com.example.at1_t1_lddm.model.Game
import com.example.at1_t1_lddm.model.NewGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.ResultSet
import javax.sql.DataSource

class JdbcGameRepository(private val dataSource: DataSource) : GameRepository {

    override suspend fun list(): List<Game> = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                """
                SELECT id, console_id, title, genre, release_year, description
                FROM games
                ORDER BY id
                """.trimIndent(),
            ).use { ps ->
                ps.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) add(rs.toGame())
                    }
                }
            }
        }
    }

    override suspend fun getById(id: Long): Game? = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                """
                SELECT id, console_id, title, genre, release_year, description
                FROM games WHERE id = ?
                """.trimIndent(),
            ).use { ps ->
                ps.setLong(1, id)
                ps.executeQuery().use { rs ->
                    if (rs.next()) rs.toGame() else null
                }
            }
        }
    }

    override suspend fun create(new: NewGame): Game = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                """
                INSERT INTO games (console_id, title, genre, release_year, description)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id, console_id, title, genre, release_year, description
                """.trimIndent(),
            ).use { ps ->
                ps.setLong(1, new.consoleId)
                ps.setString(2, new.title)
                ps.setString(3, new.genre)
                ps.setInt(4, new.releaseYear)
                if (new.description != null) ps.setString(5, new.description) else ps.setNull(5, java.sql.Types.VARCHAR)
                ps.executeQuery().use { rs ->
                    require(rs.next()) { "insert did not return row" }
                    rs.toGame()
                }
            }
        }
    }

    override suspend fun update(id: Long, new: NewGame): Game? = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                """
                UPDATE games
                SET console_id = ?, title = ?, genre = ?, release_year = ?, description = ?
                WHERE id = ?
                RETURNING id, console_id, title, genre, release_year, description
                """.trimIndent(),
            ).use { ps ->
                ps.setLong(1, new.consoleId)
                ps.setString(2, new.title)
                ps.setString(3, new.genre)
                ps.setInt(4, new.releaseYear)
                if (new.description != null) ps.setString(5, new.description) else ps.setNull(5, java.sql.Types.VARCHAR)
                ps.setLong(6, id)
                ps.executeQuery().use { rs ->
                    if (rs.next()) rs.toGame() else null
                }
            }
        }
    }

    override suspend fun delete(id: Long): Boolean = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("DELETE FROM games WHERE id = ?").use { ps ->
                ps.setLong(1, id)
                ps.executeUpdate() > 0
            }
        }
    }

    private fun ResultSet.toGame(): Game = Game(
        id = getLong("id"),
        consoleId = getLong("console_id"),
        title = getString("title"),
        genre = getString("genre"),
        releaseYear = getInt("release_year"),
        description = getString("description"),
    )
}
