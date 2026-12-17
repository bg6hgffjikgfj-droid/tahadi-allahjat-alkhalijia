import {
  BADGE_DEFINITIONS,
  GULF_COUNTRIES,
  THEME_PREFERENCES,
  getNextPlayerTitle,
  getPlayerTitleForPoints
} from './models.js';

const STORAGE_KEY = 'gulf_dialects_pwa_progress_v1';
export const BOOSTER_COOLDOWN_MS = 5 * 60 * 1000;
export const BOOSTER_REWARD_POINTS = 50;

export function todayDateKey(now = new Date()) {
  const yyyy = now.getFullYear();
  const mm = String(now.getMonth() + 1).padStart(2, '0');
  const dd = String(now.getDate()).padStart(2, '0');
  return `${yyyy}-${mm}-${dd}`;
}

export function getFeaturedCountryToday(now = new Date()) {
  const start = new Date(now.getFullYear(), 0, 0);
  const dayOfYear = Math.floor((now - start) / (1000 * 60 * 60 * 24));
  return GULF_COUNTRIES[dayOfYear % GULF_COUNTRIES.length];
}

function defaultRawState() {
  return {
    totalPoints: 0,
    bonusPoints: 0,
    lastBoosterUsedAt: 0,
    pendingBooster: null,
    roundsCompleted: 0,
    perfectRounds: 0,
    totalCorrectAnswers: 0,
    totalQuestionsAnswered: 0,
    fastAnswersCount: 0,
    bestStreak: 0,
    winStreak: 0,
    bestWinStreak: 0,
    bestRoundPoints: 0,
    bestAccuracyPercent: 0,
    bestSurvivalCount: 0,
    soundEnabled: true,
    reminderEnabled: false,
    themePreference: 'system',
    lastWheelDate: '',
    lastBoxDate: '',
    masteredCountries: [],
    discoveredPhraseIds: [],
    unlockedBadgeIds: [],
    dailyDate: '',
    dailyCorrect: 0,
    dailyPerfect: 0,
    dailyCountryCorrect: 0,
    dailyClaimedIds: [],
    recentRounds: []
  };
}

function readRawState() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultRawState();
    return { ...defaultRawState(), ...JSON.parse(raw) };
  } catch {
    return defaultRawState();
  }
}

function writeRawState(state) {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota errors gracefully
  }
}

export function buildProgressSnapshot(raw = readRawState()) {
  const today = todayDateKey();
  const isSameDay = raw.dailyDate === today;
  const dailyCorrect = isSameDay ? raw.dailyCorrect || 0 : 0;
  const dailyPerfect = isSameDay ? raw.dailyPerfect || 0 : 0;
  const dailyCountryCorrect = isSameDay ? raw.dailyCountryCorrect || 0 : 0;
  const dailyClaimed = isSameDay ? new Set(raw.dailyClaimedIds || []) : new Set();
  const featuredCountry = getFeaturedCountryToday();

  const dailyChallenges = [
    {
      id: 'daily_5_correct',
      titleAr: 'نجم المجلس اليومي',
      descriptionAr: 'أجب عن 5 عبارات خليجية بشكل صحيح اليوم',
      rewardPoints: 40,
      progress: Math.min(dailyCorrect, 5),
      target: 5,
      isClaimed: dailyClaimed.has('daily_5_correct')
    },
    {
      id: 'daily_country_focus',
      titleAr: `سفير ${featuredCountry.shortName} ${featuredCountry.flagEmoji}`,
      descriptionAr: `خمّن 3 عبارات من ${featuredCountry.arabicName} اليوم`,
      rewardPoints: 50,
      progress: Math.min(dailyCountryCorrect, 3),
      target: 3,
      isClaimed: dailyClaimed.has('daily_country_focus')
    },
    {
      id: 'daily_perfect',
      titleAr: 'جولة بلا زلة',
      descriptionAr: 'أكمل جولة واحدة اليوم بدون أي خطأ',
      rewardPoints: 60,
      progress: Math.min(dailyPerfect, 1),
      target: 1,
      isClaimed: dailyClaimed.has('daily_perfect')
    }
  ].map((item) => ({
    ...item,
    isCompleted: item.progress >= item.target
  }));

  const unlockedSet = new Set(raw.unlockedBadgeIds || []);
  const overallAccuracyPercent =
    raw.totalQuestionsAnswered <= 0
      ? 0
      : Math.floor((raw.totalCorrectAnswers / raw.totalQuestionsAnswered) * 100);

  return {
    ...raw,
    masteredCountries: new Set(raw.masteredCountries || []),
    discoveredPhraseIds: new Set((raw.discoveredPhraseIds || []).map(Number)),
    unlockedBadgeIds: unlockedSet,
    canSpinWheelToday: raw.lastWheelDate !== today,
    canOpenSurpriseBoxToday: raw.lastBoxDate !== today,
    currentTitle: getPlayerTitleForPoints(raw.totalPoints),
    nextTitle: getNextPlayerTitle(raw.totalPoints),
    overallAccuracyPercent,
    dailyChallenges,
    allBadges: BADGE_DEFINITIONS.map((b) => ({
      ...b,
      isUnlocked: unlockedSet.has(b.id)
    })),
    bonusPoints: raw.bonusPoints || 0,
    lastBoosterUsedAt: raw.lastBoosterUsedAt || 0,
    pendingBooster: raw.pendingBooster || null
  };
}

