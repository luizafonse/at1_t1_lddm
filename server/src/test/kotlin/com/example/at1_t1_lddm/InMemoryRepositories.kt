package com.example.at1_t1_lddm

import com.example.at1_t1_lddm.model.MagicCard
import com.example.at1_t1_lddm.model.MagicSet
import com.example.at1_t1_lddm.model.NewMagicCard
import com.example.at1_t1_lddm.model.NewMagicSet
import com.example.at1_t1_lddm.repository.CardRepository
import com.example.at1_t1_lddm.repository.SetRepository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

class InMemorySetRepository : SetRepository {
    private val items = ConcurrentHashMap<Long, MagicSet>()
    private val nextId = AtomicLong(1)

    override suspend fun list(): List<MagicSet> = items.values.sortedBy { it.id }

    override suspend fun getById(id: Long): MagicSet? = items[id]

    override suspend fun create(new: NewMagicSet): MagicSet {
        val id = nextId.getAndIncrement()
        val row = MagicSet(id = id, code = new.code, name = new.name, releaseDate = new.releaseDate)
        items[id] = row
        return row
    }

    override suspend fun update(id: Long, new: NewMagicSet): MagicSet? {
        if (!items.containsKey(id)) return null
        val row = MagicSet(id = id, code = new.code, name = new.name, releaseDate = new.releaseDate)
        items[id] = row
        return row
    }

    override suspend fun delete(id: Long): Boolean = items.remove(id) != null
}

class InMemoryCardRepository : CardRepository {
    private val items = ConcurrentHashMap<Long, MagicCard>()
    private val nextId = AtomicLong(1)

    override suspend fun list(): List<MagicCard> = items.values.sortedBy { it.id }

    override suspend fun getById(id: Long): MagicCard? = items[id]

    override suspend fun create(new: NewMagicCard): MagicCard {
        val id = nextId.getAndIncrement()
        val row = MagicCard(
            id = id,
            setId = new.setId,
            name = new.name,
            manaCost = new.manaCost,
            typeLine = new.typeLine,
            rarity = new.rarity,
            oracleText = new.oracleText,
        )
        items[id] = row
        return row
    }

    override suspend fun update(id: Long, new: NewMagicCard): MagicCard? {
        if (!items.containsKey(id)) return null
        val row = MagicCard(
            id = id,
            setId = new.setId,
            name = new.name,
            manaCost = new.manaCost,
            typeLine = new.typeLine,
            rarity = new.rarity,
            oracleText = new.oracleText,
        )
        items[id] = row
        return row
    }

    override suspend fun delete(id: Long): Boolean = items.remove(id) != null
}
