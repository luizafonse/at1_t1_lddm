package com.example.at1_t1_lddm.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import javax.sql.DataSource

object DatabaseFactory {

    fun createDataSource(): HikariDataSource {
        val cfg = HikariConfig().apply {
            jdbcUrl = AppConfig.databaseUrl
            username = AppConfig.databaseUser
            password = AppConfig.databasePassword
            maximumPoolSize = 10
            driverClassName = "org.postgresql.Driver"
        }
        return HikariDataSource(cfg)
    }

    fun migrate(dataSource: DataSource) {
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .load()
            .migrate()
    }

    fun createAndMigrate(): HikariDataSource {
        val ds = createDataSource()
        migrate(ds)
        return ds
    }
}
