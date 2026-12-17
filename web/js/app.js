import {
  CHALLENGE_LEVELS,
  CHALLENGE_MODES,
  COUNTRY_BY_ID,
  GULF_COUNTRIES,
  LEVEL_BY_ID,
  MODE_BY_ID,
  PHRASE_DIFFICULTIES,
  PLAYER_TITLES,
  THEME_PREFERENCES,
  isLevelUnlocked
} from './models.js';
import {
  ALL_PHRASES,
  dailyPhraseOfTheDay,
  funnyCorrectMessage,
  funnyHomeGreeting,
  funnyWrongMessage,
  phrasesForMode,
  shuffleArray
} from './catalog.js';
import {
  BOOSTER_REWARD_POINTS,
  buildProgressSnapshot,
  claimDailyChallengeReward,
  cycleThemeSetting,
  formatCooldownMmSs,
  getBoosterCooldownRemainingMs,
  recordDailyCountryHit,
  recordRoundResult,
  recordSurpriseBoxReward,
  recordWheelSpinReward,
  setReminderSetting,
  settlePendingBoosterPoints,
  startBoosterSession,
  toggleSoundSetting
} from './storage.js';
import { soundPlayer } from './audio.js';
import {
  buildChallengeLink,
  buildFriendChallengeText,
  buildHardestPhraseText,
  buildResultShareText,
  openFacebookShare,
  openTelegramShare,
  openWhatsAppShare,
  shareContent
} from './share.js';
import { createHilltopBannerSlot, openBoosterAdLink } from './ads.js';
import {
  launchConfetti,
  openDailyPhraseAndBoxModal,
  openHowToPlayModal,
  openIosInstallGuideModal,
  openLuckyWheelModal,
  openTwoPlayerSetupModal
} from './components.js';

const TABS = [
  { id: 'home', label: 'الرئيسية', icon: '🏠' },
  { id: 'challenges', label: 'التحديات', icon: '🏆' },
  { id: 'encyclopedia', label: 'الموسوعة', icon: '📖' },
  { id: 'profile', label: 'إنجازاتي', icon: '👤' }
];

const appState = {
  route: 'home',
  progress: buildProgressSnapshot(),
  selectedCountryId: null,
  incomingChallenge: parseIncomingChallengeFromUrl(),
  sessionRoundsPlayed: 0,
  breakReminderDismissed: false,
  usedPhraseIdsByPool: new Map(),
  adDismissed: {
    home: false,
    result: false,
    challenges: false,
    encyclopedia: false
  },
  encyclopediaFilterCountryId: null,
  encyclopediaSearchQuery: '',
  deferredInstallPrompt: null,
  isStandalone:
    window.matchMedia('(display-mode: standalone)').matches ||
    window.navigator.standalone === true,
  quiz: null,
  timerHandle: null,
  boosterIntervalHandle: null,
  leftAppForBooster: false,
  toastTimeout: null
};

function parseIncomingChallengeFromUrl() {
  const params = new URLSearchParams(window.location.search);
  const modeId = params.get('mode');
  const countryParam = params.get('country');
  const scoreParam = params.get('score');
  if (!modeId && !countryParam && !scoreParam) return null;

  const mode = MODE_BY_ID[modeId] || MODE_BY_ID.random;
  const country = countryParam ? COUNTRY_BY_ID[countryParam.toUpperCase()] || null : null;
  const targetScorePercent =
    scoreParam !== null && !Number.isNaN(Number(scoreParam)) ? Number(scoreParam) : null;

  return { mode, country, targetScorePercent };
}

function applyTheme() {
  const pref = appState.progress.themePreference || 'system';
  const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
  const useDark = pref === 'dark' || (pref === 'system' && prefersDark);
  document.documentElement.setAttribute('data-theme', useDark ? 'dark' : 'light');
  const metaTheme = document.querySelector('meta[name="theme-color"]');
  if (metaTheme) {
    metaTheme.setAttribute('content', useDark ? '#0E1717' : '#0D6E6E');
  }
}

function showToast(message) {
  const existing = document.querySelector('.toast-snackbar');
  if (existing) existing.remove();
  if (appState.toastTimeout) clearTimeout(appState.toastTimeout);

  const el = document.createElement('div');
  el.className = 'toast-snackbar';
  el.setAttribute('role', 'status');
  el.textContent = message;
  document.body.appendChild(el);

  appState.toastTimeout = setTimeout(() => {
    el.remove();
  }, 3200);
}

function stopQuizTimer() {
  if (appState.timerHandle) {
    clearInterval(appState.timerHandle);
    appState.timerHandle = null;
  }
}

function startQuizTimer() {
  stopQuizTimer();
  const q = appState.quiz;
  if (!q || q.awaitingPassDevice || q.summary) return;
  const secondsLimit =
    q.mode.id === 'level' ? q.level.secondsPerQuestion : q.mode.secondsPerQuestion;
  if (!secondsLimit) return;

  q.remainingSeconds = secondsLimit;
  appState.timerHandle = setInterval(() => {
    const current = appState.quiz;
    if (!current || current.isAnswered || current.awaitingPassDevice || current.summary) {
      stopQuizTimer();
      return;
    }
    current.remainingSeconds -= 1;
    const badge = document.getElementById('quiz-timer-badge');
    if (badge) {
      badge.textContent = `⏱️ ${Math.max(0, current.remainingSeconds)} ث`;
      badge.className = `pill-badge ${current.remainingSeconds <= 5 ? 'pill-wrong' : ''}`;
      if (current.remainingSeconds > 5) {
        badge.style.background = 'var(--surface-variant)';
        badge.style.color = 'var(--on-surface-variant)';
      }
    }
    if (current.remainingSeconds <= 0) {
      stopQuizTimer();
      handleTimeExpired();
    }
  }, 1000);
}

