package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GulfPhrase
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.GulfTeal
import com.example.ui.theme.GulfTealLight
import com.example.ui.theme.HennaTerracotta
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SaffronGoldBright
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class WheelSlice(
    val label: String,
    val points: Int,
    val color: Color
)

private val wheelSlices = listOf(
    WheelSlice("+10", 10, GulfTeal),
    WheelSlice("+25", 25, SaffronGold),
    WheelSlice("+50", 50, CorrectEmerald),
    WheelSlice("+15", 15, HennaTerracotta),
    WheelSlice("+100 👑", 100, SaffronGoldBright),
    WheelSlice("+20", 20, GulfTealLight),
    WheelSlice("+30", 30, Color(0xFF7B3FA0)),
    WheelSlice("+5", 5, Color(0xFF3E6B89))
)

@Composable
fun LuckyWheelDialog(
    canSpinToday: Boolean,
    onDismiss: () -> Unit,
    onRewardWon: (Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonPoints by remember { mutableStateOf<Int?>(null) }
    val textMeasurer: TextMeasurer = rememberTextMeasurer()

    AlertDialog(
        onDismissRequest = { if (!isSpinning) onDismiss() },
        title = {
            Text(
                text = "🎡 عجلة الحظ الخليجية اليومية",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(240.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(top = 12.dp)) {
                        val diameter = minOf(size.width, size.height)
                        val radius = diameter / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val sweep = 360f / wheelSlices.size

                        rotate(degrees = rotation.value, pivot = center) {
                            wheelSlices.forEachIndexed { index, slice ->
                                val startAngle = index * sweep - 90f
                                drawArc(
                                    color = slice.color,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(diameter, diameter)
                                )
                                val midAngleRad = Math.toRadians((startAngle + sweep / 2f).toDouble())
                                val textX = center.x + (radius * 0.62f * cos(midAngleRad)).toFloat()
                                val textY = center.y + (radius * 0.62f * sin(midAngleRad)).toFloat()
                                val layout = textMeasurer.measure(
                                    text = slice.label,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                drawText(
                                    textLayoutResult = layout,
                                    topLeft = Offset(
                                        textX - layout.size.width / 2f,
                                        textY - layout.size.height / 2f
                                    )
                                )
                            }
                        }

                        // Center hub
                        drawCircle(
                            color = Color.White,
                            radius = 18.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = GulfTeal,
                            radius = 12.dp.toPx(),
                            center = center
                        )
                    }

                    // Top pointer triangle
                    Canvas(modifier = Modifier.size(26.dp)) {
                        val path = Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path = path, color = Color(0xFFFFD166))
                    }
                }

                when {
                    wonPoints != null -> {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "🎉 مبروك! ربحت +$wonPoints نقطة إضافية!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    !canSpinToday -> {
                        Text(
                            text = "لقد استخدمت دورتك المجانية اليوم! عد غداً لدورة جديدة ☀️",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        Text(
                            text = "لديك لفة مجانية واحدة اليوم للحصول على نقاط إضافية!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (canSpinToday && wonPoints == null) {
                Button(
                    onClick = {
                        if (isSpinning) return@Button
                        isSpinning = true
                        val chosenIndex = Random.nextInt(wheelSlices.size)
                        val sliceSweep = 360f / wheelSlices.size
                        // Align chosen slice center to top (-90 deg, which is 0 relative to startAngle -90)
                        val targetSliceCenterOffset = 360f - (chosenIndex * sliceSweep + sliceSweep / 2f)
                        val targetAngle = rotation.value + 360f * 5 + targetSliceCenterOffset
                        scope.launch {
                            rotation.animateTo(
                                targetValue = targetAngle,
                                animationSpec = tween(
                                    durationMillis = 3200,
                                    easing = CubicBezierEasing(0.12f, 0.85f, 0.2f, 1f)
                                )
                            )
                            val reward = wheelSlices[chosenIndex].points
                            wonPoints = reward
                            isSpinning = false
                            onRewardWon(reward)
                        }
                    },
                    enabled = !isSpinning,
                    modifier = Modifier.testTag("spin_lucky_wheel_button")
                ) {
                    Text(if (isSpinning) "تدور العجلة..." else "أدر العجلة الآن! 🎡")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = { if (!isSpinning) onDismiss() },
                enabled = !isSpinning
            ) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
fun DailyPhraseAndSurpriseDialog(
    dailyPhrase: GulfPhrase,
    canOpenSurpriseBox: Boolean,
    onOpenSurpriseBox: () -> Int?,
    onDismiss: () -> Unit
) {
    var boxReward by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("☀️ عبارة اليوم وصندوق المفاجأة", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${dailyPhrase.country.flagEmoji} عبارة اليوم: «${dailyPhrase.phrase}»",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "المعنى: ${dailyPhrase.correctMeaning}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "💬 مثال: «${dailyPhrase.exampleSentence}»",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = dailyPhrase.funExplanation,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (boxReward != null || !canOpenSurpriseBox) "🎊" else "🎁",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Text(
                            text = "صندوق المفاجأة اليومي",
                            style = MaterialTheme.typography.titleMedium
                        )
                        when {
                            boxReward != null -> {
                                Text(
                                    text = "🎉 حصلت على +$boxReward نقطة إضافية!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CorrectEmerald
                                )
                            }
                            !canOpenSurpriseBox -> {
                                Text(
                                    text = "تم فتح صندوق اليوم مسبقاً، ننتظرك غداً بمفاجأة جديدة!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                            else -> {
                                Button(
                                    onClick = { boxReward = onOpenSurpriseBox() },
                                    modifier = Modifier.testTag("open_surprise_box_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Text("افتح الصندوق الآن 🎁")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("تم") }
        }
    )
}

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📖 كيفية اللعب", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "1. اختر تحدياً عشوائياً، أو دولة خليجية محددة، أو تحدياً خاصاً (السرعة، بدون أخطاء، 10/20 سؤالاً، أو منافسة شخصين).",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "2. تخمن معنى العبارة الخليجية من بين 4 خيارات. بعد الإجابة تظهر الدولة، الشرح الممتع، والمثال!",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "3. نظام النقاط: +10 للإجابة الصحيحة، +مكافأة السلسلة المتتالية، +5 للسرعة (أقل من 5 ثوانٍ)، و+30 لجولة بلا أخطاء!",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "4. افتح المستويات الخمسة، اجمع الشارات النادرة والسرية، وجرّب عجلة الحظ وصندوق المفاجأة يومياً!",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("فهمت، يلا نبدأ!") }
        }
    )
}

@Composable
fun TwoPlayerSetupDialog(
    onDismiss: () -> Unit,
    onStartTwoPlayer: (String, String) -> Unit
) {
    var player1 by remember { mutableStateOf("اللاعب الأول") }
    var player2 by remember { mutableStateOf("اللاعب الثاني") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⚔️ تحدي شخصين على نفس الجهاز", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "سؤال للّاعب الأول ثم تمرير الجهاز للّاعب الثاني في جولة من 10 عبارات خليجية!",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = player1,
                    onValueChange = { player1 = it },
                    label = { Text("اسم اللاعب الأول") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = player2,
                    onValueChange = { player2 = it },
                    label = { Text("اسم اللاعب الثاني") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onStartTwoPlayer(player1.trim(), player2.trim()) },
                modifier = Modifier.testTag("start_two_player_confirm")
            ) {
                Text("ابدأ المنافسة! ⚔️")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
