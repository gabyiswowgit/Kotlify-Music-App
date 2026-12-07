package persistence

import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
 * Saves the library to a JSON file and loads it back.
 */
class JsonSerializer(
    val file: File,
) {
    private val mapper =
        JsonMapper
            .builder()
            .addModule(kotlinModule())
            .build()

    fun save(data: LibraryData) {
        file.parentFile?.mkdirs()
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, data)
    }

    fun load(): LibraryData? {
        if (!file.exists()) {
            return null
        }
        return mapper.readValue(file, LibraryData::class.java)
    }
}
