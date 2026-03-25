package io.jadu.sdui

interface Platform {
    val name: String
}

expect val baseUrl: String