export function getBoosterCooldownRemainingMs(now = Date.now(), lastUsedAt = readRawState().lastBoosterUsedAt || 0) {
  if (!lastUsedAt || lastUsedAt <= 0) return 0;
  const elapsed = now - lastUsedAt;
  if (elapsed < 0 || elapsed >= BOOSTER_COOLDOWN_MS) return 0;
  return BOOSTER_COOLDOWN_MS - elapsed;
}

export function formatCooldownMmSs(ms) {
  const totalSeconds = Math.max(0, Math.ceil(ms / 1000));
  const mins = String(Math.floor(totalSeconds / 60)).padStart(2, '0');
  const secs = String(totalSeconds % 60).padStart(2, '0');
  return `${mins}:${secs}`;
}

export function startBoosterSession({
  kind = 'points',
  points = BOOSTER_REWARD_POINTS,
  now = Date.now()
} = {}) {
  const raw = readRawState();
  const remaining = getBoosterCooldownRemainingMs(now, raw.lastBoosterUsedAt || 0);
  if (remaining > 0) {
    return {
      started: false,
      remainingMs: remaining,
      progress: buildProgressSnapshot(raw)
    };
  }
  raw.lastBoosterUsedAt = now;
  raw.pendingBooster =
    kind === 'points'
      ? { kind: 'points', points, createdAt: now }
      : null;
  writeRawState(raw);
  return {
    started: true,
    remainingMs: BOOSTER_COOLDOWN_MS,
    progress: buildProgressSnapshot(raw)
  };
}

export function settlePendingBoosterPoints({ now = Date.now(), minDelayMs = 700 } = {}) {
  const raw = readRawState();
  const pending = raw.pendingBooster;
  if (!pending || pending.kind !== 'points') {
    return { awardedPoints: 0, progress: buildProgressSnapshot(raw) };
  }
  if (now - (pending.createdAt || 0) < minDelayMs) {
    return { awardedPoints: 0, pendingStillWaiting: true, progress: buildProgressSnapshot(raw) };
  }
  const pointsToAdd = Number(pending.points) > 0 ? Number(pending.points) : BOOSTER_REWARD_POINTS;
  raw.pendingBooster = null;
  raw.totalPoints = (raw.totalPoints || 0) + pointsToAdd;
  raw.bonusPoints = (raw.bonusPoints || 0) + pointsToAdd;
  writeRawState(raw);
  return {
    awardedPoints: pointsToAdd,
    progress: buildProgressSnapshot(raw)
  };
}

