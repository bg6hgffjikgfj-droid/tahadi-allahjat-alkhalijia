package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DialectCatalog
import com.example.data.UserProgress
import com.example.model.ChallengeLevel
import com.example.model.ChallengeMode
import com.example.model.GulfCountry
import com.example.model.ThemePreference
import com.example.ui.IncomingChallengeBanner
import com.example.ui.components.SponsoredAdCard
import com.example.ui.components.SponsoredAdPlacement
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    progress: UserProgress,
    selectedCountry: GulfCountry?,
    incomingChallenge: IncomingChallengeBanner?,
    showBreakSuggestion: Boolean,
    onDismissBreakSuggestion: () -> Unit,
    onAcceptIncomingChallenge: (IncomingChallengeBanner) -> Unit,
    onDismissIncomingChallenge: () -> Unit,
    onSelectCountry: (GulfCountry?) -> Unit,
    onToggleSound: () -> Unit,
    onCycleTheme: () -> Unit,
    onStartLevel: (ChallengeLevel) -> Unit,
    onStartMode: (ChallengeMode, GulfCountry?) -> Unit,
    onStartQuickRandom: () -> Unit,
    onOpenTwoPlayerSetup: () -> Unit,
    onOpenDailyPhraseAndBox: () -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onNavigateToChallenges: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToBestScores: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showSponsoredAd by rememberSaveable { mutableStateOf(true) }
    val extraTopItems = (if (incomingChallenge != null) 1 else 0) + (if (showBreakSuggestion) 1 else 0)
    val countriesIndex = extraTopItems + 2
    val levelsIndex = extraTopItems + 4

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (incomingChallenge != null) {
                item {
                    IncomingChallengeCard(
                        banner = incomingChallenge,
                        onAccept = { onAcceptIncomingChallenge(incomingChallenge) },
                        onDismiss = onDismissIncomingChallenge
                    )
                }
            }

            if (showBreakSuggestion) {
                item {
                    MindfulBreakCard(onDismiss = onDismissBreakSuggestion)
                }
            }

            // 1, 2, 3: App Logo & Name, Welcome Greeting, Points/Level Counter, Start Challenge CTA
            item {
                HeroHeaderCard(
                    progress = progress,
                    onToggleSound = onToggleSound,
                    onCycleTheme = onCycleTheme,
                    onStartQuickRandom = onStartQuickRandom
                )
            }

            // Quick Hub Grid (Items 5-11 from Home Checklist)
            item {
                HomeQuickMenuGrid(
                    canSpinWheel = progress.canSpinWheelToday,
                    canOpenSurprise = progress.canOpenSurpriseBoxToday,
                    onScrollToCountries = { scope.launch { listState.animateScrollToItem(countriesIndex) } },
                    onOpenTwoPlayer = onOpenTwoPlayerSetup,
                    onOpenDaily = onOpenDailyPhraseAndBox,
                    onScrollToLevels = { scope.launch { listState.animateScrollToItem(levelsIndex) } },
                    onNavigateToAchievements = onNavigateToAchievements,
                    onOpenLuckyWheel = onOpenLuckyWheel,
                    onNavigateToBestScores = onNavigateToBestScores,
                    onOpenHowToPlay = onOpenHowToPlay,
                    onNavigateToChallenges = onNavigateToChallenges
                )
            }

            // 4. Choose Your GCC Country (Interactive 6 GCC Country Cards)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اختر دولتك الخليجية",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (selectedCountry != null) {
                            TextButton(onClick = { onSelectCountry(null) }) {
                                Text("الكل 🌴")
                            }
                        }
                    }

                    val rows = GulfCountry.entries.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { country ->
                                    CountryCard(
                                        country = country,
                                        isSelected = selectedCountry == country,
                                        onClick = {
                                            onSelectCountry(country)
                                            onStartMode(ChallengeMode.COUNTRY, country)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 6: Interactive Competition Modes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "أوضاع المنافسة والتحدي",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val specialModes = listOf(
                        ChallengeMode.RANDOM,
                        ChallengeMode.TEN_QUESTIONS,
                        ChallengeMode.TWENTY_QUESTIONS,
                        ChallengeMode.SPEED,
                        ChallengeMode.NO_MISTAKES,
                        ChallengeMode.WHO_KNOWS_GULF,
                        ChallengeMode.TWO_PLAYER
                    )
                    specialModes.chunked(2).forEach { modePair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            modePair.forEach { mode ->
                                ModeTileCard(
                                    mode = mode,
                                    onClick = {
                                        if (mode == ChallengeMode.TWO_PLAYER) {
                                            onOpenTwoPlayerSetup()
                                        } else {
                                            onStartMode(mode, selectedCountry)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (modePair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Levels Header (index 4 or 5 depending on conditional cards; handled safely)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مستويات التحدي الخمسة",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "${ChallengeLevel.entries.count { progress.isLevelUnlocked(it) }} / ${ChallengeLevel.entries.size} مفتوحة",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            items(ChallengeLevel.entries, key = { it.id }) { level ->
                val isUnlocked = progress.isLevelUnlocked(level)
                ChallengeLevelCard(
                    level = level,
                    isUnlocked = isUnlocked,
                    currentPoints = progress.totalPoints,
                    onClick = { if (isUnlocked) onStartLevel(level) }
                )
            }

            if (showSponsoredAd) {
                item {
                    SponsoredAdCard(
                        placement = SponsoredAdPlacement.HOME,
                        onDismiss = { showSponsoredAd = false }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun HeroHeaderCard(
    progress: UserProgress,
    onToggleSound: () -> Unit,
    onCycleTheme: () -> Unit,
    onStartQuickRandom: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gulf_hero),
                    contentDescription = stringResource(R.string.app_full_title),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.56f),
                                    Color.Black.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.78f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = progress.currentTitle.badgeEmoji)
                            Text(
                                text = "${progress.currentTitle.titleAr} • ${progress.totalPoints} نقطة",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.45f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = onCycleTheme,
                                modifier = Modifier.testTag("toggle_theme_button")
                            ) {
                                Icon(
                                    imageVector = when (progress.themePreference) {
                                        ThemePreference.DARK -> Icons.Default.DarkMode
                                        ThemePreference.LIGHT -> Icons.Default.LightMode
                                        ThemePreference.SYSTEM -> Icons.Default.WbSunny
                                    },
                                    contentDescription = "تبديل المظهر: ${progress.themePreference.labelAr}",
                                    tint = Color.White
                                )
                            }
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.45f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = onToggleSound,
                                modifier = Modifier.testTag("toggle_sound_button")
                            ) {
                                Icon(
                                    imageVector = if (progress.soundEnabled) {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    },
                                    contentDescription = stringResource(
                                        if (progress.soundEnabled) R.string.sound_on else R.string.sound_off
                                    ),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_app_icon_fg),
                        contentDescription = "شعار التطبيق",
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.app_full_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = DialectCatalog.funnyHomeGreeting(progress.totalPoints),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 2
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartQuickRandom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("quick_random_play_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ابدأ التحدي الآن",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeQuickMenuGrid(
    canSpinWheel: Boolean,
    canOpenSurprise: Boolean,
    onScrollToCountries: () -> Unit,
    onOpenTwoPlayer: () -> Unit,
    onOpenDaily: () -> Unit,
    onScrollToLevels: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onNavigateToBestScores: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onNavigateToChallenges: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickHubButton(
                title = "اختر دولتك",
                emoji = "🇸🇦🇦🇪",
                onClick = onScrollToCountries,
                modifier = Modifier.weight(1f).testTag("hub_choose_country")
            )
            QuickHubButton(
                title = "تحدي الأصدقاء",
                emoji = "⚔️",
                onClick = onOpenTwoPlayer,
                modifier = Modifier.weight(1f).testTag("hub_challenge_friends")
            )
            QuickHubButton(
                title = "تحدي اليوم",
                emoji = if (canOpenSurprise) "🎁" else "☀️",
                highlight = canOpenSurprise,
                onClick = onOpenDaily,
                modifier = Modifier.weight(1f).testTag("hub_daily_phrase")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickHubButton(
                title = "المستويات",
                emoji = "🎯",
                onClick = onScrollToLevels,
                modifier = Modifier.weight(1f).testTag("hub_levels")
            )
            QuickHubButton(
                title = "عجلة الحظ",
                emoji = "🎡",
                highlight = canSpinWheel,
                onClick = onOpenLuckyWheel,
                modifier = Modifier.weight(1f).testTag("hub_lucky_wheel")
            )
            QuickHubButton(
                title = "الإنجازات",
                emoji = "🏅",
                onClick = onNavigateToAchievements,
                modifier = Modifier.weight(1f).testTag("hub_achievements")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickHubButton(
                title = "أفضل نتائجك",
                icon = Icons.Default.Leaderboard,
                onClick = onNavigateToBestScores,
                modifier = Modifier.weight(1f).testTag("hub_best_scores")
            )
            QuickHubButton(
                title = "مهام اليوم",
                icon = Icons.Default.EmojiEvents,
                onClick = onNavigateToChallenges,
                modifier = Modifier.weight(1f).testTag("hub_daily_tasks")
            )
            QuickHubButton(
                title = "كيفية اللعب",
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                onClick = onOpenHowToPlay,
                modifier = Modifier.weight(1f).testTag("hub_how_to_play")
            )
        }
    }
}

@Composable
private fun QuickHubButton(
    title: String,
    modifier: Modifier = Modifier,
    emoji: String? = null,
    icon: ImageVector? = null,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(78.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (highlight) 1.5.dp else 1.dp,
            color = if (highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (emoji != null) {
                Text(text = emoji, style = MaterialTheme.typography.titleLarge)
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CountryCard(
    country: GulfCountry,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag("country_card_${country.name.lowercase()}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                country.accentColor.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) country.accentColor else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = country.flagEmoji,
                style = MaterialTheme.typography.headlineMedium
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = country.shortName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "20 عبارة محلية",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ModeTileCard(
    mode: ChallengeMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag("mode_card_${mode.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = mode.emoji, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = mode.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = mode.subtitleAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun IncomingChallengeCard(
    banner: IncomingChallengeBanner,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "⚔️ وصلك تحدٍ من صديق!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            val targetText = banner.targetScorePercent?.let { "النتيجة المطلوب كسرها: $it%" } ?: "ابدأ التحدي المباشر الآن!"
            Text(
                text = "${banner.mode.emoji} ${banner.mode.titleAr} • $targetText",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAccept) { Text("اقبل التحدي!") }
                OutlinedButton(onClick = onDismiss) { Text("تجاهل") }
            }
        }
    }
}

@Composable
private fun MindfulBreakCard(onDismiss: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "☕ استراحة قهوة اختيارية! لعبت عدة جولات متتالية — يمكنك إكمال التحدي أو أخذ راحة خفيفة.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            TextButton(onClick = onDismiss) { Text("شكراً") }
        }
    }
}

@Composable
private fun ChallengeLevelCard(
    level: ChallengeLevel,
    isUnlocked: Boolean,
    currentPoints: Int,
    onClick: () -> Unit
) {
    val containerColor = if (isUnlocked) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level_card_${level.id}")
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = isUnlocked, onClick = onClick)
            .border(
                width = 1.dp,
                color = if (isUnlocked) {
                    MaterialTheme.colorScheme.outline
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                },
                shape = MaterialTheme.shapes.medium
            ),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (isUnlocked) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isUnlocked) {
                                    when (level) {
                                        ChallengeLevel.LAUGH_GUESS -> Icons.Default.EmojiEvents
                                        ChallengeLevel.IMPOSSIBLE -> Icons.Default.Bolt
                                        else -> Icons.Default.PlayArrow
                                    }
                                } else {
                                    Icons.Default.Lock
                                },
                                contentDescription = null,
                                tint = if (isUnlocked) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    Column {
                        Text(
                            text = level.titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = level.subtitleAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isUnlocked) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "العب الآن",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Text(
                text = level.descriptionAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LabelBadge(
                    icon = Icons.Default.CheckCircle,
                    text = "${level.questionCount} عبارات"
                )
                LabelBadge(
                    icon = Icons.Default.Timer,
                    text = level.secondsPerQuestion?.let { "$it ثانية/سؤال" } ?: "بدون مؤقت"
                )
                if (level.hasFiftyFiftyHint) {
                    LabelBadge(
                        icon = Icons.Default.Bolt,
                        text = "مساعدة 50:50"
                    )
                }
            }

            if (!isUnlocked && level.requiredPoints > 0) {
                val ratio = (currentPoints.toFloat() / level.requiredPoints.toFloat()).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "🔒 ${level.unlockRequirementAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LabelBadge(
    icon: ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
