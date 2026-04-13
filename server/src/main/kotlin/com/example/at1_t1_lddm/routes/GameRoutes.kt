package com.example.at1_t1_lddm.routes

import com.example.at1_t1_lddm.dto.ErrorDto
import com.example.at1_t1_lddm.model.NewGame
import com.example.at1_t1_lddm.repository.GameRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.registerGameRoutes(gameRepository: GameRepository) {
    route("/api/games") {
        get {
            call.respond(gameRepository.list())
        }
        post {
            val body = call.receive<NewGame>()
            val created = gameRepository.create(body)
            call.respond(HttpStatusCode.Created, created)
        }
        put("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorDto("invalid id"))
            val body = call.receive<NewGame>()
            val updated = gameRepository.update(id, body)
                ?: return@put call.respond(HttpStatusCode.NotFound, ErrorDto("game not found"))
            call.respond(updated)
        }
        delete("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorDto("invalid id"))
            if (gameRepository.delete(id)) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respond(HttpStatusCode.NotFound, ErrorDto("game not found"))
            }
        }
    }
}
