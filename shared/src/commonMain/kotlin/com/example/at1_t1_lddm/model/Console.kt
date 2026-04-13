package com.example.at1_t1_lddm.model

import kotlinx.serialization.Serializable

@Serializable
data class Console(
    val id: Long = 0,
    val name: String,
    val manufacturer: String,
    val releaseYear: Int,
    val description: String? = null,
)

@Serializable
data class NewConsole(
    val name: String,
    val manufacturer: String,
    val releaseYear: Int,
    val description: String? = null,
)