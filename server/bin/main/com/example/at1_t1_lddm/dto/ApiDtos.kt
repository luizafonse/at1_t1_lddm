package com.example.at1_t1_lddm.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorDto(val error: String)

@Serializable
data class HealthResponse(val status: String)
