package io.jadu.sdui

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*

class HomeRepository {
    private val client = HttpClient()

    suspend fun getHomeJson(): String {
        return client.get("$baseUrl/home").bodyAsText()
    }
}
