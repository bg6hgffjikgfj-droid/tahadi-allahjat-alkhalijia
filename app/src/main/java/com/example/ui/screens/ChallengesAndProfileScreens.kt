package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.UserProgress
import com.example.model.ChallengeLevel
import com.example.model.ChallengeMode
import com.example.model.DailyChallengeItem
import com.example.model.GulfCountry
import com.example.model.PlayerTitle
import com.example.ui.components.SponsoredAdCard
import com.example.ui.components.SponsoredAdPlacement
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.CorrectEmeraldContainer

@Composable
fun ChallengesScreen(
    progress: UserProgress,
    onClaimChallenge: (DailyChallengeItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSponsoredAd by rememberSaveable { mutableStateOf(true) }
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "التحديات اليومية وأفضل النتائج",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "أكمل مهام اليوم واستعرض سجلاتك المميزة في تحدي اللهجات",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BestScoreMini("أعلى جولة", "${progress.bestRoundPoints} ن")
                        BestScoreMini("أعلى دقة", "${progress.bestAccuracyPercent}%")
                        BestScoreMini("صمود بلا خطأ", "${progress.bestSurvivalCount}")
                        BestScoreMini("انتصارات متتالية", "${progress.bestWinStreak}")
                    }
                }
            }

            items(progress.dailyChallenges, key = { it.id }) { challenge ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                                text = challenge.titleAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "+${challenge.rewardPoints} نقطة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Text(
                            text = challenge.descriptionAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val ratio = (challenge.progress.toFloat() / challenge.target.toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = if (challenge.isCompleted) CorrectEmerald else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(
                                text = "${challenge.progress} / ${challenge.target}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (challenge.isClaimed) {
                            Surface(
                                color = CorrectEmeraldContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✅ تم استلام المكافأة بنجاح",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CorrectEmerald,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else if (challenge.isCompleted) {
                            Button(
                                onClick = { onClaimChallenge(challenge) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("claim_daily_${challenge.id}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CorrectEmerald
                                )
                            ) {
                                Text(
                                    text = "استلم الجائزة (+${challenge.rewardPoints} نقطة) 🎁",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }

            if (showSponsoredAd) {
                item {
                    SponsoredAdCard(
                        placement = SponsoredAdPlacement.CHALLENGES,
                        onDismiss = { showSponsoredAd = false }
                    )
                }
            }

            item {
                Text(
                    text = "سجل الجولات الأخيرة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (progress.recentRounds.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = "لم تلعب أي جولة بعد. ابدأ التحدي الآن لتظهر نتائجك هنا!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(progress.recentRounds, key = { it.id }) { round ->
                    val modeTitle = ChallengeMode.entries.find { it.id == round.modeId }?.titleAr
                    val levelTitle = ChallengeLevel.entries.find { it.id == round.levelId }?.titleAr ?: round.levelId
                    val titleText = if (round.modeId == ChallengeMode.LEVEL_STANDARD.id || modeTitle == null) {
                        levelTitle
                    } else {
                        modeTitle
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = titleText,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${round.countryFilter ?: "جميع دول الخليج"} • ${round.correctCount}/${round.totalCount} صحيحة",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = if (round.isPerfect) CorrectEmeraldContainer else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "+${round.pointsEarned} نقطة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (round.isPerfect) CorrectEmerald else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun BestScoreMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun ProfileScreen(
    progress: UserProgress,
    onToggleReminder: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTitle = progress.currentTitle
    val nextTitle = progress.nextTitle

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleReminder(granted)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${currentTitle.badgeEmoji} ${currentTitle.titleAr}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = currentTitle.descriptionAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "مجموع النقاط: ${progress.totalPoints} نقطة",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (nextTitle != null) {
                            val span = (nextTitle.minPoints - currentTitle.minPoints).coerceAtLeast(1)
                            val done = (progress.totalPoints - currentTitle.minPoints).coerceAtLeast(0)
                            val ratio = (done.toFloat() / span.toFloat()).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surface
                            )
                            Text(
                                text = "متبقي ${nextTitle.minPoints - progress.totalPoints} نقطة للوصول إلى لقب: ${nextTitle.badgeEmoji} ${nextTitle.titleAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard("الجولات", "${progress.roundsCompleted}", Modifier.weight(1f))
                    ProfileStatCard("نسبة الدقة", "${progress.overallAccuracyPercent}%", Modifier.weight(1f))
                    ProfileStatCard("أفضل سلسلة", "${progress.bestStreak}x", Modifier.weight(1f))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard("سلسلة الفوز", "${progress.bestWinStreak}", Modifier.weight(1f))
                    ProfileStatCard("جولات مثالية", "${progress.perfectRounds}", Modifier.weight(1f))
                    ProfileStatCard("العبارات", "${progress.discoveredPhraseIds.size}/120", Modifier.weight(1f))
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🔔 تذكير يومي اختياري",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "إشعار لطيف مساء كل يوم لتحدي وعبارة جديدة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = progress.reminderEnabled,
                            onCheckedChange = { wantEnabled ->
                                if (!wantEnabled) {
                                    onToggleReminder(false)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onToggleReminder(true)
                                    } else {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    onToggleReminder(true)
                                }
                            },
                            modifier = Modifier.testTag("optional_reminder_switch")
                        )
                    }
                }
            }

            item {
                Text(
                    text = "سُلّم الألقاب الخليجية",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(PlayerTitle.entries) { title ->
                val achieved = progress.totalPoints >= title.minPoints
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (achieved) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = title.badgeEmoji, style = MaterialTheme.typography.headlineMedium)
                            Column {
                                Text(
                                    text = title.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${title.minPoints}+ نقطة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = if (achieved) "✅ مفتوح" else "🔒 مغلق",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (achieved) CorrectEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                val allBadges = progress.allBadges()
                Text(
                    text = "الشارات والإنجازات النادرة والسرية (${progress.unlockedBadgeIds.size} / ${allBadges.size})",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(progress.allBadges().chunked(2)) { rowBadges ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowBadges.forEach { badge ->
                        val hiddenSecret = badge.isSecret && !badge.isUnlocked
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.dp,
                                    color = if (badge.isUnlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = MaterialTheme.shapes.medium
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (badge.isUnlocked) {
                                    MaterialTheme.colorScheme.surface
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when {
                                            badge.isUnlocked -> badge.emoji
                                            badge.isSecret -> "🤫"
                                            else -> "🔒"
                                        },
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                    if (badge.isRare || badge.isSecret) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (badge.isSecret) "سري" else "نادر",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (hiddenSecret) "إنجاز سري" else badge.titleAr,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = if (hiddenSecret) "اكتشفه أثناء اللعب والمفاجآت!" else badge.descriptionAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "خريطة دول الخليج الست",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GulfCountry.entries.forEach { country ->
                            val mastered = country.name in progress.masteredCountries
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${country.flagEmoji} ${country.arabicName}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = if (mastered) "تمت زيارتها ✅" else "بانتظار التحدي",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (mastered) CorrectEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
