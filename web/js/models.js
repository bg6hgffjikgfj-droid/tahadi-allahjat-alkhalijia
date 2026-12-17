export const GULF_COUNTRIES = [
  {
    id: 'SAUDI',
    arabicName: 'المملكة العربية السعودية',
    shortName: 'السعودية',
    flagEmoji: '🇸🇦',
    accentColor: '#157A4B'
  },
  {
    id: 'QATAR',
    arabicName: 'دولة قطر',
    shortName: 'قطر',
    flagEmoji: '🇶🇦',
    accentColor: '#8A1538'
  },
  {
    id: 'UAE',
    arabicName: 'الإمارات العربية المتحدة',
    shortName: 'الإمارات',
    flagEmoji: '🇦🇪',
    accentColor: '#00732F'
  },
  {
    id: 'KUWAIT',
    arabicName: 'دولة الكويت',
    shortName: 'الكويت',
    flagEmoji: '🇰🇼',
    accentColor: '#007A3D'
  },
  {
    id: 'OMAN',
    arabicName: 'سلطنة عُمان',
    shortName: 'عُمان',
    flagEmoji: '🇴🇲',
    accentColor: '#C8102E'
  },
  {
    id: 'BAHRAIN',
    arabicName: 'مملكة البحرين',
    shortName: 'البحرين',
    flagEmoji: '🇧🇭',
    accentColor: '#CE1126'
  }
];

export const COUNTRY_BY_ID = Object.fromEntries(
  GULF_COUNTRIES.map((country) => [country.id, country])
);

export const PHRASE_DIFFICULTIES = {
  BEGINNER: { id: 'BEGINNER', labelAr: 'مبتدئ', weight: 1 },
  PRO: { id: 'PRO', labelAr: 'محترف', weight: 2 },
  EXPERT: { id: 'EXPERT', labelAr: 'خبير', weight: 3 },
  IMPOSSIBLE: { id: 'IMPOSSIBLE', labelAr: 'مستحيل', weight: 4 },
  FUNNY: { id: 'FUNNY', labelAr: 'ضحك وتخمين', weight: 2 }
};

export const CHALLENGE_LEVELS = [
  {
    id: 'beginner',
    titleAr: 'مستوى المبتدئين',
    subtitleAr: 'بداية خليجية لطيفة',
    descriptionAr: 'عبارات مشهورة وممتعة بدون ضغط وقت، مثالية لبداية رحلتك في الخليج.',
    unlockRequirementAr: 'مفتوح من البداية',
    requiredPoints: 0,
    requiredRoundsCompleted: 0,
    questionCount: 8,
    secondsPerQuestion: null,
    streakMultiplier: 5,
    hasFiftyFiftyHint: true
  },
  {
    id: 'pro',
    titleAr: 'مستوى المحترفين',
    subtitleAr: 'تحدي اللهجات المتنوع',
    descriptionAr: 'كلمات يومية محلية أعمق مع مكافأة سرعة خلال 20 ثانية لكل عبارة.',
    unlockRequirementAr: 'يُفتح عند 60 نقطة أو إكمال جولة واحدة',
    requiredPoints: 60,
    requiredRoundsCompleted: 1,
    questionCount: 10,
    secondsPerQuestion: 20,
    streakMultiplier: 6,
    hasFiftyFiftyHint: true
  },
  {
    id: 'experts',
    titleAr: 'مستوى خبراء الخليج',
    subtitleAr: 'لأهل الدار والمتمكنين',
    descriptionAr: 'أمثال ومفردات تراثية ومحلية دقيقة مع مؤقت 15 ثانية لكل سؤال.',
    unlockRequirementAr: 'يُفتح عند 180 نقطة أو إكمال 3 جولات',
    requiredPoints: 180,
    requiredRoundsCompleted: 3,
    questionCount: 10,
    secondsPerQuestion: 15,
    streakMultiplier: 8,
    hasFiftyFiftyHint: false
  },
  {
    id: 'impossible',
    titleAr: 'مستوى المستحيل',
    subtitleAr: 'أسرار اللهجات النادرة',
    descriptionAr: 'أصعب العبارات الخليجية التراثية النادرة مع مؤقت صارم 10 ثوانٍ!',
    unlockRequirementAr: 'يُفتح عند 360 نقطة أو إكمال 5 جولات',
    requiredPoints: 360,
    requiredRoundsCompleted: 5,
    questionCount: 12,
    secondsPerQuestion: 10,
    streakMultiplier: 10,
    hasFiftyFiftyHint: false
  },
  {
    id: 'laugh_guess',
    titleAr: 'مستوى الضحك والتخمين',
    subtitleAr: 'سوالف ومواقف طريفة',
    descriptionAr: 'أطرف العبارات والمواقف الخليجية المضحكة مع مضاعفة نقاط السلسلة!',
    unlockRequirementAr: 'يُفتح عند 120 نقطة أو إكمال جولتين',
    requiredPoints: 120,
    requiredRoundsCompleted: 2,
    questionCount: 10,
    secondsPerQuestion: 18,
    streakMultiplier: 10,
    hasFiftyFiftyHint: true
  }
];

