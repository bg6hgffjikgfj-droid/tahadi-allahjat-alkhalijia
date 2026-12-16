package com.example.data

import com.example.data.phrases.omanAndBahrainPhrases
import com.example.data.phrases.saudiAndQatarPhrases
import com.example.data.phrases.uaeAndKuwaitPhrases
import com.example.model.ChallengeLevel
import com.example.model.ChallengeMode
import com.example.model.GulfCountry
import com.example.model.GulfPhrase
import com.example.model.PhraseDifficulty
import java.util.Calendar

object DialectCatalog {
    val allPhrases: List<GulfPhrase> =
        saudiAndQatarPhrases + uaeAndKuwaitPhrases + omanAndBahrainPhrases

    fun phrasesFor(
        level: ChallengeLevel,
        selectedCountry: GulfCountry?
    ): List<GulfPhrase> {
        val countryFiltered = if (selectedCountry == null) {
            allPhrases
        } else {
            allPhrases.filter { it.country == selectedCountry }
        }

        val preferred = when (level) {
            ChallengeLevel.BEGINNER -> countryFiltered.filter {
                it.difficulty == PhraseDifficulty.BEGINNER || it.difficulty == PhraseDifficulty.FUNNY
            }
            ChallengeLevel.PRO -> countryFiltered.filter {
                it.difficulty == PhraseDifficulty.PRO || it.difficulty == PhraseDifficulty.BEGINNER
            }
            ChallengeLevel.EXPERTS -> countryFiltered.filter {
                it.difficulty == PhraseDifficulty.EXPERT || it.difficulty == PhraseDifficulty.PRO
            }
            ChallengeLevel.IMPOSSIBLE -> countryFiltered.filter {
                it.difficulty == PhraseDifficulty.IMPOSSIBLE || it.difficulty == PhraseDifficulty.EXPERT
            }
            ChallengeLevel.LAUGH_GUESS -> countryFiltered.filter {
                it.difficulty == PhraseDifficulty.FUNNY || it.difficulty == PhraseDifficulty.PRO
            }
        }

        return if (preferred.size >= level.questionCount) {
            preferred
        } else {
            preferred + countryFiltered.filterNot { it in preferred }
        }
    }

    fun phrasesForMode(
        mode: ChallengeMode,
        level: ChallengeLevel,
        selectedCountry: GulfCountry?,
        usedIds: MutableSet<Int>
    ): List<GulfPhrase> {
        if (mode == ChallengeMode.WHO_KNOWS_GULF) {
            // Exactly 2 phrases from each of the 6 GCC countries (12 total)
            return GulfCountry.entries.flatMap { country ->
                val pool = allPhrases.filter { it.country == country }
                val fresh = pool.filterNot { it.id in usedIds }
                val source = if (fresh.size >= 2) fresh else pool
                source.shuffled().take(2)
            }.shuffled().also { picked ->
                usedIds.addAll(picked.map { it.id })
            }
        }

        val targetCount = when (mode) {
            ChallengeMode.LEVEL_STANDARD -> level.questionCount
            else -> mode.questionCount
        }

        val fullPool = when (mode) {
            ChallengeMode.LEVEL_STANDARD -> phrasesFor(level, selectedCountry)
            ChallengeMode.COUNTRY -> {
                val country = selectedCountry ?: GulfCountry.entries.random()
                allPhrases.filter { it.country == country }
            }
            ChallengeMode.SPEED -> allPhrases.filter {
                it.difficulty == PhraseDifficulty.BEGINNER ||
                    it.difficulty == PhraseDifficulty.PRO ||
                    it.difficulty == PhraseDifficulty.FUNNY
            }
            ChallengeMode.NO_MISTAKES,
            ChallengeMode.RANDOM,
            ChallengeMode.TEN_QUESTIONS,
            ChallengeMode.TWENTY_QUESTIONS,
            ChallengeMode.TWO_PLAYER -> {
                if (selectedCountry != null) {
                    allPhrases.filter { it.country == selectedCountry }
                } else {
                    allPhrases
                }
            }
            ChallengeMode.WHO_KNOWS_GULF -> allPhrases
        }

        var available = fullPool.filterNot { it.id in usedIds }
        if (available.size < minOf(targetCount, fullPool.size)) {
            usedIds.clear()
            available = fullPool
        }

        val picked = available.shuffled().take(minOf(targetCount, available.size))
        usedIds.addAll(picked.map { it.id })
        return picked
    }

    fun dailyPhraseOfTheDay(): GulfPhrase {
        val cal = Calendar.getInstance()
        val seed = cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
        return allPhrases[seed % allPhrases.size]
    }

    fun funnyCorrectMessage(): String = listOf(
        "🎉 كفو والله! طلعت ولد الديرة الأصلي!",
        "🔥 عيني عليك باردة! جبتها بالثانية!",
        "☕ تستاهل دلة قهوة عربية على هالإجابة!",
        "🌟 ما شاء الله! ما تطوف عليك رمسة الخليج!",
        "⚡ يا سلام! صايدها وهي طايرة!"
    ).random()

    fun funnyWrongMessage(): String = listOf(
        "😅 راحت عليك هالمرة، بس الجاية أكيد لك!",
        "🤭 هذي صعبة شوي، يبيلها فنجان كرك وتضبط!",
        "😂 لا تحاتي، حتى أهل الخليج أحياناً يحتارون فيها!",
        "🌴 معلومة جديدة انضافت لرصيدك الخليجي!"
    ).random()

    fun funnyHomeGreeting(points: Int): String = when {
        points >= 1000 -> "حيّ الله ملك اللهجات! الديوانية اليوم تحت أمرك 👑"
        points >= 600 -> "يا مرحبا بالأسطورة! مستعد تكسر رقمك القياسي؟ 🌟"
        points >= 300 -> "هلا بالخبير! القهوة جاهزة والتحديات بانتظارك ☕"
        points >= 120 -> "منوّر يا عاشق اللهجات! كل يوم كلمة خليجية جديدة 🌴"
        else -> "حيّاك الله في مجلس الخليج! تقدر تفهم كلام أهلها؟ 🐪"
    }
}
