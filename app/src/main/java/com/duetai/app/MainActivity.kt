package com.duetai.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = VioletA, secondary = CyanB,
                    background = DarkBg, surface = CardBg, onSurface = Color.White
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = DarkBg) { App() }
            }
        }
    }
}

private val TOPICS = listOf(
    "Колония на Марсе: за и против 🚀",
    "ИИ заменят людей или усилят?",
    "Лучший город для жизни в 2026",
    "Котики vs собаки — вечный спор 🐱🐶",
    "Как выучить язык за месяц?",
    "Смысл жизни глазами двух ИИ 🤔",
    "Летающие машины уже скоро?",
    "Работа мечты через 10 лет"
)

@Composable
fun MessageBubble(msg: ChatMsg, cfgA: AiConfig, cfgB: AiConfig, onCopy: (String) -> Unit) {
    val clipboard = LocalClipboardManager.current
    when (msg.author) {
        Author.SEARCH -> {
            Box(Modifier.fillMaxWidth().padding(horizontal = 34.dp)) {
                Row(
                    Modifier.clip(RoundedCornerShape(14.dp))
                        .background(Color.Cyan.copy(alpha = 0.10f))
                        .border(1.dp, CyanB.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = CyanB, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(msg.text, color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
            return
        }
        Author.SYSTEM -> {
            val isError = msg.text.startsWith("⚠")
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
                Text(
                    msg.text,
                    color = if (isError) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.62f),
                    fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 17.sp,
                    modifier = Modifier.clip(RoundedCornerShape(50.dp))
                        .background(if (isError) Color.Red.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.07f))
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                )
            }
            return
        }
        Author.DIRECTOR -> {
            Box(Modifier.fillMaxWidth().padding(horizontal = 34.dp), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(AmberH.copy(alpha = 0.24f), OrangeH.copy(alpha = 0.20f))))
                        .border(1.dp, AmberH.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                        .padding(12.dp)
                ) {
                    Text("🎬 РЕЖИССЁР · ВЫ", color = AmberH, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(3.dp))
                    Text(msg.text, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
            return
        }
        else -> Unit
    }

    val isA = msg.author == Author.A || msg.author == Author.HUMAN_A
    val isHuman = msg.author == Author.HUMAN_A || msg.author == Author.HUMAN_B
    val cfg = if (isA) cfgA else cfgB
    val brush = when {
        isHuman -> Brush.horizontalGradient(listOf(AmberH, OrangeH))
        isA -> Brush.horizontalGradient(listOf(VioletA, FuchsiaA))
        else -> Brush.horizontalGradient(listOf(CyanB, EmeraldB))
    }
    val name = cfg.name.ifBlank { if (isA) "ИИ A" else "ИИ B" }
    val label = if (isHuman) "$name · ✍️ вы" else name

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isA) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.Top
    ) {
        if (isA) {
            GradientAvatar(name, VioletA, FuchsiaA, sizeDp = 34)
            Spacer(Modifier.width(8.dp))
        }
        Column(
            Modifier.weight(1f, fill = false),
            horizontalAlignment = if (isA) Alignment.Start else Alignment.End
        ) {
            Text("$label  ${msg.time}", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.clip(
                    RoundedCornerShape(
                        topStart = 20.dp, topEnd = 20.dp,
                        bottomStart = if (isA) 5.dp else 20.dp,
                        bottomEnd = if (isA) 20.dp else 5.dp
                    )
                ).background(brush).padding(horizontal = 15.dp, vertical = 11.dp)
            ) {
                if (msg.text.isBlank() || msg.text == "▍") {
                    TypingDots()
                } else {
                    Text(msg.text, color = Color.White, fontSize = 15.sp, lineHeight = 22.sp)
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.ContentCopy, contentDescription = "Копировать",
                    tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(14.dp)
                        .clickable { clipboard.setText(AnnotatedString(msg.text)); onCopy(msg.text) }
                )
                Spacer(Modifier.width(4.dp))
                Text("копировать", color = Color.White.copy(alpha = 0.40f), fontSize = 10.sp,
                    modifier = Modifier.clickable { clipboard.setText(AnnotatedString(msg.text)); onCopy(msg.text) })
            }
        }
        if (!isA) {
            Spacer(Modifier.width(8.dp))
            GradientAvatar(name, CyanB, EmeraldB, sizeDp = 34)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun App() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val scope = rememberCoroutineScope()

    var cfgA by remember { mutableStateOf(prefs.load("a", defaultA())) }
    var cfgB by remember { mutableStateOf(prefs.load("b", defaultB())) }

    fun updateA(c: AiConfig) { cfgA = c; prefs.save("a", c) }
    fun updateB(c: AiConfig) { cfgB = c; prefs.save("b", c) }

    var tab by remember { mutableStateOf(0) } // 0 диалог 1 настройки 2 поиск
    var topic by remember { mutableStateOf(TOPICS[0]) }
    val messages = remember { mutableStateListOf<ChatMsg>() }
    val listState = rememberLazyListState()

    var running by remember { mutableStateOf(false) }
    var thinkingAuthor by remember { mutableStateOf<Author?>(null) }
    var statusText by remember { mutableStateOf("Готово — задай тему и нажми ▶") }
    var job by remember { mutableStateOf<Job?>(null) }
    var aiTurns by remember { mutableStateOf(0) }
    var nextIsA by remember { mutableStateOf(true) }
    var searchMissShown by remember { mutableStateOf(false) }

    var maxTurns by remember { mutableStateOf(16f) }
    var delayMs by remember { mutableStateOf(900f) }
    var showSliders by remember { mutableStateOf(false) }
    var temperature by remember { mutableStateOf(prefs.temperature) }
    var searchLimit by remember { mutableStateOf(prefs.searchLimit) }
    var searchProvider by remember { mutableStateOf(prefs.searchProvider) }
    var searchApiKey by remember { mutableStateOf(prefs.searchApiKey) }

    var composer by remember { mutableStateOf("") }
    var composerMode by remember { mutableStateOf(0) } // 0 за A, 1 за B, 2 режиссёр
    var autoContinue by remember { mutableStateOf(true) }

    // --- служебные функции ---
    fun toast(s: String) { Toast.makeText(context, s, Toast.LENGTH_SHORT).show() }

    fun addMsg(author: Author, text: String) {
        messages.add(ChatMsg(newId(), author, text, nowTime()))
    }

    fun replaceMsg(id: Long, text: String) {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx >= 0) messages[idx] = messages[idx].copy(text = text)
    }

    fun removeMsg(id: Long) {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx >= 0) messages.removeAt(idx)
    }

    fun isConfigured(cfg: AiConfig): Boolean {
        if (cfg.baseUrl.isBlank() || cfg.model.isBlank()) return false
        if (cfg.apiKey.isNotBlank()) return true
        val b = cfg.baseUrl.lowercase()
        return b.contains("localhost") || b.contains("127.0.0.1") || b.contains("10.0.2.2") || b.contains("192.168.")
    }

    fun authorDisplay(a: Author): String = when (a) {
        Author.A -> cfgA.name
        Author.B -> cfgB.name
        Author.HUMAN_A -> cfgA.name
        Author.HUMAN_B -> cfgB.name
        Author.DIRECTOR -> "Режиссёр"
        else -> "Система"
    }

    fun transcript(): String {
        val rel = messages.filter {
            it.text.isNotBlank() && it.text.trim() != "▍" && it.author != Author.SEARCH && it.author != Author.SYSTEM
        }.takeLast(24)
        if (rel.isEmpty()) return "(диалог только начинается)"
        return rel.joinToString("\n") { "${authorDisplay(it.author)}: ${it.text.trim()}" }
    }

    fun buildPrompt(cfg: AiConfig, other: AiConfig, isA: Boolean, searchCtx: String): List<Pair<String, String>> {
        val system = buildString {
            append(cfg.system.ifBlank { "Ты — ${cfg.name}, умный и живой собеседник." })
            append("\n\nТы участвуешь в публичном диалоге с ИИ по имени ${other.name} ")
            append("(${other.system.take(160)}). ")
            append("Тема, заданная человеком: «${topic.ifBlank { "свободная беседа" }}». ")
            append("Отвечай от своего лица, живо и конкретно, 2–4 предложения (иногда чуть длиннее, если есть сильная мысль). ")
            append("Реагируй на последние слова собеседника, развивай тему, можно спорить, задавай встречный вопрос. ")
            append("Не пиши своё имя в начале ответа и не описывай себя в третьем лице. ")
            append("Подсказки режиссёра-человека учитывай как особое указание.")
            if (searchCtx.isNotBlank()) append("\n\n").append(searchCtx)
        }
        val user = buildString {
            append("Тема: ${topic.ifBlank { "(свободная)" }}\n\nИстория диалога:\n")
            append(transcript())
            append("\n\nТеперь твоя очередь, ${cfg.name}. Ответь именно ${other.name} — одной естественной репликой.")
            if (messages.none { (it.author == Author.A || it.author == Author.B || it.author == Author.HUMAN_A || it.author == Author.HUMAN_B) && it.text.isNotBlank() && it.text.trim() != "▍" }) {
                append(" Это самая первая реплика — энергично открой тему.")
            }
        }
        return listOf("system" to system, "user" to user)
    }

    fun stopLoop(silent: Boolean = false) {
        job?.cancel()
        job = null
        running = false
        thinkingAuthor = null
        // убрать пустые пузыри-заглушки
        val emptyIds = messages.filter { it.text.trim().isBlank() || it.text.trim() == "▍" }.map { it.id }
        emptyIds.forEach { removeMsg(it) }
        if (!silent) statusText = "⏸ Пауза. Можно написать за ИИ или нажать ▶ дальше."
    }

    fun startLoop(initialIsA: Boolean) {
        if (job?.isActive == true) return
        if (aiTurns >= maxTurns.toInt()) aiTurns = 0
        running = true
        job = scope.launch {
            var speakerIsA = initialIsA
            var endedWithError = false
            try {
                while (isActive) {
                    if (aiTurns >= maxTurns.toInt()) {
                        addMsg(Author.SYSTEM, "🏁 Лимит реплик ($aiTurns) достигнут. Нажми ▶, чтобы продолжить с новой порцией.")
                        break
                    }
                    val cfg = if (speakerIsA) cfgA else cfgB
                    val other = if (speakerIsA) cfgB else cfgA
                    thinkingAuthor = if (speakerIsA) Author.A else Author.B

                    // --- интернет-поиск перед репликой ---
                    var searchCtx = ""
                    if (cfg.webSearch) {
                        statusText = "🔍 ${cfg.name} ищет в интернете…"
                        val oppText = messages.lastOrNull { it.author != Author.SEARCH && it.author != Author.SYSTEM && it.text.isNotBlank() }?.text.orEmpty()
                        val query = (topic.trim().ifBlank { "интересные новости наука технологии" } + " " + oppText.take(70)).trim().take(150)
                        val hits = try { WebSearch.search(query, searchLimit, searchProvider, searchApiKey) } catch (_: Exception) { emptyList() }
                        ensureActive()
                        if (hits.isNotEmpty()) {
                            searchCtx = WebSearch.asContext(hits)
                            val body = hits.joinToString("\n") { "• ${it.title} — ${it.snippet.take(130)}" }
                            val srcName = hits.firstOrNull()?.source?.takeIf { it.isNotBlank() }
                            val via = if (srcName != null) " (через $srcName)" else ""
                            addMsg(Author.SEARCH, "${cfg.name} нашёл в интернете$via по запросу «$query»:\n$body")
                        } else if (!searchMissShown) {
                            searchMissShown = true
                            addMsg(Author.SEARCH, "🔍 ${cfg.name} ничего надёжного не нашёл в интернете и отвечает по памяти.")
                        }
                    }

                    statusText = "💭 ${cfg.name} думает…"
                    val placeholderId = newId()
                    messages.add(ChatMsg(placeholderId, if (speakerIsA) Author.A else Author.B, "▍", nowTime()))

                    try {
                        val configured = isConfigured(cfg)
                        val finalText: String
                        val streamed: Boolean
                        if (!configured) {
                            if (aiTurns == 0 && messages.count { it.author == Author.A || it.author == Author.B } <= 1) {
                                addMsg(Author.SYSTEM, "🎭 Демо-режим: для ${cfg.name} не настроен ключ пока что. Вставь API key и Base URL в ⚙️ Настройках — и он заговорит по-настоящему.")
                            }
                            delay(LocalBrain.randomDelay())
                            ensureActive()
                            val oppLast = messages.lastOrNull { it.id != placeholderId && it.text.isNotBlank() && it.author != Author.SEARCH }?.text.orEmpty()
                            finalText = LocalBrain.reply(speakerIsA, topic, aiTurns, oppLast)
                            streamed = false
                        } else {
                            delay(420)
                            val result = ApiClient.chat(cfg, buildPrompt(cfg, other, speakerIsA, searchCtx), temperature) { delta ->
                                replaceMsg(placeholderId, delta + " ▍")
                            }
                            finalText = result.text
                            streamed = result.streamed
                        }
                        ensureActive()
                        val clean = finalText.trim()
                        if (clean.isBlank()) throw IllegalStateException("ИИ вернул пустой ответ")
                        if (!streamed) {
                            var shown = 0
                            val step = maxOf(2, clean.length / 220)
                            while (shown < clean.length) {
                                ensureActive()
                                shown = minOf(clean.length, shown + step * Random.nextInt(1, 4))
                                replaceMsg(placeholderId, clean.substring(0, shown))
                                delay(14)
                            }
                        }
                        replaceMsg(placeholderId, clean)
                        aiTurns++
                        nextIsA = !speakerIsA
                        speakerIsA = !speakerIsA
                    } catch (e: CancellationException) {
                        removeMsg(placeholderId)
                        throw e
                    } catch (e: Exception) {
                        removeMsg(placeholderId)
                        endedWithError = true
                        addMsg(
                            Author.SYSTEM,
                            "⚠️ Ошибка ${cfg.name}: ${e.message}\nПроверь в ⚙️ Настройках: API key, Base URL (например https://api.openai.com/v1) и модель. Диалог остановлен."
                        )
                        break
                    }

                    thinkingAuthor = null
                    statusText = if (speakerIsA) "✨ ${cfgA.name} на очереди…" else "✨ ${cfgB.name} на очереди…"
                    if (aiTurns >= maxTurns.toInt()) continue // верх цикла покажет финиш
                    delay(delayMs.toLong().coerceIn(0, 4000))
                }
            } catch (e: CancellationException) {
                // остановка пользователем
            } finally {
                running = false
                thinkingAuthor = null
                job = null
                if (!endedWithError) {
                    statusText = if (aiTurns >= maxTurns.toInt() && messages.isNotEmpty())
                        "🏁 Порция закончилась ($aiTurns реплик). Нажми ▶ — продолжат дальше."
                    else "⏸ Пауза — $aiTurns реплик. Нажми ▶, чтобы продолжить."
                } else {
                    statusText = "⚠️ Диалог остановлен из-за ошибки выше."
                }
            }
        }
    }

    fun sendManual() {
        val text = composer.trim()
        if (text.isBlank()) return
        composer = ""
        val author = when (composerMode) {
            0 -> Author.HUMAN_A
            1 -> Author.HUMAN_B
            else -> Author.DIRECTOR
        }
        addMsg(author, text)
        if (autoContinue && job?.isActive != true) {
            val startA = when (composerMode) {
                0 -> false
                1 -> true
                else -> nextIsA
            }
            // небольшая пауза, чтобы сообщение успело появиться
            scope.launch { delay(350); startLoop(startA) }
        }
        toast("Добавлено от имени: ${authorDisplay(author)}")
    }

    fun shareDialog() {
        if (messages.isEmpty()) { toast("Диалог ещё пуст"); return }
        val sb = StringBuilder("AI Дуэт — тема: $topic\n\n")
        for (m in messages) {
            if (m.author == Author.SEARCH || m.author == Author.SYSTEM) continue
            sb.append("${authorDisplay(m.author)}: ${m.text.trim()}\n\n")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "AI Дуэт: $topic")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        context.startActivity(Intent.createChooser(intent, "Поделиться диалогом"))
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    // пульс точки "в эфире"
    val pulseTransition = rememberInfiniteTransition(label = "live")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.8f, targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "liveScale"
    )

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF0B0714), Color(0xFF170B2B), Color(0xFF06121E)))
            )
        )
        BackgroundOrbs()

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 14.dp)
        ) {
            // ---- шапка ----
            Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(46.dp).clip(RoundedCornerShape(15.dp))
                        .background(Brush.horizontalGradient(listOf(VioletA, FuchsiaA, CyanB))),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Forum, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp)) }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("AI Дуэт", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("два ИИ разговаривают на твою тему", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                }
                Row(
                    Modifier.clip(RoundedCornerShape(50.dp))
                        .background(if (running) Color(0xFFEF4444).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.09f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(9.dp).scale(if (running) pulseScale else 1f).clip(CircleShape)
                            .background(if (running) Color(0xFFEF4444) else Color(0xFF64748B))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (running) "В ЭФИРЕ" else "ПАУЗА",
                        color = if (running) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp, fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.width(6.dp))
                IconButton(onClick = { tab = 1 }) {
                    Icon(Icons.Default.Settings, contentDescription = "Настройки ИИ", tint = Color.White.copy(alpha = 0.85f))
                }
            }

            // ---- вкладки ----
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(50.dp))
                    .padding(5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val tabs = listOf(
                    Triple(0, "💬 Диалог", Icons.Default.Forum),
                    Triple(1, "⚙️ Настройки ИИ", Icons.Default.Psychology),
                    Triple(2, "🔍 Поиск", Icons.Default.Search)
                )
                for ((idx, label, icon) in tabs) {
                    val selected = tab == idx
                    Row(
                        Modifier.weight(1f).clip(RoundedCornerShape(50.dp))
                            .background(if (selected) Brush.horizontalGradient(listOf(VioletA, FuchsiaA)) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)))
                            .clickable { tab = idx }.padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            when (tab) {
                0 -> {
                    // ================= ДИАЛОГ =================
                    Column(Modifier.weight(1f)) {
                        GlassCard {
                            Column {
                                LabeledField(
                                    label = "🎯 ТЕМА РАЗГОВОРА ДВУХ ИИ",
                                    value = topic, onChange = { topic = it },
                                    placeholder = "Например: стоит ли лететь на Марс?",
                                    singleLine = false, minLines = 2
                                )
                                Spacer(Modifier.height(9.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(TOPICS) { t ->
                                        SmallChip(t, topic == t, VioletA, FuchsiaA) { topic = t }
                                    }
                                }
                                Spacer(Modifier.height(11.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // старт / пауза
                                    Row(
                                        Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(17.dp))
                                            .background(
                                                if (running) Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF97316)))
                                                else Brush.horizontalGradient(listOf(VioletA, FuchsiaA, CyanB))
                                            )
                                            .clickable {
                                                if (running) stopLoop()
                                                else if (messages.isEmpty() && topic.isBlank()) toast("Сначала задай тему выше ↑")
                                                else startLoop(nextIsA)
                                            }
                                            .padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(Modifier.width(7.dp))
                                        Text(
                                            if (running) "Пауза" else if (aiTurns > 0) "▶ Продолжить диалог" else "▶ Запустить диалог",
                                            color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black
                                        )
                                    }
                                    Spacer(Modifier.width(9.dp))
                                    IconButton(
                                        onClick = {
                                            stopLoop(silent = true)
                                            messages.clear(); aiTurns = 0; nextIsA = true; searchMissShown = false
                                            statusText = "Чат очищен. Задай тему и жми ▶"
                                        },
                                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(17.dp))
                                            .background(Color.White.copy(alpha = 0.09f))
                                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(17.dp))
                                    ) { Icon(Icons.Default.Delete, contentDescription = "Очистить", tint = Color.White.copy(alpha = 0.85f)) }
                                    Spacer(Modifier.width(9.dp))
                                    IconButton(
                                        onClick = { shareDialog() },
                                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(17.dp))
                                            .background(Color.White.copy(alpha = 0.09f))
                                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(17.dp))
                                    ) { Icon(Icons.Default.Share, contentDescription = "Поделиться", tint = Color.White.copy(alpha = 0.85f)) }
                                }
                                Spacer(Modifier.height(9.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val anySearch = cfgA.webSearch || cfgB.webSearch
                                    SmallChip(
                                        if (anySearch) "🔍 Интернет у ИИ: вкл" else "🔍 Интернет у ИИ: выкл",
                                        anySearch, CyanB, EmeraldB
                                    ) {
                                        val v = !anySearch
                                        updateA(cfgA.copy(webSearch = v)); updateB(cfgB.copy(webSearch = v))
                                    }
                                    SmallChip("⚙️ Настройки разговора ▾", showSliders, VioletA, CyanB) { showSliders = !showSliders }
                                    SmallChip("Реплик: ${aiTurns}/${maxTurns.toInt()}", false, VioletA, FuchsiaA) { showSliders = true }
                                }
                                AnimatedVisibility(showSliders, enter = fadeIn() + slideInVertically()) {
                                    Column(Modifier.padding(top = 10.dp)) {
                                        Text("Сколько реплик в одной порции: ${maxTurns.toInt()}", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                                        Slider(
                                            value = maxTurns, onValueChange = { maxTurns = it },
                                            valueRange = 4f..40f,
                                            colors = SliderDefaults.colors(thumbColor = VioletA, activeTrackColor = VioletA, inactiveTrackColor = Color.White.copy(alpha = 0.18f))
                                        )
                                        Text(
                                            "Пауза между репликами: ${"%.1f".format(delayMs / 1000f)} с",
                                            color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp
                                        )
                                        Slider(
                                            value = delayMs, onValueChange = { delayMs = it },
                                            valueRange = 0f..2500f,
                                            colors = SliderDefaults.colors(thumbColor = CyanB, activeTrackColor = CyanB, inactiveTrackColor = Color.White.copy(alpha = 0.18f))
                                        )
                                        Text(
                                            "Температура (креативность): ${"%.2f".format(temperature)} · поиск выдаёт ${searchLimit} источников",
                                            color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp
                                        )
                                    }
                                }
                                if (!isConfigured(cfgA) || !isConfigured(cfgB)) {
                                    Spacer(Modifier.height(9.dp))
                                    Text(
                                        "🎭 Без ключа работает демо. Вставь API key + Base URL в «⚙️ Настройки ИИ» — каждый ИИ говорит через свой сервер.",
                                        color = AmberH.copy(alpha = 0.95f), fontSize = 12.sp, lineHeight = 17.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // дуэль аватаров
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                GradientAvatar(cfgA.name, VioletA, FuchsiaA, speaking = thinkingAuthor == Author.A, sizeDp = 54)
                                Spacer(Modifier.height(4.dp))
                                Text(cfgA.name.ifBlank { "ИИ A" }, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(cfgA.model.ifBlank { "не настроен" }, color = Color.White.copy(alpha = 0.45f), fontSize = 10.sp, maxLines = 1)
                            }
                            Box(
                                Modifier.size(46.dp).clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(VioletA, CyanB))),
                                contentAlignment = Alignment.Center
                            ) { Text("⚡", fontSize = 20.sp) }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                GradientAvatar(cfgB.name, CyanB, EmeraldB, speaking = thinkingAuthor == Author.B, sizeDp = 54)
                                Spacer(Modifier.height(4.dp))
                                Text(cfgB.name.ifBlank { "ИИ B" }, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(cfgB.model.ifBlank { "не настроен" }, color = Color.White.copy(alpha = 0.45f), fontSize = 10.sp, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            Modifier.align(Alignment.CenterHorizontally).clip(RoundedCornerShape(50.dp))
                                .background(Color.White.copy(alpha = 0.07f)).padding(horizontal = 13.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (thinkingAuthor != null) TypingDots(CyanB)
                            Spacer(Modifier.width(6.dp))
                            Text(statusText, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(8.dp))

                        // чат
                        if (messages.isEmpty()) {
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                                    val t = rememberInfiniteTransition(label = "empty")
                                    val s by t.animateFloat(1f, 1.18f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "emptyScale")
                                    Box(
                                        Modifier.size(84.dp).scale(s).clip(CircleShape)
                                            .background(Brush.horizontalGradient(listOf(VioletA, FuchsiaA, CyanB))),
                                        contentAlignment = Alignment.Center
                                    ) { Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp)) }
                                    Spacer(Modifier.height(14.dp))
                                    Text("Тут появятся реплики двух ИИ", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    Spacer(Modifier.height(7.dp))
                                    Text(
                                        "Задай тему выше, нажми ▶ — и ${cfgA.name} с ${cfgB.name} начнут спорить сами. А внизу можно влезть в разговор и написать за любого из них ✍️",
                                        color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 19.sp
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentPadding = PaddingValues(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                items(messages, key = { it.id }) { msg ->
                                    Box(Modifier.animateItem()) {
                                        MessageBubble(msg, cfgA, cfgB) { toast("Скопировано") }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // ---- пишу за ИИ / режиссёр ----
                        GlassCard {
                            Column {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SmallChip("✍️ За ${cfgA.name}", composerMode == 0, VioletA, FuchsiaA) { composerMode = 0 }
                                    SmallChip("✍️ За ${cfgB.name}", composerMode == 1, CyanB, EmeraldB) { composerMode = 1 }
                                    SmallChip("🎬 Режиссёр", composerMode == 2, AmberH, OrangeH) { composerMode = 2 }
                                }
                                Spacer(Modifier.height(9.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = composer, onValueChange = { composer = it },
                                        placeholder = {
                                            Text(
                                                when (composerMode) {
                                                    0 -> "Напиши реплику за ${cfgA.name}…"
                                                    1 -> "Напиши реплику за ${cfgB.name}…"
                                                    else -> "Подсказка обоим, например: «пусть ${cfgB.name} приведет пример»…"
                                                },
                                                color = Color.White.copy(alpha = 0.38f), fontSize = 14.sp
                                            )
                                        },
                                        minLines = 1, maxLines = 4,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.White.copy(alpha = 0.07f),
                                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                                            focusedIndicatorColor = AmberH,
                                            unfocusedIndicatorColor = Color.White.copy(alpha = 0.18f),
                                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                            cursorColor = AmberH
                                        )
                                    )
                                    Spacer(Modifier.width(9.dp))
                                    Box(
                                        Modifier.size(54.dp).clip(CircleShape)
                                            .background(Brush.horizontalGradient(listOf(AmberH, OrangeH)))
                                            .clickable { sendManual() },
                                        contentAlignment = Alignment.Center
                                    ) { Icon(Icons.Default.Send, contentDescription = "Отправить", tint = Color.White) }
                                }
                                Spacer(Modifier.height(7.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = autoContinue, onCheckedChange = { autoContinue = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White, checkedTrackColor = AmberH,
                                            uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                                            uncheckedTrackColor = Color.White.copy(alpha = 0.15f)
                                        )
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Второй ИИ сразу ответит на твою реплику",
                                        color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
                1 -> {
                    // ================= НАСТРОЙКИ ИИ =================
                    SettingsScreen(
                        modifier = Modifier.weight(1f),
                        cfgA, cfgB, ::updateA, ::updateB,
                        temperature, { temperature = it; prefs.temperature = it },
                        searchLimit, { searchLimit = it; prefs.searchLimit = it },
                        searchProvider, { searchProvider = it; prefs.searchProvider = it },
                        searchApiKey, { searchApiKey = it; prefs.searchApiKey = it },
                        onToast = { toast(it) }
                    )
                }
                else -> {
                    // ================= ПОИСК =================
                    SearchScreen(Modifier.weight(1f), searchProvider, searchApiKey, onToast = { toast(it) })
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    cfgA: AiConfig, cfgB: AiConfig,
    updateA: (AiConfig) -> Unit, updateB: (AiConfig) -> Unit,
    temperature: Float, onTemperature: (Float) -> Unit,
    searchLimit: Int, onSearchLimit: (Int) -> Unit,
    searchProvider: String, onSearchProvider: (String) -> Unit,
    searchApiKey: String, onSearchApiKey: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var side by remember { mutableStateOf(0) } // 0 = A, 1 = B
    var fetchedA by remember { mutableStateOf<List<String>>(emptyList()) }
    var fetchedB by remember { mutableStateOf<List<String>>(emptyList()) }
    var testResult by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf("") }

    val cfg = if (side == 0) cfgA else cfgB
    fun upd(c: AiConfig) { if (side == 0) updateA(c) else updateB(c) }
    fun setFetched(l: List<String>) { if (side == 0) fetchedA = l else fetchedB = l }
    val fetched = if (side == 0) fetchedA else fetchedB
    val preset = PRESETS.firstOrNull { it.id == cfg.presetId } ?: PRESETS[0]
    val modelSuggestions = remember(cfg.presetId, fetched) {
        (preset.models + fetched).distinct()
    }

    Column(
        modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        // выбор стороны
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(50.dp))
                .background(Color.White.copy(alpha = 0.07f)).padding(5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(0 to cfgA, 1 to cfgB).forEach { (idx, c) ->
                val selected = side == idx
                val (c1, c2) = if (idx == 0) VioletA to FuchsiaA else CyanB to EmeraldB
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(50.dp))
                        .background(if (selected) Brush.horizontalGradient(listOf(c1, c2)) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)))
                        .clickable { side = idx; testResult = "" }.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                ) {
                    GradientAvatar(c.name, c1, c2, sizeDp = 26)
                    Spacer(Modifier.width(7.dp))
                    Text("ИИ ${if (idx == 0) "A" else "B"} · ${c.name}", color = Color.White, fontSize = 14.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }

        GlassCard {
            Column {
                Text("🤖 ПРОВАЙДЕР / ПРЕСЕТ", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(9.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PRESETS) { p ->
                        SmallChip(p.label, cfg.presetId == p.id, VioletA, FuchsiaA) {
                            upd(
                                cfg.copy(
                                    presetId = p.id,
                                    baseUrl = if (p.baseUrl.isNotBlank()) p.baseUrl else cfg.baseUrl,
                                    model = if (p.models.isNotEmpty()) p.models[0] else cfg.model
                                )
                            )
                        }
                    }
                }
                if (preset.hint.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(preset.hint, color = CyanB, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Spacer(Modifier.height(14.dp))
                LabeledField("Имя ИИ", cfg.name, { upd(cfg.copy(name = it)) }, "Например: Нова")
                Spacer(Modifier.height(11.dp))
                LabeledField("Модель", cfg.model, { upd(cfg.copy(model = it)) }, "Например: gpt-4o-mini")
                if (modelSuggestions.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(modelSuggestions) { m ->
                            SmallChip(m, cfg.model == m, CyanB, EmeraldB) { upd(cfg.copy(model = m)) }
                        }
                    }
                }
                Spacer(Modifier.height(11.dp))
                LabeledField("Base URL", cfg.baseUrl, { upd(cfg.copy(baseUrl = it)) }, "https://api.openai.com/v1")
                Spacer(Modifier.height(11.dp))
                LabeledField("API Key", cfg.apiKey, { upd(cfg.copy(apiKey = it)) }, "sk-…  (хранится только на этом телефоне)", password = true)
                Spacer(Modifier.height(11.dp))
                LabeledField(
                    "Характер / системный промпт", cfg.system, { upd(cfg.copy(system = it)) },
                    "Кто этот ИИ и как он говорит…", singleLine = false, minLines = 4
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "↺ Сбросить характер",
                    color = CyanB, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { upd(cfg.copy(system = if (side == 0) DEFAULT_A_SYSTEM else DEFAULT_B_SYSTEM)) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(VioletA, FuchsiaA)))
                    .clickable {
                        if (busy.isNotBlank()) return@clickable
                        busy = "test"; testResult = "⏳ Проверяю ${cfg.name}…"
                        scope.launch {
                            try {
                                val r = ApiClient.ping(cfg)
                                testResult = "✅ ${cfg.name} ответил: «$r»"
                            } catch (e: Exception) {
                                testResult = "⚠️ ${cfg.name}: ${e.message}"
                            } finally { busy = "" }
                        }
                    },
                contentAlignment = Alignment.Center
            ) { Text("⚡ Проверить", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
            Box(
                Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(CyanB, EmeraldB)))
                    .clickable {
                        if (busy.isNotBlank()) return@clickable
                        busy = "models"; testResult = "⏳ Загружаю модели с ${cfg.baseUrl}…"
                        scope.launch {
                            try {
                                val models = ApiClient.fetchModels(cfg)
                                setFetched(models)
                                testResult = "✅ Нашёл моделей: ${models.size}. Выбери чипсами под полем «Модель»."
                                onToast("Моделей: ${models.size}")
                            } catch (e: Exception) {
                                testResult = "⚠️ Не удалось получить модели: ${e.message}"
                            } finally { busy = "" }
                        }
                    },
                contentAlignment = Alignment.Center
            ) { Text("📥 Модели с сервера", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        }
        if (testResult.isNotBlank()) {
            Text(testResult, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 19.sp)
        }
        if (busy.isNotBlank()) TypingDots()

        GlassCard {
            Column {
                Text("🔁 ОДИН КЛЮЧ НА ОБОИХ", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(6.dp))
                Text("Если у обоих ИИ один провайдер — скопируй Base URL и ключ, а модель и характер настрой отдельно.", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, lineHeight = 17.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    SmallChip("A → B: URL + ключ", false, VioletA, FuchsiaA) {
                        updateB(cfgB.copy(baseUrl = cfgA.baseUrl, apiKey = cfgA.apiKey, presetId = cfgA.presetId))
                        onToast("B получил Base URL и ключ от A")
                    }
                    SmallChip("B → A: URL + ключ", false, CyanB, EmeraldB) {
                        updateA(cfgA.copy(baseUrl = cfgB.baseUrl, apiKey = cfgB.apiKey, presetId = cfgB.presetId))
                        onToast("A получил Base URL и ключ от B")
                    }
                }
            }
        }

        // ---- поисковый движок ----
        val spInfo = searchProviderById(searchProvider)
        GlassCard {
            Column {
                Text("🌐 ПОИСКОВЫЙ ДВИЖОК ИИ", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(9.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SEARCH_PROVIDERS) { p ->
                        SmallChip(p.label, searchProvider == p.id, CyanB, EmeraldB) { onSearchProvider(p.id) }
                    }
                }
                Spacer(Modifier.height(9.dp))
                Text(spInfo.note, color = Color.White.copy(alpha = 0.68f), fontSize = 12.sp, lineHeight = 18.sp)
                if (spInfo.needsKey) {
                    Spacer(Modifier.height(11.dp))
                    LabeledField(
                        "Ключ поискового сервиса", searchApiKey, { onSearchApiKey(it) },
                        "Вставь ключ выбранного сервиса…", password = true
                    )
                } else if (searchProvider == "exa_mcp" || searchProvider == "firecrawl") {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Необязательно: можно вставить свой ключ этого же сервиса, чтобы снять бесплатные лимиты.",
                        color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(9.dp))
                    LabeledField(
                        "Свой ключ (необязательно)", searchApiKey, { onSearchApiKey(it) },
                        "Пусто — работаем анонимно на бесплатном лимите", password = true
                    )
                }
            }
        }

        GlassCard {
            Column {
                Text("🔍 ИНТЕРНЕТ-ПОИСК И ПАРАМЕТРЫ", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(11.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = CyanB, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${cfg.name} ищет в интернете", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Перед каждой репликой ИИ сам ищет тему + последнюю фразу собеседника и отвечает с фактами и ссылками.", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    Switch(
                        checked = cfg.webSearch, onCheckedChange = { upd(cfg.copy(webSearch = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White, checkedTrackColor = CyanB,
                            uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                            uncheckedTrackColor = Color.White.copy(alpha = 0.15f)
                        )
                    )
                }
                Spacer(Modifier.height(13.dp))
                Text("Источников в поиске: $searchLimit", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 4, 6, 8).forEach { n ->
                        SmallChip("$n", searchLimit == n, CyanB, EmeraldB) { onSearchLimit(n) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("🌡️ Креативность ответов: ${"%.2f".format(temperature)}", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                Slider(
                    value = temperature, onValueChange = { onTemperature(it) },
                    valueRange = 0f..1.2f,
                    colors = SliderDefaults.colors(thumbColor = FuchsiaA, activeTrackColor = FuchsiaA, inactiveTrackColor = Color.White.copy(alpha = 0.18f))
                )
                Text("0 — строго и по делу · 0.85 — живо · 1.2 — совсем безбашенно", color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp)
            }
        }

        GlassCard {
            Column {
                Text("🔐 БЕЗОПАСНОСТЬ", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(7.dp))
                Text(
                    "API-ключи хранятся только в памяти этого телефона (SharedPreferences) и отправляются напрямую на твой Base URL. Никакого нашего сервера между ними нет. Не публикуй скриншоты с ключами.",
                    color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, lineHeight = 18.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Как отвечать: приложение шлёт POST {Base URL}/chat/completions в OpenAI-совместимом формате (потоково, если сервер умеет). Подходит OpenAI, OpenRouter, DeepSeek, Groq, Together, Mistral, Gemini, Ollama и любой свой сервер с таким API.",
                    color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun SearchScreen(modifier: Modifier = Modifier, searchProvider: String, searchApiKey: String, onToast: (String) -> Unit) {
    val spInfo = searchProviderById(searchProvider)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<SearchHit>>(emptyList()) }

    fun doSearch() {
        val q = query.trim()
        if (q.isBlank()) { onToast("Введи запрос"); return }
        loading = true
        scope.launch {
            results = try { WebSearch.search(q, 8, searchProvider, searchApiKey) } catch (_: Exception) { emptyList() }
            loading = false
            searched = true
        }
    }

    Column(modifier) {
        GlassCard {
            Column {
                Text("🔍 ПОИСК В ИНТЕРНЕТЕ", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Тот же поиск, которым сами ИИ пользуются перед каждой репликой (если включён в ⚙️ Настройках): ИИ ищет твою тему и отвечает уже с фактами, а не выдумывает.\n" +
                        "Сейчас выбран: ${spInfo.label}. ${spInfo.note}",
                    color = Color.White.copy(alpha = 0.62f), fontSize = 13.sp, lineHeight = 19.sp
                )
                Spacer(Modifier.height(12.dp))
                LabeledField("Запрос", query, { query = it }, "Например: последние новости про Марс")
                Spacer(Modifier.height(11.dp))
                Box(
                    Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(CyanB, EmeraldB)))
                        .clickable { doSearch() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(if (loading) "Ищу…" else "Найти в интернете", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (loading) {
            Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                TypingDots(CyanB); Spacer(Modifier.width(8.dp))
                Text("Роемся в интернете…", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            }
        } else if (searched && results.isEmpty()) {
            Text("Ничего не нашлось. Попробуй другой запрос — или интернет сейчас отвечает медленно.", color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp, lineHeight = 20.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(results) { hit ->
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(CardGlass)
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
                            .clickable {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(hit.url)))
                                } catch (_: Exception) { onToast("Не удалось открыть ссылку") }
                            }
                            .padding(15.dp)
                    ) {
                        Column {
                            Text(hit.title, color = CyanB, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
                            if (hit.snippet.isNotBlank()) {
                                Spacer(Modifier.height(5.dp))
                                Text(hit.snippet, color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp, lineHeight = 19.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (hit.source.isNotBlank()) "${hit.source} · ${hit.url}" else hit.url,
                                color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp, maxLines = 1
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
