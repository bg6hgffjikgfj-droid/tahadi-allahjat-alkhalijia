package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BadgeItem
import com.example.model.ChallengeLevel
import com.example.model.ChallengeMode
import com.example.model.DailyChallengeItem
import com.example.model.GulfCountry
import com.example.model.PlayerTitle
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "gulf_dialects_prefs")

data class UserProgress(
    val totalPoints: Int = 0,
    val roundsCompleted: Int = 0,
    val perfectRounds: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val totalQuestionsAnswered: Int = 0,
    val fastAnswersCount: Int = 0,
    val bestStreak: Int = 0,
    val winStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val bestRoundPoints: Int = 0,
    val bestAccuracyPercent: Int = 0,
    val bestSurvivalCount: Int = 0,
    val soundEnabled: Boolean = true,
    val reminderEnabled: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val canSpinWheelToday: Boolean = true,
    val canOpenSurpriseBoxToday: Boolean = true,
    val masteredCountries: Set<String> = emptySet(),
    val discoveredPhraseIds: Set<Int> = emptySet(),
    val unlockedBadgeIds: Set<String> = emptySet(),
    val dailyChallenges: List<DailyChallengeItem> = emptyList(),
    val recentRounds: List<RoundHistoryEntity> = emptyList()
) {
    val currentTitle: PlayerTitle get() = PlayerTitle.forPoints(totalPoints)
    val nextTitle: PlayerTitle? get() = PlayerTitle.nextTitle(totalPoints)
    val overallAccuracyPercent: Int
        get() = if (totalQuestionsAnswered <= 0) 0 else {
            ((totalCorrectAnswers.toFloat() / totalQuestionsAnswered.toFloat()) * 100f).toInt()
        }

    fun isLevelUnlocked(level: ChallengeLevel): Boolean {
        return totalPoints >= level.requiredPoints || roundsCompleted >= level.requiredRoundsCompleted
    }

    fun allBadges(): List<BadgeItem> = listOf(
        BadgeItem(
            id = "first_win",
            titleAr = "أول خطوة",
            descriptionAr = "أكمل أول جولة في تحدي اللهجات",
            emoji = "🌟",
            isUnlocked = "first_win" in unlockedBadgeIds
        ),
        BadgeItem(
            id = "streak_5",
            titleAr = "سلسلة نارية",
            descriptionAr = "حقق 5 إجابات صحيحة متتالية",
            emoji = "🔥",
            isUnlocked = "streak_5" in unlockedBadgeIds
        ),
        BadgeItem(
            id = "speed_demon",
            titleAr = "برق الخليج",
            descriptionAr = "أجب خلال 5 ثوانٍ 3 مرات",
            emoji = "⚡",
            isUnlocked = "speed_demon" in unlockedBadgeIds
        ),
        BadgeItem(
            id = "perfect_round",
            titleAr = "علامة كاملة",
            descriptionAr = "أكمل جولة كاملة بدون أي خطأ",
            emoji = "💎",
            isUnlocked = "perfect_round" in unlockedBadgeIds
        ),
        BadgeItem(
            id = "gcc_traveler",
            titleAr = "رحالة الخليج",
            descriptionAr = "أجب بشكل صحيح من دول الخليج الست جميعها",
            emoji = "🧭",
            isUnlocked = "gcc_traveler" in unlockedBadgeIds
        ),
        BadgeItem(
            id = "daily_hero",
            titleAr = "بطل اليومي",
            descriptionAr = "أتمم تحدياً يومياً واستلم جائزته",
            emoji = "🏆",
            isUnlocked = "daily_hero" in unlockedBadgeIds
        ),
        BadgeItem(
            id = "rare_survivor",
            titleAr = "الناجي الأسطوري",
            descriptionAr = "تجاوز 8 إجابات صحيحة في تحدي بدون أخطاء",
            emoji = "🛡️",
            isUnlocked = "rare_survivor" in unlockedBadgeIds,
            isRare = true
        ),
        BadgeItem(
            id = "rare_two_player",
            titleAr = "زعيم الديوانية",
            descriptionAr = "العب تحدي المنافسة بين شخصين على نفس الجهاز",
            emoji = "⚔️",
            isUnlocked = "rare_two_player" in unlockedBadgeIds,
            isRare = true
        ),
        BadgeItem(
            id = "secret_ten_streak",
            titleAr = "قناص العشرة",
            descriptionAr = "حقق 10 إجابات صحيحة متتالية دون توقف",
            emoji = "🎯",
            isUnlocked = "secret_ten_streak" in unlockedBadgeIds,
            isSecret = true,
            isRare = true
        ),
        BadgeItem(
            id = "secret_night_owl",
            titleAr = "ساهر الليل الخليجي",
            descriptionAr = "أكمل جولة بعد الساعة 10 مساءً",
            emoji = "🌙",
            isUnlocked = "secret_night_owl" in unlockedBadgeIds,
            isSecret = true
        )
    )
}