export const LEVEL_BY_ID = Object.fromEntries(
  CHALLENGE_LEVELS.map((level) => [level.id, level])
);

export const CHALLENGE_MODES = [
  {
    id: 'level',
    titleAr: 'تحدي المستويات',
    subtitleAr: 'العب حسب مستواك المفتوح',
    emoji: '🎯',
    questionCount: 10,
    secondsPerQuestion: null
  },
  {
    id: 'random',
    titleAr: 'تحدي عشوائي',
    subtitleAr: 'عبارات من كل دول الخليج عشوائياً',
    emoji: '🎲',
    questionCount: 10,
    secondsPerQuestion: 18
  },
  {
    id: 'country',
    titleAr: 'تحدي دولة معينة',
    subtitleAr: 'اختبر نفسك في لهجة دولة واحدة',
    emoji: '🏳️',
    questionCount: 10,
    secondsPerQuestion: 18
  },
  {
    id: 'ten',
    titleAr: 'تحدي 10 أسئلة',
    subtitleAr: 'جولة سريعة من 10 عبارات متنوعة',
    emoji: '🔟',
    questionCount: 10,
    secondsPerQuestion: 18
  },
  {
    id: 'twenty',
    titleAr: 'تحدي 20 سؤالاً',
    subtitleAr: 'ماراثون الخليج الشامل',
    emoji: '🏁',
    questionCount: 20,
    secondsPerQuestion: 20
  },
  {
    id: 'speed',
    titleAr: 'تحدي السرعة',
    subtitleAr: '8 ثوانٍ فقط لكل عبارة ومكافأة مضاعفة!',
    emoji: '⚡',
    questionCount: 10,
    secondsPerQuestion: 8
  },
  {
    id: 'no_mistakes',
    titleAr: 'تحدي بدون أخطاء',
    subtitleAr: 'خطأ واحد ينهي الجولة! كم تصمد؟',
    emoji: '🛡️',
    questionCount: 25,
    secondsPerQuestion: 16
  },
  {
    id: 'who_knows',
    titleAr: 'من يعرف الخليج أكثر؟',
    subtitleAr: 'عبارتان من كل دولة خليجية (12 سؤالاً)',
    emoji: '🧭',
    questionCount: 12,
    secondsPerQuestion: 18
  },
  {
    id: 'two_player',
    titleAr: 'منافسة شخصين',
    subtitleAr: 'تنافس وجهاً لوجه على نفس الجهاز',
    emoji: '⚔️',
    questionCount: 10,
    secondsPerQuestion: 18
  }
];

export const MODE_BY_ID = Object.fromEntries(
  CHALLENGE_MODES.map((mode) => [mode.id, mode])
);

