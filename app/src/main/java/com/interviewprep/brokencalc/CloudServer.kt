package com.interviewprep.brokencalc

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// ─────────────────────────────────────────────────────────────────────────────
// THE PRETEND SERVER. NOT PART OF THE EXERCISE, DON'T FIX IT.
//
// Pretend this file runs on another computer: read it like API docs, but the app
// must only talk to it through HTTP. It keeps everything in memory, so restarting
// the app also restarts the server. Watch it with: adb logcat -s CloudServer
//
//   POST auth/login    {"user"}          -> 200 tokens
//   POST auth/refresh  {"refreshToken"}  -> 200 new tokens, or 401
//   GET  account                         -> 200 {"name"}
//   GET  devices                         -> 200 {"devices"}
//   GET  history                         -> 200 {"entries"}
//   POST history       {"entries"}       -> 200 {"saved", "total"}
//
//   - Everything except auth/ needs the header "Authorization: Bearer <access token>".
//     Without a valid one the answer is 401.
//   - An access token works for 30 seconds.
//   - A refresh token works once. The answer has a new access token and a new refresh token.
//   - POST history adds the entries to the ones that are already there. The header
//     "Idempotency-Key" is optional: a key the server has seen before gets the same
//     answer as the first time, and nothing is added.
//   - 503 comes with the header "Retry-After: <seconds>".
// ─────────────────────────────────────────────────────────────────────────────

const val ACCESS_TOKEN_SECONDS = 30
const val SLOW_ANSWER_MS = 5000L
const val BUSY_SECONDS = 2

// what the server is going through right now. picked in the Cloud sync dialog
enum class ServerMode(val label: String) {
    NORMAL("Normal"),
    SLOW_ONCE("Slow once"), // the next answer takes 5 seconds, then back to normal
    BUSY("Busy") // 503 until nobody has sent a request for 2 seconds, then back to normal
}

class ServerRequest(val method: String, val path: String, val headers: Map<String, String>, val body: String)

class ServerResponse(
    val code: Int,
    val body: String,
    val headers: Map<String, String> = emptyMap(),
    val delayMs: Long = 100
)

object CloudServer {
    val mode = MutableStateFlow(ServerMode.NORMAL)

    private val json = Json { ignoreUnknownKeys = true }
    private val accessTokens = HashMap<String, Long>() // token -> when it expires
    private val refreshTokens = HashSet<String>()
    private val entries = ArrayList<String>()
    private val answersByKey = HashMap<String, String>()
    private var tokenCount = 0
    private var lastBusyRequest = 0L

    // one request at a time, like a database transaction. the slow part happens after this returns
    @Synchronized
    fun handle(request: ServerRequest): ServerResponse {
        val response = route(request)
        val who = request.headers["authorization"]?.removePrefix("Bearer ")
        Log.d(
            "CloudServer",
            request.method + " " + request.path +
                (if (who.isNullOrBlank() || request.path.startsWith("/auth/")) "" else " [$who]") +
                " -> " + response.code + " " + response.body
        )
        return response
    }

    private fun route(request: ServerRequest): ServerResponse {
        when (request.method + " " + request.path) {
            "POST /auth/login" -> return newTokens()
            "POST /auth/refresh" -> {
                val token = json.decodeFromString<RefreshRequest>(request.body).refreshToken
                if (!refreshTokens.remove(token)) return error(401, "$token was already used or never existed")
                return newTokens()
            }
        }

        val now = System.currentTimeMillis()
        if (mode.value == ServerMode.BUSY) {
            val quietFor = now - lastBusyRequest
            val firstOne = lastBusyRequest == 0L
            lastBusyRequest = now
            if (firstOne || quietFor < BUSY_SECONDS * 1000) {
                return error(503, "too many requests", mapOf("Retry-After" to BUSY_SECONDS.toString()))
            }
            setMode(ServerMode.NORMAL)
        }

        val token = request.headers["authorization"].orEmpty().removePrefix("Bearer ")
        val expiresAt = accessTokens[token]
        if (expiresAt == null) return error(401, "unknown access token", mapOf("WWW-Authenticate" to "Bearer"))
        if (now >= expiresAt) return error(401, "$token has expired", mapOf("WWW-Authenticate" to "Bearer"))

        val answer = when (request.method + " " + request.path) {
            "GET /account" -> json.encodeToString(AccountResponse("demo"))
            "GET /devices" -> json.encodeToString(DevicesResponse(listOf("This phone", "Old tablet")))
            "GET /history" -> json.encodeToString(HistoryResponse(entries.toList()))
            "POST /history" -> saveHistory(request)
            else -> return error(404, "not found")
        }
        if (mode.value == ServerMode.SLOW_ONCE) {
            setMode(ServerMode.NORMAL)
            return ServerResponse(200, answer, delayMs = SLOW_ANSWER_MS)
        }
        return ServerResponse(200, answer)
    }

    private fun saveHistory(request: ServerRequest): String {
        val key = request.headers["idempotency-key"]
        val oldAnswer = answersByKey[key]
        if (oldAnswer != null) return oldAnswer

        val sent = json.decodeFromString<UploadRequest>(request.body).entries
        entries.addAll(sent)
        val answer = json.encodeToString(UploadResponse(saved = sent.size, total = entries.size))
        if (key != null) answersByKey[key] = answer
        return answer
    }

    private fun newTokens(): ServerResponse {
        tokenCount++
        val access = "access-$tokenCount"
        val refresh = "refresh-$tokenCount"
        accessTokens[access] = System.currentTimeMillis() + ACCESS_TOKEN_SECONDS * 1000
        refreshTokens.add(refresh)
        return ServerResponse(200, json.encodeToString(TokenResponse(access, refresh, ACCESS_TOKEN_SECONDS)), delayMs = 300)
    }

    private fun error(code: Int, message: String, headers: Map<String, String> = emptyMap()): ServerResponse {
        return ServerResponse(code, json.encodeToString(ErrorResponse(message)), headers)
    }

    @Synchronized
    fun setMode(newMode: ServerMode) {
        lastBusyRequest = 0L
        mode.value = newMode
    }
}

@Serializable
data class ErrorResponse(val error: String)
