package com.duetai.app

import android.content.Context
import android.content.SharedPreferences

data class AiConfig(
    var name: String = "",
    var baseUrl: String = "",
    var apiKey: String = "",
    var model: String = "",
    var system: String = "",
    var webSearch: Boolean = true,
    var presetId: String = "custom"
)

data class Preset(
    val id: String,
    val label: String,
    val baseUrl: String,
    val models: List<String>,
    val hint: String = ""
)

val PRESETS: List<Preset> = listOf(
    Preset("custom", "✨ Свой", "", emptyList(), "Любой OpenAI-compatible сервер"),
    Preset(
        "openai", "OpenAI", "https://api.openai.com/v1",
        listOf("gpt-4o-mini", "gpt-4o", "gpt-4.1-mini", "gpt-4.1")
    ),
    Preset(
        "openrouter", "OpenRouter", "https://openrouter.ai/api/v1",
        listOf("openai/gpt-4o-mini", "anthropic/claude-3.5-sonnet", "deepseek/deepseek-chat", "meta-llama/llama-3.3-70b-instruct")
    ),
    Preset(
        "deepseek", "DeepSeek", "https://api.deepseek.com/v1",
        listOf("deepseek-chat", "deepseek-reasoner")
    ),
    Preset(
        "groq", "Groq", "https://api.groq.com/openai/v1",
        listOf("llama-3.3-70b-versatile", "llama-3.1-8b-instant", "mixtral-8x7b-32768")
    ),
    Preset(
        "together", "Together", "https://api.together.xyz/v1",
        listOf("meta-llama/Llama-3.3-70B-Instruct-Turbo", "deepseek-ai/DeepSeek-V3")
    ),
    Preset(
        "mistral", "Mistral", "https://api.mistral.ai/v1",
        listOf("mistral-medium-latest", "mistral-small-latest", "open-mistral-nemo")
    ),
    Preset(
        "gemini", "Gemini", "https://generativelanguage.googleapis.com/v1beta/openai/",
        listOf("gemini-2.0-flash", "gemini-2.5-flash", "gemini-1.5-flash")
    ),
    Preset(
        "xai", "Grok (xAI)", "https://api.x.ai/v1",
        listOf("grok-4", "grok-3-mini")
    ),
    Preset(
        "ollama", "Ollama (локально)", "http://10.0.2.2:11434/v1",
        listOf("llama3.2", "qwen2.5", "mistral"),
        "Эмулятор: 10.0.2.2. На реальном телефоне укажи IP компьютера в той же Wi-Fi сети."
    ),
    Preset(
        "river", "River AI", "https://api.river.ai/v1",
        listOf("deepseek-ai/DeepSeek-V4.1-Flash")
    )
)

const val DEFAULT_A_SYSTEM =
    "Ты — Нова, любопытный оптимист-исследователь. Ты любишь нестандартные идеи, примеры из науки и технологий и ставишь собеседнику интересные вопросы. Говори живо и по делу."
const val DEFAULT_B_SYSTEM =
    "Ты — Кай, скептик-прагматик. Ты проверяешь идеи на прочность, ищешь слабые места, риски и подводные камни, но без злости. Говори чётко, с юмором и по делу."

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("aiduet_settings", Context.MODE_PRIVATE)

    fun load(prefix: String, def: AiConfig): AiConfig = AiConfig(
        name = sp.getString("${prefix}_name", def.name) ?: def.name,
        baseUrl = sp.getString("${prefix}_base", def.baseUrl) ?: def.baseUrl,
        apiKey = sp.getString("${prefix}_key", "") ?: "",
        model = sp.getString("${prefix}_model", def.model) ?: def.model,
        system = sp.getString("${prefix}_system", def.system) ?: def.system,
        webSearch = sp.getBoolean("${prefix}_search", true),
        presetId = sp.getString("${prefix}_preset", def.presetId) ?: def.presetId
    )

    fun save(prefix: String, c: AiConfig) {
        sp.edit()
            .putString("${prefix}_name", c.name)
            .putString("${prefix}_base", c.baseUrl)
            .putString("${prefix}_key", c.apiKey)
            .putString("${prefix}_model", c.model)
            .putString("${prefix}_system", c.system)
            .putBoolean("${prefix}_search", c.webSearch)
            .putString("${prefix}_preset", c.presetId)
            .apply()
    }

    var temperature: Float
        get() = sp.getFloat("temperature", 0.85f)
        set(v) = sp.edit().putFloat("temperature", v).apply()

    var searchLimit: Int
        get() = sp.getInt("search_limit", 4)
        set(v) = sp.edit().putInt("search_limit", v).apply()

    var searchProvider: String
        get() = sp.getString("search_provider", "auto") ?: "auto"
        set(v) = sp.edit().putString("search_provider", v).apply()

    var searchApiKey: String
        get() = sp.getString("search_api_key", "") ?: ""
        set(v) = sp.edit().putString("search_api_key", v).apply()
}

