package com.global

import com.wiseSaying.entity.WiseSaying
import java.io.File

class FileUtil(private val dirPath: String = "db/wiseSaying") {
    private val lastIdFile = File("$dirPath/lastId.txt")

    init {
        File(dirPath).mkdirs()
    }

    fun saveLastId(id: Int) {
        lastIdFile.writeText(id.toString())
    }

    fun loadLastId(): Int =
        lastIdFile.takeIf { it.exists() }?.readText()?.trim()?.toIntOrNull() ?: 0

    fun saveWiseSaying(wiseSaying: WiseSaying) {
        val json = """
        {
          "id": ${wiseSaying.id},
          "content": "${wiseSaying.content}",
          "author": "${wiseSaying.author}"
        }
        """.trimIndent()
        File("$dirPath/${wiseSaying.id}.json").writeText(json)
    }

    fun loadWiseSaying(): List<WiseSaying> =
        File(dirPath).listFiles { _, name -> name.endsWith(".json") }
            ?.map { file ->
                val jsonText = file.readText()
                WiseSaying(
                    id = jsonText.substringAfter("\"id\": ").substringBefore(",").trim().toInt(),
                    content = jsonText.substringAfter("\"content\": \"").substringBefore("\","),
                    author = jsonText.substringAfter("\"author\": \"").substringBefore("\"")
                )
            }
            ?.sortedBy { it.id } ?: emptyList()

    fun deleteWiseSaying(id: Int) {
        File("$dirPath/$id.json").takeIf { it.exists() }?.delete()
    }

    fun buildWiseSaying(wiseSayings: List<WiseSaying>) {
        val jsonElements = wiseSayings.joinToString(",\n") { saying ->
            """
            |  {
            |    "id": ${saying.id},
            |    "content": "${saying.content}",
            |    "author": "${saying.author}"
            |  }
            """.trimMargin()
        }
        File("$dirPath/data.json").writeText("[\n$jsonElements\n]")
    }
}