package com.trishula.webhook

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

private fun hmacSha256Hex(secret: String, payload: ByteArray): String {
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
    return mac.doFinal(payload).joinToString("") { "%02x".format(it) }
}

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    val secret = System.getenv("WEBHOOK_SECRET") ?: "trishula-dev-secret"

    embeddedServer(CIO, port = port, host = "0.0.0.0") {
        routing {
            get("/health") {
                call.respondText("""{"status":"ok","service":"trishula-ktor-webhook-relay"}""", ContentType.Application.Json)
            }
            post("/webhook") {
                val sigHeader = call.request.header("X-Hub-Signature-256") ?: ""
                val body = call.receive<ByteArray>()
                val expected = "sha256=" + hmacSha256Hex(secret, body)
                val valid = MessageDigest.isEqual(sigHeader.toByteArray(), expected.toByteArray())
                if (!valid) {
                    call.respondText("""{"verified":false,"error":"Invalid HMAC signature"}""", ContentType.Application.Json, HttpStatusCode.Unauthorized)
                    return@post
                }
                call.respondText("""{"verified":true,"bytes":${body.size}}""", ContentType.Application.Json, HttpStatusCode.OK)
            }
        }
    }.start(wait = true)
}
