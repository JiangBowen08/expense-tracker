package com.nuist.expense.persistence

import com.nuist.expense.error.PersistenceException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.exists

/**
 * Reads and writes the JSON data file.
 *
 * Writes are atomic: data is first written to a temporary sibling file and
 * then moved over the real file, so a crash cannot leave a half-written data
 * file. All low-level IO errors are translated into a [PersistenceException].
 */
class JsonStore(private val path: Path) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Loads the data file, returning an empty file model when it does not
     * exist yet.
     */
    fun load(): DataFile {
        if (!path.exists()) return DataFile(nextId = 1, expenses = emptyList())
        val text = try {
            Files.readString(path)
        } catch (e: IOException) {
            throw PersistenceException("cannot read data file at $path", e)
        }
        if (text.isBlank()) return DataFile(nextId = 1, expenses = emptyList())
        return try {
            json.decodeFromString(DataFile.serializer(), text)
        } catch (e: SerializationException) {
            throw PersistenceException(
                "data file at $path is corrupted: ${e.message ?: "invalid JSON"}",
                e,
            )
        }
    }

    /** Atomically persists the given data file. */
    fun save(dataFile: DataFile) {
        val parent = path.parent
        try {
            Files.createDirectories(parent)
            val temp = Files.createTempFile(parent, "expense-", ".tmp")
            Files.writeString(temp, json.encodeToString(DataFile.serializer(), dataFile))
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (e: IOException) {
            throw PersistenceException("cannot write data file at $path", e)
        }
    }
}
