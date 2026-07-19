package com.wiseSaying.repository

import com.global.FileUtil
import com.wiseSaying.entity.WiseSaying

class WiseSayingRepository {
    val wiseSayings = mutableListOf<WiseSaying>()
    var count = 0
    private val fileUtil = FileUtil()

    init {
        count = fileUtil.loadLastId()
        wiseSayings.addAll(fileUtil.loadWiseSaying())
    }

    fun save(content: String, author: String): Int {
        ++count
        val newWiseSaying = WiseSaying(count, content, author)
        wiseSayings.add(newWiseSaying)
        fileUtil.saveWiseSaying(newWiseSaying)
        fileUtil.saveLastId(count)

        return count
    }

    fun findAll(): List<WiseSaying> = wiseSayings

    fun findById(id: Int): WiseSaying? = wiseSayings.find { it.id == id }

    fun deleteById(id: Int): Boolean {
        val isRemoved = wiseSayings.removeIf { it.id == id }
        if (isRemoved) {
            fileUtil.deleteWiseSaying(id)
        }
        return isRemoved
    }

    fun update(id: Int, content: String, author: String) {
        val index = wiseSayings.indexOfFirst { it.id == id }
        if (index != -1) {
            val updated = WiseSaying(id, content, author)
            wiseSayings[index] = updated
            fileUtil.saveWiseSaying(updated)
        }
    }

    fun build() = fileUtil.buildWiseSaying(wiseSayings)
}