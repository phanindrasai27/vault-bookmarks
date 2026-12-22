package dev.vaultbookmarks.app.llm

import dev.vaultbookmarks.app.sync.Http
import dev.vaultbookmarks.app.sync.HttpException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** One method the answer needs, so the provider can be swapped and the tests can use a fake. */
interface Llm {
    val label: String
    suspend fun stream(prompt: String, onDelta: (String) -> Unit): String
    suspend fun complete(prompt: String, maxTokens: Int = 220): String
}

/**
 * Groq, on its free tier, with OpenAI-shaped chat completions. Streaming so the answer starts
 * appearing in the time it takes to read a sentence.
 */
class GroqLlm(
    private val http: Http = Http(),
    private val apiKey: String,
    private val model: String = DEFAULT_MODEL,
    private val baseUrl: String = DEFAULT_BASE_URL,
) : Llm {

    override val label: String get() = "groq:$model"

    override suspend fun stream(prompt: String, onDelta: (String) -> Unit): String = withContext(Dispatchers.IO) {
        val builder = StringBuilder()
        http.stream("POST", "$baseUrl/chat/completions", headers(), payload(prompt, maxTokens = 500, stream = true)) { line ->
            if (!line.startsWith("data:")) return@stream
            val data = line.removePrefix("data:").trim()
            if (data.isEmpty() || data == "[DONE]") return@stream
            val delta = runCatching {
                Json.parseToJsonElement(data).jsonObject["choices"]?.jsonArray?.firstOrNull()
                    ?.jsonObject?.get("delta")?.jsonObject?.get("content")?.jsonPrimitive?.contentOrNull
            }.getOrNull()
            if (!delta.isNullOrEmpty()) {
                builder.append(delta)
                onDelta(delta)
            }
        }
        val text = builder.toString()
        if (text.isBlank()) throw HttpException(0, "Groq streamed no text for $model")
        text
    }

    override suspend fun complete(prompt: String, maxTokens: Int): String = withContext(Dispatchers.IO) {
        val response = http.request("POST", "$baseUrl/chat/completions", headers(), payload(prompt, maxTokens, stream = false))
        if (!response.ok) throw HttpException(response.code, "Groq said ${response.code}: " + response.body.take(200))
        val message = Json.parseToJsonElement(response.body).jsonObject["choices"]?.jsonArray?.firstOrNull()
            ?.jsonObject?.get("message")?.jsonObject
        message?.get("content")?.jsonPrimitive?.contentOrNull.orEmpty()
    }

    private fun payload(prompt: String, maxTokens: Int, stream: Boolean): String = buildJsonObject {
        put("model", model)
        put("temperature", 0)
        put("max_tokens", maxTokens)
        put("stream", stream)
        put(
            "messages",
            buildJsonArray {
                add(
                    buildJsonObject {
                        put("role", "user")
                        put("content", prompt)
                    }
                )
            }
        )
    }.toString()

    private fun headers(): Map<String, String> = mapOf(
        "Authorization" to "Bearer $apiKey",
        "Content-Type" to "application/json",
        "Accept" to "application/json",
        "User-Agent" to "vault-bookmarks",
    )

    companion object {
        const val DEFAULT_BASE_URL = "https://api.groq.com/openai/v1"

        /** Checked against Groq's model list on 2026-12-21: it answers directly, with no reasoning prelude. */
        const val DEFAULT_MODEL = "qwen/qwen3.8-27b"
    }
}
