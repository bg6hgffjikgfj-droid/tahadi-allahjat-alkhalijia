package com.example.model

import androidx.compose.ui.graphics.Color

enum class GulfCountry(
    val arabicName: String,
    val shortName: String,
    val flagEmoji: String,
    val accentColor: Color
) {
    SAUDI("المملكة العربية السعودية", "السعودية", "🇸🇦", Color(0xFF157A4B)),
    QATAR("دولة قطر", "قطر", "🇶🇦", Color(0xFF8A1538)),
    UAE("الإمارات العربية المتحدة", "الإمارات", "🇦🇪", Color(0xFF00732F)),
    KUWAIT("دولة الكويت", "الكويت", "🇰🇼", Color(0xFF007A3D)),
    OMAN("سلطنة عُمان", "عُمان", "🇴🇲", Color(0xFFC8102E)),
    BAHRAIN("مملكة البحرين", "البحرين", "🇧🇭", Color(0xFFCE1126))
}

enum class PhraseDifficulty(val labelAr: String, val weight: Int) {
    BEGINNER("مبتدئ", 1),
    PRO("محترف", 2),
    EXPERT("خبير", 3),
    IMPOSSIBLE("مستحيل", 4),
    FUNNY("ضحك وتخمين", 2)
}

enum class ChallengeLevel(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val descriptionAr: String,
    val unlockRequirementAr: String,
    val requiredPoints: Int,
    val requiredRoundsCompleted: Int,
    val questionCount: Int,
    val secondsPerQuestion: Int?,
    val streakMultiplier: Int,
    val hasFiftyFiftyHint: Boolean
) {
    BEGINNER(
        id = "beginner",
        titleAr = "مستوى المبتدئين",
        subtitleAr = "بداية خليجية لطيفة",
        descriptionAr = "عبارات مشهورة وممتعة بدون ضغط وقت، مثالية لبداية رحلتك في الخليج.",
        unlockRequirementAr = "مفتوح من البداية",
        requiredPoints = 0,
        requiredRoundsCompleted = 0,
        questionCount = 8,
        secondsPerQuestion = null,
        streakMultiplier = 5,
        hasFiftyFiftyHint = true
    ),
    PRO(
        id = "pro",
        titleAr = "مستوى المحترفين",
        subtitleAr = "تحدي اللهجات المتنوع",
        descriptionAr = "كلمات يومية محلية أعمق مع مكافأة سرعة خلال 20 ثانية لكل عبارة.",
        unlockRequirementAr = "يُفتح عند 60 نقطة أو إكمال جولة واحدة",
        requiredPoints = 60,
        requiredRoundsCompleted = 1,
        questionCount = 10,
        secondsPerQuestion = 20,
        streakMultiplier = 6,
        hasFiftyFiftyHint = true
    ),
    EXPERTS(
        id = "experts",
        titleAr = "مستوى خبراء الخليج",
        subtitleAr = "لأهل الدار والمتمكنين",
        descriptionAr = "أمثال ومفردات تراثية ومحلية دقيقة مع مؤقت 15 ثانية لكل سؤال.",
        unlockRequirementAr = "يُفتح عند 180 نقطة أو إكمال 3 جولات",
        requiredPoints = 180,
        requiredRoundsCompleted = 3,
        questionCount = 10,
        secondsPerQuestion = 15,
        streakMultiplier = 8,
        hasFiftyFiftyHint = false
    ),
    IMPOSSIBLE(
        id = "impossible",
        titleAr = "مستوى المستحيل",
        subtitleAr = "أسرار اللهجات النادرة",
        descriptionAr = "أصعب العبارات الخليجية التراثية النادرة مع مؤقت صارم 10 ثوانٍ!",
        unlockRequirementAr = "يُفتح عند 360 نقطة أو إكمال 5 جولات",
        requiredPoints = 360,
        requiredRoundsCompleted = 5,
        questionCount = 12,
        secondsPerQuestion = 10,
        streakMultiplier = 10,
        hasFiftyFiftyHint = false
    ),
    LAUGH_GUESS(
        id = "laugh_guess",
        titleAr = "مستوى الضحك والتخمين",
        subtitleAr = "سوالف ومواقف طريفة",
        descriptionAr = "أطرف العبارات والمواقف الخليجية المضحكة مع مضاعفة نقاط السلسلة!",
        unlockRequirementAr = "يُفتح عند 120 نقطة أو إكمال جولتين",
        requiredPoints = 120,
        requiredRoundsCompleted = 2,
        questionCount = 10,
        secondsPerQuestion = 18,
        streakMultiplier = 10,
        hasFiftyFiftyHint = true
    )
}