function startRound({
  level = CHALLENGE_LEVELS[0],
  mode = MODE_BY_ID.level,
  countryOverride = appState.selectedCountryId,
  player1Name = 'اللاعب الأول',
  player2Name = 'اللاعب الثاني',
  targetScoreToBeat = null
} = {}) {
  stopQuizTimer();
  const poolKey = `${mode.id}_${level.id}_${countryOverride || 'ALL'}`;
  if (!appState.usedPhraseIdsByPool.has(poolKey)) {
    appState.usedPhraseIdsByPool.set(poolKey, new Set());
  }
  const usedIds = appState.usedPhraseIdsByPool.get(poolKey);
  const picked = phrasesForMode(mode, level, countryOverride, usedIds);
  const questions = picked.map((phrase) => ({
    phrase,
    shuffledOptions: shuffleArray([phrase.correctMeaning, ...phrase.wrongMeanings])
  }));
  const secondsLimit =
    mode.id === 'level' ? level.secondsPerQuestion : mode.secondsPerQuestion;

  appState.quiz = {
    level,
    mode,
    countryFilter: countryOverride ? COUNTRY_BY_ID[countryOverride] : null,
    questions,
    currentIndex: 0,
    selectedOption: null,
    isTimedOut: false,
    isAnswered: false,
    feedbackMessage: '',
    eliminatedOptions: new Set(),
    hintUsedInRound: false,
    freeHintShown: false,
    remainingSeconds: secondsLimit,
    questionStartTimeMs: Date.now(),
    lastAnswerBreakdown: null,
    currentStreak: 0,
    maxStreakInRound: 0,
    correctCount: 0,
    fastAnswersCount: 0,
    pointsEarnedInRound: 0,
    correctlyAnsweredCountries: new Set(),
    missedPhrases: [],
    player1Name: player1Name || 'اللاعب الأول',
    player2Name: player2Name || 'اللاعب الثاني',
    activePlayerIndex: 1,
    player1Score: 0,
    player2Score: 0,
    player1Correct: 0,
    player2Correct: 0,
    awaitingPassDevice: false,
    targetScoreToBeat,
    summary: null
  };
  appState.adDismissed.result = false;
  appState.route = 'quiz';
  render();
  startQuizTimer();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function handleTimeExpired() {
  const q = appState.quiz;
  if (!q || q.isAnswered) return;
  const currentPhrase = q.questions[q.currentIndex]?.phrase;
  soundPlayer.playWrong(appState.progress.soundEnabled);
  q.isTimedOut = true;
  q.isAnswered = true;
  q.feedbackMessage = '⏰ انتهى الوقت! حاول أسرع في الجاية';
  q.currentStreak = 0;
  q.lastAnswerBreakdown = { basePoints: 0, streakBonus: 0, speedBonus: 0, total: 0 };
  if (currentPhrase) q.missedPhrases.push(currentPhrase);
  render();
}

function submitAnswer(option) {
  const q = appState.quiz;
  const currentQ = q?.questions[q.currentIndex];
  if (!q || !currentQ || q.isAnswered || q.awaitingPassDevice) return;
  stopQuizTimer();

  const elapsedSec = Math.floor((Date.now() - q.questionStartTimeMs) / 1000);
  const isCorrect = option === currentQ.phrase.correctMeaning;
  const soundOn = appState.progress.soundEnabled;

  q.selectedOption = option;
  q.isAnswered = true;

  if (isCorrect) {
    soundPlayer.playCorrect(soundOn);
    const newStreak = q.currentStreak + 1;
    const basePoints = 10;
    const streakBonus =
      newStreak >= 2 ? Math.min((newStreak - 1) * q.level.streakMultiplier, 30) : 0;
    const isFast = elapsedSec <= 5;
    const speedBonus = !isFast ? 0 : q.mode.id === 'speed' ? 10 : 5;
    const total = basePoints + streakBonus + speedBonus;

    q.lastAnswerBreakdown = { basePoints, streakBonus, speedBonus, total };
    q.feedbackMessage = funnyCorrectMessage();
    q.currentStreak = newStreak;
    q.maxStreakInRound = Math.max(q.maxStreakInRound, newStreak);
    q.correctCount += 1;
    if (isFast) q.fastAnswersCount += 1;
    q.pointsEarnedInRound += total;
    q.correctlyAnsweredCountries.add(currentQ.phrase.countryId);

    if (q.mode.id === 'two_player') {
      if (q.activePlayerIndex === 1) {
        q.player1Score += total;
        q.player1Correct += 1;
      } else {
        q.player2Score += total;
        q.player2Correct += 1;
      }
    }

    appState.progress = recordDailyCountryHit(currentQ.phrase.countryId);
  } else {
    soundPlayer.playWrong(soundOn);
    q.feedbackMessage = funnyWrongMessage();
    q.currentStreak = 0;
    q.lastAnswerBreakdown = { basePoints: 0, streakBonus: 0, speedBonus: 0, total: 0 };
    q.missedPhrases.push(currentQ.phrase);
  }

  render();
}

function useFiftyFiftyHint() {
  const q = appState.quiz;
  const currentQ = q?.questions[q.currentIndex];
  if (!q || !currentQ || q.hintUsedInRound || q.isAnswered) return;
  const hintAllowed =
    q.mode.id !== 'no_mistakes' &&
    q.mode.id !== 'speed' &&
    (q.mode.id !== 'level' || q.level.hasFiftyFiftyHint);
  if (!hintAllowed) return;

  const wrongChoices = shuffleArray(
    currentQ.shuffledOptions.filter((opt) => opt !== currentQ.phrase.correctMeaning)
  ).slice(0, 2);

  q.hintUsedInRound = true;
  q.eliminatedOptions = new Set(wrongChoices);
  render();
}

function stopBoosterCountdownLoop() {
  if (appState.boosterIntervalHandle) {
    clearInterval(appState.boosterIntervalHandle);
    appState.boosterIntervalHandle = null;
  }
}

function updateBoosterCountdownDom() {
  const rem = getBoosterCooldownRemainingMs();
  if (rem <= 0) {
    stopBoosterCountdownLoop();
    render();
    return;
  }
  const mmss = formatCooldownMmSs(rem);
  document.querySelectorAll('[data-booster-countdown]').forEach((el) => {
    const kind = el.getAttribute('data-booster-countdown');
    if (kind === 'hint') {
      el.textContent = `💡 تلميح (${mmss})`;
    } else {
      el.textContent = `⏳ متاح بعد ${mmss}`;
    }
  });
}

function ensureBoosterCountdownLoop() {
  if (getBoosterCooldownRemainingMs() <= 0) {
    stopBoosterCountdownLoop();
    return;
  }
  if (!appState.boosterIntervalHandle) {
    appState.boosterIntervalHandle = setInterval(updateBoosterCountdownDom, 1000);
  }
}

function handleBoosterPointsClick() {
  const remainingMs = getBoosterCooldownRemainingMs();
  if (remainingMs > 0) {
    ensureBoosterCountdownLoop();
    showToast(
      `⏳ يمكنك استخدام العرض مرة كل 5 دقائق — متبقي ${formatCooldownMmSs(remainingMs)}`
    );
    return;
  }

  const res = startBoosterSession({
    kind: 'points',
    points: BOOSTER_REWARD_POINTS
  });
  appState.progress = res.progress;
  if (!res.started) {
    ensureBoosterCountdownLoop();
    showToast(`⏳ متبقي ${formatCooldownMmSs(res.remainingMs)} قبل المحاولة القادمة`);
    return;
  }

  appState.leftAppForBooster = false;
  openBoosterAdLink();
  ensureBoosterCountdownLoop();
  showToast('🎁 تم فتح العرض في نافذة جديدة — ستُضاف +50 نقطة فور عودتك للتطبيق!');
  render();
}

function useBoosterFreeHint() {
  const q = appState.quiz;
  const currentQ = q?.questions[q.currentIndex];
  if (!q || !currentQ || q.isAnswered || q.freeHintShown) return;

  const remainingMs = getBoosterCooldownRemainingMs();
  if (remainingMs > 0) {
    ensureBoosterCountdownLoop();
    showToast(
      `⏳ التلميح المجاني متاح مرة كل 5 دقائق — متبقي ${formatCooldownMmSs(remainingMs)}`
    );
    return;
  }

  const res = startBoosterSession({ kind: 'hint', points: 0 });
  appState.progress = res.progress;
  if (!res.started) {
    ensureBoosterCountdownLoop();
    showToast(`⏳ متبقي ${formatCooldownMmSs(res.remainingMs)}`);
    return;
  }

  q.freeHintShown = true;
  openBoosterAdLink();
  ensureBoosterCountdownLoop();
  showToast('💡 تم كشف تلميح الإجابة مجاناً!');
  render();
}

function trySettleBoosterOnReturn(forceElapsed = false) {
  const res = settlePendingBoosterPoints({
    minDelayMs: appState.leftAppForBooster || forceElapsed ? 200 : 900
  });
  if (res.awardedPoints > 0) {
    appState.leftAppForBooster = false;
    appState.progress = res.progress;
    soundPlayer.playCelebration(appState.progress.soundEnabled);
    showToast(`🎉 أهلاً بعودتك! تم إضافة +${res.awardedPoints} نقطة مجاناً إلى رصيدك!`);
    ensureBoosterCountdownLoop();
    render();
  }
}

function createBoosterRewardCard({ buttonLabel, subtitle, tag }) {
  const remainingMs = getBoosterCooldownRemainingMs();
  const isCooldown = remainingMs > 0;
  const mmss = formatCooldownMmSs(remainingMs);
  const p = appState.progress;

  const card = document.createElement('section');
  card.className = 'card booster-card';
  card.setAttribute('aria-label', 'مكافأة النقاط المجانية');

  const head = document.createElement('div');
  head.className = 'booster-card-head';

  const title = document.createElement('span');
  title.className = 'booster-title';
  title.textContent = '✨ مكافأة خليجية ذهبية';

  const statusPill = document.createElement('span');
  statusPill.className = 'booster-cooldown-pill';
  if (isCooldown) {
    statusPill.setAttribute('data-booster-countdown', 'pill');
    statusPill.textContent = `⏳ متاح بعد ${mmss}`;
  } else {
    statusPill.textContent = `+${BOOSTER_REWARD_POINTS} نقطة مجاناً`;
  }
  head.append(title, statusPill);

  const desc = document.createElement('p');
  desc.className = 'muted-text';
  if (p.pendingBooster && p.pendingBooster.kind === 'points') {
    desc.textContent = '🎯 جاري تأكيد عودتك من الإعلان لإضافة +50 نقطة تلقائياً لرصيدك.';
  } else {
    desc.textContent =
      p.bonusPoints > 0
        ? `${subtitle} • نقاطك الإضافية المحفوظة: +${p.bonusPoints}`
        : subtitle;
  }

  const btn = document.createElement('button');
  btn.type = 'button';
  btn.className = `btn-gold-booster ${isCooldown ? 'is-cooldown' : ''}`;
  btn.setAttribute('data-testid', tag);
  if (isCooldown) {
    btn.setAttribute('data-booster-countdown', 'btn');
    btn.textContent = `⏳ متاح بعد ${mmss}`;
  } else {
    btn.textContent = buttonLabel;
  }
  btn.addEventListener('click', handleBoosterPointsClick);

  card.append(head, desc, btn);
  if (isCooldown) ensureBoosterCountdownLoop();
  return card;
}

function nextQuestionOrFinish() {
  const q = appState.quiz;
  if (!q) return;
  const currentPhrase = q.questions[q.currentIndex]?.phrase;
  const wasWrongOrTimeout =
    q.isTimedOut ||
    (q.selectedOption !== null && q.selectedOption !== currentPhrase?.correctMeaning);

  if (q.mode.id === 'no_mistakes' && wasWrongOrTimeout) {
    finishRound(q.currentIndex + 1);
    return;
  }

  const nextIdx = q.currentIndex + 1;
  if (nextIdx < q.questions.length) {
    q.currentIndex = nextIdx;
    q.selectedOption = null;
    q.isTimedOut = false;
    q.isAnswered = false;
    q.feedbackMessage = '';
    q.eliminatedOptions = new Set();
    q.freeHintShown = false;
    q.lastAnswerBreakdown = null;

    if (q.mode.id === 'two_player') {
      q.activePlayerIndex = q.activePlayerIndex === 1 ? 2 : 1;
      q.awaitingPassDevice = true;
      render();
    } else {
      q.questionStartTimeMs = Date.now();
      render();
      startQuizTimer();
    }
    window.scrollTo({ top: 0, behavior: 'smooth' });
  } else {
    finishRound();
  }
}

function confirmPassDeviceReady() {
  const q = appState.quiz;
  if (!q) return;
  q.awaitingPassDevice = false;
  q.questionStartTimeMs = Date.now();
  render();
  startQuizTimer();
}

function finishRound(answeredCountOverride = null) {
  stopQuizTimer();
  const q = appState.quiz;
  if (!q) return;

  const totalQ = answeredCountOverride ?? q.questions.length;
  const isPerfect =
    q.mode.id !== 'no_mistakes' &&
    q.mode.id !== 'two_player' &&
    q.correctCount === totalQ &&
    totalQ > 0;
  const perfectBonus = isPerfect ? 30 : 0;
  const finalPoints = q.pointsEarnedInRound + perfectBonus;

  const prevProgress = appState.progress;
  const prevTitle = prevProgress.currentTitle;
  const prevUnlocked = new Set(
    CHALLENGE_LEVELS.filter((lvl) =>
      isLevelUnlocked(lvl, prevProgress.totalPoints, prevProgress.roundsCompleted)
    ).map((l) => l.id)
  );

  const hardestPhrase =
    [...q.missedPhrases].sort(
      (a, b) =>
        (PHRASE_DIFFICULTIES[b.difficulty]?.weight || 0) -
        (PHRASE_DIFFICULTIES[a.difficulty]?.weight || 0)
    )[0] ||
    [...q.questions.map((it) => it.phrase)].sort(
      (a, b) =>
        (PHRASE_DIFFICULTIES[b.difficulty]?.weight || 0) -
        (PHRASE_DIFFICULTIES[a.difficulty]?.weight || 0)
    )[0] ||
    null;

  appState.sessionRoundsPlayed += 1;
  const seenIds = q.questions.slice(0, totalQ).map((item) => item.phrase.id);
  const { newlyUnlockedBadges, progress: updatedProgress } = recordRoundResult({
    level: q.level,
    mode: q.mode,
    countryFilter: q.countryFilter,
    correctCount: q.correctCount,
    totalCount: totalQ,
    pointsEarned: finalPoints,
    maxStreakInRound: q.maxStreakInRound,
    fastAnswersInRound: q.fastAnswersCount,
    correctlyAnsweredCountries: q.correctlyAnsweredCountries,
    seenPhraseIds: seenIds
  });

  appState.progress = updatedProgress;
  const promotedTitle =
    updatedProgress.currentTitle.id !== prevTitle.id ? updatedProgress.currentTitle : null;
  const newlyUnlockedLevels = CHALLENGE_LEVELS.filter(
    (lvl) =>
      !prevUnlocked.has(lvl.id) &&
      isLevelUnlocked(lvl, updatedProgress.totalPoints, updatedProgress.roundsCompleted)
  );

  const isVictory =
    q.mode.id === 'two_player' || (totalQ > 0 && q.correctCount >= totalQ / 2);
  if (isVictory) {
    soundPlayer.playCelebration(prevProgress.soundEnabled);
  }

  q.summary = {
    level: q.level,
    mode: q.mode,
    countryFilter: q.countryFilter,
    correctCount: q.correctCount,
    totalCount: totalQ,
    totalPointsEarned: finalPoints,
    perfectBonus,
    maxStreak: q.maxStreakInRound,
    fastAnswersCount: q.fastAnswersCount,
    hardestPhrase,
    newlyUnlockedLevels,
    newlyUnlockedBadgeIds: newlyUnlockedBadges,
    promotedTitle,
    isTwoPlayer: q.mode.id === 'two_player',
    player1Name: q.player1Name,
    player2Name: q.player2Name,
    player1Score: q.player1Score,
    player2Score: q.player2Score,
    player1Correct: q.player1Correct,
    player2Correct: q.player2Correct,
    targetScoreToBeat: q.targetScoreToBeat
  };

  render();
  if (isVictory) launchConfetti();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function navigateToTab(tabId) {
  if (appState.route === 'quiz') {
    stopQuizTimer();
    appState.quiz = null;
  }
  appState.route = tabId;
  render();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function openWheel() {
  openLuckyWheelModal({
    canSpinToday: appState.progress.canSpinWheelToday,
    onRewardWon: (points) => {
      const res = recordWheelSpinReward(points);
      appState.progress = res.progress;
      if (res.granted) {
        soundPlayer.playCelebration(appState.progress.soundEnabled);
        showToast(`🎡 مبروك! ربحت +${points} نقطة من عجلة الحظ!`);
        render();
      }
    }
  });
}

function openDailyBox() {
  const phrase = dailyPhraseOfTheDay();
  const country = COUNTRY_BY_ID[phrase.countryId];
  openDailyPhraseAndBoxModal({
    dailyPhrase: phrase,
    country,
    canOpenSurpriseBox: appState.progress.canOpenSurpriseBoxToday,
    onOpenSurpriseBox: () => {
      if (!appState.progress.canOpenSurpriseBoxToday) return null;
      const rewards = [15, 20, 25, 35, 50];
      const reward = rewards[Math.floor(Math.random() * rewards.length)];
      const res = recordSurpriseBoxReward(reward);
      appState.progress = res.progress;
      if (res.granted) {
        soundPlayer.playCelebration(appState.progress.soundEnabled);
        showToast(`🎁 مفاجأة اليوم! حصلت على +${reward} نقطة إضافية!`);
        render();
        return reward;
      }
      return null;
    }
  });
}

function renderHomeView(container) {
  const p = appState.progress;

  if (appState.incomingChallenge) {
    const banner = appState.incomingChallenge;
    const card = document.createElement('div');
    card.className = 'card card-secondary-container card-padded';
    card.style.display = 'flex';
    card.style.flexDirection = 'column';
    card.style.gap = '10px';
    const targetText =
      banner.targetScorePercent !== null
        ? `النتيجة المطلوب كسرها: ${banner.targetScorePercent}%`
        : 'ابدأ التحدي المباشر الآن!';
    card.innerHTML = `
      <strong>⚔️ وصلك تحدٍ من صديق!</strong>
      <span>${banner.mode.emoji} ${banner.mode.titleAr} • ${targetText}</span>
    `;
    const row = document.createElement('div');
    row.style.display = 'flex';
    row.style.gap = '8px';
    const acceptBtn = document.createElement('button');
    acceptBtn.type = 'button';
    acceptBtn.className = 'btn btn-primary';
    acceptBtn.textContent = 'اقبل التحدي!';
    acceptBtn.addEventListener('click', () => {
      appState.incomingChallenge = null;
      startRound({
        mode: banner.mode,
        countryOverride: banner.country?.id || null,
        targetScoreToBeat: banner.targetScorePercent
      });
    });
    const dismissBtn = document.createElement('button');
    dismissBtn.type = 'button';
    dismissBtn.className = 'btn btn-outline';
    dismissBtn.textContent = 'تجاهل';
    dismissBtn.addEventListener('click', () => {
      appState.incomingChallenge = null;
      render();
    });
    row.append(acceptBtn, dismissBtn);
    card.appendChild(row);
    container.appendChild(card);
  }

  if (appState.sessionRoundsPlayed >= 3 && !appState.breakReminderDismissed) {
    const breakCard = document.createElement('div');
    breakCard.className = 'card card-primary-container card-padded';
    breakCard.style.display = 'flex';
    breakCard.style.alignItems = 'center';
    breakCard.style.justifyContent = 'space-between';
    breakCard.style.gap = '10px';
    const msg = document.createElement('span');
    msg.textContent =
      '☕ استراحة قهوة اختيارية! لعبت عدة جولات متتالية — يمكنك إكمال التحدي أو أخذ راحة خفيفة.';
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'btn btn-text';
    btn.textContent = 'شكراً';
    btn.addEventListener('click', () => {
      appState.breakReminderDismissed = true;
      render();
    });
    breakCard.append(msg, btn);
    container.appendChild(breakCard);
  }

  // Hero Header
  const hero = document.createElement('section');
  hero.className = 'card hero-card';

  const media = document.createElement('div');
  media.className = 'hero-media';
  const heroImg = document.createElement('img');
  heroImg.src = './assets/images/img_gulf_hero.jpg';
  heroImg.alt = 'تحدي اللهجات الخليجية';
  heroImg.className = 'hero-bg';

  const overlay = document.createElement('div');
  overlay.className = 'hero-overlay';

  const topRow = document.createElement('div');
  topRow.className = 'hero-top-row';
  const titlePill = document.createElement('div');
  titlePill.className = 'title-pill';
  titlePill.textContent = `${p.currentTitle.badgeEmoji} ${p.currentTitle.titleAr} • ${p.totalPoints} نقطة`;

  const actionsRow = document.createElement('div');
  actionsRow.className = 'hero-actions-row';

  const themeBtn = document.createElement('button');
  themeBtn.type = 'button';
  themeBtn.className = 'icon-btn hero-glass';
  themeBtn.title = `تبديل المظهر: ${
    THEME_PREFERENCES.find((t) => t.key === p.themePreference)?.labelAr || 'تلقائي'
  }`;
  themeBtn.setAttribute('aria-label', themeBtn.title);
  themeBtn.textContent =
    p.themePreference === 'dark' ? '🌙' : p.themePreference === 'light' ? '☀️' : '🌓';
  themeBtn.addEventListener('click', () => {
    appState.progress = cycleThemeSetting();
    applyTheme();
    render();
  });

  const soundBtn = document.createElement('button');
  soundBtn.type = 'button';
  soundBtn.className = 'icon-btn hero-glass';
  soundBtn.title = p.soundEnabled ? 'المؤثرات الصوتية مفعلة' : 'المؤثرات الصوتية صامتة';
  soundBtn.setAttribute('aria-label', soundBtn.title);
  soundBtn.textContent = p.soundEnabled ? '🔊' : '🔇';
  soundBtn.addEventListener('click', () => {
    appState.progress = toggleSoundSetting();
    render();
  });

  actionsRow.append(themeBtn, soundBtn);
  topRow.append(titlePill, actionsRow);

  const brandRow = document.createElement('div');
  brandRow.className = 'hero-brand-row';
  const logoImg = document.createElement('img');
  logoImg.src = './assets/images/img_app_icon_fg.jpg';
  logoImg.alt = 'شعار التطبيق';
  logoImg.className = 'hero-logo';
  const brandText = document.createElement('div');
  const h1 = document.createElement('h1');
  h1.className = 'hero-title';
  h1.textContent = 'تحدي اللهجات الخليجية';
  const greet = document.createElement('p');
  greet.className = 'hero-greeting';
  greet.textContent = funnyHomeGreeting(p.totalPoints);
  brandText.append(h1, greet);
  brandRow.append(logoImg, brandText);

  overlay.append(topRow, brandRow);
  media.append(heroImg, overlay);

  const ctaBox = document.createElement('div');
  ctaBox.className = 'hero-cta-box';
  const startBtn = document.createElement('button');
  startBtn.type = 'button';
  startBtn.className = 'btn btn-primary btn-full';
  startBtn.textContent = '🎲 ابدأ التحدي الآن';
  startBtn.addEventListener('click', () => {
    const unlocked = CHALLENGE_LEVELS.filter((lvl) =>
      isLevelUnlocked(lvl, p.totalPoints, p.roundsCompleted)
    );
    const chosen = unlocked[Math.floor(Math.random() * unlocked.length)] || CHALLENGE_LEVELS[0];
    startRound({ level: chosen, mode: MODE_BY_ID.random });
  });
  ctaBox.appendChild(startBtn);
  hero.append(media, ctaBox);
  container.appendChild(hero);

  // PWA Install Banner (when not installed as standalone)
  if (!appState.isStandalone) {
    const installCard = document.createElement('div');
    installCard.className = 'card install-banner';
    const textWrap = document.createElement('div');
    textWrap.innerHTML = `
      <strong>📲 ثبّت تحدي اللهجات الخليجية على جهازك</strong>
      <p class="muted-text" style="color: inherit; opacity: 0.9;">العب بسرعة كتطبيق مستقل حتى بدون إنترنت!</p>
    `;
    const installBtn = document.createElement('button');
    installBtn.type = 'button';
    installBtn.className = 'btn btn-primary';
    installBtn.textContent = appState.deferredInstallPrompt ? 'تثبيت التطبيق' : 'طريقة التثبيت';
    installBtn.addEventListener('click', async () => {
      if (appState.deferredInstallPrompt) {
        appState.deferredInstallPrompt.prompt();
        const choice = await appState.deferredInstallPrompt.userChoice;
        if (choice?.outcome === 'accepted') {
          appState.deferredInstallPrompt = null;
          appState.isStandalone = true;
          render();
        }
      } else {
        openIosInstallGuideModal();
      }
    });
    installCard.append(textWrap, installBtn);
    container.appendChild(installCard);
  }

  // Quick Hub Grid (9 items)
  const hubGrid = document.createElement('div');
  hubGrid.className = 'hub-grid';
  const hubItems = [
    {
      label: 'اختر دولتك',
      emoji: '🇸🇦🇦🇪',
      action: () =>
        document.getElementById('countries-section')?.scrollIntoView({ behavior: 'smooth' })
    },
    {
      label: 'تحدي الأصدقاء',
      emoji: '⚔️',
      action: () =>
        openTwoPlayerSetupModal((p1, p2) =>
          startRound({
            mode: MODE_BY_ID.two_player,
            countryOverride: appState.selectedCountryId,
            player1Name: p1,
            player2Name: p2
          })
        )
    },
    {
      label: 'تحدي اليوم',
      emoji: p.canOpenSurpriseBoxToday ? '🎁' : '☀️',
      highlight: p.canOpenSurpriseBoxToday,
      action: openDailyBox
    },
    {
      label: 'المستويات',
      emoji: '🎯',
      action: () =>
        document.getElementById('levels-section')?.scrollIntoView({ behavior: 'smooth' })
    },
    {
      label: 'عجلة الحظ',
      emoji: '🎡',
      highlight: p.canSpinWheelToday,
      action: openWheel
    },
    {
      label: 'الإنجازات',
      emoji: '🏅',
      action: () => navigateToTab('profile')
    },
    {
      label: 'أفضل نتائجك',
      emoji: '📊',
      action: () => navigateToTab('challenges')
    },
    {
      label: 'مهام اليوم',
      emoji: '🏆',
      action: () => navigateToTab('challenges')
    },
    {
      label: 'كيفية اللعب',
      emoji: '📖',
      action: openHowToPlayModal
    }
  ];

  for (const item of hubItems) {
    const tile = document.createElement('button');
    tile.type = 'button';
    tile.className = `hub-tile ${item.highlight ? 'highlight' : ''}`;
    tile.innerHTML = `<span class="hub-emoji">${item.emoji}</span><span class="hub-label">${item.label}</span>`;
    tile.addEventListener('click', item.action);
    hubGrid.appendChild(tile);
  }
  container.appendChild(hubGrid);

  // Golden HilltopAds Booster Card (Home)
  container.appendChild(
    createBoosterRewardCard({
      buttonLabel: '🎁 احصل على 50 نقطة مجاناً',
      subtitle: 'افتح العرض في نافذة جديدة وعد للتطبيق لتحصل على +50 نقطة فورية (مرة كل 5 دقائق).',
      tag: 'home_booster_button'
    })
  );

  // Countries Section (6 GCC Countries Exclusively)
  const countriesSection = document.createElement('section');
  countriesSection.id = 'countries-section';
  countriesSection.style.display = 'flex';
  countriesSection.style.flexDirection = 'column';
  countriesSection.style.gap = '10px';

  const countriesHeader = document.createElement('div');
  countriesHeader.className = 'section-header';
  const cTitle = document.createElement('h2');
  cTitle.className = 'section-title';
  cTitle.textContent = 'اختر دولتك الخليجية';
  countriesHeader.appendChild(cTitle);
  if (appState.selectedCountryId) {
    const allBtn = document.createElement('button');
    allBtn.type = 'button';
    allBtn.className = 'btn btn-text';
    allBtn.textContent = 'الكل 🌴';
    allBtn.addEventListener('click', () => {
      appState.selectedCountryId = null;
      render();
    });
    countriesHeader.appendChild(allBtn);
  }

  const countriesGrid = document.createElement('div');
  countriesGrid.className = 'two-col-grid';
  for (const country of GULF_COUNTRIES) {
    const selected = appState.selectedCountryId === country.id;
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'country-card';
    if (selected) {
      btn.style.borderColor = country.accentColor;
      btn.style.borderWidth = '2px';
      btn.style.background = `${country.accentColor}22`;
    }
    btn.innerHTML = `
      <span class="country-flag">${country.flagEmoji}</span>
      <div>
        <span class="country-name">${country.shortName}</span>
        <span class="country-sub">20 عبارة محلية</span>
      </div>
    `;
    btn.addEventListener('click', () => {
      appState.selectedCountryId = country.id;
      startRound({ mode: MODE_BY_ID.country, countryOverride: country.id });
    });
    countriesGrid.appendChild(btn);
  }
  countriesSection.append(countriesHeader, countriesGrid);
  container.appendChild(countriesSection);

  // Special Modes Section
  const modesSection = document.createElement('section');
  modesSection.style.display = 'flex';
  modesSection.style.flexDirection = 'column';
  modesSection.style.gap = '10px';
  const mTitle = document.createElement('h2');
  mTitle.className = 'section-title';
  mTitle.textContent = 'أوضاع المنافسة والتحدي';
  const modesGrid = document.createElement('div');
  modesGrid.className = 'two-col-grid';
  const specialModeIds = ['random', 'ten', 'twenty', 'speed', 'no_mistakes', 'who_knows', 'two_player'];
  for (const mid of specialModeIds) {
    const mode = MODE_BY_ID[mid];
    const card = document.createElement('button');
    card.type = 'button';
    card.className = 'mode-card';
    card.innerHTML = `
      <div class="mode-card-head"><span>${mode.emoji}</span><span>${mode.titleAr}</span></div>
      <div class="mode-card-sub">${mode.subtitleAr}</div>
    `;
    card.addEventListener('click', () => {
      if (mode.id === 'two_player') {
        openTwoPlayerSetupModal((p1, p2) =>
          startRound({
            mode,
            countryOverride: appState.selectedCountryId,
            player1Name: p1,
            player2Name: p2
          })
        );
      } else {
        startRound({ mode, countryOverride: appState.selectedCountryId });
      }
    });
    modesGrid.appendChild(card);
  }
  modesSection.append(mTitle, modesGrid);
  container.appendChild(modesSection);

  // Levels Section
  const levelsSection = document.createElement('section');
  levelsSection.id = 'levels-section';
  levelsSection.style.display = 'flex';
  levelsSection.style.flexDirection = 'column';
  levelsSection.style.gap = '10px';
  const unlockedCount = CHALLENGE_LEVELS.filter((lvl) =>
    isLevelUnlocked(lvl, p.totalPoints, p.roundsCompleted)
  ).length;
  const lvlHeader = document.createElement('div');
  lvlHeader.className = 'section-header';
  lvlHeader.innerHTML = `
    <h2 class="section-title">مستويات التحدي الخمسة</h2>
    <span class="pill-badge pill-secondary-container">${unlockedCount} / ${CHALLENGE_LEVELS.length} مفتوحة</span>
  `;
  levelsSection.appendChild(lvlHeader);

  for (const level of CHALLENGE_LEVELS) {
    const unlocked = isLevelUnlocked(level, p.totalPoints, p.roundsCompleted);
    const el = document.createElement(unlocked ? 'button' : 'div');
    if (unlocked) el.type = 'button';
    el.className = `level-card ${unlocked ? 'unlocked' : 'locked'}`;
    const icon = !unlocked
      ? '🔒'
      : level.id === 'laugh_guess'
      ? '🏆'
      : level.id === 'impossible'
      ? '⚡'
      : '▶️';
    const ratio =
      level.requiredPoints > 0
        ? Math.min(100, Math.max(0, (p.totalPoints / level.requiredPoints) * 100))
        : 100;

    el.innerHTML = `
      <div class="level-top">
        <div style="display:flex;align-items:center;gap:10px;">
          <span class="level-icon-circle">${icon}</span>
          <div>
            <strong style="display:block;font-family:Cairo,sans-serif;">${level.titleAr}</strong>
            <span class="muted-text">${level.subtitleAr}</span>
          </div>
        </div>
        ${unlocked ? '<span class="pill-badge pill-primary">العب الآن</span>' : ''}
      </div>
      <p class="muted-text">${level.descriptionAr}</p>
      <div class="level-meta-row">
        <span>✅ ${level.questionCount} عبارات</span>
        <span>⏱️ ${level.secondsPerQuestion ? `${level.secondsPerQuestion} ثانية/سؤال` : 'بدون مؤقت'}</span>
        ${level.hasFiftyFiftyHint ? '<span>⚡ مساعدة 50:50</span>' : ''}
      </div>
      ${
        !unlocked && level.requiredPoints > 0
          ? `<div style="display:flex;flex-direction:column;gap:5px;">
               <span style="font-size:0.82rem;color:var(--tertiary);font-weight:700;">🔒 ${level.unlockRequirementAr}</span>
               <div class="progress-track"><div class="progress-fill secondary" style="width:${ratio}%"></div></div>
             </div>`
          : ''
      }
    `;
    if (unlocked) {
      el.addEventListener('click', () => startRound({ level, mode: MODE_BY_ID.level }));
    }
    levelsSection.appendChild(el);
  }
  container.appendChild(levelsSection);

  // HilltopAds Banner Slot (Home)
  if (!appState.adDismissed.home) {
    const ad = createHilltopBannerSlot('home', () => {
      appState.adDismissed.home = true;
      render();
    });
    if (ad) container.appendChild(ad);
  }
}

function renderQuizView(container) {
  const q = appState.quiz;
  if (!q) return;

  if (q.summary) {
    renderResultView(container, q.summary);
    return;
  }

  if (q.mode.id === 'two_player' && q.awaitingPassDevice) {
    const nextName = q.activePlayerIndex === 1 ? q.player1Name : q.player2Name;
    const passCard = document.createElement('div');
    passCard.className = 'card card-padded';
    passCard.style.textAlign = 'center';
    passCard.style.display = 'flex';
    passCard.style.flexDirection = 'column';
    passCard.style.alignItems = 'center';
    passCard.style.gap = '14px';
    passCard.style.marginTop = '32px';

    const emoji = document.createElement('div');
    emoji.style.fontSize = '3.2rem';
    emoji.textContent = '⚔️';
    const sub = document.createElement('p');
    sub.className = 'muted-text';
    sub.textContent = 'مرّر الجهاز الآن إلى:';
    const playerTitle = document.createElement('h2');
    playerTitle.className = 'page-title';
    playerTitle.style.color = 'var(--primary)';
    playerTitle.textContent = nextName;
    const scoreLine = document.createElement('p');
    scoreLine.textContent = `${q.player1Name}: ${q.player1Score}  •  ${q.player2Name}: ${q.player2Score}`;
    const readyBtn = document.createElement('button');
    readyBtn.type = 'button';
    readyBtn.className = 'btn btn-primary btn-full';
    readyBtn.textContent = 'أنا جاهز للسؤال! 🎯';
    readyBtn.addEventListener('click', confirmPassDeviceReady);

    passCard.append(emoji, sub, playerTitle, scoreLine, readyBtn);
    container.appendChild(passCard);
    return;
  }

  const currentQ = q.questions[q.currentIndex];
  if (!currentQ) return;
  const phrase = currentQ.phrase;
  const country = COUNTRY_BY_ID[phrase.countryId];
  const optionLetters = ['أ', 'ب', 'ج', 'د'];
  const headerTitle =
    q.mode.id === 'level' ? q.level.titleAr : `${q.mode.emoji} ${q.mode.titleAr}`;
  const hintAllowed =
    q.mode.id !== 'no_mistakes' &&
    q.mode.id !== 'speed' &&
    (q.mode.id !== 'level' || q.level.hasFiftyFiftyHint);

  // Top Bar
  const topBar = document.createElement('div');
  topBar.className = 'quiz-topbar';

  const exitBtn = document.createElement('button');
  exitBtn.type = 'button';
  exitBtn.className = 'icon-btn';
  exitBtn.setAttribute('aria-label', 'العودة');
  exitBtn.textContent = '➜';
  exitBtn.addEventListener('click', () => navigateToTab('home'));

  const centerCol = document.createElement('div');
  centerCol.style.textAlign = 'center';
  centerCol.innerHTML = `
    <strong style="display:block;font-family:Cairo,sans-serif;">${headerTitle}</strong>
    <span class="muted-text" style="font-size:0.82rem;">السؤال ${q.currentIndex + 1} من ${q.questions.length}</span>
  `;

  const rightRow = document.createElement('div');
  rightRow.style.display = 'flex';
  rightRow.style.alignItems = 'center';
  rightRow.style.gap = '6px';
  if (q.currentStreak >= 2) {
    const streak = document.createElement('span');
    streak.className = 'pill-badge pill-secondary-container';
    streak.textContent = `🔥 ${q.currentStreak}x`;
    rightRow.appendChild(streak);
  }
  const soundBtn = document.createElement('button');
  soundBtn.type = 'button';
  soundBtn.className = 'icon-btn';
  soundBtn.setAttribute('aria-label', 'تبديل الصوت');
  soundBtn.textContent = appState.progress.soundEnabled ? '🔊' : '🔇';
  soundBtn.addEventListener('click', () => {
    appState.progress = toggleSoundSetting();
    render();
  });
  rightRow.appendChild(soundBtn);
  topBar.append(exitBtn, centerCol, rightRow);
  container.appendChild(topBar);

  if (q.mode.id === 'two_player') {
    const pBar = document.createElement('div');
    pBar.className = 'card card-secondary-container card-padded';
    pBar.style.display = 'flex';
    pBar.style.justifyContent = 'space-between';
    const activeName = q.activePlayerIndex === 1 ? q.player1Name : q.player2Name;
    const left = document.createElement('strong');
    left.textContent = `دور: ${activeName}`;
    const right = document.createElement('strong');
    right.style.color = 'var(--primary)';
    right.textContent = `${q.player1Score} - ${q.player2Score}`;
    pBar.append(left, right);
    container.appendChild(pBar);
  }

  if (q.targetScoreToBeat !== null) {
    const targetBar = document.createElement('div');
    targetBar.className = 'card card-secondary-container card-padded';
    targetBar.style.textAlign = 'center';
    targetBar.textContent = `🎯 التحدي: اهزم نتيجة صديقك (${q.targetScoreToBeat}%)`;
    container.appendChild(targetBar);
  }

  // Progress & Timer
  const progressRatio = ((q.currentIndex + 1) / Math.max(1, q.questions.length)) * 100;
  const progressWrap = document.createElement('div');
  progressWrap.style.display = 'flex';
  progressWrap.style.flexDirection = 'column';
  progressWrap.style.gap = '8px';
  progressWrap.innerHTML = `<div class="progress-track"><div class="progress-fill" style="width:${progressRatio}%"></div></div>`;

  const metaRow = document.createElement('div');
  metaRow.className = 'section-header';
  const ptsSpan = document.createElement('strong');
  ptsSpan.style.color = 'var(--primary)';
  ptsSpan.textContent =
    q.mode.id === 'no_mistakes'
      ? `🛡️ تحدي بدون أخطاء • النقاط: ${q.pointsEarnedInRound}`
      : `نقاط الجولة: ${q.pointsEarnedInRound}`;
  metaRow.appendChild(ptsSpan);

  if (q.remainingSeconds !== null) {
    const tBadge = document.createElement('span');
    tBadge.id = 'quiz-timer-badge';
    tBadge.className = `pill-badge ${q.remainingSeconds <= 5 ? 'pill-wrong' : ''}`;
    if (q.remainingSeconds > 5) {
      tBadge.style.background = 'var(--surface-variant)';
      tBadge.style.color = 'var(--on-surface-variant)';
    }
    tBadge.textContent = `⏱️ ${q.remainingSeconds} ث`;
    metaRow.appendChild(tBadge);
  }
  progressWrap.appendChild(metaRow);
  container.appendChild(progressWrap);

  // Prompt Card
  const promptCard = document.createElement('div');
  promptCard.className = 'quiz-prompt-card';
  const pill = document.createElement('span');
  pill.className = 'quiz-prompt-pill';
  pill.textContent = !q.isAnswered
    ? 'خمّن معنى هذه العبارة الخليجية'
    : `${country.flagEmoji} ${country.arabicName}`;
  const phraseH = document.createElement('h2');
  phraseH.className = 'quiz-phrase-text';
  phraseH.textContent = `« ${phrase.phrase} »`;
  promptCard.append(pill, phraseH);

  if (!q.isAnswered) {
    const actionsWrap = document.createElement('div');
    actionsWrap.className = 'quiz-hint-actions';

    if (hintAllowed) {
      const hintBtn = document.createElement('button');
      hintBtn.type = 'button';
      hintBtn.className = 'btn-hint-white';
      hintBtn.disabled = q.hintUsedInRound;
      hintBtn.textContent = q.hintUsedInRound
        ? '✨ تم استخدام المساعدة'
        : '✨ حذف إجابتين (50:50)';
      hintBtn.addEventListener('click', useFiftyFiftyHint);
      actionsWrap.appendChild(hintBtn);
    }

    if (!q.freeHintShown) {
      const remMs = getBoosterCooldownRemainingMs();
      const freeHintBtn = document.createElement('button');
      freeHintBtn.type = 'button';
      freeHintBtn.className = `btn-gold-booster-sm ${remMs > 0 ? 'is-cooldown' : ''}`;
      freeHintBtn.setAttribute('data-testid', 'quiz_free_hint_button');
      if (remMs > 0) {
        freeHintBtn.setAttribute('data-booster-countdown', 'hint');
        freeHintBtn.textContent = `💡 تلميح (${formatCooldownMmSs(remMs)})`;
        ensureBoosterCountdownLoop();
      } else {
        freeHintBtn.textContent = '💡 تلميح مجاني';
      }
      freeHintBtn.addEventListener('click', useBoosterFreeHint);
      actionsWrap.appendChild(freeHintBtn);
    }

    if (actionsWrap.childElementCount > 0) {
      promptCard.appendChild(actionsWrap);
    }
  }
  container.appendChild(promptCard);

  if (q.freeHintShown && !q.isAnswered) {
    const hintBox = document.createElement('div');
    hintBox.className = 'free-hint-box';
    hintBox.innerHTML = `
      <strong>💡 تلميح مجاني للإجابة:</strong>
      <span>هذه العبارة من لهجة ${country.flagEmoji} ${country.shortName}</span>
      <span>💬 مثال في جملة: «${phrase.exampleSentence}»</span>
    `;
    container.appendChild(hintBox);
  }

  // Options
  const optionsStack = document.createElement('div');
  optionsStack.className = 'options-stack';
  currentQ.shuffledOptions.forEach((option, idx) => {
    const isEliminated = q.eliminatedOptions.has(option);
    const isSelected = option === q.selectedOption;
    const isCorrectOpt = option === phrase.correctMeaning;

    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'option-card';
    btn.disabled = q.isAnswered || isEliminated;

    if (!q.isAnswered && isEliminated) btn.classList.add('eliminated');
    if (q.isAnswered && isCorrectOpt) btn.classList.add('correct');
    else if (q.isAnswered && isSelected && !isCorrectOpt) btn.classList.add('wrong');

    const badge = document.createElement('span');
    badge.className = 'option-badge';
    badge.textContent =
      q.isAnswered && isCorrectOpt
        ? '✓'
        : q.isAnswered && isSelected
        ? '✕'
        : optionLetters[idx] || String(idx + 1);

    const text = document.createElement('span');
    text.textContent = option;

    btn.append(badge, text);
    btn.addEventListener('click', () => submitAnswer(option));
    optionsStack.appendChild(btn);
  });
  container.appendChild(optionsStack);

  // Explanation Card after answer
  if (q.isAnswered) {
    const isCorrect = q.selectedOption === phrase.correctMeaning;
    const b = q.lastAnswerBreakdown;
    const expCard = document.createElement('div');
    expCard.className = 'explanation-card';

    const top = document.createElement('div');
    top.className = 'section-header';
    const fb = document.createElement('strong');
    fb.style.color = isCorrect ? 'var(--correct)' : 'var(--wrong)';
    fb.textContent = q.feedbackMessage || (isCorrect ? '🎉 كفو! إجابة صحيحة' : '😅 قريبة!');
    top.appendChild(fb);
    if (isCorrect && b) {
      const ptsPill = document.createElement('span');
      ptsPill.className = 'pill-badge pill-correct';
      ptsPill.textContent = `+${b.total} نقطة`;
      top.appendChild(ptsPill);
    }
    expCard.appendChild(top);

    if (isCorrect && b && (b.streakBonus > 0 || b.speedBonus > 0)) {
      const parts = [`+${b.basePoints} أساسي`];
      if (b.streakBonus > 0) parts.push(`+${b.streakBonus} سلسلة 🔥`);
      if (b.speedBonus > 0) parts.push(`+${b.speedBonus} سرعة ⚡`);
      const br = document.createElement('small');
      br.style.color = 'var(--primary)';
      br.style.fontWeight = '700';
      br.textContent = parts.join('  •  ');
      expCard.appendChild(br);
    }

    const inner = document.createElement('div');
    inner.className = 'explanation-inner';
    const origin = document.createElement('strong');
    origin.style.color = 'var(--primary)';
    origin.textContent = `${country.flagEmoji} تنتمي إلى: ${country.arabicName}`;
    inner.appendChild(origin);

    if (phrase.sharedCountryIds.length > 0) {
      const sharedText = phrase.sharedCountryIds
        .map((cid) => `${COUNTRY_BY_ID[cid].flagEmoji} ${COUNTRY_BY_ID[cid].shortName}`)
        .join('، ');
      const sharedEl = document.createElement('small');
      sharedEl.style.color = 'var(--secondary)';
      sharedEl.style.fontWeight = '700';
      sharedEl.textContent = `شائعة أيضاً في: ${sharedText}`;
      inner.appendChild(sharedEl);
    }

    const funP = document.createElement('p');
    funP.className = 'muted-text';
    funP.style.color = 'var(--on-surface)';
    funP.textContent = phrase.funExplanation;

    const exP = document.createElement('strong');
    exP.style.color = 'var(--on-surface-variant)';
    exP.textContent = `💬 مثال: «${phrase.exampleSentence}»`;

    inner.append(funP, exP);
    expCard.appendChild(inner);

    const endForNoMistakes = q.mode.id === 'no_mistakes' && !isCorrect;
    const isLast = endForNoMistakes || q.currentIndex + 1 >= q.questions.length;
    const nextBtn = document.createElement('button');
    nextBtn.type = 'button';
    nextBtn.className = 'btn btn-primary btn-full';
    nextBtn.textContent = isLast ? 'عرض النتيجة ⬅' : 'العبارة التالية ⬅';
    nextBtn.addEventListener('click', nextQuestionOrFinish);
    expCard.appendChild(nextBtn);

    container.appendChild(expCard);
  }
}

function renderResultView(container, summary) {
  const accuracyPercent =
    summary.totalCount > 0 ? Math.floor((summary.correctCount / summary.totalCount) * 100) : 0;
  const isVictory = summary.isTwoPlayer || accuracyPercent >= 50;
  const shareText = buildResultShareText(summary);
  const friendText = buildFriendChallengeText(summary);
  const shareUrl = buildChallengeLink(summary.mode, summary.countryFilter, accuracyPercent);

  const mainCard = document.createElement('section');
  mainCard.className = 'card card-padded';
  mainCard.style.textAlign = 'center';
  mainCard.style.display = 'flex';
  mainCard.style.flexDirection = 'column';
  mainCard.style.gap = '12px';

  const img = document.createElement('img');
  img.src = './assets/images/img_trophy_celebration.jpg';
  img.alt = 'احتفالية الفوز';
  img.className = 'trophy-img';
  mainCard.appendChild(img);

  if (summary.isTwoPlayer) {
    const h = document.createElement('h2');
    h.className = 'page-title';
    h.style.color = 'var(--primary)';
    h.textContent =
      summary.player1Score > summary.player2Score
        ? `🏆 الفائز: ${summary.player1Name}!`
        : summary.player2Score > summary.player1Score
        ? `🏆 الفائز: ${summary.player2Name}!`
        : '🤝 تعادل خليجي مثير!';
    mainCard.appendChild(h);

    const pRow = document.createElement('div');
    pRow.className = 'two-col-grid';
    const c1 = document.createElement('div');
    c1.className = 'stat-chip';
    c1.innerHTML = `<span class="stat-chip-val">${summary.player1Score} ن</span>`;
    const l1 = document.createElement('span');
    l1.className = 'stat-chip-lbl';
    l1.textContent = `${summary.player1Name} (${summary.player1Correct} صح)`;
    c1.appendChild(l1);

    const c2 = document.createElement('div');
    c2.className = 'stat-chip';
    c2.innerHTML = `<span class="stat-chip-val">${summary.player2Score} ن</span>`;
    const l2 = document.createElement('span');
    l2.className = 'stat-chip-lbl';
    l2.textContent = `${summary.player2Name} (${summary.player2Correct} صح)`;
    c2.appendChild(l2);

    pRow.append(c1, c2);
    mainCard.appendChild(pRow);
  } else {
    const h = document.createElement('h2');
    h.className = 'page-title';
    h.style.color = 'var(--primary)';
    h.textContent =
      summary.perfectBonus > 0
        ? '🏆 جولة مثالية بلا أخطاء!'
        : accuracyPercent >= 80
        ? `🔥 أسطوري! نتيجتك ${accuracyPercent}%`
        : isVictory
        ? `🎉 كفو والله! أداء رائع (${accuracyPercent}%)`
        : `💪 محاولة طيبة (${accuracyPercent}%)، جرب مرة ثانية!`;
    mainCard.appendChild(h);

    if (summary.targetScoreToBeat !== null) {
      const beatIt = accuracyPercent > summary.targetScoreToBeat;
      const badge = document.createElement('div');
      badge.className = `pill-badge ${beatIt ? 'pill-correct' : 'pill-secondary-container'}`;
      badge.style.margin = '0 auto';
      badge.textContent = beatIt
        ? `🥇 كفو! تفوقت على نتيجة صديقك (${summary.targetScoreToBeat}%)`
        : `😅 صديقك جاب ${summary.targetScoreToBeat}% — جرب مرة ثانية وغلبه!`;
      mainCard.appendChild(badge);
    }

    const sub = document.createElement('strong');
    sub.textContent = `${summary.correctCount} من ${summary.totalCount} إجابات صحيحة`;
    mainCard.appendChild(sub);

    const statsRow = document.createElement('div');
    statsRow.className = 'stats-row-3';
    statsRow.innerHTML = `
      <div class="stat-chip"><span class="stat-chip-val">+${summary.totalPointsEarned}</span><span class="stat-chip-lbl">النقاط المكتسبة</span></div>
      <div class="stat-chip"><span class="stat-chip-val">${summary.maxStreak}x 🔥</span><span class="stat-chip-lbl">أعلى سلسلة</span></div>
      <div class="stat-chip"><span class="stat-chip-val">${summary.fastAnswersCount} ⚡</span><span class="stat-chip-lbl">إجابات سريعة</span></div>
    `;
    mainCard.appendChild(statsRow);
  }

  if (summary.perfectBonus > 0) {
    const perf = document.createElement('div');
    perf.className = 'pill-badge pill-correct';
    perf.style.margin = '0 auto';
    perf.textContent = `✨ مكافأة الجولة بدون أخطاء: +${summary.perfectBonus} نقطة إضافية!`;
    mainCard.appendChild(perf);
  }
  container.appendChild(mainCard);

  if (summary.promotedTitle) {
    const promo = document.createElement('div');
    promo.className = 'card card-secondary-container card-padded';
    promo.style.textAlign = 'center';
    promo.innerHTML = `
      <span style="display:block;font-weight:700;">🎖️ ترقية لقب جديد!</span>
      <strong style="font-size:1.2rem;">${summary.promotedTitle.badgeEmoji} ${summary.promotedTitle.titleAr}</strong>
    `;
    container.appendChild(promo);
  }

  if (summary.newlyUnlockedLevels.length > 0) {
    const lvlCard = document.createElement('div');
    lvlCard.className = 'card card-primary-container card-padded';
    lvlCard.innerHTML = `
      <strong style="display:block;margin-bottom:6px;">🔓 تم فتح مستويات جديدة:</strong>
      ${summary.newlyUnlockedLevels.map((l) => `<div>• ${l.titleAr}</div>`).join('')}
    `;
    container.appendChild(lvlCard);
  }

  if (summary.newlyUnlockedBadgeIds.length > 0) {
    const names = appState.progress.allBadges
      .filter((b) => summary.newlyUnlockedBadgeIds.includes(b.id))
      .map((b) => `${b.emoji} ${b.titleAr}`)
      .join('  •  ');
    if (names) {
      const bCard = document.createElement('div');
      bCard.className = 'card card-surface-variant card-padded';
      bCard.innerHTML = `<strong>🏅 شارات جديدة: ${names}</strong>`;
      container.appendChild(bCard);
    }
  }

  // Viral Sharing Card
  const shareCard = document.createElement('section');
  shareCard.className = 'card card-padded';
  shareCard.style.display = 'flex';
  shareCard.style.flexDirection = 'column';
  shareCard.style.gap = '10px';
  const sTitle = document.createElement('strong');
  sTitle.style.color = 'var(--primary)';
  sTitle.textContent = '🚀 شارك نتيجتك وتحدَّ أصدقاءك!';
  shareCard.appendChild(sTitle);

  const primaryRow = document.createElement('div');
  primaryRow.className = 'share-row';
  const shareResBtn = document.createElement('button');
  shareResBtn.type = 'button';
  shareResBtn.className = 'btn btn-primary';
  shareResBtn.textContent = '📤 مشاركة النتيجة';
  shareResBtn.addEventListener('click', () =>
    shareContent(shareText, 'مشاركة النتيجة', showToast)
  );
  const challFriendsBtn = document.createElement('button');
  challFriendsBtn.type = 'button';
  challFriendsBtn.className = 'btn btn-secondary';
  challFriendsBtn.textContent = '⚔️ تحدَّ أصدقاءك';
  challFriendsBtn.addEventListener('click', () =>
    shareContent(friendText, 'تحدَّ أصدقاءك', showToast)
  );
  primaryRow.append(shareResBtn, challFriendsBtn);
  shareCard.appendChild(primaryRow);

  if (summary.hardestPhrase) {
    const hardestBtn = document.createElement('button');
    hardestBtn.type = 'button';
    hardestBtn.className = 'btn btn-outline btn-full';
    hardestBtn.textContent = `🧠 شارك أصعب عبارة: «${summary.hardestPhrase.phrase}»`;
    hardestBtn.addEventListener('click', () => {
      const txt = buildHardestPhraseText(summary.hardestPhrase, summary.mode);
      shareContent(txt, 'مشاركة أصعب عبارة', showToast);
    });
    shareCard.appendChild(hardestBtn);
  }

  const socialRow = document.createElement('div');
  socialRow.className = 'share-row';
  const waBtn = document.createElement('button');
  waBtn.type = 'button';
  waBtn.className = 'btn btn-outline';
  waBtn.textContent = 'واتساب';
  waBtn.addEventListener('click', () => openWhatsAppShare(shareText));

  const tgBtn = document.createElement('button');
  tgBtn.type = 'button';
  tgBtn.className = 'btn btn-outline';
  tgBtn.textContent = 'تليجرام';
  tgBtn.addEventListener('click', () => openTelegramShare(shareText, shareUrl));

  const fbBtn = document.createElement('button');
  fbBtn.type = 'button';
  fbBtn.className = 'btn btn-outline';
  fbBtn.textContent = 'فيسبوك';
  fbBtn.addEventListener('click', () => openFacebookShare(shareText, shareUrl));

  socialRow.append(waBtn, tgBtn, fbBtn);
  shareCard.appendChild(socialRow);
  container.appendChild(shareCard);

  // Golden HilltopAds Booster Card (Result)
  container.appendChild(
    createBoosterRewardCard({
      buttonLabel: 'شاهد إعلان واحصل على نقاط إضافية',
      subtitle: 'ارفع رصيدك فوراً بمقدار +50 نقطة عند العودة من النافذة الجديدة.',
      tag: 'result_booster_button'
    })
  );

  // HilltopAds Banner Slot (Result)
  if (!appState.adDismissed.result) {
    const ad = createHilltopBannerSlot('result', () => {
      appState.adDismissed.result = true;
      render();
    });
    if (ad) container.appendChild(ad);
  }

  const playAgainBtn = document.createElement('button');
  playAgainBtn.type = 'button';
  playAgainBtn.className = 'btn btn-primary btn-full';
  playAgainBtn.textContent = '🔄 العب جولة جديدة';
  playAgainBtn.addEventListener('click', () =>
    startRound({
      level: summary.level,
      mode: summary.mode,
      countryOverride: summary.countryFilter?.id || null,
      player1Name: summary.player1Name,
      player2Name: summary.player2Name
    })
  );

  const homeBtn = document.createElement('button');
  homeBtn.type = 'button';
  homeBtn.className = 'btn btn-outline btn-full';
  homeBtn.textContent = '🏠 العودة للرئيسية';
  homeBtn.addEventListener('click', () => navigateToTab('home'));

  container.append(playAgainBtn, homeBtn);
}

function renderChallengesView(container) {
  const p = appState.progress;

  const head = document.createElement('div');
  head.innerHTML = `
    <h2 class="page-title">التحديات اليومية وأفضل النتائج</h2>
    <p class="muted-text">أكمل مهام اليوم واستعرض سجلاتك المميزة في تحدي اللهجات</p>
  `;
  container.appendChild(head);

  const bestCard = document.createElement('div');
  bestCard.className = 'card card-primary-container card-padded';
  bestCard.innerHTML = `
    <div class="stats-row-4">
      <div style="text-align:center;"><strong style="display:block;color:var(--primary);font-size:1.15rem;">${p.bestRoundPoints} ن</strong><small>أعلى جولة</small></div>
      <div style="text-align:center;"><strong style="display:block;color:var(--primary);font-size:1.15rem;">${p.bestAccuracyPercent}%</strong><small>أعلى دقة</small></div>
      <div style="text-align:center;"><strong style="display:block;color:var(--primary);font-size:1.15rem;">${p.bestSurvivalCount}</strong><small>صمود بلا خطأ</small></div>
      <div style="text-align:center;"><strong style="display:block;color:var(--primary);font-size:1.15rem;">${p.bestWinStreak}</strong><small>انتصارات متتالية</small></div>
    </div>
  `;
  container.appendChild(bestCard);

  for (const ch of p.dailyChallenges) {
    const ratio = Math.min(100, Math.max(0, (ch.progress / ch.target) * 100));
    const card = document.createElement('div');
    card.className = 'card card-padded';
    card.style.display = 'flex';
    card.style.flexDirection = 'column';
    card.style.gap = '10px';
    card.innerHTML = `
      <div class="section-header">
        <strong style="font-size:1.05rem;">${ch.titleAr}</strong>
        <span class="pill-badge pill-secondary-container">+${ch.rewardPoints} نقطة</span>
      </div>
      <p class="muted-text">${ch.descriptionAr}</p>
      <div style="display:flex;align-items:center;gap:10px;">
        <div class="progress-track" style="flex:1;">
          <div class="progress-fill ${ch.isCompleted ? 'correct' : ''}" style="width:${ratio}%"></div>
        </div>
        <strong>${ch.progress} / ${ch.target}</strong>
      </div>
    `;
    if (ch.isClaimed) {
      const claimed = document.createElement('div');
      claimed.className = 'pill-badge pill-correct';
      claimed.textContent = '✅ تم استلام المكافأة بنجاح';
      card.appendChild(claimed);
    } else if (ch.isCompleted) {
      const claimBtn = document.createElement('button');
      claimBtn.type = 'button';
      claimBtn.className = 'btn btn-emerald btn-full';
      claimBtn.textContent = `استلم الجائزة (+${ch.rewardPoints} نقطة) 🎁`;
      claimBtn.addEventListener('click', () => {
        const res = claimDailyChallengeReward(ch.id, ch.rewardPoints);
        appState.progress = res.progress;
        if (res.claimed) {
          soundPlayer.playCelebration(appState.progress.soundEnabled);
          showToast(`🎁 تم إضافة +${ch.rewardPoints} نقطة إلى رصيدك!`);
          render();
        }
      });
      card.appendChild(claimBtn);
    }
    container.appendChild(card);
  }

  // HilltopAds Banner Slot (Challenges)
  if (!appState.adDismissed.challenges) {
    const ad = createHilltopBannerSlot('challenges', () => {
      appState.adDismissed.challenges = true;
      render();
    });
    if (ad) container.appendChild(ad);
  }

  const recentTitle = document.createElement('h3');
  recentTitle.className = 'section-title';
  recentTitle.textContent = 'سجل الجولات الأخيرة';
  container.appendChild(recentTitle);

  if (p.recentRounds.length === 0) {
    const empty = document.createElement('div');
    empty.className = 'card card-surface-variant card-padded';
    empty.textContent = 'لم تلعب أي جولة بعد. ابدأ التحدي الآن لتظهر نتائجك هنا!';
    container.appendChild(empty);
  } else {
    for (const round of p.recentRounds) {
      const modeTitle = MODE_BY_ID[round.modeId]?.titleAr;
      const levelTitle = LEVEL_BY_ID[round.levelId]?.titleAr || round.levelId;
      const titleText =
        round.modeId === 'level' || !modeTitle ? levelTitle : modeTitle;
      const rowCard = document.createElement('div');
      rowCard.className = 'card card-padded';
      rowCard.style.display = 'flex';
      rowCard.style.alignItems = 'center';
      rowCard.style.justifyContent = 'space-between';
      rowCard.style.gap = '10px';
      rowCard.innerHTML = `
        <div>
          <strong style="display:block;">${titleText}</strong>
          <span class="muted-text">${round.countryFilter || 'جميع دول الخليج'} • ${round.correctCount}/${round.totalCount} صحيحة</span>
        </div>
        <span class="pill-badge ${round.isPerfect ? 'pill-correct' : 'pill-primary-container'}">+${round.pointsEarned} نقطة</span>
      `;
      container.appendChild(rowCard);
    }
  }
}

function renderEncyclopediaView(container) {
  const discovered = appState.progress.discoveredPhraseIds;

  const head = document.createElement('div');
  head.innerHTML = `
    <h2 class="page-title">موسوعة اللهجات الخليجية (120 عبارة)</h2>
    <p class="muted-text">اكتشفت ${discovered.size} من 120 عبارة أثناء اللعب • 20 عبارة لكل دولة خليجية</p>
  `;
  container.appendChild(head);

  const search = document.createElement('input');
  search.type = 'search';
  search.className = 'search-input';
  search.placeholder = '🔍 ابحث عن كلمة أو معنى خليجي...';
  search.value = appState.encyclopediaSearchQuery;
  search.addEventListener('input', (e) => {
    appState.encyclopediaSearchQuery = e.target.value;
    renderEncyclopediaListOnly();
  });
  container.appendChild(search);

  const chipsRow = document.createElement('div');
  chipsRow.className = 'chips-row';
  const allChip = document.createElement('button');
  allChip.type = 'button';
  allChip.className = `filter-chip ${!appState.encyclopediaFilterCountryId ? 'active' : ''}`;
  allChip.textContent = 'الكل (120)';
  allChip.addEventListener('click', () => {
    appState.encyclopediaFilterCountryId = null;
    render();
  });
  chipsRow.appendChild(allChip);

  for (const country of GULF_COUNTRIES) {
    const active = appState.encyclopediaFilterCountryId === country.id;
    const chip = document.createElement('button');
    chip.type = 'button';
    chip.className = `filter-chip ${active ? 'active' : ''}`;
    if (active) chip.style.background = country.accentColor;
    chip.textContent = `${country.flagEmoji} ${country.shortName}`;
    chip.addEventListener('click', () => {
      appState.encyclopediaFilterCountryId = country.id;
      render();
    });
    chipsRow.appendChild(chip);
  }
  container.appendChild(chipsRow);

  if (!appState.adDismissed.encyclopedia) {
    const ad = createHilltopBannerSlot('encyclopedia', () => {
      appState.adDismissed.encyclopedia = true;
      render();
    });
    if (ad) container.appendChild(ad);
  }

  const listWrap = document.createElement('div');
  listWrap.id = 'encyclopedia-list-wrap';
  listWrap.style.display = 'flex';
  listWrap.style.flexDirection = 'column';
  listWrap.style.gap = '12px';
  container.appendChild(listWrap);

  renderEncyclopediaListOnly();
}

function renderEncyclopediaListOnly() {
  const listWrap = document.getElementById('encyclopedia-list-wrap');
  if (!listWrap) return;
  listWrap.innerHTML = '';

  const discovered = appState.progress.discoveredPhraseIds;
  const q = appState.encyclopediaSearchQuery.trim();
  const cid = appState.encyclopediaFilterCountryId;
  const filtered = ALL_PHRASES.filter((item) => {
    const matchesCountry =
      !cid || item.countryId === cid || item.sharedCountryIds.includes(cid);
    const matchesSearch =
      !q ||
      item.phrase.includes(q) ||
      item.correctMeaning.includes(q) ||
      item.funExplanation.includes(q);
    return matchesCountry && matchesSearch;
  });

  if (filtered.length === 0) {
    const empty = document.createElement('div');
    empty.className = 'card card-surface-variant card-padded';
    empty.style.textAlign = 'center';
    empty.innerHTML = `<div style="font-size:2rem;">🔍</div><strong>لم نعثر على عبارة مطابقة لبحثك</strong>`;
    listWrap.appendChild(empty);
    return;
  }

  for (const phrase of filtered) {
    const country = COUNTRY_BY_ID[phrase.countryId];
    const isDiscovered = discovered.has(phrase.id);
    const card = document.createElement('article');
    card.className = 'card card-padded';
    card.style.display = 'flex';
    card.style.flexDirection = 'column';
    card.style.gap = '6px';

    const sharedLine =
      phrase.sharedCountryIds.length > 0
        ? `<small style="color:var(--secondary);font-weight:700;">مشتركة مع: ${phrase.sharedCountryIds
            .map((id) => `${COUNTRY_BY_ID[id].flagEmoji} ${COUNTRY_BY_ID[id].shortName}`)
            .join('، ')}</small>`
        : '';

    card.innerHTML = `
      <div class="section-header">
        <strong style="font-size:1.15rem;color:var(--primary);">« ${phrase.phrase} »</strong>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          ${isDiscovered ? '<span class="pill-badge pill-secondary-container">مُكتشفة ✓</span>' : ''}
          <span class="pill-badge" style="background:${country.accentColor}22;color:${country.accentColor};">${country.flagEmoji} ${country.shortName}</span>
        </div>
      </div>
      <strong>${phrase.correctMeaning}</strong>
      ${sharedLine}
      <p class="muted-text">💬 «${phrase.exampleSentence}»</p>
      <p class="muted-text">${phrase.funExplanation}</p>
    `;
    listWrap.appendChild(card);
  }
}

function renderProfileView(container) {
  const p = appState.progress;
  const currentTitle = p.currentTitle;
  const nextTitle = p.nextTitle;

  const titleCard = document.createElement('div');
  titleCard.className = 'card card-primary-container card-padded';
  titleCard.style.display = 'flex';
  titleCard.style.flexDirection = 'column';
  titleCard.style.gap = '8px';

  let nextHtml = '';
  if (nextTitle) {
    const span = Math.max(1, nextTitle.minPoints - currentTitle.minPoints);
    const done = Math.max(0, p.totalPoints - currentTitle.minPoints);
    const ratio = Math.min(100, Math.max(0, (done / span) * 100));
    nextHtml = `
      <div class="progress-track" style="background:var(--surface);">
        <div class="progress-fill" style="width:${ratio}%"></div>
      </div>
      <small>متبقي ${nextTitle.minPoints - p.totalPoints} نقطة للوصول إلى لقب: ${nextTitle.badgeEmoji} ${nextTitle.titleAr}</small>
    `;
  }

  const bonusNote =
    p.bonusPoints > 0
      ? `<small style="color:var(--secondary);font-weight:700;">🎁 تشمل +${p.bonusPoints} نقطة إضافية محفوظة</small>`
      : '';

  titleCard.innerHTML = `
    <h2 class="page-title">${currentTitle.badgeEmoji} ${currentTitle.titleAr}</h2>
    <p class="muted-text" style="color:inherit;opacity:0.9;">${currentTitle.descriptionAr}</p>
    <strong style="color:var(--primary);">مجموع النقاط: ${p.totalPoints} نقطة</strong>
    ${bonusNote}
    ${nextHtml}
  `;
  container.appendChild(titleCard);

  const row1 = document.createElement('div');
  row1.className = 'stats-row-3';
  row1.innerHTML = `
    <div class="card stat-chip"><span class="stat-chip-val">${p.roundsCompleted}</span><span class="stat-chip-lbl">الجولات</span></div>
    <div class="card stat-chip"><span class="stat-chip-val">${p.overallAccuracyPercent}%</span><span class="stat-chip-lbl">نسبة الدقة</span></div>
    <div class="card stat-chip"><span class="stat-chip-val">${p.bestStreak}x</span><span class="stat-chip-lbl">أفضل سلسلة</span></div>
  `;
  const row2 = document.createElement('div');
  row2.className = 'stats-row-3';
  row2.innerHTML = `
    <div class="card stat-chip"><span class="stat-chip-val">${p.bestWinStreak}</span><span class="stat-chip-lbl">سلسلة الفوز</span></div>
    <div class="card stat-chip"><span class="stat-chip-val">${p.perfectRounds}</span><span class="stat-chip-lbl">جولات مثالية</span></div>
    <div class="card stat-chip"><span class="stat-chip-val">${p.discoveredPhraseIds.size}/120</span><span class="stat-chip-lbl">العبارات</span></div>
  `;
  container.append(row1, row2);

  // Optional Daily Reminder Card (Web Notifications API)
  const remCard = document.createElement('div');
  remCard.className = 'card card-padded';
  remCard.style.display = 'flex';
  remCard.style.alignItems = 'center';
  remCard.style.justifyContent = 'space-between';
  remCard.style.gap = '12px';
  remCard.innerHTML = `
    <div>
      <strong style="display:block;">🔔 تذكير يومي اختياري</strong>
      <span class="muted-text">إشعار لطيف عبر المتصفح لتحدي وعبارة جديدة</span>
    </div>
  `;
  const remSwitch = document.createElement('input');
  remSwitch.type = 'checkbox';
  remSwitch.className = 'switch-input';
  remSwitch.checked = p.reminderEnabled;
  remSwitch.setAttribute('aria-label', 'تفعيل التذكير اليومي');
  remSwitch.addEventListener('change', async () => {
    if (!remSwitch.checked) {
      appState.progress = setReminderSetting(false);
      render();
      return;
    }
    if (!('Notification' in window)) {
      remSwitch.checked = false;
      showToast('المتصفح الحالي لا يدعم إشعارات الويب.');
      return;
    }
    const perm = await Notification.requestPermission();
    if (perm === 'granted') {
      appState.progress = setReminderSetting(true);
      showToast('🔔 تم تفعيل التذكير اليومي بنجاح!');
    } else {
      appState.progress = setReminderSetting(false);
      showToast('تم رفض إذن الإشعارات في المتصفح.');
    }
    render();
  });
  remCard.appendChild(remSwitch);
  container.appendChild(remCard);

  // Titles Ladder
  const titlesHead = document.createElement('h3');
  titlesHead.className = 'section-title';
  titlesHead.textContent = 'سُلّم الألقاب الخليجية';
  container.appendChild(titlesHead);

  for (const title of PLAYER_TITLES) {
    const achieved = p.totalPoints >= title.minPoints;
    const tCard = document.createElement('div');
    tCard.className = `card card-padded ${achieved ? '' : 'card-surface-variant'}`;
    tCard.style.display = 'flex';
    tCard.style.alignItems = 'center';
    tCard.style.justifyContent = 'space-between';
    tCard.innerHTML = `
      <div style="display:flex;align-items:center;gap:10px;">
        <span style="font-size:1.6rem;">${title.badgeEmoji}</span>
        <div>
          <strong style="display:block;">${title.titleAr}</strong>
          <small class="muted-text">${title.minPoints}+ نقطة</small>
        </div>
      </div>
      <strong style="color:${achieved ? 'var(--correct)' : 'var(--on-surface-variant)'};">${achieved ? '✅ مفتوح' : '🔒 مغلق'}</strong>
    `;
    container.appendChild(tCard);
  }

  // Badges Grid (10 badges including Rare & Secret)
  const badgesHead = document.createElement('h3');
  badgesHead.className = 'section-title';
  badgesHead.textContent = `الشارات والإنجازات النادرة والسرية (${p.unlockedBadgeIds.size} / ${p.allBadges.length})`;
  container.appendChild(badgesHead);

  const badgesGrid = document.createElement('div');
  badgesGrid.className = 'badges-grid';
  for (const badge of p.allBadges) {
    const hiddenSecret = badge.isSecret && !badge.isUnlocked;
    const bCard = document.createElement('div');
    bCard.className = `badge-card ${badge.isUnlocked ? 'unlocked' : 'locked'}`;
    const tagHtml =
      badge.isRare || badge.isSecret
        ? `<span class="pill-badge pill-secondary-container">${badge.isSecret ? 'سري' : 'نادر'}</span>`
        : '';
    bCard.innerHTML = `
      <div class="section-header">
        <span style="font-size:1.7rem;">${badge.isUnlocked ? badge.emoji : badge.isSecret ? '🤫' : '🔒'}</span>
        ${tagHtml}
      </div>
      <strong>${hiddenSecret ? 'إنجاز سري' : badge.titleAr}</strong>
      <p class="muted-text">${hiddenSecret ? 'اكتشفه أثناء اللعب والمفاجآت!' : badge.descriptionAr}</p>
    `;
    badgesGrid.appendChild(bCard);
  }
  container.appendChild(badgesGrid);

  // 6 GCC Map Checklist
  const mapHead = document.createElement('h3');
  mapHead.className = 'section-title';
  mapHead.textContent = 'خريطة دول الخليج الست';
  container.appendChild(mapHead);

  const mapCard = document.createElement('div');
  mapCard.className = 'card card-padded';
  mapCard.style.display = 'flex';
  mapCard.style.flexDirection = 'column';
  mapCard.style.gap = '10px';
  for (const country of GULF_COUNTRIES) {
    const mastered = p.masteredCountries.has(country.id);
    const row = document.createElement('div');
    row.className = 'section-header';
    row.innerHTML = `
      <span>${country.flagEmoji} ${country.arabicName}</span>
      <strong style="color:${mastered ? 'var(--correct)' : 'var(--on-surface-variant)'};">${mastered ? 'تمت زيارتها ✅' : 'بانتظار التحدي'}</strong>
    `;
    mapCard.appendChild(row);
  }
  container.appendChild(mapCard);
}

function renderNavBars() {
  const rail = document.getElementById('nav-rail');
  const bottom = document.getElementById('bottom-nav');
  const isInQuiz = appState.route === 'quiz';

  if (rail) {
    rail.innerHTML = '';
    rail.classList.toggle('hidden', isInQuiz);
  }
  if (bottom) {
    bottom.innerHTML = '';
    bottom.style.display = isInQuiz ? 'none' : '';
  }

  if (isInQuiz) return;

  for (const tab of TABS) {
    const active = appState.route === tab.id;
    const mkBtn = () => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `nav-item ${active ? 'active' : ''}`;
      btn.innerHTML = `
        <span class="nav-pill">${tab.icon}</span>
        <span class="nav-label">${tab.label}</span>
      `;
      btn.addEventListener('click', () => navigateToTab(tab.id));
      return btn;
    };
    if (rail) rail.appendChild(mkBtn());
    if (bottom) bottom.appendChild(mkBtn());
  }
}

function render() {
  renderNavBars();
  const main = document.getElementById('main-viewport');
  const col = document.getElementById('content-column');
  if (!main || !col) return;

  const isInQuiz = appState.route === 'quiz';
  main.classList.toggle('in-quiz', isInQuiz);
  col.classList.toggle('narrow', isInQuiz || appState.route === 'challenges' || appState.route === 'encyclopedia' || appState.route === 'profile');
  col.innerHTML = '';

  switch (appState.route) {
    case 'home':
      renderHomeView(col);
      break;
    case 'quiz':
      renderQuizView(col);
      break;
    case 'challenges':
      renderChallengesView(col);
      break;
    case 'encyclopedia':
      renderEncyclopediaView(col);
      break;
    case 'profile':
      renderProfileView(col);
      break;
    default:
      renderHomeView(col);
  }
}

// PWA Install Prompt & Service Worker Registration
window.addEventListener('beforeinstallprompt', (event) => {
  event.preventDefault();
  appState.deferredInstallPrompt = event;
  render();
});

window.addEventListener('appinstalled', () => {
  appState.deferredInstallPrompt = null;
  appState.isStandalone = true;
  showToast('✅ تم تثبيت تحدي اللهجات الخليجية على جهازك!');
  render();
});

window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', () => {
  if (appState.progress.themePreference === 'system') applyTheme();
});

if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./sw.js').catch(() => {
      // Non-fatal in unsupported contexts
    });
  });
}

document.addEventListener('visibilitychange', () => {
  if (document.visibilityState === 'hidden') {
    if (appState.progress.pendingBooster) {
      appState.leftAppForBooster = true;
    }
  } else if (document.visibilityState === 'visible') {
    trySettleBoosterOnReturn(false);
  }
});

window.addEventListener('blur', () => {
  if (appState.progress.pendingBooster) {
    appState.leftAppForBooster = true;
  }
});

window.addEventListener('focus', () => {
  trySettleBoosterOnReturn(false);
});

applyTheme();
trySettleBoosterOnReturn(true);
ensureBoosterCountdownLoop();
render();
