package com.example.at1_t1_lddm.repository

import com.example.at1_t1_lddm.model.Console
import com.example.at1_t1_lddm.model.NewConsole

interface ConsoleRepository {
    suspend fun list(): List<Console>
    suspend fun getById(id: Long): Console?
    suspend fun create(new: NewConsole): Console
    suspend fun update(id: Long, new: NewConsole): Console?
    suspend fun delete(id: Long): Boolean
}
