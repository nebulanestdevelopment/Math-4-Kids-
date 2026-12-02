package com.example.domain.engine

import com.example.data.local.entity.StudentAnswerEntity
import com.example.data.local.entity.TopicProgressEntity
import com.example.domain.model.MasteryStatus
import com.example.domain.model.TopicCode
import kotlin.math.roundToInt

data class AdaptiveRecommendation(
    val topicCode: TopicCode,
    val targetDifficulty: Int,
    val masteryScore: Int,
    val status: MasteryStatus,
    val shouldReviewExplanationFirst: Boolean,
    val weakFactors: List<Int>,
    val robotAdvice: String
)

object AdaptiveEngine {

    /**
     * Calcula la dificultad recomendada según el rendimiento, cantidad de respuestas
     * y resultados recientes (Reglas 9.3, 9.4 y 11.4).
     */
    fun recommendDifficulty(
        accuracyPercent: Int,
        currentDifficulty: Int,
        totalAnswered: Int,
        recentAnswers: List<StudentAnswerEntity>
    ): Int {
        val base = currentDifficulty.coerceIn(1, 3)
        if (totalAnswered < 3) {
            return when {
                accuracyPercent < 60 -> 1
                else -> base
            }
        }

        val recentWindow = recentAnswers.take(6)
        val recentAccuracy = if (recentWindow.isNotEmpty()) {
            (recentWindow.count { it.isCorrect } * 100.0 / recentWindow.size).roundToInt()
        } else {
            accuracyPercent
        }

        val blended = ((accuracyPercent * 0.45) + (recentAccuracy * 0.55)).roundToInt()

        return when {
            blended < 60 -> 1
            blended < 80 -> base.coerceAtLeast(1)
            blended < 90 -> if (recentWindow.size >= 4) (base + 1).coerceAtMost(3) else base
            else -> if (totalAnswered >= 5) (base + 1).coerceAtMost(3) else base
        }
    }

    /**
     * Detecta factores débiles en tablas de multiplicar (por ejemplo, si falla en 7 u 8).
     */
    fun detectWeakFactors(answers: List<StudentAnswerEntity>): List<Int> {
        val errorCounts = mutableMapOf<Int, Int>()
        val factorRegex = Regex("""(\d+)\s*[×x*]\s*(\d+)""")
        for (ans in answers) {
            if (!ans.isCorrect) {
                val match = factorRegex.find(ans.questionText)
                if (match != null) {
                    val a = match.groupValues[1].toIntOrNull()
                    val b = match.groupValues[2].toIntOrNull()
                    if (a != null && a in 2..10) errorCounts[a] = (errorCounts[a] ?: 0) + 1
                    if (b != null && b in 2..10) errorCounts[b] = (errorCounts[b] ?: 0) + 1
                }
            }
        }
        return errorCounts.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
    }

    fun buildTopicRecommendation(
        topicCode: TopicCode,
        progress: TopicProgressEntity?,
        recentAnswers: List<StudentAnswerEntity>
    ): AdaptiveRecommendation {
        val total = progress?.totalAnswered ?: 0
        val accuracy = if (total == 0) 0 else progress?.masteryScore ?: 0
        val currentDiff = progress?.currentDifficulty ?: 1
        val nextDiff = if (total == 0) 1 else recommendDifficulty(
            accuracyPercent = accuracy,
            currentDifficulty = currentDiff,
            totalAnswered = total,
            recentAnswers = recentAnswers
        )
        val status = MasteryStatus.fromScore(accuracy, total)
        val weakFactors = if (topicCode == TopicCode.TABLES) {
            detectWeakFactors(recentAnswers)
        } else {
            emptyList()
        }

        val advice = when {
            total == 0 -> "Comienza explorando la lección de ${topicCode.shortTitle.lowercase()} y prueba unos ejercicios."
            status == MasteryStatus.NEEDS_REINFORCEMENT -> {
                if (weakFactors.isNotEmpty()) {
                    "Vamos a repasar con calma las tablas del ${weakFactors.joinToString(" y del ")}. ¡Tú puedes!"
                } else {
                    "Repasemos juntos el ejemplo de ${topicCode.shortTitle.lowercase()} antes de practicar más."
                }
            }
            status == MasteryStatus.IN_PROGRESS ->
                "¡Vas muy bien! Practiquemos unos ejercicios más de nivel $nextDiff para reforzar."
            status == MasteryStatus.GOOD_MASTERY ->
                "¡Gran trabajo! Probemos retos de nivel $nextDiff para seguir avanzando."
            else ->
                "¡Excelente dominio! Haz un repaso corto de vez en cuando para no olvidarlo."
        }

        return AdaptiveRecommendation(
            topicCode = topicCode,
            targetDifficulty = nextDiff,
            masteryScore = accuracy,
            status = status,
            shouldReviewExplanationFirst = total > 0 && accuracy < 60,
            weakFactors = weakFactors,
            robotAdvice = advice
        )
    }

    /**
     * Selecciona el tema prioritario para recomendar en el panel principal.
     */
    fun pickPriorityTopic(progressList: List<TopicProgressEntity>): TopicCode {
        if (progressList.isEmpty()) return TopicCode.TABLES
        val byCode = progressList.associateBy { it.topicCode }
        val unstarted = TopicCode.entries.firstOrNull { (byCode[it.code]?.totalAnswered ?: 0) == 0 }
        val lowest = TopicCode.entries
            .map { code -> code to (byCode[code.code]?.masteryScore ?: 0) }
            .minByOrNull { it.second }
            ?.first
        return when {
            lowest != null && (byCode[lowest.code]?.totalAnswered ?: 0) > 0 && (byCode[lowest.code]?.masteryScore ?: 100) < 75 -> lowest
            unstarted != null -> unstarted
            else -> lowest ?: TopicCode.TABLES
        }
    }
}
