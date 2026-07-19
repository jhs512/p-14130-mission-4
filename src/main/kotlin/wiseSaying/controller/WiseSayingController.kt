package com.wiseSaying.controller

import com.wiseSaying.service.WiseSayingService

class WiseSayingController(private val wiseSayingService: WiseSayingService) {

    fun write() {
        print("명언 : ")
        val content = readlnOrNull() ?: ""
        print("작가 : ")
        val author = readlnOrNull() ?: ""
        val id = wiseSayingService.save(content, author)
        println("${id}번 명언이 등록되었습니다.")
    }

    fun list(input: String) {
        val queryParams = input.substringAfter("목록?", "")
        val params = queryParams.split("&").associate { param ->
            val parts = param.split("=", limit = 2)
            parts[0] to parts.getOrElse(1) { "" }
        }

        val page = params["page"]?.toIntOrNull() ?: 1
        val keywordType = params["keywordType"]
        val keyword = params["keyword"]

        val (pagedList, totalPages) = wiseSayingService.findAll(page, keywordType, keyword)

        val header = if (keywordType != null && keyword != null) {
            """
            ----------------------
            검색타입 : $keywordType
            검색어 : $keyword
            ----------------------
            번호 / 작가 / 명언
            ----------------------
            """.trimIndent()
        } else {
            """
            번호 / 작가 / 명언
            ----------------------
            """.trimIndent()
        }
        println(header)

        pagedList.forEach {
            println("${it.id} / ${it.author} / ${it.content}")
        }

        val pageNav = (1..totalPages).joinToString(" / ") { i ->
            if (i == page) "[$i]" else "$i"
        }
        println("----------------------")
        println("페이지 : $pageNav")
    }

    fun delete(input: String) {
        val id = parseId(input)
        if (id == null) {
            println("올바른 id를 입력해주세요.")
            return
        }
        val isDeleted = wiseSayingService.delete(id)
        if (isDeleted) {
            println("${id}번 명언이 삭제되었습니다.")
        } else {
            println("${id}번 명언은 존재하지 않습니다.")
        }
    }

    fun modify(input: String) {
        val id = parseId(input)
        if (id == null) {
            println("올바른 id를 입력해주세요.")
            return
        }
        val found = wiseSayingService.findById(id)
        if (found != null) {
            println("명언(기존) : ${found.content}")
            print("명언 : ")
            val newContent = readlnOrNull() ?: ""
            println("작가(기존) : ${found.author}")
            print("작가 : ")
            val newAuthor = readlnOrNull() ?: ""
            wiseSayingService.update(id, newContent, newAuthor)
            println("${id}번 명언이 수정되었습니다.")
        } else {
            println("${id}번 명언은 존재하지 않습니다.")
        }
    }

    fun build() {
        wiseSayingService.build()
        println("data.json 파일의 내용이 갱신되었습니다.")
    }

    private fun parseId(input: String): Int? {
        return input.substringAfter("?id=", "").toIntOrNull()
    }
}