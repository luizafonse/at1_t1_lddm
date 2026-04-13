package com.example.at1_t1_lddm.repository

import com.example.at1_t1_lddm.model.Console
import com.example.at1_t1_lddm.model.NewConsole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.ResultSet
import javax.sql.DataSource

class JdbcConsoleRepository(private val dataSource: DataSource) : ConsoleRepository {

    override suspend fun list(): List<Console> = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "SELECT id, name, manufacturer, release_year, description FROM consoles ORDER BY id",
            ).use { ps ->
                ps.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) add(rs.toConsole())
                    }
                }
            }
        }
    }

    override suspend fun getById(id: Long): Console? = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "SELECT id, name, manufacturer, release_year, description FROM consoles WHERE id = ?",
            ).use { ps ->
                ps.setLong(1, id)
                ps.executeQuery().use { rs ->
                    if (rs.next()) rs.toConsole() else null
                }
            }
        }
    }

    override suspend fun create(new: NewConsole): Console = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                """
                INSERT INTO consoles (name, manufacturer, release_year, description)
                VALUES (?, ?, ?, ?)
                RETURNING id, name, manufacturer, release_year, description
                """.trimIndent(),
            ).use { ps ->
                ps.setString(1, new.name)
                ps.setString(2, new.manufacturer)
                ps.setInt(3, new.releaseYear)
                if (new.description != null) ps.setString(4, new.description) else ps.setNull(4, java.sql.Types.VARCHAR)
                ps.executeQuery().use { rs ->
                    require(rs.next()) { "insert did not return row" }
                    rs.toConsole()
                }
            }
        }
    }

    override suspend fun update(id: Long, new: NewConsole): Console? = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                """
                UPDATE consoles
                SET name = ?, manufacturer = ?, release_year = ?, description = ?
                WHERE id = ?
                RETURNING id, name, manufacturer, release_year, description
                """.trimIndent(),
            ).use { ps ->
                ps.setString(1, new.name)
                ps.setString(2, new.manufacturer)
                ps.setInt(3, new.releaseYear)
                if (new.description != null) ps.setString(4, new.description) else ps.setNull(4, java.sql.Types.VARCHAR)
                ps.setLong(4, id)
                ps.executeQuery().use { rs ->
                    if (rs.next()) rs.toConsole() else null
                }
            }
        }
    }

    override suspend fun delete(id: Long): Boolean = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("DELETE FROM consoles WHERE id = ?").use { ps ->
                ps.setLong(1, id)
                ps.executeUpdate() > 0
            }
        }
    }

    private fun ResultSet.toConsole(): Console = Console(
        id = getLong("id"),
        name = getString("name"),
        manufacturer = getString("manufacturer"),
        releaseYear = getInt("release_year"),
        description = getString("description"),
    )
}
