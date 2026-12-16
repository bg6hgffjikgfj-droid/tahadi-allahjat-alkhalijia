package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserProgress
import com.example.share.ShareHelper
import com.example.ui.RoundSummary
import com.example.ui.components.ConfettiCanvas
import com.example.ui.components.SponsoredAdCard
import com.example.ui.components.SponsoredAdPlacement
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.CorrectEmeraldContainer

@Composable
fun ResultScreen(
    summary: RoundSummary,
    progress: UserProgress,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSponsoredAd by remember(summary) { mutableStateOf(true) }
    val accuracyPercent = if (summary.totalCount > 0) {
        ((summary.correctCount * 100f) / summary.totalCount).toInt()
    } else 0
    val isVictory = summary.isTwoPlayer || accuracyPercent >= 50
    val resultShareText = ShareHelper.buildResultShareText(summary)
    val friendChallengeText = ShareHelper.buildFriendChallengeText(summary)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_trophy_celebration),
                        contentDescription = "احتفالية الفوز",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop
                    )

                    if (summary.isTwoPlayer) {
                        val headline = when {
                            summary.player1Score > summary.player2Score -> "🏆 الفائز: ${summary.player1Name}!"
                            summary.player2Score > summary.player1Score -> "🏆 الفائز: ${summary.player2Name}!"
                            else -> "🤝 تعادل خليجي مثير!"
                        }
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatChip(
                                title = "${summary.player1Name} (${summary.player1Correct} صح)",
                                value = "${summary.player1Score} ن",
                                modifier = Modifier.weight(1f)
                            )
                            StatChip(
                                title = "${summary.player2Name} (${summary.player2Correct} صح)",
                                value = "${summary.player2Score} ن",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Text(
                            text = when {
                                summary.perfectBonus > 0 -> "🏆 جولة مثالية بلا أخطاء!"
                                accuracyPercent >= 80 -> "🔥 أسطوري! نتيجتك $accuracyPercent%"
                                isVictory -> "🎉 كفو والله! أداء رائع ($accuracyPercent%)"
                                else -> "💪 محاولة طيبة ($accuracyPercent%)، جرب مرة ثانية!"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )

                        summary.targetScoreToBeat?.let { target ->
                            val beatIt = accuracyPercent > target
                            Surface(
                                color = if (beatIt) CorrectEmeraldContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (beatIt) {
                                        "🥇 كفو! تفوقت على نتيجة صديقك ($target%)"
                                    } else {
                                        "😅 صديقك جاب $target% — جرب مرة ثانية وغلبه!"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Text(
                            text = "${summary.correctCount} من ${summary.totalCount} إجابات صحيحة",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatChip(
                                title = "النقاط المكتسبة",
                                value = "+${summary.totalPointsEarned}",
                                modifier = Modifier.weight(1f)
                            )
                            StatChip(
                                title = "أعلى سلسلة",
                                value = "${summary.maxStreak}x 🔥",
                                modifier = Modifier.weight(1f)
                            )
                            StatChip(
                                title = "إجابات سريعة",
                                value = "${summary.fastAnswersCount} ⚡",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (summary.perfectBonus > 0) {
                        Surface(
                            color = CorrectEmeraldContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "✨ مكافأة الجولة بدون أخطاء: +${summary.perfectBonus} نقطة إضافية!",
                                style = MaterialTheme.typography.labelLarge,
                                color = CorrectEmerald,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (summary.promotedTitle != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎖️ ترقية لقب جديد!",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "${summary.promotedTitle.badgeEmoji} ${summary.promotedTitle.titleAr}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (summary.newlyUnlockedLevels.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🔓 تم فتح مستويات جديدة:",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        summary.newlyUnlockedLevels.forEach { lvl ->
                            Text(
                                text = "• ${lvl.titleAr}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            if (summary.newlyUnlockedBadgeIds.isNotEmpty()) {
                val badgeNames = progress.allBadges()
                    .filter { it.id in summary.newlyUnlockedBadgeIds }
                    .joinToString("  •  ") { "${it.emoji} ${it.titleAr}" }
                if (badgeNames.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = "🏅 شارات جديدة: $badgeNames",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Section 7: Viral Sharing Panel
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🚀 شارك نتيجتك وتحدَّ أصدقاءك!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { ShareHelper.shareViaSystem(context, resultShareText, "مشاركة النتيجة") },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("result_share_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مشاركة النتيجة")
                        }

                        Button(
                            onClick = { ShareHelper.shareViaSystem(context, friendChallengeText, "تحدَّ أصدقاءك") },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("result_challenge_friends_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.SportsKabaddi, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تحدَّ أصدقاءك")
                        }
                    }

                    summary.hardestPhrase?.let { hardest ->
                        OutlinedButton(
                            onClick = {
                                val text = ShareHelper.buildHardestPhraseText(hardest, summary.mode)
                                ShareHelper.shareViaSystem(context, text, "مشاركة أصعب عبارة")
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("result_share_hardest_button")
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("شارك أصعب عبارة: «${hardest.phrase}»")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { ShareHelper.shareToWhatsApp(context, resultShareText) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("share_whatsapp_button")
                        ) {
                            Text("واتساب")
                        }
                        OutlinedButton(
                            onClick = { ShareHelper.shareToTelegram(context, resultShareText) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("share_telegram_button")
                        ) {
                            Text("تليجرام")
                        }
                        OutlinedButton(
                            onClick = { ShareHelper.shareToFacebook(context, resultShareText) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("share_facebook_button")
                        ) {
                            Text("فيسبوك")
                        }
                    }
                }
            }

            if (showSponsoredAd) {
                SponsoredAdCard(
                    placement = SponsoredAdPlacement.RESULT,
                    onDismiss = { showSponsoredAd = false }
                )
            }

            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("result_play_again_button")
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "العب جولة جديدة", style = MaterialTheme.typography.titleMedium)
            }

            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("result_home_button")
            ) {
                Icon(imageVector = Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("العودة للرئيسية")
            }
        }

        ConfettiCanvas(isPlaying = isVictory)
    }
}

@Composable
private fun StatChip(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
