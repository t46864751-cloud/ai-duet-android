package com.duetai.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val DarkBg = Color(0xFF0B0714)
val VioletA = Color(0xFF8B5CF6)
val FuchsiaA = Color(0xFFD946EF)
val CyanB = Color(0xFF06B6D4)
val EmeraldB = Color(0xFF34D399)
val AmberH = Color(0xFFF59E0B)
val OrangeH = Color(0xFFF97316)
val CardBg = Color(0xFF1A1229)
val CardGlass = Color(0xCC1E1533)

fun nowTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

fun newId(): Long = System.currentTimeMillis() * 1000L + (0..999).random()

@Composable
fun BackgroundOrbs() {
    val transition = rememberInfiniteTransition(label = "bg")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val phase2 by transition.animateFloat(
        initialValue = 6.283f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(19000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase2"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        drawCircle(
            color = VioletA.copy(alpha = 0.20f),
            radius = w * 0.48f,
            center = Offset(w * (0.18f + 0.07f * kotlin.math.cos(phase)), h * (0.16f + 0.06f * kotlin.math.sin(phase)))
        )
        drawCircle(
            color = CyanB.copy(alpha = 0.15f),
            radius = w * 0.42f,
            center = Offset(w * (0.88f + 0.06f * kotlin.math.sin(phase2)), h * (0.72f + 0.08f * kotlin.math.cos(phase2)))
        )
        drawCircle(
            color = FuchsiaA.copy(alpha = 0.10f),
            radius = w * 0.30f,
            center = Offset(w * (0.55f + 0.10f * kotlin.math.sin(phase * 0.7f)), h * (0.42f + 0.10f * kotlin.math.cos(phase2 * 0.8f)))
        )
        // звёздочки
        for (i in 0..26) {
            val fx = ((i * 37) % 100) / 100f
            val fy = ((i * 53 + 13) % 100) / 100f
            val tw = 0.25f + 0.55f * (0.5f + 0.5f * kotlin.math.sin(phase * 2f + i))
            drawCircle(Color.White.copy(alpha = tw * 0.5f), radius = 2.2f, center = Offset(w * fx, h * fy))
        }
    }
}

@Composable
fun GradientAvatar(name: String, c1: Color, c2: Color, speaking: Boolean = false, sizeDp: Int = 42) {
    val transition = rememberInfiniteTransition(label = "avatar$name")
    val pulse by transition.animateFloat(
        initialValue = 1f, targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulse"
    )
    val letter = name.trim().firstOrNull()?.uppercase() ?: "?"
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .then(if (speaking) Modifier.scale(pulse) else Modifier)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(c1, c2)))
            .then(if (speaking) Modifier.border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, color = Color.White, fontWeight = FontWeight.Black, fontSize = (sizeDp / 2.2f).sp)
    }
}

@Composable
fun TypingDots(color: Color = Color.White) {
    val transition = rememberInfiniteTransition(label = "dots")
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 0..2) {
            val scale by transition.animateFloat(
                initialValue = 0.55f, targetValue = 1.25f,
                animationSpec = infiniteRepeatable(
                    tween(480, delayMillis = i * 170), RepeatMode.Reverse
                ),
                label = "dot$i"
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .size((9 * scale).dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.35f + 0.6f * scale / 1.25f))
            )
        }
    }
}

@Composable
fun LabeledField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String = "",
    password: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    modifier: Modifier = Modifier
) {
    var show by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(label, color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.35f), fontSize = 14.sp) },
            singleLine = singleLine,
            minLines = minLines,
            isError = false,
            visualTransformation = if (password && !show) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else KeyboardType.Text),
            trailingIcon = if (password) {
                {
                    IconButton(onClick = { show = !show }) {
                        Icon(
                            if (show) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Показать ключ",
                            tint = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.07f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                disabledContainerColor = Color.White.copy(alpha = 0.05f),
                focusedIndicatorColor = VioletA,
                unfocusedIndicatorColor = Color.White.copy(alpha = 0.18f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = CyanB
            ),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp)
        )
    }
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardGlass)
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) { content() }
}

@Composable
fun SmallChip(text: String, selected: Boolean, c1: Color, c2: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) Brush.horizontalGradient(listOf(c1, c2)) else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.08f))))
            .border(1.dp, if (selected) Color.Transparent else Color.White.copy(alpha = 0.15f), RoundedCornerShape(50.dp))
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Text(text, color = Color.White, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}