class ProgressRepository(private val context: Context) {
    private val roundHistoryDao = AppDatabase.getInstance(context).roundHistoryDao()

    private object Keys {
        val TOTAL_POINTS = intPreferencesKey("total_points")
        val ROUNDS_COMPLETED = intPreferencesKey("rounds_completed")
        val PERFECT_ROUNDS = intPreferencesKey("perfect_rounds")
        val TOTAL_CORRECT = intPreferencesKey("total_correct")
        val TOTAL_ANSWERED = intPreferencesKey("total_answered")
        val FAST_ANSWERS = intPreferencesKey("fast_answers")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val WIN_STREAK = intPreferencesKey("win_streak")
        val BEST_WIN_STREAK = intPreferencesKey("best_win_streak")
        val BEST_ROUND_POINTS = intPreferencesKey("best_round_points")
        val BEST_ACCURACY = intPreferencesKey("best_accuracy")
        val BEST_SURVIVAL = intPreferencesKey("best_survival")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val THEME_PREF = stringPreferencesKey("theme_pref")
        val LAST_WHEEL_DATE = stringPreferencesKey("last_wheel_date")
        val LAST_BOX_DATE = stringPreferencesKey("last_box_date")
        val MASTERED_COUNTRIES = stringSetPreferencesKey("mastered_countries")
        val DISCOVERED_PHRASES = stringSetPreferencesKey("discovered_phrases")
        val UNLOCKED_BADGES = stringSetPreferencesKey("unlocked_badges")
        val DAILY_DATE = stringPreferencesKey("daily_date")
        val DAILY_CORRECT = intPreferencesKey("daily_correct")
        val DAILY_PERFECT = intPreferencesKey("daily_perfect")
        val DAILY_COUNTRY_CORRECT = intPreferencesKey("daily_country_correct")
        val DAILY_CLAIMED_IDS = stringSetPreferencesKey("daily_claimed_ids")
    }

