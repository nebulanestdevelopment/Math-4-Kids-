package com.example

import com.example.data.local.entity.StudentAnswerEntity
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.ExerciseGenerator
import com.example.domain.model.TopicCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MateKidsEngineTest {

    @Test
    fun diagnostic40_containsExpectedTopicCountsAndValidOptions() {
        val diagnostic = ExerciseGenerator.generateDiagnostic40Questions(seed = 42)
        assertEquals(40, diagnostic.size)
        assertEquals(10, diagnostic.count { it.topicCode == TopicCode.TABLES })
        assertEquals(10, diagnostic.count { it.topicCode == TopicCode.MULTIPLICATION })
        assertEquals(10, diagnostic.count { it.topicCode == TopicCode.DIVISION })
        assertEquals(5, diagnostic.count { it.topicCode == TopicCode.MONEY })
        assertEquals(5, diagnostic.count { it.topicCode == TopicCode.MEASURES })

        diagnostic.forEach { q ->
            assertTrue("Missing options for ${q.question}", q.options.size >= 3)
            assertEquals("Duplicate options in ${q.question}", q.options.distinct().size, q.options.size)
            assertTrue("Correct answer ${q.correctAnswer} missing in ${q.options}", q.options.contains(q.correctAnswer))
            assertTrue(ExerciseGenerator.validateAnswer(q, q.correctAnswer))
        }
    }

    @Test
    fun moneyValidator_acceptsCordobaWithOrWithoutPrefix() {
        val moneyQ = ExerciseGenerator.generateMoneyQuestion(difficulty = 1, rng = Random(7))
        val numericOnly = moneyQ.correctAnswer.replace("C$", "")
        assertTrue(ExerciseGenerator.validateAnswer(moneyQ, moneyQ.correctAnswer))
        assertTrue(ExerciseGenerator.validateAnswer(moneyQ, numericOnly))
        assertFalse(ExerciseGenerator.validateAnswer(moneyQ, "99999"))
    }

    @Test
    fun adaptiveEngine_lowAccuracyDropsToLevel1AndDetectsWeakFactors() {
        val wrongAnswers = listOf(
            StudentAnswerEntity(
                sessionId = 1,
                studentId = 1,
                exerciseId = null,
                topicCode = TopicCode.TABLES.code,
                questionText = "¿Cuánto es 7 × 8?",
                givenAnswer = "54",
                correctAnswer = "56",
                isCorrect = false,
                timeSeconds = 8,
                difficulty = 2
            ),
            StudentAnswerEntity(
                sessionId = 1,
                studentId = 1,
                exerciseId = null,
                topicCode = TopicCode.TABLES.code,
                questionText = "¿Cuánto es 7 × 6?",
                givenAnswer = "40",
                correctAnswer = "42",
                isCorrect = false,
                timeSeconds = 7,
                difficulty = 2
            ),
            StudentAnswerEntity(
                sessionId = 1,
                studentId = 1,
                exerciseId = null,
                topicCode = TopicCode.TABLES.code,
                questionText = "¿Cuánto es 7 × 9?",
                givenAnswer = "62",
                correctAnswer = "63",
                isCorrect = false,
                timeSeconds = 9,
                difficulty = 2
            )
        )

        val nextDiff = AdaptiveEngine.recommendDifficulty(
            accuracyPercent = 40,
            currentDifficulty = 2,
            totalAnswered = 10,
            recentAnswers = wrongAnswers
        )
        assertEquals(1, nextDiff)

        val weak = AdaptiveEngine.detectWeakFactors(wrongAnswers)
        assertTrue(weak.contains(7))
    }

    @Test
    fun adaptiveEngine_highAccuracyAdvancesDifficulty() {
        val correctAnswers = List(6) { idx ->
            StudentAnswerEntity(
                sessionId = 2,
                studentId = 1,
                exerciseId = null,
                topicCode = TopicCode.MULTIPLICATION.code,
                questionText = "Pregunta $idx",
                givenAnswer = "100",
                correctAnswer = "100",
                isCorrect = true,
                timeSeconds = 5,
                difficulty = 1
            )
        }
        val nextDiff = AdaptiveEngine.recommendDifficulty(
            accuracyPercent = 92,
            currentDifficulty = 1,
            totalAnswered = 8,
            recentAnswers = correctAnswers
        )
        assertEquals(2, nextDiff)
    }
}
