package com.example.at1_t1_lddm

import com.example.at1_t1_lddm.config.AppConfig
import com.example.at1_t1_lddm.config.DatabaseFactory
import com.example.at1_t1_lddm.config.Env
import com.example.at1_t1_lddm.dto.ErrorDto
import com.example.at1_t1_lddm.dto.HealthResponse
import com.example.at1_t1_lddm.routes.registerConsoleRoutes
import com.example.at1_t1_lddm.routes.registerGameRoutes
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import org.postgresql.util.PSQLException
import kotlin.system.exitProcess

private fun Throwable.isConnectionRefused(): Boolean {
    var t: Throwable? = this
    while (t != null) {
        if (t is java.net.ConnectException) return true
        val m = t.message
        if (m != null && m.contains("refused", ignoreCase = true)) return true
        t = t.cause
    }
    return false
}

fun main() {
    Env.loadFromProjectRoot()
    val dataSource = try {
        DatabaseFactory.createAndMigrate()
    } catch (e: Exception) {
        if (e.isConnectionRefused()) {
            System.err.println(
                """
                Não foi possível conectar ao PostgreSQL (${AppConfig.databaseUrl}).
                Suba o banco na raiz do repositório e tente de novo:
                  docker compose up -d
                Confira usuário/senha/banco em .env (veja .env.example).
                """.trimIndent(),
            )
            exitProcess(1)
        }
        throw e
    }
    val deps = AppDependencies.jdbc(dataSource)
    embeddedServer(Netty, port = AppConfig.serverPort, host = "0.0.0.0", module = { module(deps) })
        .start(wait = true)
}

fun Application.module(deps: AppDependencies) {
    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
    }
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
            },
        )
    }
    install(StatusPages) {
        exception<PSQLException> { call, cause ->
            when (cause.sqlState) {
                "23505" -> call.respond(HttpStatusCode.Conflict, ErrorDto("unique constraint violation"))
                "23503" -> call.respond(HttpStatusCode.BadRequest, ErrorDto("referential integrity violation"))
                else -> {
                    call.application.environment.log.error(cause.message, cause)
                    call.respond(HttpStatusCode.InternalServerError, ErrorDto("database error"))
                }
            }
        }
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorDto(cause.message ?: "bad request"))
        }
        exception<Throwable> { call, cause ->
            call.application.environment.log.error(cause.message, cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorDto("internal error"))
        }
    }
    routing {
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.json")
        get("/") {
            call.respondText("Retro API - Ktor + KMP com /swagger. Consoles and Games.")
        }
        get("/api/health") {
            call.respond(HealthResponse(status = "ok"))
        }
        registerGameRoutes(deps.gameRepository)
        registerConsoleRoutes(deps.consoleRepository)
    }
}
