package io.jadu.sdui

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual val baseUrl: String = "http://localhost:$SERVER_PORT"
