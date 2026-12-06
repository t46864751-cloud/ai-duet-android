package com.duetai.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class ChatResult(val text: String, val streamed: Boolean)

object ApiClient {

    fun normalizeBase(raw: String): String {
        var b = raw.trim().trimEnd('/')
        if (b.endsWith("/chat/completions")) b = b.removeSuffix("/chat/completions")
        if (b.endsWith("/models")) b = b.removeSuffix("/models")
        return b.trimEnd('/')
    }

    private fun open(urlStr: String, key: String, accept: String): HttpURLConnection {
        val conn = URL(urlStr).openConnection() as HttpURLConnection
        conn.connectTimeout = 30_000
        conn.readTimeout = 120_000
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Accept", accept)
        conn.setRequestProperty("User-Agent", "AIDuet-Android/1.0")
        if (key.isNotBlank()) conn.setRequestProperty("Authorization", "Bearer ${key.trim()}")
        return conn
    }

    private fun readError(conn: HttpURLConnection): String {
        return try {
            val stream = conn.errorStream ?: conn.inputStream
            val body = BufferedReader(InputStreamReader(stream, "UTF-8")).readText()
            try {
                val j = JSONObject(body)
                val err = j.optJSONObject("error")
                err?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: j.optString("message").takeIf { it.isNotBlank() }
                    ?: body.take(400)
            } catch (_: Exception) {
                body.take(400).ifBlank { "HTTP ${conn.responseCode}" }
            }
        } catch (e: Exception) {
            "HTTP ${conn.responseCode}: ${e.message}"
        }
    }

    suspend fun fetchModels(cfg: AiConfig): List<String> = withContext(Dispatchers.IO) {
        val base = normalizeBase(cfg.baseUrl)
        require(base.isNotBlank()) { "Не указан Base URL" }
        val conn = open("$base/models", cfg.apiKey, "application/json")
        conn.requestMethod = "GET"
        val code = conn.responseCode
        if (code !in 200..299) throw IllegalStateException("HTTP $code: ${readError(conn)}")
        val body = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8")).readText()
        conn.disconnect()
        val arr: JSONArray = JSONObject(body).optJSONArray("data")
            ?: throw IllegalStateException("Сервер не вернул список моделей")
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val id = arr.optJSONObject(i)?.optString("id")?.trim().orEmpty()
            if (id.isNotBlank()) out += id
        }
        out.sorted()
    }

    /** Проверка соединения одним коротким запросом. */
    suspend fun ping(cfg: AiConfig): String {
        val msgs = listOf(
            "system" to "Отвечай очень коротко.",
            "user" to "Напиши одно слово: работает"
        )
        val r = chat(cfg, msgs, 0.0f, null)
        return r.text.trim().take(120).ifBlank { "OK (пустой ответ)" }
    }

    suspend fun chat(
        cfg: AiConfig,
        messages: List<Pair<String, String>>,
        temperature: Float,
        onDelta: ((String) -> Unit)?
    ): ChatResult = withContext(Dispatchers.IO) {
        val base = normalizeBase(cfg.baseUrl)
        require(base.isNotBlank()) { "Не указан Base URL для ${cfg.name}" }
        require(cfg.model.isNotBlank()) { "Не выбрана модель для ${cfg.name}" }

        // 1) пробуем потоковый ответ (красиво печатается по буквам)
        if (onDelta != null) {
            try {
                val streamed = chatStream(base, cfg, messages, temperature, onDelta)
                if (streamed.isNotBlank()) return@withContext ChatResult(streamed, true)
            } catch (_: Exception) {
                // упадём в обычный запрос ниже
            }
        }
        // 2) обычный запрос
        ChatResult(chatPlain(base, cfg, messages, temperature), false)
    }

    private fun buildBody(cfg: AiConfig, messages: List<Pair<String, String>>, temperature: Float, stream: Boolean): String {
        val arr = JSONArray()
        for ((role, content) in messages) {
            arr.put(JSONObject().put("role", role).put("content", content))
        }
        val body = JSONObject()
            .put("model", cfg.model.trim())
            .put("messages", arr)
            .put("temperature", temperature.toDouble())
            .put("stream", stream)
        return body.toString()
    }

    private fun chatPlain(base: String, cfg: AiConfig, messages: List<Pair<String, String>>, temperature: Float): String {
        val conn = open("$base/chat/completions", cfg.apiKey, "application/json")
        conn.requestMethod = "POST"
        conn.doOutput = true
        val payload = buildBody(cfg, messages, temperature, false).toByteArray(Charsets.UTF_8)
        conn.outputStream.use { it.write(payload) }
        val code = conn.responseCode
        if (code !in 200..299) {
            val err = readError(conn); conn.disconnect()
            throw IllegalStateException("HTTP $code: $err")
        }
        val body = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8")).readText()
        conn.disconnect()
        val root = JSONObject(body)
        val choices = root.optJSONArray("choices")
        if (choices == null || choices.length() == 0) {
            // некоторые провайдеры кладут текст иначе
            return root.optString("content").ifBlank { root.optString("text") }
        }
        val first = choices.getJSONObject(0)
        val msg = first.optJSONObject("message")
        val text = msg?.optString("content")?.trim().orEmpty()
        if (text.isNotBlank()) return text
        return first.optString("text").trim()
    }

    private fun chatStream(
        base: String,
        cfg: AiConfig,
        messages: List<Pair<String, String>>,
        temperature: Float,
        onDelta: (String) -> Unit
    ): String {
        val conn = open("$base/chat/completions", cfg.apiKey, "text/event-stream")
        conn.requestMethod = "POST"
        conn.doOutput = true
        val payload = buildBody(cfg, messages, temperature, true).toByteArray(Charsets.UTF_8)
        conn.outputStream.use { it.write(payload) }
        val code = conn.responseCode
        if (code !in 200..299) {
            val err = readError(conn); conn.disconnect()
            throw IllegalStateException("HTTP $code: $err")
        }
        val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
        val sb = StringBuilder()
        var line: String?
        var lastUi = 0L
        while (reader.readLine().also { line = it } != null) {
            val l = line!!.trim()
            if (!l.startsWith("data:")) continue
            val data = l.removePrefix("data:").trim()
            if (data == "[DONE]" || data.isEmpty()) continue
            try {
                val j = JSONObject(data)
                val choices = j.optJSONArray("choices") ?: continue
                if (choices.length() == 0) continue
                val delta = choices.getJSONObject(0).optJSONObject("delta")
                val piece = delta?.optString("content")
                    ?: choices.getJSONObject(0).optJSONObject("message")?.optString("content")
                    ?: ""
                if (piece.isNotEmpty()) {
                    sb.append(piece)
                    val now = System.currentTimeMillis()
                    if (now - lastUi > 30) { lastUi = now; onDelta(sb.toString()) }
                }
            } catch (_: Exception) { /* пропускаем служебные чанки */ }
        }
        conn.disconnect()
        onDelta(sb.toString())
        return sb.toString().trim()
    }
}
