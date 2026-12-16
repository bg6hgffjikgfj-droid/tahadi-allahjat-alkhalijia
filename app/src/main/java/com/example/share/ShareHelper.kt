package com.example.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.ChallengeMode
import com.example.model.GulfCountry
import com.example.model.GulfPhrase
import com.example.ui.RoundSummary

object ShareHelper {
    private const val APP_WEB_LINK =
        "https://ais-pre-njje7teeirftsvjwuidi2p-1019622107398.europe-west2.run.app/challenge"

    fun buildChallengeLink(
        mode: ChallengeMode,
        country: GulfCountry?,
        scorePercent: Int
    ): String {
        val builder = Uri.parse(APP_WEB_LINK).buildUpon()
            .appendQueryParameter("mode", mode.id)
            .appendQueryParameter("score", scorePercent.toString())
        if (country != null) {
            builder.appendQueryParameter("country", country.name)
        }
        return builder.build().toString()
    }

    fun buildResultShareText(summary: RoundSummary): String {
        val percent = if (summary.totalCount > 0) {
            ((summary.correctCount * 100f) / summary.totalCount).toInt()
        } else 0
        val link = buildChallengeLink(summary.mode, summary.countryFilter, percent)

        return if (summary.isTwoPlayer) {
            val winnerText = when {
                summary.player1Score > summary.player2Score -> "الفائز: ${summary.player1Name} 🏆"
                summary.player2Score > summary.player1Score -> "الفائز: ${summary.player2Name} 🏆"
                else -> "تعادل مثير! 🤝"
            }
            "نتيجة تحدي اللهجات الخليجية بين ${summary.player1Name} (${summary.player1Score} نقطة) و${summary.player2Name} (${summary.player2Score} نقطة)! $winnerText 😂🇸🇦🇶🇦🇦🇪🇰🇼🇴🇲🇧🇭\nجربوا التحدي الآن:\n$link"
        } else {
            val flags = summary.countryFilter?.flagEmoji ?: "🇸🇦🇶🇦🇦🇪🇰🇼🇴🇲🇧🇭"
            "أنا جبت $percent% في تحدي اللهجات الخليجية! 😂$flags هل تقدر تتفوق علي؟ ادخل التحدي واختبر نفسك!\n$link"
        }
    }

    fun buildFriendChallengeText(summary: RoundSummary): String {
        val percent = if (summary.totalCount > 0) {
            ((summary.correctCount * 100f) / summary.totalCount).toInt()
        } else 0
        val link = buildChallengeLink(summary.mode, summary.countryFilter, percent)
        return "أتحدّاك تكسر رقمي ($percent%) في ${summary.mode.titleAr} بتطبيق تحدي اللهجات الخليجية! 🔥🇸🇦🇰🇼🇦🇪\nافتح الرابط وابدأ نفس التحدي فوراً:\n$link"
    }

    fun buildHardestPhraseText(phrase: GulfPhrase, mode: ChallengeMode): String {
        val link = buildChallengeLink(mode, phrase.country, 0)
        return "أصعب عبارة واجهتني في تحدي اللهجات الخليجية 😂\nوش معنى «${phrase.phrase}»؟ ${phrase.country.flagEmoji}\nتقدر تخمن معناها؟ ادخل التحدي الآن:\n$link"
    }

    fun shareViaSystem(context: Context, text: String, title: String = "مشاركة التحدي") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun shareToAppOrFallback(context: Context, text: String, packageName: String, chooserTitle: String) {
        val targeted = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage(packageName)
        }
        runCatching {
            context.startActivity(targeted)
        }.onFailure {
            shareViaSystem(context, text, chooserTitle)
        }
    }

    fun shareToWhatsApp(context: Context, text: String) {
        shareToAppOrFallback(context, text, "com.whatsapp", "مشاركة عبر واتساب")
    }

    fun shareToTelegram(context: Context, text: String) {
        shareToAppOrFallback(context, text, "org.telegram.messenger", "مشاركة عبر تليجرام")
    }

    fun shareToFacebook(context: Context, text: String) {
        shareToAppOrFallback(context, text, "com.facebook.katana", "مشاركة على فيسبوك")
    }
}
