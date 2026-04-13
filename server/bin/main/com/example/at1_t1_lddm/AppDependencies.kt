package com.example.at1_t1_lddm

import com.example.at1_t1_lddm.repository.ConsoleRepository
import com.example.at1_t1_lddm.repository.GameRepository
import com.example.at1_t1_lddm.repository.JdbcConsoleRepository
import com.example.at1_t1_lddm.repository.JdbcGameRepository
import javax.sql.DataSource

data class AppDependencies(
    val gameRepository: GameRepository,
    val consoleRepository: ConsoleRepository,
) {
    companion object {
        fun jdbc(dataSource: DataSource): AppDependencies =
            AppDependencies(
                gameRepository = JdbcGameRepository(dataSource),
                consoleRepository = JdbcConsoleRepository(dataSource),
            )
    }
}
