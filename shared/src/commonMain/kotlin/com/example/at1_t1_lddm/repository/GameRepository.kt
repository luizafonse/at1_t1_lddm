package com.example.at1_t1_lddm.repository

import com.example.at1_t1_lddm.model.Game
import com.example.at1_t1_lddm.model.NewGame

interface GameRepository {
    suspend fun list(): List<Game>
    suspend fun getById(id: Long): Game?
    suspend fun create(new: NewGame): Game
    suspend fun update(id: Long, new: NewGame): Game?
    suspend fun delete(id: Long): Boolean
}
