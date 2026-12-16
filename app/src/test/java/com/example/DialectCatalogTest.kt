package com.example

import com.example.data.DialectCatalog
import com.example.model.ChallengeLevel
import com.example.model.ChallengeMode
import com.example.model.GulfCountry
import com.example.model.PlayerTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DialectCatalogTest {

    @Test
    fun catalogHasExactly120UniquePhrasesWith20PerCountry() {
        val all = DialectCatalog.allPhrases
        assertEquals(120, all.size)

        val uniqueIds = all.map { it.id }.toSet()
        assertEquals(120, uniqueIds.size)

        val uniqueTexts = all.map { it.phrase.trim() }.toSet()
        assertEquals(120, uniqueTexts.size)

        GulfCountry.entries.forEach { country ->
            val count = all.count { it.country == country }
            assertEquals("Expected 20 phrases for ${country.name}", 20, count)
        }
    }

    @Test
    fun everyPhraseHasValidMeaningAndThreeDistractors() {
        DialectCatalog.allPhrases.forEach { phrase ->
            assertTrue(phrase.phrase.isNotBlank())
            assertTrue(phrase.correctMeaning.isNotBlank())
            assertEquals(3, phrase.wrongMeanings.size)
            assertTrue(phrase.wrongMeanings.all { it.isNotBlank() && it != phrase.correctMeaning })
            assertTrue(phrase.exampleSentence.isNotBlank())
            assertTrue(phrase.funExplanation.isNotBlank())
        }
    }

    @Test
    fun whoKnowsGulfModeSelectsTwoPhrasesFromEachGccCountry() {
        val used = mutableSetOf<Int>()
        val picked = DialectCatalog.phrasesForMode(
            mode = ChallengeMode.WHO_KNOWS_GULF,
            level = ChallengeLevel.BEGINNER,
            selectedCountry = null,
            usedIds = used
        )
        assertEquals(12, picked.size)
        assertEquals(12, picked.map { it.id }.toSet().size)
        GulfCountry.entries.forEach { country ->
            assertEquals(2, picked.count { it.country == country })
        }
    }

    @Test
    fun twentyQuestionsModeSelectsTwentyUniquePhrases() {
        val used = mutableSetOf<Int>()
        val picked = DialectCatalog.phrasesForMode(
            mode = ChallengeMode.TWENTY_QUESTIONS,
            level = ChallengeLevel.BEGINNER,
            selectedCountry = null,
            usedIds = used
        )
        assertEquals(20, picked.size)
        assertEquals(20, picked.map { it.id }.toSet().size)
    }

    @Test
    fun everyLevelAndCountryPoolProvidesEnoughPhrasesForRound() {
        ChallengeLevel.entries.forEach { level ->
            val allCountriesPool = DialectCatalog.phrasesFor(level, null)
            assertTrue(allCountriesPool.size >= level.questionCount)
            GulfCountry.entries.forEach { country ->
                val countryPool = DialectCatalog.phrasesFor(level, country)
                assertTrue(countryPool.size >= level.questionCount)
            }
        }
    }

    @Test
    fun playerTitlesScaleProperly() {
        assertEquals(PlayerTitle.GULF_BEGINNER, PlayerTitle.forPoints(0))
        assertEquals(PlayerTitle.DIALECT_LOVER, PlayerTitle.forPoints(120))
        assertEquals(PlayerTitle.GULF_EXPERT, PlayerTitle.forPoints(300))
        assertEquals(PlayerTitle.DIALECT_LEGEND, PlayerTitle.forPoints(600))
        assertEquals(PlayerTitle.GULF_KING, PlayerTitle.forPoints(1000))
    }
}
