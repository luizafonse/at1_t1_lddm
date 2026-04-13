package com.example.at1_t1_lddm.config

import com.example.at1_t1_lddm.SERVER_PORT

object AppConfig {
    val databaseUrl: String
        get() = Env["DATABASE_URL"] ?: "jdbc:postgresql://localhost:5432/retro_games_db"

    val databaseUser: String
        get() = Env["DATABASE_USER"] ?: "retro_user"

    val databasePassword: String
        get() = Env["DATABASE_PASSWORD"] ?: "retro_pass"

    val serverPort: Int
        get() = Env["PORT"]?.toIntOrNull() ?: SERVER_PORT
}