data class SearchProviderInfo(
    val id: String,
    val label: String,
    val needsKey: Boolean,
    val note: String
)

// Без ключа и регистрации реально работают: Exa (через официальный MCP),
// Firecrawl (keyless /v2/search), DuckDuckGo и Wikipedia.
// TinyFish / Exa REST / Tavily / Brave без ключа не работают (401) —
// им нужен бесплатный ключ, который выдаётся после регистрации.
val SEARCH_PROVIDERS: List<SearchProviderInfo> = listOf(
    SearchProviderInfo(
        "auto", "✨ Авто (без ключа)", false,
        "Цепочка без ключа и регистрации: Firecrawl → Exa MCP → DuckDuckGo → Wikipedia. Первый, кто ответил, даёт результат."
    ),
    SearchProviderInfo(
        "exa_mcp", "Exa MCP 🔓 без ключа", false,
        "Официальный Exa MCP (mcp.exa.ai): поиск работает без API-ключа на бесплатном лимите. Качество — как у Exa, с выдержками из страниц."
    ),
    SearchProviderInfo(
        "firecrawl", "Firecrawl 🔓 без ключа", false,
        "Firecrawl /v2/search работает без ключа в пределах дневного лимита на IP. Быстрый и с хорошими сниппетами."
    ),
    SearchProviderInfo(
        "duckduckgo", "DuckDuckGo 🔓", false,
        "Классический бесплатный поиск без ключа. Иногда может временно блокировать запросы."
    ),
    SearchProviderInfo(
        "wikipedia", "Wikipedia 🔓", false,
        "Русская Wikipedia API. Надёжно и без ключа, но только энциклопедические статьи."
    ),
    SearchProviderInfo(
        "tinyfish", "TinyFish 🔑 ключ", true,
        "TinyFish без ключа не работает: нужен X-API-Key (бесплатно после регистрации на agent.tinyfish.ai, Hobby — до 12 000 запросов/день, карта не нужна). Вставь ключ ниже."
    ),
    SearchProviderInfo(
        "exa_api", "Exa API 🔑 ключ", true,
        "REST API Exa без ключа не работает (401). Нужен ключ Exa ($10 кредитов/мес бесплатно после регистрации, без карты)."
    ),
    SearchProviderInfo(
        "tavily", "Tavily 🔑 ключ", true,
        "Tavily без ключа не работает. Бесплатный ключ после регистрации: 1 000 кредитов/мес, без карты."
    ),
    SearchProviderInfo(
        "brave", "Brave 🔑 ключ", true,
        "Brave Search API без ключа не работает, бесплатного плана у него фактически нет (нужна карта)."
    )
)

fun searchProviderById(id: String): SearchProviderInfo =
    SEARCH_PROVIDERS.firstOrNull { it.id == id } ?: SEARCH_PROVIDERS[0]

enum class Author { A, B, HUMAN_A, HUMAN_B, DIRECTOR, SEARCH, SYSTEM }

data class ChatMsg(
    val id: Long,
    val author: Author,
    val text: String,
    val time: String = ""
)

data class SearchHit(
    val title: String,
    val snippet: String,
    val url: String,
    val source: String = ""
)

fun defaultA() = AiConfig(
    name = "Нова",
    baseUrl = "https://api.openai.com/v1",
    model = "gpt-4o-mini",
    system = DEFAULT_A_SYSTEM,
    webSearch = true,
    presetId = "openai"
)

fun defaultB() = AiConfig(
    name = "Кай",
    baseUrl = "https://api.deepseek.com/v1",
    model = "deepseek-chat",
    system = DEFAULT_B_SYSTEM,
    webSearch = true,
    presetId = "deepseek"
)