    private fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    }

    private fun dailyFeaturedCountry(): GulfCountry {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val countries = GulfCountry.entries
        return countries[dayOfYear % countries.size]
    }

    val progressFlow: Flow<UserProgress> = combine(
        context.gameDataStore.data,
        roundHistoryDao.observeRecentRounds()
    ) { prefs, recentRounds ->
        val today = todayDateKey()
        val storedDate = prefs[Keys.DAILY_DATE]
        val isSameDay = storedDate == today

        val dailyCorrect = if (isSameDay) prefs[Keys.DAILY_CORRECT] ?: 0 else 0
        val dailyPerfect = if (isSameDay) prefs[Keys.DAILY_PERFECT] ?: 0 else 0
        val dailyCountryCorrect = if (isSameDay) prefs[Keys.DAILY_COUNTRY_CORRECT] ?: 0 else 0
        val dailyClaimed = if (isSameDay) prefs[Keys.DAILY_CLAIMED_IDS] ?: emptySet() else emptySet()
        val featuredCountry = dailyFeaturedCountry()

        val themeRaw = prefs[Keys.THEME_PREF] ?: ThemePreference.SYSTEM.key
        val themePref = ThemePreference.entries.firstOrNull { it.key == themeRaw } ?: ThemePreference.SYSTEM

        val dailyList = listOf(
            DailyChallengeItem(
                id = "daily_5_correct",
                titleAr = "نجم المجلس اليومي",
                descriptionAr = "أجب عن 5 عبارات خليجية بشكل صحيح اليوم",
                rewardPoints = 40,
                progress = dailyCorrect.coerceAtMost(5),
                target = 5,
                isClaimed = "daily_5_correct" in dailyClaimed
            ),
            DailyChallengeItem(
                id = "daily_country_focus",
                titleAr = "سفير ${featuredCountry.shortName} ${featuredCountry.flagEmoji}",
                descriptionAr = "خمّن 3 عبارات من ${featuredCountry.arabicName} اليوم",
                rewardPoints = 50,
                progress = dailyCountryCorrect.coerceAtMost(3),
                target = 3,
                isClaimed = "daily_country_focus" in dailyClaimed
            ),
            DailyChallengeItem(
                id = "daily_perfect",
                titleAr = "جولة بلا زلة",
                descriptionAr = "أكمل جولة واحدة اليوم بدون أي خطأ",
                rewardPoints = 60,
                progress = dailyPerfect.coerceAtMost(1),
                target = 1,
                isClaimed = "daily_perfect" in dailyClaimed
            )
        )

        UserProgress(
            totalPoints = prefs[Keys.TOTAL_POINTS] ?: 0,
            roundsCompleted = prefs[Keys.ROUNDS_COMPLETED] ?: 0,
            perfectRounds = prefs[Keys.PERFECT_ROUNDS] ?: 0,
            totalCorrectAnswers = prefs[Keys.TOTAL_CORRECT] ?: 0,
            totalQuestionsAnswered = prefs[Keys.TOTAL_ANSWERED] ?: 0,
            fastAnswersCount = prefs[Keys.FAST_ANSWERS] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            winStreak = prefs[Keys.WIN_STREAK] ?: 0,
            bestWinStreak = prefs[Keys.BEST_WIN_STREAK] ?: 0,
            bestRoundPoints = prefs[Keys.BEST_ROUND_POINTS] ?: 0,
            bestAccuracyPercent = prefs[Keys.BEST_ACCURACY] ?: 0,
            bestSurvivalCount = prefs[Keys.BEST_SURVIVAL] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            themePreference = themePref,
            canSpinWheelToday = prefs[Keys.LAST_WHEEL_DATE] != today,
            canOpenSurpriseBoxToday = prefs[Keys.LAST_BOX_DATE] != today,
            masteredCountries = prefs[Keys.MASTERED_COUNTRIES] ?: emptySet(),
            discoveredPhraseIds = (prefs[Keys.DISCOVERED_PHRASES] ?: emptySet())
                .mapNotNull { it.toIntOrNull() }
                .toSet(),
            unlockedBadgeIds = prefs[Keys.UNLOCKED_BADGES] ?: emptySet(),
            dailyChallenges = dailyList,
            recentRounds = recentRounds
        )
    }

    suspend fun toggleSound() {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = !(prefs[Keys.SOUND_ENABLED] ?: true)
        }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
        }
    }

    suspend fun cycleThemePreference(): ThemePreference {
        var next = ThemePreference.SYSTEM
        context.gameDataStore.edit { prefs ->
            val currentKey = prefs[Keys.THEME_PREF] ?: ThemePreference.SYSTEM.key
            val current = ThemePreference.entries.firstOrNull { it.key == currentKey } ?: ThemePreference.SYSTEM
            val all = ThemePreference.entries
            next = all[(all.indexOf(current) + 1) % all.size]
            prefs[Keys.THEME_PREF] = next.key
        }
        return next
    }

    suspend fun recordWheelSpinReward(points: Int): Boolean {
        val today = todayDateKey()
        val current = progressFlow.first()
        if (!current.canSpinWheelToday) return false
        context.gameDataStore.edit { prefs ->
            prefs[Keys.LAST_WHEEL_DATE] = today
            prefs[Keys.TOTAL_POINTS] = (prefs[Keys.TOTAL_POINTS] ?: 0) + points
        }
        return true
    }

    suspend fun recordSurpriseBoxReward(points: Int): Boolean {
        val today = todayDateKey()
        val current = progressFlow.first()
        if (!current.canOpenSurpriseBoxToday) return false
        context.gameDataStore.edit { prefs ->
            prefs[Keys.LAST_BOX_DATE] = today
            prefs[Keys.TOTAL_POINTS] = (prefs[Keys.TOTAL_POINTS] ?: 0) + points
        }
        return true
    }

    suspend fun recordRoundResult(
        level: ChallengeLevel,
        mode: ChallengeMode,
        countryFilter: GulfCountry?,
        correctCount: Int,
        totalCount: Int,
        pointsEarned: Int,
        maxStreakInRound: Int,
        fastAnswersInRound: Int,
        correctlyAnsweredCountries: Set<GulfCountry>,
        seenPhraseIds: Set<Int>
    ): List<String> {
        val today = todayDateKey()
        val isPerfect = correctCount == totalCount && totalCount > 0 && mode != ChallengeMode.NO_MISTAKES
        val isWin = totalCount > 0 && correctCount * 2 >= totalCount
        val accuracyPercent = if (totalCount > 0) ((correctCount * 100f) / totalCount).toInt() else 0
        val newlyUnlockedBadges = mutableListOf<String>()

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        context.gameDataStore.edit { prefs ->
            val prevPoints = prefs[Keys.TOTAL_POINTS] ?: 0
            val prevRounds = prefs[Keys.ROUNDS_COMPLETED] ?: 0
            val prevPerfect = prefs[Keys.PERFECT_ROUNDS] ?: 0
            val prevCorrect = prefs[Keys.TOTAL_CORRECT] ?: 0
            val prevAnswered = prefs[Keys.TOTAL_ANSWERED] ?: 0
            val prevFast = prefs[Keys.FAST_ANSWERS] ?: 0
            val prevBestStreak = prefs[Keys.BEST_STREAK] ?: 0
            val prevWinStreak = prefs[Keys.WIN_STREAK] ?: 0
            val prevBestWinStreak = prefs[Keys.BEST_WIN_STREAK] ?: 0
            val prevBestRoundPoints = prefs[Keys.BEST_ROUND_POINTS] ?: 0
            val prevBestAccuracy = prefs[Keys.BEST_ACCURACY] ?: 0
            val prevBestSurvival = prefs[Keys.BEST_SURVIVAL] ?: 0
            val prevCountries = prefs[Keys.MASTERED_COUNTRIES] ?: emptySet()
            val prevDiscovered = prefs[Keys.DISCOVERED_PHRASES] ?: emptySet()
            val prevBadges = prefs[Keys.UNLOCKED_BADGES] ?: emptySet()

            val newRounds = prevRounds + 1
            val newPerfect = prevPerfect + if (isPerfect) 1 else 0
            val newFast = prevFast + fastAnswersInRound
            val newBestStreak = maxOf(prevBestStreak, maxStreakInRound)
            val newWinStreak = if (isWin) prevWinStreak + 1 else 0
            val newBestWinStreak = maxOf(prevBestWinStreak, newWinStreak)
            val newCountries = prevCountries + correctlyAnsweredCountries.map { it.name }
            val newDiscovered = prevDiscovered + seenPhraseIds.map { it.toString() }

            val updatedBadges = prevBadges.toMutableSet()
            fun unlock(id: String) {
                if (updatedBadges.add(id)) newlyUnlockedBadges.add(id)
            }

            if (newRounds >= 1) unlock("first_win")
            if (newBestStreak >= 5) unlock("streak_5")
            if (newBestStreak >= 10) unlock("secret_ten_streak")
            if (newFast >= 3) unlock("speed_demon")
            if (isPerfect) unlock("perfect_round")
            if (newCountries.size >= GulfCountry.entries.size) unlock("gcc_traveler")
            if (mode == ChallengeMode.NO_MISTAKES && correctCount >= 8) unlock("rare_survivor")
            if (mode == ChallengeMode.TWO_PLAYER) unlock("rare_two_player")
            if (currentHour >= 22 || currentHour < 4) unlock("secret_night_owl")

            val storedDate = prefs[Keys.DAILY_DATE]
            val sameDay = storedDate == today
            val dCorrect = (if (sameDay) prefs[Keys.DAILY_CORRECT] ?: 0 else 0) + correctCount
            val dPerfect = (if (sameDay) prefs[Keys.DAILY_PERFECT] ?: 0 else 0) + if (isPerfect) 1 else 0
            val dCountry = if (sameDay) prefs[Keys.DAILY_COUNTRY_CORRECT] ?: 0 else 0
            val dClaimed = if (sameDay) prefs[Keys.DAILY_CLAIMED_IDS] ?: emptySet() else emptySet()

            prefs[Keys.TOTAL_POINTS] = prevPoints + pointsEarned
            prefs[Keys.ROUNDS_COMPLETED] = newRounds
            prefs[Keys.PERFECT_ROUNDS] = newPerfect
            prefs[Keys.TOTAL_CORRECT] = prevCorrect + correctCount
            prefs[Keys.TOTAL_ANSWERED] = prevAnswered + totalCount
            prefs[Keys.FAST_ANSWERS] = newFast
            prefs[Keys.BEST_STREAK] = newBestStreak
            prefs[Keys.WIN_STREAK] = newWinStreak
            prefs[Keys.BEST_WIN_STREAK] = newBestWinStreak
            prefs[Keys.BEST_ROUND_POINTS] = maxOf(prevBestRoundPoints, pointsEarned)
            prefs[Keys.BEST_ACCURACY] = maxOf(prevBestAccuracy, accuracyPercent)
            if (mode == ChallengeMode.NO_MISTAKES) {
                prefs[Keys.BEST_SURVIVAL] = maxOf(prevBestSurvival, correctCount)
            }
            prefs[Keys.MASTERED_COUNTRIES] = newCountries
            prefs[Keys.DISCOVERED_PHRASES] = newDiscovered
            prefs[Keys.UNLOCKED_BADGES] = updatedBadges

            prefs[Keys.DAILY_DATE] = today
            prefs[Keys.DAILY_CORRECT] = dCorrect
            prefs[Keys.DAILY_PERFECT] = dPerfect
            prefs[Keys.DAILY_COUNTRY_CORRECT] = dCountry
            prefs[Keys.DAILY_CLAIMED_IDS] = dClaimed
        }

        roundHistoryDao.insertRound(
            RoundHistoryEntity(
                levelId = level.id,
                modeId = mode.id,
                countryFilter = countryFilter?.shortName,
                correctCount = correctCount,
                totalCount = totalCount,
                pointsEarned = pointsEarned,
                isPerfect = isPerfect
            )
        )

        return newlyUnlockedBadges
    }

    suspend fun recordDailyCountryHit(country: GulfCountry) {
        if (country != dailyFeaturedCountry()) return
        val today = todayDateKey()
        context.gameDataStore.edit { prefs ->
            val sameDay = prefs[Keys.DAILY_DATE] == today
            val current = if (sameDay) prefs[Keys.DAILY_COUNTRY_CORRECT] ?: 0 else 0
            if (!sameDay) {
                prefs[Keys.DAILY_DATE] = today
                prefs[Keys.DAILY_CORRECT] = 0
                prefs[Keys.DAILY_PERFECT] = 0
                prefs[Keys.DAILY_CLAIMED_IDS] = emptySet()
            }
            prefs[Keys.DAILY_COUNTRY_CORRECT] = current + 1
        }
    }

    suspend fun claimDailyChallenge(challengeId: String, rewardPoints: Int): Boolean {
        val today = todayDateKey()
        val currentProgress = progressFlow.first()
        val targetChallenge = currentProgress.dailyChallenges.find { it.id == challengeId } ?: return false
        if (!targetChallenge.isCompleted || targetChallenge.isClaimed) return false

        context.gameDataStore.edit { prefs ->
            val sameDay = prefs[Keys.DAILY_DATE] == today
            val claimed = if (sameDay) (prefs[Keys.DAILY_CLAIMED_IDS] ?: emptySet()).toMutableSet() else mutableSetOf()
            if (claimed.add(challengeId)) {
                prefs[Keys.DAILY_DATE] = today
                prefs[Keys.DAILY_CLAIMED_IDS] = claimed
                prefs[Keys.TOTAL_POINTS] = (prefs[Keys.TOTAL_POINTS] ?: 0) + rewardPoints
                val badges = (prefs[Keys.UNLOCKED_BADGES] ?: emptySet()).toMutableSet()
                badges.add("daily_hero")
                prefs[Keys.UNLOCKED_BADGES] = badges
            }
        }
        return true
    }

    fun getFeaturedCountryToday(): GulfCountry = dailyFeaturedCountry()
}
