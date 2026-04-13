package com.example.at1_t1_lddm.config

import java.io.File
import java.nio.file.Paths

object Env {
    private val fromFile = mutableMapOf<String, String>()

    fun loadFromProjectRoot() {
        fromFile.clear()
        val roots = listOf(
            Paths.get("").toAbsolutePath().toString(),
            File(System.getProperty("user.dir", ".")).absolutePath,
        ).distinct()
        for (root in roots) {
            val f = File(root, ".env")
            if (!f.isFile) continue
            f.readLines().forEach { line ->
                val t = line.trim()
                if (t.isEmpty() || t.startsWith("#")) return@forEach
                val i = t.indexOf('=')
                if (i <= 0) return@forEach
                val k = t.substring(0, i).trim()
                var v = t.substring(i + 1).trim()
                if ((v.startsWith('"') && v.endsWith('"')) || (v.startsWith('\'') && v.endsWith('\''))) {
                    v = v.substring(1, v.length - 1)
                }
                fromFile[k] = v
            }
            break
        }
    }

    operator fun get(key: String): String? = System.getenv(key) ?: fromFile[key]
}