export const PLAYER_TITLES = [
  {
    id: 'GULF_BEGINNER',
    titleAr: 'مبتدئ خليجي',
    minPoints: 0,
    badgeEmoji: '🌴',
    descriptionAr: 'بداية مشوقة في عالم اللهجات الخليجية'
  },
  {
    id: 'DIALECT_LOVER',
    titleAr: 'عاشق اللهجات',
    minPoints: 120,
    badgeEmoji: '☕',
    descriptionAr: 'أصبحت تميز كلمات المجالس الخليجية بسهولة'
  },
  {
    id: 'GULF_EXPERT',
    titleAr: 'خبير الخليج',
    minPoints: 300,
    badgeEmoji: '🧭',
    descriptionAr: 'معرفتك بلهجات الخليج الست تثير الإعجاب'
  },
  {
    id: 'DIALECT_LEGEND',
    titleAr: 'أسطورة اللهجات',
    minPoints: 600,
    badgeEmoji: '🌟',
    descriptionAr: 'لا تفوتك شاردة ولا واردة في كلام أهل الخليج'
  },
  {
    id: 'GULF_KING',
    titleAr: 'ملك اللهجات الخليجية',
    minPoints: 1000,
    badgeEmoji: '👑',
    descriptionAr: 'القمة المطلقة! تتقن لهجات الخليج الست كأهلها'
  }
];

export function getPlayerTitleForPoints(points) {
  let current = PLAYER_TITLES[0];
  for (const title of PLAYER_TITLES) {
    if (points >= title.minPoints) {
      current = title;
    }
  }
  return current;
}

export function getNextPlayerTitle(points) {
  return PLAYER_TITLES.find((title) => points < title.minPoints) || null;
}

export function isLevelUnlocked(level, totalPoints, roundsCompleted) {
  return totalPoints >= level.requiredPoints || roundsCompleted >= level.requiredRoundsCompleted;
}

export const BADGE_DEFINITIONS = [
  {
    id: 'first_win',
    titleAr: 'أول خطوة',
    descriptionAr: 'أكمل أول جولة في تحدي اللهجات',
    emoji: '🌟',
    isSecret: false,
    isRare: false
  },
  {
    id: 'streak_5',
    titleAr: 'سلسلة نارية',
    descriptionAr: 'حقق 5 إجابات صحيحة متتالية',
    emoji: '🔥',
    isSecret: false,
    isRare: false
  },
  {
    id: 'speed_demon',
    titleAr: 'برق الخليج',
    descriptionAr: 'أجب خلال 5 ثوانٍ 3 مرات',
    emoji: '⚡',
    isSecret: false,
    isRare: false
  },
  {
    id: 'perfect_round',
    titleAr: 'علامة كاملة',
    descriptionAr: 'أكمل جولة كاملة بدون أي خطأ',
    emoji: '💎',
    isSecret: false,
    isRare: false
  },
  {
    id: 'gcc_traveler',
    titleAr: 'رحالة الخليج',
    descriptionAr: 'أجب بشكل صحيح من دول الخليج الست جميعها',
    emoji: '🧭',
    isSecret: false,
    isRare: false
  },
  {
    id: 'daily_hero',
    titleAr: 'بطل اليومي',
    descriptionAr: 'أتمم تحدياً يومياً واستلم جائزته',
    emoji: '🏆',
    isSecret: false,
    isRare: false
  },
  {
    id: 'rare_survivor',
    titleAr: 'الناجي الأسطوري',
    descriptionAr: 'تجاوز 8 إجابات صحيحة في تحدي بدون أخطاء',
    emoji: '🛡️',
    isSecret: false,
    isRare: true
  },
  {
    id: 'rare_two_player',
    titleAr: 'زعيم الديوانية',
    descriptionAr: 'العب تحدي المنافسة بين شخصين على نفس الجهاز',
    emoji: '⚔️',
    isSecret: false,
    isRare: true
  },
  {
    id: 'secret_ten_streak',
    titleAr: 'قناص العشرة',
    descriptionAr: 'حقق 10 إجابات صحيحة متتالية دون توقف',
    emoji: '🎯',
    isSecret: true,
    isRare: true
  },
  {
    id: 'secret_night_owl',
    titleAr: 'ساهر الليل الخليجي',
    descriptionAr: 'أكمل جولة بعد الساعة 10 مساءً',
    emoji: '🌙',
    isSecret: true,
    isRare: false
  }
];

export const THEME_PREFERENCES = [
  { key: 'system', labelAr: 'تلقائي' },
  { key: 'light', labelAr: 'نهاري' },
  { key: 'dark', labelAr: 'ليلي' }
];
