package com.example.domain.model

enum class TopicCode(
    val code: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String
) {
    TABLES(
        code = "TABLES",
        title = "Tablas de multiplicar",
        shortTitle = "Tablas",
        subtitle = "Del 2 al 10, factores y retos rápidos"
    ),
    MULTIPLICATION(
        code = "MULTIPLICATION",
        title = "Multiplicaciones",
        shortTitle = "Multiplicar",
        subtitle = "Dos y tres cifras con llevadas"
    ),
    DIVISION(
        code = "DIVISION",
        title = "Divisiones",
        shortTitle = "Dividir",
        subtitle = "Reparto en grupos exactos y residuo"
    ),
    MONEY(
        code = "MONEY",
        title = "Problemas de dinero",
        shortTitle = "Dinero",
        subtitle = "Compras, totales y vueltos en C$"
    ),
    MEASURES(
        code = "MEASURES",
        title = "Problemas de medidas",
        shortTitle = "Medidas",
        subtitle = "Longitud, peso y capacidad"
    );

    companion object {
        fun fromCode(code: String): TopicCode {
            return entries.firstOrNull { it.code == code } ?: TABLES
        }
    }
}

enum class ExerciseType(val typeName: String) {
    MULTIPLE_CHOICE("MULTIPLE_CHOICE"),
    NUMERIC_INPUT("NUMERIC_INPUT"),
    MISSING_FACTOR("MISSING_FACTOR"),
    WORD_PROBLEM("WORD_PROBLEM"),
    VISUAL_SHARING("VISUAL_SHARING"),
    ORDER_STEPS("ORDER_STEPS");

    companion object {
        fun fromName(name: String): ExerciseType {
            return entries.firstOrNull { it.typeName == name } ?: MULTIPLE_CHOICE
        }
    }
}

enum class MasteryStatus(val label: String, val recommendation: String) {
    NEEDS_REINFORCEMENT(
        label = "Necesita reforzar",
        recommendation = "Repasa la explicación paso a paso y practica ejercicios básicos."
    ),
    IN_PROGRESS(
        label = "En progreso",
        recommendation = "Vas por buen camino. Sigue practicando para ganar seguridad."
    ),
    GOOD_MASTERY(
        label = "Buen dominio",
        recommendation = "¡Excelente avance! Ya puedes intentar retos intermedios y avanzados."
    ),
    PROVISIONAL_MASTERY(
        label = "Dominio logrado",
        recommendation = "¡Muy bien! Haz un repaso corto cada semana para mantenerlo fresco."
    );

    companion object {
        fun fromScore(score: Int, totalAnswered: Int): MasteryStatus {
            if (totalAnswered == 0) return IN_PROGRESS
            return when {
                score < 60 -> NEEDS_REINFORCEMENT
                score < 80 -> IN_PROGRESS
                score < 90 -> GOOD_MASTERY
                else -> PROVISIONAL_MASTERY
            }
        }
    }
}

enum class RobotMood {
    HAPPY,
    EXPLAINING,
    CHEERING,
    THINKING,
    ENCOURAGING
}

data class ExerciseQuestion(
    val id: Long = 0,
    val lessonId: Long = 0,
    val topicCode: TopicCode,
    val exerciseType: ExerciseType,
    val question: String,
    val correctAnswer: String,
    val options: List<String>,
    val explanation: String,
    val hint: String,
    val difficulty: Int,
    val visualGroups: Int? = null,
    val visualTotalItems: Int? = null,
    val orderedSteps: List<String> = emptyList()
)

data class DiagnosticAreaResult(
    val topicCode: TopicCode,
    val total: Int,
    val correct: Int,
    val percentage: Int,
    val recommendedDifficulty: Int,
    val status: MasteryStatus
)

data class DiagnosticSummary(
    val totalQuestions: Int,
    val totalCorrect: Int,
    val overallPercentage: Int,
    val starsEarned: Int,
    val areaResults: List<DiagnosticAreaResult>
)

data class AnswerRecordInput(
    val exerciseId: Long?,
    val topicCode: TopicCode,
    val questionText: String,
    val givenAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val timeSeconds: Int,
    val difficulty: Int
)

data class TopicDashboardItem(
    val code: TopicCode,
    val title: String,
    val description: String,
    val masteryScore: Int,
    val currentDifficulty: Int,
    val totalAnswered: Int,
    val correctAnswered: Int,
    val status: MasteryStatus,
    val needsReinforcement: Boolean
)
