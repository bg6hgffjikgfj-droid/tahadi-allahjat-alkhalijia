package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectPlayer
import com.example.data.DialectCatalog
import com.example.data.ProgressRepository
import com.example.data.UserProgress
import com.example.model.ChallengeLevel
import com.example.model.ChallengeMode
import com.example.model.GulfCountry
import com.example.model.GulfPhrase
import com.example.model.PlayerTitle
import com.example.notifications.DailyReminderScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizQuestion(
    val phrase: GulfPhrase,
    val shuffledOptions: List<String>
)

data class AnswerBreakdown(
    val basePoints: Int = 0,
    val streakBonus: Int = 0,
    val speedBonus: Int = 0
) {
    val total: Int get() = basePoints + streakBonus + speedBonus
}

data class IncomingChallengeBanner(
    val mode: ChallengeMode,
    val country: GulfCountry?,
    val targetScorePercent: Int?,
    val challengerName: String?
)

data class RoundSummary(
    val level: ChallengeLevel,
    val mode: ChallengeMode,
    val countryFilter: GulfCountry?,
    val correctCount: Int,
    val totalCount: Int,
    val totalPointsEarned: Int,
    val perfectBonus: Int,
    val maxStreak: Int,
    val fastAnswersCount: Int,
    val hardestPhrase: GulfPhrase?,
    val newlyUnlockedLevels: List<ChallengeLevel>,
    val newlyUnlockedBadgeIds: List<String>,
    val promotedTitle: PlayerTitle?,
    val isTwoPlayer: Boolean = false,
    val player1Name: String = "اللاعب الأول",
    val player2Name: String = "اللاعب الثاني",
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val player1Correct: Int = 0,
    val player2Correct: Int = 0,
    val targetScoreToBeat: Int? = null
)

data class ActiveQuizState(
    val level: ChallengeLevel = ChallengeLevel.BEGINNER,
    val mode: ChallengeMode = ChallengeMode.LEVEL_STANDARD,
    val countryFilter: GulfCountry? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val isTimedOut: Boolean = false,
    val feedbackMessage: String = "",
    val eliminatedOptions: Set<String> = emptySet(),
    val hintUsedInRound: Boolean = false,
    val remainingSeconds: Int? = null,
    val questionStartTimeMs: Long = 0L,
    val lastAnswerBreakdown: AnswerBreakdown? = null,
    val currentStreak: Int = 0,
    val maxStreakInRound: Int = 0,
    val correctCount: Int = 0,
    val fastAnswersCount: Int = 0,
    val pointsEarnedInRound: Int = 0,
    val correctlyAnsweredCountries: Set<GulfCountry> = emptySet(),
    val missedPhrases: List<GulfPhrase> = emptyList(),
    val player1Name: String = "اللاعب الأول",
    val player2Name: String = "اللاعب الثاني",
    val activePlayerIndex: Int = 1,
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val player1Correct: Int = 0,
    val player2Correct: Int = 0,
    val awaitingPassDevice: Boolean = false,
    val targetScoreToBeat: Int? = null,
    val summary: RoundSummary? = null
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val isAnswered: Boolean get() = selectedOption != null || isTimedOut
}

class GameViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application)
    private val soundPlayer = SoundEffectPlayer()

    val progress: StateFlow<UserProgress> = repository.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UserProgress()
        )

    private val _selectedCountryFilter = MutableStateFlow<GulfCountry?>(null)
    val selectedCountryFilter: StateFlow<GulfCountry?> = _selectedCountryFilter.asStateFlow()

    private val _quizState = MutableStateFlow(ActiveQuizState())
    val quizState: StateFlow<ActiveQuizState> = _quizState.asStateFlow()

    private val _sessionRoundsPlayed = MutableStateFlow(0)
    private val _breakReminderDismissed = MutableStateFlow(false)
    val showBreakSuggestion: StateFlow<Boolean> = MutableStateFlow(false).also { flow ->
        viewModelScope.launch {
            _sessionRoundsPlayed.collect { count ->
                flow.value = count >= 3 && !_breakReminderDismissed.value
            }
        }
    }

    private val _incomingChallenge = MutableStateFlow<IncomingChallengeBanner?>(null)
    val incomingChallenge: StateFlow<IncomingChallengeBanner?> = _incomingChallenge.asStateFlow()

    private val _toastEvent = MutableStateFlow<String?>(null)
    val toastEvent: StateFlow<String?> = _toastEvent.asStateFlow()

    private val usedPhraseIdsByPool = mutableMapOf<String, MutableSet<Int>>()
    private var timerJob: Job? = null

    fun selectCountryFilter(country: GulfCountry?) {
        _selectedCountryFilter.value = country
    }

    fun toggleSound() {
        viewModelScope.launch { repository.toggleSound() }
    }

    fun cycleThemePreference() {
        viewModelScope.launch { repository.cycleThemePreference() }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setReminderEnabled(enabled)
            if (enabled) {
                DailyReminderScheduler.scheduleDailyReminder(getApplication())
            } else {
                DailyReminderScheduler.cancelDailyReminder(getApplication())
            }
        }
    }

    fun dismissBreakSuggestion() {
        _breakReminderDismissed.value = true
        (showBreakSuggestion as MutableStateFlow).value = false
    }

    fun clearToastEvent() {
        _toastEvent.value = null
    }

    fun featuredCountryToday(): GulfCountry = repository.getFeaturedCountryToday()

    fun dailyPhraseOfTheDay(): GulfPhrase = DialectCatalog.dailyPhraseOfTheDay()

    fun handleIncomingChallengeUri(uri: Uri?) {
        if (uri == null) return
        val modeId = uri.getQueryParameter("mode")
        val countryName = uri.getQueryParameter("country")
        val targetScore = uri.getQueryParameter("score")?.toIntOrNull()
        val challenger = uri.getQueryParameter("challenger")

        val mode = ChallengeMode.entries.firstOrNull { it.id == modeId } ?: ChallengeMode.RANDOM
        val country = countryName?.let { name -> GulfCountry.entries.firstOrNull { it.name == name } }
        _incomingChallenge.value = IncomingChallengeBanner(
            mode = mode,
            country = country,
            targetScorePercent = targetScore,
            challengerName = challenger
        )
    }

    fun dismissIncomingChallenge() {
        _incomingChallenge.value = null
    }

    fun startRound(
        level: ChallengeLevel = ChallengeLevel.BEGINNER,
        mode: ChallengeMode = ChallengeMode.LEVEL_STANDARD,
        countryOverride: GulfCountry? = _selectedCountryFilter.value,
        player1Name: String = "اللاعب الأول",
        player2Name: String = "اللاعب الثاني",
        targetScoreToBeat: Int? = null
    ) {
        timerJob?.cancel()
        val poolKey = "${mode.id}_${level.id}_${countryOverride?.name ?: "ALL"}"
        val usedIds = usedPhraseIdsByPool.getOrPut(poolKey) { mutableSetOf() }

        val pickedPhrases = DialectCatalog.phrasesForMode(
            mode = mode,
            level = level,
            selectedCountry = countryOverride,
            usedIds = usedIds
        )

        val questions = pickedPhrases.map { phrase ->
            val options = (listOf(phrase.correctMeaning) + phrase.wrongMeanings).shuffled()
            QuizQuestion(phrase = phrase, shuffledOptions = options)
        }

        val secondsLimit = when (mode) {
            ChallengeMode.LEVEL_STANDARD -> level.secondsPerQuestion
            else -> mode.secondsPerQuestion
        }

        _quizState.value = ActiveQuizState(
            level = level,
            mode = mode,
            countryFilter = countryOverride,
            questions = questions,
            currentIndex = 0,
            remainingSeconds = secondsLimit,
            questionStartTimeMs = System.currentTimeMillis(),
            player1Name = player1Name.ifBlank { "اللاعب الأول" },
            player2Name = player2Name.ifBlank { "اللاعب الثاني" },
            activePlayerIndex = 1,
            targetScoreToBeat = targetScoreToBeat
        )
        startQuestionTimer()
    }

    private fun startQuestionTimer() {
        timerJob?.cancel()
        val state = _quizState.value
        if (state.awaitingPassDevice) return
        val secondsLimit = when (state.mode) {
            ChallengeMode.LEVEL_STANDARD -> state.level.secondsPerQuestion
            else -> state.mode.secondsPerQuestion
        } ?: return

        _quizState.update { it.copy(remainingSeconds = secondsLimit) }
        timerJob = viewModelScope.launch {
            var left = secondsLimit
            while (left > 0) {
                delay(1000L)
                left -= 1
                _quizState.update { current ->
                    if (current.isAnswered || current.awaitingPassDevice) return@launch
                    current.copy(remainingSeconds = left)
                }
            }
            onTimeExpired()
        }
    }

    private fun onTimeExpired() {
        val state = _quizState.value
        if (state.isAnswered) return
        val currentPhrase = state.currentQuestion?.phrase
        soundPlayer.playWrong(progress.value.soundEnabled)
        _quizState.update {
            it.copy(
                isTimedOut = true,
                feedbackMessage = "⏰ انتهى الوقت! حاول أسرع في الجاية",
                currentStreak = 0,
                lastAnswerBreakdown = AnswerBreakdown(0, 0, 0),
                missedPhrases = if (currentPhrase != null) it.missedPhrases + currentPhrase else it.missedPhrases
            )
        }
    }

    fun submitAnswer(option: String) {
        val state = _quizState.value
        val currentQ = state.currentQuestion ?: return
        if (state.isAnswered || state.awaitingPassDevice) return
        timerJob?.cancel()

        val elapsedSec = ((System.currentTimeMillis() - state.questionStartTimeMs) / 1000L).toInt()
        val isCorrect = option == currentQ.phrase.correctMeaning
        val soundOn = progress.value.soundEnabled

        if (isCorrect) {
            soundPlayer.playCorrect(soundOn)
            val newStreak = state.currentStreak + 1
            val basePts = 10
            val streakBonus = if (newStreak >= 2) {
                ((newStreak - 1) * state.level.streakMultiplier).coerceAtMost(30)
            } else 0
            val isFast = elapsedSec <= 5
            val speedBonus = when {
                !isFast -> 0
                state.mode == ChallengeMode.SPEED -> 10
                else -> 5
            }
            val breakdown = AnswerBreakdown(
                basePoints = basePts,
                streakBonus = streakBonus,
                speedBonus = speedBonus
            )

            viewModelScope.launch {
                repository.recordDailyCountryHit(currentQ.phrase.country)
            }

            _quizState.update {
                val p1Delta = if (it.mode == ChallengeMode.TWO_PLAYER && it.activePlayerIndex == 1) breakdown.total else 0
                val p2Delta = if (it.mode == ChallengeMode.TWO_PLAYER && it.activePlayerIndex == 2) breakdown.total else 0
                val p1CorrectDelta = if (it.mode == ChallengeMode.TWO_PLAYER && it.activePlayerIndex == 1) 1 else 0
                val p2CorrectDelta = if (it.mode == ChallengeMode.TWO_PLAYER && it.activePlayerIndex == 2) 1 else 0

                it.copy(
                    selectedOption = option,
                    feedbackMessage = DialectCatalog.funnyCorrectMessage(),
                    currentStreak = newStreak,
                    maxStreakInRound = maxOf(it.maxStreakInRound, newStreak),
                    correctCount = it.correctCount + 1,
                    fastAnswersCount = it.fastAnswersCount + if (isFast) 1 else 0,
                    pointsEarnedInRound = it.pointsEarnedInRound + breakdown.total,
                    correctlyAnsweredCountries = it.correctlyAnsweredCountries + currentQ.phrase.country,
                    lastAnswerBreakdown = breakdown,
                    player1Score = it.player1Score + p1Delta,
                    player2Score = it.player2Score + p2Delta,
                    player1Correct = it.player1Correct + p1CorrectDelta,
                    player2Correct = it.player2Correct + p2CorrectDelta
                )
            }
        } else {
            soundPlayer.playWrong(soundOn)
            _quizState.update {
                it.copy(
                    selectedOption = option,
                    feedbackMessage = DialectCatalog.funnyWrongMessage(),
                    currentStreak = 0,
                    lastAnswerBreakdown = AnswerBreakdown(0, 0, 0),
                    missedPhrases = it.missedPhrases + currentQ.phrase
                )
            }
        }
    }

    fun useFiftyFiftyHint() {
        val state = _quizState.value
        val currentQ = state.currentQuestion ?: return
        val hintAllowed = state.mode != ChallengeMode.NO_MISTAKES &&
            state.mode != ChallengeMode.SPEED &&
            (state.mode != ChallengeMode.LEVEL_STANDARD || state.level.hasFiftyFiftyHint)
        if (state.hintUsedInRound || state.isAnswered || !hintAllowed) return
        val wrongToEliminate = currentQ.shuffledOptions
            .filter { it != currentQ.phrase.correctMeaning }
            .shuffled()
            .take(2)
            .toSet()

        _quizState.update {
            it.copy(
                hintUsedInRound = true,
                eliminatedOptions = wrongToEliminate
            )
        }
    }

    fun nextQuestionOrFinish() {
        val state = _quizState.value
        val wasWrongOrTimeout = state.isTimedOut ||
            (state.selectedOption != null && state.selectedOption != state.currentQuestion?.phrase?.correctMeaning)

        if (state.mode == ChallengeMode.NO_MISTAKES && wasWrongOrTimeout) {
            finishRound(answeredCountOverride = state.currentIndex + 1)
            return
        }

        val nextIdx = state.currentIndex + 1
        if (nextIdx < state.questions.size) {
            if (state.mode == ChallengeMode.TWO_PLAYER) {
                val nextPlayer = if (state.activePlayerIndex == 1) 2 else 1
                _quizState.update {
                    it.copy(
                        currentIndex = nextIdx,
                        selectedOption = null,
                        isTimedOut = false,
                        feedbackMessage = "",
                        eliminatedOptions = emptySet(),
                        lastAnswerBreakdown = null,
                        activePlayerIndex = nextPlayer,
                        awaitingPassDevice = true
                    )
                }
            } else {
                _quizState.update {
                    it.copy(
                        currentIndex = nextIdx,
                        selectedOption = null,
                        isTimedOut = false,
                        feedbackMessage = "",
                        eliminatedOptions = emptySet(),
                        lastAnswerBreakdown = null,
                        questionStartTimeMs = System.currentTimeMillis()
                    )
                }
                startQuestionTimer()
            }
        } else {
            finishRound()
        }
    }

    fun confirmPassDeviceReady() {
        _quizState.update {
            it.copy(
                awaitingPassDevice = false,
                questionStartTimeMs = System.currentTimeMillis()
            )
        }
        startQuestionTimer()
    }

    private fun finishRound(answeredCountOverride: Int? = null) {
        timerJob?.cancel()
        val state = _quizState.value
        val totalQ = answeredCountOverride ?: state.questions.size
        val isPerfect = state.mode != ChallengeMode.NO_MISTAKES &&
            state.mode != ChallengeMode.TWO_PLAYER &&
            state.correctCount == totalQ && totalQ > 0
        val perfectBonus = if (isPerfect) 30 else 0
        val finalPoints = state.pointsEarnedInRound + perfectBonus

        val prevProgress = progress.value
        val prevTitle = prevProgress.currentTitle
        val prevUnlockedLevels = ChallengeLevel.entries.filter { prevProgress.isLevelUnlocked(it) }.toSet()

        val projectedPoints = prevProgress.totalPoints + finalPoints
        val projectedRounds = prevProgress.roundsCompleted + 1
        val newTitle = PlayerTitle.forPoints(projectedPoints)
        val promotedTitle = if (newTitle != prevTitle) newTitle else null
        val newlyUnlockedLevels = ChallengeLevel.entries.filter { level ->
            level !in prevUnlockedLevels &&
                (projectedPoints >= level.requiredPoints || projectedRounds >= level.requiredRoundsCompleted)
        }

        if (state.correctCount >= (totalQ / 2.0) || state.mode == ChallengeMode.TWO_PLAYER) {
            soundPlayer.playCelebration(prevProgress.soundEnabled)
        }

        val hardestPhrase = state.missedPhrases.maxByOrNull { it.difficulty.weight }
            ?: state.questions.map { it.phrase }.maxByOrNull { it.difficulty.weight }

        _sessionRoundsPlayed.update { it + 1 }

        viewModelScope.launch {
            val newBadges = repository.recordRoundResult(
                level = state.level,
                mode = state.mode,
                countryFilter = state.countryFilter,
                correctCount = state.correctCount,
                totalCount = totalQ,
                pointsEarned = finalPoints,
                maxStreakInRound = state.maxStreakInRound,
                fastAnswersInRound = state.fastAnswersCount,
                correctlyAnsweredCountries = state.correctlyAnsweredCountries,
                seenPhraseIds = state.questions.take(totalQ).map { it.phrase.id }.toSet()
            )
            _quizState.update {
                it.copy(
                    summary = RoundSummary(
                        level = state.level,
                        mode = state.mode,
                        countryFilter = state.countryFilter,
                        correctCount = state.correctCount,
                        totalCount = totalQ,
                        totalPointsEarned = finalPoints,
                        perfectBonus = perfectBonus,
                        maxStreak = state.maxStreakInRound,
                        fastAnswersCount = state.fastAnswersCount,
                        hardestPhrase = hardestPhrase,
                        newlyUnlockedLevels = newlyUnlockedLevels,
                        newlyUnlockedBadgeIds = newBadges,
                        promotedTitle = promotedTitle,
                        isTwoPlayer = state.mode == ChallengeMode.TWO_PLAYER,
                        player1Name = state.player1Name,
                        player2Name = state.player2Name,
                        player1Score = state.player1Score,
                        player2Score = state.player2Score,
                        player1Correct = state.player1Correct,
                        player2Correct = state.player2Correct,
                        targetScoreToBeat = state.targetScoreToBeat
                    )
                )
            }
        }
    }

    fun claimDailyChallenge(challengeId: String, rewardPoints: Int) {
        viewModelScope.launch {
            val claimed = repository.claimDailyChallenge(challengeId, rewardPoints)
            if (claimed) {
                soundPlayer.playCelebration(progress.value.soundEnabled)
            }
        }
    }

    fun claimWheelSpinReward(points: Int) {
        viewModelScope.launch {
            val granted = repository.recordWheelSpinReward(points)
            if (granted) {
                soundPlayer.playCelebration(progress.value.soundEnabled)
                _toastEvent.value = "🎡 مبروك! ربحت +$points نقطة من عجلة الحظ!"
            }
        }
    }

    fun openDailySurpriseBox(): Int? {
        if (!progress.value.canOpenSurpriseBoxToday) return null
        val rewards = listOf(15, 20, 25, 35, 50)
        val reward = rewards.random()
        viewModelScope.launch {
            val granted = repository.recordSurpriseBoxReward(reward)
            if (granted) {
                soundPlayer.playCelebration(progress.value.soundEnabled)
                _toastEvent.value = "🎁 مفاجأة اليوم! حصلت على +$reward نقطة إضافية!"
            }
        }
        return reward
    }

    fun stopTimer() {
        timerJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
