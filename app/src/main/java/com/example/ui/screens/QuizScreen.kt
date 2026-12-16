package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChallengeMode
import com.example.ui.ActiveQuizState
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.CorrectEmeraldContainer
import com.example.ui.theme.WrongCrimson
import com.example.ui.theme.WrongCrimsonContainer

@Composable
fun QuizScreen(
    quizState: ActiveQuizState,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onSelectOption: (String) -> Unit,
    onUseHint: () -> Unit,
    onConfirmPassDevice: () -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onExit() }

    if (quizState.mode == ChallengeMode.TWO_PLAYER && quizState.awaitingPassDevice) {
        val nextPlayerName = if (quizState.activePlayerIndex == 1) quizState.player1Name else quizState.player2Name
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(text = "⚔️", style = MaterialTheme.typography.displayLarge)
                    Text(
                        text = "مرّر الجهاز الآن إلى:",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = nextPlayerName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${quizState.player1Name}: ${quizState.player1Score}  •  ${quizState.player2Name}: ${quizState.player2Score}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = onConfirmPassDevice,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("pass_device_ready_button")
                    ) {
                        Text("أنا جاهز للسؤال! 🎯", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        return
    }

    val question = quizState.currentQuestion ?: return
    val phrase = question.phrase
    val optionLetters = listOf("أ", "ب", "ج", "د")
    val headerTitle = if (quizState.mode == ChallengeMode.LEVEL_STANDARD) {
        quizState.level.titleAr
    } else {
        "${quizState.mode.emoji} ${quizState.mode.titleAr}"
    }
    val hintAllowed = quizState.mode != ChallengeMode.NO_MISTAKES &&
        quizState.mode != ChallengeMode.SPEED &&
        (quizState.mode != ChallengeMode.LEVEL_STANDARD || quizState.level.hasFiftyFiftyHint)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("quiz_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "العودة",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "السؤال ${quizState.currentIndex + 1} من ${quizState.questions.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (quizState.currentStreak >= 2) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${quizState.currentStreak}x",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("quiz_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = stringResource(
                                if (soundEnabled) R.string.sound_on else R.string.sound_off
                            )
                        )
                    }
                }
            }

            if (quizState.mode == ChallengeMode.TWO_PLAYER) {
                val activeName = if (quizState.activePlayerIndex == 1) quizState.player1Name else quizState.player2Name
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "دور: $activeName",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "${quizState.player1Score} - ${quizState.player2Score}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (quizState.targetScoreToBeat != null) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🎯 التحدي: اهزم نتيجة صديقك (${quizState.targetScoreToBeat}%)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val questionProgress = (quizState.currentIndex + 1).toFloat() /
                    quizState.questions.size.coerceAtLeast(1).toFloat()
                LinearProgressIndicator(
                    progress = { questionProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (quizState.mode == ChallengeMode.NO_MISTAKES) {
                            "🛡️ تحدي بدون أخطاء • النقاط: ${quizState.pointsEarnedInRound}"
                        } else {
                            "نقاط الجولة: ${quizState.pointsEarnedInRound}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    quizState.remainingSeconds?.let { sec ->
                        val isLow = sec <= 5
                        Surface(
                            color = if (isLow) WrongCrimsonContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = if (isLow) WrongCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$sec ث",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isLow) WrongCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = if (!quizState.isAnswered) {
                                    "خمّن معنى هذه العبارة الخليجية"
                                } else {
                                    "${phrase.country.flagEmoji} ${phrase.country.arabicName}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Text(
                            text = "« ${phrase.phrase} »",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        if (hintAllowed && !quizState.isAnswered) {
                            OutlinedButton(
                                onClick = onUseHint,
                                enabled = !quizState.hintUsedInRound,
                                modifier = Modifier.testTag("quiz_hint_button"),
                                border = BorderStroke(
                                    1.dp,
                                    Color.White.copy(alpha = if (quizState.hintUsedInRound) 0.3f else 0.7f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White,
                                    disabledContentColor = Color.White.copy(alpha = 0.4f)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (quizState.hintUsedInRound) "تم استخدام المساعدة" else "حذف إجابتين (50:50)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.shuffledOptions.forEachIndexed { index, option ->
                    val isEliminated = option in quizState.eliminatedOptions
                    val isSelected = option == quizState.selectedOption
                    val isCorrectOption = option == phrase.correctMeaning

                    val cardColors = when {
                        !quizState.isAnswered && isEliminated -> CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                        !quizState.isAnswered -> CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                        isCorrectOption -> CardDefaults.cardColors(
                            containerColor = CorrectEmeraldContainer
                        )
                        isSelected && !isCorrectOption -> CardDefaults.cardColors(
                            containerColor = WrongCrimsonContainer
                        )
                        else -> CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        )
                    }

                    val borderColor = when {
                        !quizState.isAnswered -> MaterialTheme.colorScheme.outline
                        isCorrectOption -> CorrectEmerald
                        isSelected && !isCorrectOption -> WrongCrimson
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }

                    Card(
                        onClick = { if (!quizState.isAnswered && !isEliminated) onSelectOption(option) },
                        enabled = !quizState.isAnswered && !isEliminated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("answer_option_$index"),
                        shape = MaterialTheme.shapes.medium,
                        colors = cardColors,
                        border = BorderStroke(
                            if (quizState.isAnswered && (isCorrectOption || isSelected)) 2.dp else 1.dp,
                            borderColor
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = when {
                                    quizState.isAnswered && isCorrectOption -> CorrectEmerald
                                    quizState.isAnswered && isSelected -> WrongCrimson
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                },
                                shape = CircleShape,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (quizState.isAnswered && isCorrectOption) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "إجابة صحيحة",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (quizState.isAnswered && isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "إجابة خاطئة",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Text(
                                            text = optionLetters.getOrElse(index) { "${index + 1}" },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }

                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (quizState.isAnswered && isCorrectOption) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isEliminated && !quizState.isAnswered -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    quizState.isAnswered && isCorrectOption -> Color(0xFF0A3622)
                                    quizState.isAnswered && isSelected -> Color(0xFF58151C)
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = quizState.isAnswered,
                enter = fadeIn() + slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { it / 4 }
                )
            ) {
                val isCorrect = quizState.selectedOption == phrase.correctMeaning
                val breakdown = quizState.lastAnswerBreakdown
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("answer_explanation_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = quizState.feedbackMessage.ifBlank {
                                    if (isCorrect) "🎉 كفو! إجابة صحيحة" else "😅 قريبة!"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCorrect) CorrectEmerald else WrongCrimson,
                                modifier = Modifier.weight(1f)
                            )

                            if (isCorrect && breakdown != null) {
                                Surface(
                                    color = CorrectEmeraldContainer,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = "+${breakdown.total} نقطة",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF0A3622),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        if (isCorrect && breakdown != null && (breakdown.streakBonus > 0 || breakdown.speedBonus > 0)) {
                            val parts = buildList {
                                add("+${breakdown.basePoints} أساسي")
                                if (breakdown.streakBonus > 0) add("+${breakdown.streakBonus} سلسلة 🔥")
                                if (breakdown.speedBonus > 0) add("+${breakdown.speedBonus} سرعة ⚡")
                            }
                            Text(
                                text = parts.joinToString("  •  "),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${phrase.country.flagEmoji} تنتمي إلى: ${phrase.country.arabicName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (phrase.sharedCountries.isNotEmpty()) {
                                    val sharedText = phrase.sharedCountries.joinToString("، ") {
                                        "${it.flagEmoji} ${it.shortName}"
                                    }
                                    Text(
                                        text = "شائعة أيضاً في: $sharedText",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Text(
                                    text = phrase.funExplanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "💬 مثال: «${phrase.exampleSentence}»",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val endForNoMistakes = quizState.mode == ChallengeMode.NO_MISTAKES && !isCorrect
                        val isLast = endForNoMistakes || (quizState.currentIndex + 1 >= quizState.questions.size)

                        Button(
                            onClick = onNext,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quiz_next_button"),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Text(
                                text = stringResource(if (isLast) R.string.finish_round else R.string.next_question),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
