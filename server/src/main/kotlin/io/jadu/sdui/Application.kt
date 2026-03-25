package io.jadu.sdui

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.*

fun main() {
    embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) { json() }
    routing {
        get("/") {
            call.respondText("Hi")
        }
        get("/home") {
            call.respond(homeScreenJson())
        }
        get("/api/features/{apiKey}") {
            call.respond<JsonObject>(featuresJson())
        }
    }
}

private fun featuresJson(): JsonObject = buildJsonObject {
    put("status", 200)
    put("features", buildJsonObject {
        put("use-new-ui", buildJsonObject {
            put("defaultValue", false)
        })
    })
}

private fun homeScreenJson(): JsonObject = Json.parseToJsonElement(
    """
    {
      "card": {
        "log_id": "home_screen",
        "states": [
          {
            "state_id": 0,
            "div": {
              "type": "container",
              "orientation": "vertical",
              "paddings": { "left": 16, "right": 16, "top": 16, "bottom": 16 },
              "items": [
                {
                  "type": "container",
                  "orientation": "vertical",
                  "background": [{ "type": "solid", "color": "#FFFFFF" }],
                  "border": { "corner_radius": 12 },
                  "margins": { "bottom": 16 },
                  "action": { "log_id": "card_click", "url": "app://action/one" },
                  "items": [
                    {
                      "type": "image",
                      "image_url": "https://picsum.photos/seed/one/400/200",
                      "width": { "type": "match_parent" },
                      "height": { "type": "fixed", "value": 180 },
                      "scale": "fill"
                    },
                    {
                      "type": "text",
                      "text": "Item One",
                      "font_size": 16,
                      "font_weight": "bold",
                      "text_color": "#1A1A1A",
                      "paddings": { "left": 12, "right": 12, "top": 12, "bottom": 12 }
                    }
                  ]
                },
                {
                  "type": "container",
                  "orientation": "vertical",
                  "background": [{ "type": "solid", "color": "#FFFFFF" }],
                  "border": { "corner_radius": 12 },
                  "margins": { "bottom": 16 },
                  "action": { "log_id": "card_click", "url": "app://action/two" },
                  "items": [
                    {
                      "type": "image",
                      "image_url": "https://picsum.photos/seed/two/400/200",
                      "width": { "type": "match_parent" },
                      "height": { "type": "fixed", "value": 180 },
                      "scale": "fill"
                    },
                    {
                      "type": "text",
                      "text": "Item Two",
                      "font_size": 16,
                      "font_weight": "bold",
                      "text_color": "#1A1A1A",
                      "paddings": { "left": 12, "right": 12, "top": 12, "bottom": 12 }
                    }
                  ]
                },
                {
                  "type": "container",
                  "orientation": "vertical",
                  "background": [{ "type": "solid", "color": "#FFFFFF" }],
                  "border": { "corner_radius": 12 },
                  "margins": { "bottom": 16 },
                  "action": { "log_id": "card_click", "url": "app://action/three" },
                  "items": [
                    {
                      "type": "image",
                      "image_url": "https://picsum.photos/seed/three/400/200",
                      "width": { "type": "match_parent" },
                      "height": { "type": "fixed", "value": 180 },
                      "scale": "fill"
                    },
                    {
                      "type": "text",
                      "text": "Item Three",
                      "font_size": 16,
                      "font_weight": "bold",
                      "text_color": "#1A1A1A",
                      "paddings": { "left": 12, "right": 12, "top": 12, "bottom": 12 }
                    }
                  ]
                }
              ]
            }
          }
        ]
      }
    }
    """.trimIndent()
).jsonObject
