package com.example.at1_t1_lddm

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform