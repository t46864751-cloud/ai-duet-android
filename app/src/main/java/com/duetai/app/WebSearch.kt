package com.duetai.app

import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Поиск в интернете без ключа (Exa MCP, Firecrawl keyless, DuckDuckGo, Wikipedia)
 * и с бесплатным ключом (TinyFish, Exa REST, Tavily, Brave).
 *
 * TinyFish и REST-API Exa/Tavily/Brave без ключа честно отвечают 401 —
 * для них ключ вводится в настройках приложения.
 */
object WebSearch {

    private const val UA =
        "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36"

    private data class HttpResult(val code: Int, val body: String, val sessionId: String? = null)

    private fun http(
        method: String,
        urlStr: String,
        headers: Map<String, String> = emptyMap(),
        jsonBody: String? = null,
        connectTimeout: Int = 15_000,
        readTimeout: Int = 35_000
    ): HttpResult {
        val conn = URL(urlStr).openConnection() as HttpURLConnection
        conn.connectTimeout = connectTimeout
        conn.readTimeout = readTimeout
        conn.instanceFollowRedirects = true
        conn.requestMethod = method
        conn.setRequestProperty("User-Agent", UA)
        conn.setRequestProperty("Accept-Language", "ru-RU,ru;q=0.9,en;q=0.8")
        for ((k, v) in headers) conn.setRequestProperty(k, v)
        if (jsonBody != null) {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
        }
        val code = conn.responseCode
        val sessionId = conn.getHeaderField("Mcp-Session-Id") ?: conn.getHeaderField("mcp-session-id")
        val stream = if (code in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
        val body = try {
            BufferedReader(InputStreamReader(stream, "UTF-8")).readText()
        } catch (_: Exception) { "" }
        conn.disconnect()
        return HttpResult(code, body, sessionId)
    }

    private fun clean(s: String): String {
        val noTags = s.replace(Regex("<[^>]+>"), " ")
        val decoded = try { Html.fromHtml(noTags, Html.FROM_HTML_MODE_LEGACY).toString() }
        catch (_: Exception) { noTags }
        return decoded.replace(Regex("\\s+"), " ").trim()
    }

    // ---------- DuckDuckGo (без ключа) ----------
    private fun ddgResults(html: String, limit: Int): List<SearchHit> {
        val out = mutableListOf<SearchHit>()
        val linkRe = Regex(
            """<a[^>]*?(?:class="[^"]*(?:result-link|result__a)[^"]*"[^>]*?href="([^"]+)"|href="([^"]+)"[^>]*?class="[^"]*(?:result-link|result__a)[^"]*")[^>]*>(.*?)</a>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val snipRe = Regex(
            """class="[^"]*(?:result-snippet|result__snippet)[^"]*"[^>]*>(.*?)</(?:td|a|span)>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val snippets = snipRe.findAll(html).map { clean(it.groupValues[1]) }.toList()
        val matches = linkRe.findAll(html).toList()
        for ((idx, m) in matches.withIndex()) {
            var href = m.groupValues[1].ifBlank { m.groupValues[2] }
            val title = clean(m.groupValues[3])
            if (href.startsWith("//")) href = "https:$href"
            if (href.contains("uddg=")) {
                try {
                    val enc = href.substringAfter("uddg=").substringBefore("&")
                    href = URLDecoder.decode(enc, "UTF-8")
                } catch (_: Exception) { }
            }
            if (!href.startsWith("http") || title.isBlank()) continue
            out += SearchHit(title, snippets.getOrElse(idx) { "" }, href, "DuckDuckGo")
            if (out.size >= limit) break
        }
        return out
    }

    private fun ddgSearch(query: String, limit: Int): List<SearchHit> {
        val enc = URLEncoder.encode(query, "UTF-8")
        var results = emptyList<SearchHit>()
        try {
            val r = http("GET", "https://lite.duckduckgo.com/lite/?q=$enc")
            if (r.code in 200..299 && r.body.isNotBlank()) results = ddgResults(r.body, limit)
        } catch (_: Exception) { }
        if (results.size < 2) {
            try {
                val r = http("GET", "https://html.duckduckgo.com/html/?q=$enc")
                if (r.code in 200..299 && r.body.isNotBlank()) {
                    val r2 = ddgResults(r.body, limit)
                    if (r2.size > results.size) results = r2
                }
            } catch (_: Exception) { }
        }
        return results
    }

    // ---------- Wikipedia (без ключа) ----------
    private fun wikiResults(query: String, limit: Int): List<SearchHit> {
        return try {
            val s = URLEncoder.encode(query, "UTF-8")
            val r = http(
                "GET",
                "https://ru.wikipedia.org/w/api.php?action=query&list=search&srsearch=$s&srlimit=$limit&format=json"
            )
            if (r.code !in 200..299 || r.body.isBlank()) return emptyList()
            val search = JSONObject(r.body).optJSONObject("query")?.optJSONArray("search") ?: return emptyList()
            val out = mutableListOf<SearchHit>()
            for (i in 0 until search.length()) {
                val o = search.optJSONObject(i) ?: continue
                val title = o.optString("title")
                val snip = clean(o.optString("snippet"))
                val u = "https://ru.wikipedia.org/wiki/" + URLEncoder.encode(title.replace(" ", "_"), "UTF-8")
                if (title.isNotBlank()) out += SearchHit(title, snip, u, "Wikipedia")
            }
            out
        } catch (_: Exception) { emptyList() }
    }

    // ---------- Firecrawl keyless (/v2/search без ключа) ----------
    private fun firecrawlSearch(query: String, limit: Int, apiKey: String): List<SearchHit> {
        return try {
            val headers = mutableMapOf("Accept" to "application/json")
            if (apiKey.isNotBlank()) headers["Authorization"] = "Bearer ${apiKey.trim()}"
            val body = JSONObject().put("query", query).put("limit", limit).toString()
            val r = http("POST", "https://api.firecrawl.dev/v2/search", headers, body)
            if (r.code !in 200..299) return emptyList()
            val web = JSONObject(r.body).optJSONObject("data")?.optJSONArray("web") ?: return emptyList()
            val out = mutableListOf<SearchHit>()
            for (i in 0 until web.length()) {
                val o = web.optJSONObject(i) ?: continue
                val title = o.optString("title").trim()
                val url = o.optString("url").trim()
                if (title.isBlank() || !url.startsWith("http")) continue
                out += SearchHit(title, o.optString("description").trim(), url, "Firecrawl")
            }
            out
        } catch (_: Exception) { emptyList() }
    }

    // ---------- Exa MCP (без ключа, официальный https://mcp.exa.ai/mcp) ----------
    private fun parseSseJson(body: String): JSONObject? {
        // ответ streamable-http MCP приходит как SSE: строки data: {...}
        var last: JSONObject? = null
        for (line in body.lineSequence()) {
            val t = line.trim()
            if (t.startsWith("data:")) {
                try { last = JSONObject(t.removePrefix("data:").trim()) } catch (_: Exception) { }
            }
        }
        if (last != null) return last
        return try { JSONObject(body) } catch (_: Exception) { null }
    }

    private fun parseExaMcpText(text: String, limit: Int): List<SearchHit> {
        val out = mutableListOf<SearchHit>()
        var title = ""
        var url = ""
        val highlights = StringBuilder()
        fun flush() {
            if (title.isNotBlank() && url.startsWith("http")) {
                out += SearchHit(
                    title.trim(),
                    highlights.toString().replace(Regex("\\s+"), " ").trim().take(420),
                    url.trim(),
                    "Exa MCP"
                )
            }
            title = ""; url = ""; highlights.clear()
        }
        var inHighlights = false
        for (raw in text.lineSequence()) {
            val line = raw.trimEnd()
            when {
                line.startsWith("Title:") -> { flush(); title = line.removePrefix("Title:").trim(); inHighlights = false }
                line.startsWith("URL:") -> { url = line.removePrefix("URL:").trim(); inHighlights = false }
                line.startsWith("Highlights:") -> { inHighlights = true; highlights.append(line.removePrefix("Highlights:").trim()).append(" ") }
                line.startsWith("Published:") || line.startsWith("Author:") || line == "---" -> inHighlights = false
                inHighlights -> highlights.append(line.trim()).append(" ")
            }
        }
        flush()
        if (out.isEmpty()) {
            // запасной вариант: просто выдираем URL-ы
            val urlRe = Regex("""https?://[^\s"')\]]+""")
            for (m in urlRe.findAll(text)) {
                val u = m.value.trimEnd(',', '.')
                out += SearchHit(u, "", u, "Exa MCP")
                if (out.size >= limit) break
            }
            return out
        }
        return out.take(limit)
    }

    private fun exaMcpSearch(query: String, limit: Int, apiKey: String): List<SearchHit> {
        return try {
            val baseHeaders = mutableMapOf(
                "Accept" to "application/json, text/event-stream"
            )
            if (apiKey.isNotBlank()) {
                baseHeaders["x-api-key"] = apiKey.trim()
                baseHeaders["Authorization"] = "Bearer ${apiKey.trim()}"
            }
            fun rpc(method: String, id: Int?, params: JSONObject?, sessionId: String?): HttpResult {
                val headers = HashMap(baseHeaders)
                if (!sessionId.isNullOrBlank()) headers["Mcp-Session-Id"] = sessionId
                val req = JSONObject().put("jsonrpc", "2.0").put("method", method)
                if (id != null) req.put("id", id)
                if (params != null) req.put("params", params)
                return http("POST", "https://mcp.exa.ai/mcp", headers, req.toString(), readTimeout = 60_000)
            }

            // 1) initialize -> сессия в заголовке Mcp-Session-Id
            val initParams = JSONObject()
                .put("protocolVersion", "2025-03-26")
                .put("capabilities", JSONObject())
                .put("clientInfo", JSONObject().put("name", "AIDuet").put("version", "1.0"))
            val init = rpc("initialize", 1, initParams, null)
            if (init.code !in 200..299) return emptyList()
            val sid = init.sessionId ?: return emptyList()

            // 2) notifications/initialized (без id)
            try { rpc("notifications/initialized", null, null, sid) } catch (_: Exception) { }

            // 3) tools/call web_search_exa
            val callParams = JSONObject()
                .put("name", "web_search_exa")
                .put(
                    "arguments",
                    JSONObject().put("query", query).put("numResults", limit)
                )
            val call = rpc("tools/call", 2, callParams, sid)
            if (call.code !in 200..299) return emptyList()
            val root = parseSseJson(call.body) ?: return emptyList()
            val content: JSONArray = root.optJSONObject("result")?.optJSONArray("content") ?: return emptyList()
            val sb = StringBuilder()
            for (i in 0 until content.length()) {
                val o = content.optJSONObject(i) ?: continue
                if (o.optString("type") == "text") sb.append(o.optString("text")).append("\n")
            }
            parseExaMcpText(sb.toString(), limit)
        } catch (_: Exception) { emptyList() }
    }

    // ---------- TinyFish (нужен бесплатный X-API-Key) ----------
    private fun tinyfishSearch(query: String, limit: Int, apiKey: String): List<SearchHit> {
        if (apiKey.isBlank()) return emptyList()
        return try {
            val enc = URLEncoder.encode(query, "UTF-8")
            val isRu = query.any { it in 'а'..'я' || it in 'А'..'Я' }
            val lang = if (isRu) "ru" else "en"
            val loc = if (isRu) "RU" else "US"
            val url = "https://api.search.tinyfish.ai?query=$enc&language=$lang&location=$loc&page=0"
            val r = http(
                "GET", url,
                mapOf("X-API-Key" to apiKey.trim(), "Accept" to "application/json")
            )
            if (r.code !in 200..299) return emptyList()
            val arr = JSONObject(r.body).optJSONArray("results") ?: return emptyList()
            val out = mutableListOf<SearchHit>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title").trim()
                val u = o.optString("url").trim()
                if (title.isBlank() || !u.startsWith("http")) continue
                out += SearchHit(title, o.optString("snippet").trim(), u, "TinyFish")
                if (out.size >= limit) break
            }
            out
        } catch (_: Exception) { emptyList() }
    }

    // ---------- Exa REST API (нужен ключ) ----------
    private fun exaApiSearch(query: String, limit: Int, apiKey: String): List<SearchHit> {
        if (apiKey.isBlank()) return emptyList()
        return try {
            val body = JSONObject()
                .put("query", query)
                .put("numResults", limit)
                .put("type", "auto")
                .put("contents", JSONObject().put("text", JSONObject().put("maxCharacters", 1500)))
                .toString()
            val r = http(
                "POST", "https://api.exa.ai/search",
                mapOf("x-api-key" to apiKey.trim(), "Accept" to "application/json"), body
            )
            if (r.code !in 200..299) return emptyList()
            val arr = JSONObject(r.body).optJSONArray("results") ?: return emptyList()
            val out = mutableListOf<SearchHit>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title").trim()
                val u = o.optString("url").trim()
                if (title.isBlank() || !u.startsWith("http")) continue
                val highlights = o.optJSONArray("highlights")
                val hl = if (highlights != null && highlights.length() > 0)
                    highlights.optString(0) else ""
                val snippet = o.optString("text").ifBlank { hl }.replace(Regex("\\s+"), " ").trim().take(420)
                out += SearchHit(title, snippet, u, "Exa API")
            }
            out
        } catch (_: Exception) { emptyList() }
    }

    // ---------- Tavily (нужен бесплатный ключ) ----------
    private fun tavilySearch(query: String, limit: Int, apiKey: String): List<SearchHit> {
        if (apiKey.isBlank()) return emptyList()
        return try {
            val body = JSONObject()
                .put("api_key", apiKey.trim())
                .put("query", query)
                .put("max_results", limit)
                .put("search_depth", "basic")
                .put("include_answer", false)
                .toString()
            val r = http(
                "POST", "https://api.tavily.com/search",
                mapOf("Accept" to "application/json"), body
            )
            if (r.code !in 200..299) return emptyList()
            val arr = JSONObject(r.body).optJSONArray("results") ?: return emptyList()
            val out = mutableListOf<SearchHit>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title").trim()
                val u = o.optString("url").trim()
                if (title.isBlank() || !u.startsWith("http")) continue
                out += SearchHit(title, o.optString("content").trim().take(420), u, "Tavily")
            }
            out
        } catch (_: Exception) { emptyList() }
    }

    // ---------- Brave (нужен ключ) ----------
    private fun braveSearch(query: String, limit: Int, apiKey: String): List<SearchHit> {
        if (apiKey.isBlank()) return emptyList()
        return try {
            val enc = URLEncoder.encode(query, "UTF-8")
            val r = http(
                "GET",
                "https://api.search.brave.com/res/v1/web/search?q=$enc&count=$limit",
                mapOf(
                    "X-Subscription-Token" to apiKey.trim(),
                    "Accept" to "application/json"
                )
            )
            if (r.code !in 200..299) return emptyList()
            val arr = JSONObject(r.body).optJSONObject("web")?.optJSONArray("results") ?: return emptyList()
            val out = mutableListOf<SearchHit>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title").trim()
                val u = o.optString("url").trim()
                if (title.isBlank() || !u.startsWith("http")) continue
                out += SearchHit(title, clean(o.optString("description")), u, "Brave")
            }
            out
        } catch (_: Exception) { emptyList() }
    }

    // ---------- публичный вход ----------
    suspend fun search(
        query: String,
        limit: Int = 4,
        provider: String = "auto",
        apiKey: String = ""
    ): List<SearchHit> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.isBlank()) return@withContext emptyList()
        val key = apiKey.trim()
        val results: List<SearchHit> = when (provider) {
            "exa_mcp" -> exaMcpSearch(q, limit, key)
            "firecrawl" -> firecrawlSearch(q, limit, key)
            "duckduckgo" -> ddgSearch(q, limit)
            "wikipedia" -> wikiResults(q, limit)
            "tinyfish" -> tinyfishSearch(q, limit, key)
            "exa_api" -> exaApiSearch(q, limit, key)
            "tavily" -> tavilySearch(q, limit, key)
            "brave" -> braveSearch(q, limit, key)
            else -> {
                // авто: полная цепочка без ключа
                var r = firecrawlSearch(q, limit, key)
                if (r.isEmpty()) r = exaMcpSearch(q, limit, key)
                if (r.isEmpty()) r = ddgSearch(q, limit)
                if (r.isEmpty()) r = wikiResults(q, limit)
                r
            }
        }
        // дедупликация по URL
        val seen = HashSet<String>()
        results.filter { seen.add(it.url) }.take(limit)
    }

    fun asContext(hits: List<SearchHit>): String {
        if (hits.isEmpty()) return ""
        val sb = StringBuilder()
        val src = hits.firstOrNull()?.source?.takeIf { it.isNotBlank() }
        sb.append("СВЕЖИЕ ДАННЫЕ ИЗ ИНТЕРНЕТА")
        if (src != null) sb.append(" (поиск: $src)")
        sb.append(" — используй как факты, в споре ссылайся кратко:\n")
        hits.forEachIndexed { i, h ->
            sb.append("${i + 1}. ${h.title} — ${h.snippet}\nИсточник: ${h.url}\n")
        }
        return sb.toString().trim()
    }
}
