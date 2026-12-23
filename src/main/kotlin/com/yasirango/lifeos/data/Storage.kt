package com.yasirango.lifeos.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

object Storage {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val dir = File(System.getProperty("user.home"), ".lifeos").apply { mkdirs() }
    private val dataFile = File(dir, "data.json")
    private val snapsDir = File(dir, "snaps").apply { mkdirs() }

    fun load(): LifeOSState {
        return try {
            if (dataFile.exists()) {
                json.decodeFromString<LifeOSState>(dataFile.readText())
            } else {
                LifeOSState().also { save(it) }
            }
        } catch (_: Exception) {
            LifeOSState()
        }
    }

    fun save(state: LifeOSState) {
        try {
            dataFile.writeText(json.encodeToString(state))
        } catch (_: Exception) { }
    }

    fun snapshotDaily(state: LifeOSState) {
        val today = LocalDate.now().toString()
        val snapFile = File(snapsDir, "$today.json")
        if (!snapFile.exists()) {
            try {
                snapFile.writeText(json.encodeToString(state))
                val files = snapsDir.listFiles { f -> f.extension == "json" }
                    ?.sortedBy { it.name } ?: emptyList()
                if (files.size > 7) {
                    files.take(files.size - 7).forEach { it.delete() }
                }
            } catch (_: Exception) { }
        }
    }

    fun listSnapshots(): List<Pair<String, LifeOSState>> {
        val files = snapsDir.listFiles { f -> f.extension == "json" }
            ?.sortedByDescending { it.name } ?: return emptyList()
        return files.mapNotNull { file ->
            try {
                file.nameWithoutExtension to json.decodeFromString<LifeOSState>(file.readText())
            } catch (_: Exception) {
                null
            }
        }
    }

    fun exportToFile(state: LifeOSState, target: File) {
        target.writeText(json.encodeToString(state))
    }

    fun importFromFile(source: File): LifeOSState {
        return json.decodeFromString<LifeOSState>(source.readText())
    }
}