export function toggleSoundSetting() {
  const raw = readRawState();
  raw.soundEnabled = !raw.soundEnabled;
  writeRawState(raw);
  return buildProgressSnapshot(raw);
}

export function setReminderSetting(enabled) {
  const raw = readRawState();
  raw.reminderEnabled = Boolean(enabled);
  writeRawState(raw);
  return buildProgressSnapshot(raw);
}

export function cycleThemeSetting() {
  const raw = readRawState();
  const idx = THEME_PREFERENCES.findIndex((t) => t.key === raw.themePreference);
  const next = THEME_PREFERENCES[(idx + 1) % THEME_PREFERENCES.length];
  raw.themePreference = next.key;
  writeRawState(raw);
  return buildProgressSnapshot(raw);
}

export function recordWheelSpinReward(points) {
  const today = todayDateKey();
  const raw = readRawState();
  if (raw.lastWheelDate === today) {
    return { granted: false, progress: buildProgressSnapshot(raw) };
  }
  raw.lastWheelDate = today;
  raw.totalPoints += points;
  writeRawState(raw);
  return { granted: true, progress: buildProgressSnapshot(raw) };
}

export function recordSurpriseBoxReward(points) {
  const today = todayDateKey();
  const raw = readRawState();
  if (raw.lastBoxDate === today) {
    return { granted: false, progress: buildProgressSnapshot(raw) };
  }
  raw.lastBoxDate = today;
  raw.totalPoints += points;
  writeRawState(raw);
  return { granted: true, progress: buildProgressSnapshot(raw) };
}

export function recordDailyCountryHit(countryId) {
  if (countryId !== getFeaturedCountryToday().id) {
    return buildProgressSnapshot();
  }
  const today = todayDateKey();
  const raw = readRawState();
  if (raw.dailyDate !== today) {
    raw.dailyDate = today;
    raw.dailyCorrect = 0;
    raw.dailyPerfect = 0;
    raw.dailyCountryCorrect = 0;
    raw.dailyClaimedIds = [];
  }
  raw.dailyCountryCorrect = (raw.dailyCountryCorrect || 0) + 1;
  writeRawState(raw);
  return buildProgressSnapshot(raw);
}