enum class ChallengeMode(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val emoji: String,
    val questionCount: Int,
    val secondsPerQuestion: Int?
) {
    LEVEL_STANDARD("level", "تحدي المستويات", "العب حسب مستواك المفتوح", "🎯", 10, null),
    RANDOM("random", "تحدي عشوائي", "عبارات من كل دول الخليج عشوائياً", "🎲", 10, 18),
    COUNTRY("country", "تحدي دولة معينة", "اختبر نفسك في لهجة دولة واحدة", "🏳️", 10, 18),
    TEN_QUESTIONS("ten", "تحدي 10 أسئلة", "جولة سريعة من 10 عبارات متنوعة", "🔟", 10, 18),
    TWENTY_QUESTIONS("twenty", "تحدي 20 سؤالاً", "ماراثون الخليج الشامل", "🏁", 20, 20),
    SPEED("speed", "تحدي السرعة", "8 ثوانٍ فقط لكل عبارة ومكافأة مضاعفة!", "⚡", 10, 8),
    NO_MISTAKES("no_mistakes", "تحدي بدون أخطاء", "خطأ واحد ينهي الجولة! كم تصمد؟", "🛡️", 25, 16),
    WHO_KNOWS_GULF("who_knows", "من يعرف الخليج أكثر؟", "عبارتان من كل دولة خليجية (12 سؤالاً)", "🧭", 12, 18),
    TWO_PLAYER("two_player", "منافسة شخصين", "تنافس وجهاً لوجه على نفس الجهاز", "⚔️", 10, 18)
}

data class GulfPhrase(
    val id: Int,
    val phrase: String,
    val country: GulfCountry,
    val sharedCountries: List<GulfCountry> = emptyList(),
    val correctMeaning: String,
    val wrongMeanings: List<String>,
    val exampleSentence: String,
    val funExplanation: String,
    val difficulty: PhraseDifficulty
)

enum class PlayerTitle(
    val titleAr: String,
    val minPoints: Int,
    val badgeEmoji: String,
    val descriptionAr: String
) {
    GULF_BEGINNER("مبتدئ خليجي", 0, "🌴", "بداية مشوقة في عالم اللهجات الخليجية"),
    DIALECT_LOVER("عاشق اللهجات", 120, "☕", "أصبحت تميز كلمات المجالس الخليجية بسهولة"),
    GULF_EXPERT("خبير الخليج", 300, "🧭", "معرفتك بلهجات الخليج الست تثير الإعجاب"),
    DIALECT_LEGEND("أسطورة اللهجات", 600, "🌟", "لا تفوتك شاردة ولا واردة في كلام أهل الخليج"),
    GULF_KING("ملك اللهجات الخليجية", 1000, "👑", "القمة المطلقة! تتقن لهجات الخليج الست كأهلها");

    companion object {
        fun forPoints(points: Int): PlayerTitle {
            return entries.lastOrNull { points >= it.minPoints } ?: GULF_BEGINNER
        }

        fun nextTitle(points: Int): PlayerTitle? {
            return entries.firstOrNull { points < it.minPoints }
        }
    }
}

data class BadgeItem(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val emoji: String,
    val isUnlocked: Boolean,
    val isSecret: Boolean = false,
    val isRare: Boolean = false
)

data class DailyChallengeItem(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val rewardPoints: Int,
    val progress: Int,
    val target: Int,
    val isClaimed: Boolean
) {
    val isCompleted: Boolean get() = progress >= target
}

enum class ThemePreference(val key: String, val labelAr: String) {
    SYSTEM("system", "تلقائي"),
    LIGHT("light", "نهاري"),
    DARK("dark", "ليلي")
}
