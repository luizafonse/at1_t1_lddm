package com.example.at1_t1_lddm.model

import kotlinx.serialization.Serializable

@Serializable
data class Game(
    val id: Long = 0,
    val consoleId: Long,
    val title: String,
    val genre: String,
    val releaseYear: Int,
    val description: String? = null,
)

@Serializable
data class NewGame(
    val consoleId: Long,
    val title: String,
    val genre: String,
    val releaseYear: Int,
    val description: String? = null,
)