export function recordRoundResult({
  level,
  mode,
  countryFilter,
  correctCount,
  totalCount,
  pointsEarned,
  maxStreakInRound,
  fastAnswersInRound,
  correctlyAnsweredCountries,
  seenPhraseIds
}) {
  const today = todayDateKey();
  const raw = readRawState();
  const isPerfect =
    correctCount === totalCount && totalCount > 0 && mode.id !== 'no_mistakes';
  const isWin = totalCount > 0 && correctCount * 2 >= totalCount;
  const accuracyPercent =
    totalCount > 0 ? Math.floor((correctCount / totalCount) * 100) : 0;
  const newlyUnlockedBadges = [];
  const currentHour = new Date().getHours();

  const newRounds = (raw.roundsCompleted || 0) + 1;
  const newPerfect = (raw.perfectRounds || 0) + (isPerfect ? 1 : 0);
  const newFast = (raw.fastAnswersCount || 0) + fastAnswersInRound;
  const newBestStreak = Math.max(raw.bestStreak || 0, maxStreakInRound);
  const newWinStreak = isWin ? (raw.winStreak || 0) + 1 : 0;
  const newBestWinStreak = Math.max(raw.bestWinStreak || 0, newWinStreak);

  const masteredSet = new Set(raw.masteredCountries || []);
  for (const cid of correctlyAnsweredCountries) {
    masteredSet.add(cid);
  }

  const discoveredSet = new Set((raw.discoveredPhraseIds || []).map(Number));
  for (const pid of seenPhraseIds) {
    discoveredSet.add(pid);
  }

  const badgeSet = new Set(raw.unlockedBadgeIds || []);
  const unlock = (id) => {
    if (!badgeSet.has(id)) {
      badgeSet.add(id);
      newlyUnlockedBadges.push(id);
    }
  };

  if (newRounds >= 1) unlock('first_win');
  if (newBestStreak >= 5) unlock('streak_5');
  if (newBestStreak >= 10) unlock('secret_ten_streak');
  if (newFast >= 3) unlock('speed_demon');
  if (isPerfect) unlock('perfect_round');
  if (masteredSet.size >= GULF_COUNTRIES.length) unlock('gcc_traveler');
  if (mode.id === 'no_mistakes' && correctCount >= 8) unlock('rare_survivor');
  if (mode.id === 'two_player') unlock('rare_two_player');
  if (currentHour >= 22 || currentHour < 4) unlock('secret_night_owl');

  const sameDay = raw.dailyDate === today;
  const dCorrect = (sameDay ? raw.dailyCorrect || 0 : 0) + correctCount;
  const dPerfect = (sameDay ? raw.dailyPerfect || 0 : 0) + (isPerfect ? 1 : 0);
  const dCountry = sameDay ? raw.dailyCountryCorrect || 0 : 0;
  const dClaimed = sameDay ? raw.dailyClaimedIds || [] : [];

  raw.totalPoints = (raw.totalPoints || 0) + pointsEarned;
  raw.roundsCompleted = newRounds;
  raw.perfectRounds = newPerfect;
  raw.totalCorrectAnswers = (raw.totalCorrectAnswers || 0) + correctCount;
  raw.totalQuestionsAnswered = (raw.totalQuestionsAnswered || 0) + totalCount;
  raw.fastAnswersCount = newFast;
  raw.bestStreak = newBestStreak;
  raw.winStreak = newWinStreak;
  raw.bestWinStreak = newBestWinStreak;
  raw.bestRoundPoints = Math.max(raw.bestRoundPoints || 0, pointsEarned);
  raw.bestAccuracyPercent = Math.max(raw.bestAccuracyPercent || 0, accuracyPercent);
  if (mode.id === 'no_mistakes') {
    raw.bestSurvivalCount = Math.max(raw.bestSurvivalCount || 0, correctCount);
  }
  raw.masteredCountries = [...masteredSet];
  raw.discoveredPhraseIds = [...discoveredSet];
  raw.unlockedBadgeIds = [...badgeSet];

  raw.dailyDate = today;
  raw.dailyCorrect = dCorrect;
  raw.dailyPerfect = dPerfect;
  raw.dailyCountryCorrect = dCountry;
  raw.dailyClaimedIds = dClaimed;

  const entry = {
    id: `${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
    levelId: level.id,
    modeId: mode.id,
    countryFilter: countryFilter ? countryFilter.shortName : null,
    correctCount,
    totalCount,
    pointsEarned,
    isPerfect,
    playedAtMs: Date.now()
  };
  raw.recentRounds = [entry, ...(raw.recentRounds || [])].slice(0, 30);

  writeRawState(raw);
  return {
    newlyUnlockedBadges,
    progress: buildProgressSnapshot(raw)
  };
}

export function claimDailyChallengeReward(challengeId, rewardPoints) {
  const today = todayDateKey();
  const raw = readRawState();
  const snapshot = buildProgressSnapshot(raw);
  const target = snapshot.dailyChallenges.find((c) => c.id === challengeId);
  if (!target || !target.isCompleted || target.isClaimed) {
    return { claimed: false, progress: snapshot };
  }

  const sameDay = raw.dailyDate === today;
  const claimedSet = new Set(sameDay ? raw.dailyClaimedIds || [] : []);
  if (claimedSet.add(challengeId)) {
    raw.dailyDate = today;
    raw.dailyClaimedIds = [...claimedSet];
    raw.totalPoints = (raw.totalPoints || 0) + rewardPoints;
    const badgeSet = new Set(raw.unlockedBadgeIds || []);
    badgeSet.add('daily_hero');
    raw.unlockedBadgeIds = [...badgeSet];
    writeRawState(raw);
    return { claimed: true, progress: buildProgressSnapshot(raw) };
  }
  return { claimed: false, progress: buildProgressSnapshot(raw) };
}
