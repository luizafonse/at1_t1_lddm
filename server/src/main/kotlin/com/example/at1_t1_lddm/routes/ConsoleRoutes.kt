package com.example.at1_t1_lddm.routes

import com.example.at1_t1_lddm.dto.ErrorDto
import com.example.at1_t1_lddm.model.NewConsole
import com.example.at1_t1_lddm.repository.ConsoleRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.registerConsoleRoutes(consoleRepository: ConsoleRepository) {
    route("/api/consoles") {
        get {
            call.respond(consoleRepository.list())
        }
        post {
            val body = call.receive<NewConsole>()
            val created = consoleRepository.create(body)
            call.respond(HttpStatusCode.Created, created)
        }
        put("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorDto("invalid id"))
            val body = call.receive<NewConsole>()
            val updated = consoleRepository.update(id, body)
                ?: return@put call.respond(HttpStatusCode.NotFound, ErrorDto("console not found"))
            call.respond(updated)
        }
        delete("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorDto("invalid id"))
            if (consoleRepository.delete(id)) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respond(HttpStatusCode.NotFound, ErrorDto("console not found"))
            }
        }
    }
}
