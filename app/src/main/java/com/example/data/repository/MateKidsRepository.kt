package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.MateKidsDatabase
import com.example.data.local.SeedData
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.LessonEntity
import com.example.data.local.entity.StudentAchievementEntity
import com.example.data.local.entity.StudentAnswerEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.StudyPlanEntity
import com.example.data.local.entity.StudySessionEntity
import com.example.data.local.entity.StudyWeekEntity
import com.example.data.local.entity.TopicEntity
import com.example.data.local.entity.TopicProgressEntity
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.model.AnswerRecordInput
import com.example.domain.model.DiagnosticAreaResult
import com.example.domain.model.DiagnosticSummary
import com.example.domain.model.MasteryStatus
import com.example.domain.model.TopicCode
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class MateKidsRepository(
    private val db: MateKidsDatabase
) {
    private val studentDao = db.studentDao()
    private val curriculumDao = db.curriculumDao()
    private val progressDao = db.progressDao()
    private val achievementDao = db.achievementDao()

    fun observePrimaryStudent(): Flow<StudentEntity?> = studentDao.observePrimaryStudent()
    fun observeTopics(): Flow<List<TopicEntity>> = curriculumDao.observeTopics()
    fun observeLessonsByTopic(topicCode: String): Flow<List<LessonEntity>> =
        curriculumDao.observeLessonsByTopic(topicCode)
    fun observeStudyWeeks(): Flow<List<StudyWeekEntity>> = curriculumDao.observeStudyWeeks()
    fun observeAllAchievements(): Flow<List<AchievementEntity>> = achievementDao.observeAllAchievements()

    fun observeTopicProgress(studentId: Long): Flow<List<TopicProgressEntity>> =
        progressDao.observeTopicProgress(studentId)

    fun observeSessions(studentId: Long): Flow<List<StudySessionEntity>> =
        progressDao.observeSessions(studentId)

    fun observeWeeklySessions(studentId: Long): Flow<List<StudySessionEntity>> {
        val sevenDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
        return progressDao.observeSessionsSince(studentId, sevenDaysAgo)
    }

    fun observeAllAnswers(studentId: Long): Flow<List<StudentAnswerEntity>> =
        progressDao.observeAnswers(studentId)

    fun observeRecentMistakes(studentId: Long, limit: Int = 20): Flow<List<StudentAnswerEntity>> =
        progressDao.observeRecentMistakes(studentId, limit)

    fun observeStudentAchievements(studentId: Long): Flow<List<StudentAchievementEntity>> =
        achievementDao.observeStudentAchievements(studentId)

    suspend fun ensureSeeded() {
        db.withTransaction {
            if (curriculumDao.countTopics() == 0) {
                val topicIds = curriculumDao.insertTopics(SeedData.initialTopics)
                val topicMap = SeedData.initialTopics.zip(topicIds).associate { (t, id) -> t.code to id }
                val lessons = SeedData.buildLessons(topicMap)
                val lessonIds = curriculumDao.insertLessons(lessons)
                val insertedLessons = lessons.zip(lessonIds).map { (l, id) -> l.copy(id = id) }
                val exercises = SeedData.buildSeedExercises(insertedLessons)
                curriculumDao.insertExercises(exercises)
            }
            if (achievementDao.countAchievements() == 0) {
                achievementDao.insertAchievements(SeedData.initialAchievements)
            }
        }
    }

    suspend fun createOrUpdateStudent(name: String, avatar: String): Long {
        ensureSeeded()
        val cleanName = name.trim().ifBlank { "Estudiante" }
        val todayEpoch = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)
        return db.withTransaction {
            val existing = studentDao.getPrimaryStudent()
            if (existing == null) {
                val studentId = studentDao.insertStudent(
                    StudentEntity(
                        name = cleanName,
                        grade = 4,
                        avatar = avatar,
                        stars = 5,
                        streakDays = 1,
                        lastStudyEpochDay = todayEpoch
                    )
                )
                val planId = curriculumDao.insertStudyPlan(
                    StudyPlanEntity(
                        studentId = studentId,
                        name = "Plan MateKids 4° (4 semanas)",
                        startDate = System.currentTimeMillis(),
                        status = "ACTIVO"
                    )
                )
                curriculumDao.insertStudyWeeks(SeedData.buildStudyWeeks(planId))

                val initialProgress = TopicCode.entries.map {
                    TopicProgressEntity(
                        studentId = studentId,
                        topicCode = it.code,
                        masteryScore = 0,
                        currentDifficulty = 1,
                        totalAnswered = 0,
                        correctAnswered = 0
                    )
                }
                progressDao.upsertAllTopicProgress(initialProgress)
                unlockAchievementByCode(studentId, "FIRST_STEPS")
                studentId
            } else {
                studentDao.updateProfile(existing.id, cleanName, avatar)
                existing.id
            }
        }
    }

    suspend fun getExercisesByTopic(topicCode: String): List<ExerciseEntity> =
        curriculumDao.getExercisesByTopic(topicCode)

    suspend fun getRecentAnswersForTopic(studentId: Long, topicCode: String, limit: Int = 25): List<StudentAnswerEntity> =
        progressDao.getRecentAnswersForTopic(studentId, topicCode, limit)

    suspend fun getTopicProgress(studentId: Long, topicCode: String): TopicProgressEntity? =
        progressDao.getTopicProgress(studentId, topicCode)

    /**
     * Guarda una sesión completa en una transacción atómica, actualiza TopicProgress,
     * estrellas, racha y logros desbloqueados.
     */
    suspend fun saveCompletedPracticeSession(
        studentId: Long,
        topicCodeLabel: String,
        sessionType: String,
        startedAt: Long,
        records: List<AnswerRecordInput>
    ): Int {
        if (records.isEmpty()) return 0
        val completedAt = System.currentTimeMillis()
        val correctCount = records.count { it.isCorrect }
        // Estrellas por esfuerzo y constancia (siempre se premia terminar, + bono por aciertos)
        val starsEarned = 2 + correctCount

        db.withTransaction {
            val sessionId = progressDao.insertSession(
                StudySessionEntity(
                    studentId = studentId,
                    topicCode = topicCodeLabel,
                    startedAt = startedAt,
                    completedAt = completedAt,
                    sessionType = sessionType,
                    totalQuestions = records.size,
                    correctCount = correctCount,
                    starsEarned = starsEarned
                )
            )

            val answerEntities = records.map { rec ->
                StudentAnswerEntity(
                    sessionId = sessionId,
                    studentId = studentId,
                    exerciseId = rec.exerciseId,
                    topicCode = rec.topicCode.code,
                    questionText = rec.questionText,
                    givenAnswer = rec.givenAnswer,
                    correctAnswer = rec.correctAnswer,
                    isCorrect = rec.isCorrect,
                    timeSeconds = rec.timeSeconds.coerceAtLeast(1),
                    difficulty = rec.difficulty,
                    answeredAt = completedAt
                )
            }
            progressDao.insertAnswers(answerEntities)

            // Actualizar progreso por cada tema presente en la sesión
            val grouped = records.groupBy { it.topicCode }
            for ((topic, topicRecords) in grouped) {
                val prev = progressDao.getTopicProgress(studentId, topic.code)
                val newTotal = (prev?.totalAnswered ?: 0) + topicRecords.size
                val newCorrect = (prev?.correctAnswered ?: 0) + topicRecords.count { it.isCorrect }
                val recentAll = progressDao.getRecentAnswersForTopic(studentId, topic.code, 20)
                val recentWindow = recentAll.take(12)
                val overallPct = if (newTotal == 0) 0 else (newCorrect * 100.0 / newTotal).roundToInt()
                val recentPct = if (recentWindow.isEmpty()) overallPct else (recentWindow.count { it.isCorrect } * 100.0 / recentWindow.size).roundToInt()
                val blendedMastery = ((overallPct * 0.4) + (recentPct * 0.6)).roundToInt().coerceIn(0, 100)

                val nextDiff = AdaptiveEngine.recommendDifficulty(
                    accuracyPercent = blendedMastery,
                    currentDifficulty = prev?.currentDifficulty ?: 1,
                    totalAnswered = newTotal,
                    recentAnswers = recentAll
                )

                progressDao.upsertTopicProgress(
                    TopicProgressEntity(
                        studentId = studentId,
                        topicCode = topic.code,
                        masteryScore = blendedMastery,
                        currentDifficulty = nextDiff,
                        totalAnswered = newTotal,
                        correctAnswered = newCorrect,
                        updatedAt = completedAt
                    )
                )

                if (blendedMastery >= 80 && newTotal >= 5) {
                    when (topic) {
                        TopicCode.TABLES -> unlockAchievementByCode(studentId, "TABLES_SPARK")
                        TopicCode.MULTIPLICATION -> unlockAchievementByCode(studentId, "MULTIPLY_MASTER")
                        TopicCode.DIVISION -> unlockAchievementByCode(studentId, "DIVISION_SHERIFF")
                        TopicCode.MONEY -> unlockAchievementByCode(studentId, "CORDOBA_SAVER")
                        TopicCode.MEASURES -> unlockAchievementByCode(studentId, "MEASURE_PRO")
                    }
                }
            }

            // Actualizar estrellas y racha
            val student = studentDao.getPrimaryStudent()
            if (student != null) {
                val todayEpoch = completedAt / TimeUnit.DAYS.toMillis(1)
                val newStreak = when {
                    student.lastStudyEpochDay == todayEpoch -> student.streakDays.coerceAtLeast(1)
                    student.lastStudyEpochDay == todayEpoch - 1 -> student.streakDays + 1
                    else -> 1
                }
                studentDao.updateStudent(
                    student.copy(
                        stars = student.stars + starsEarned,
                        streakDays = newStreak,
                        lastStudyEpochDay = todayEpoch
                    )
                )
            }

            val totalAnswersCount = progressDao.getAllTopicProgress(studentId).sumOf { it.totalAnswered }
            if (totalAnswersCount >= 50) {
                unlockAchievementByCode(studentId, "CONSTANCY_50")
            }
        }
        return starsEarned
    }

    /**
     * Guarda el diagnóstico inicial de 40 preguntas y calcula resumen por área.
     */
    suspend fun saveDiagnosticSession(
        studentId: Long,
        startedAt: Long,
        records: List<AnswerRecordInput>
    ): DiagnosticSummary {
        val starsEarned = saveCompletedPracticeSession(
            studentId = studentId,
            topicCodeLabel = "DIAGNOSTIC",
            sessionType = "DIAGNOSTICO",
            startedAt = startedAt,
            records = records
        )

        db.withTransaction {
            studentDao.setDiagnosticCompleted(studentId, true)
            unlockAchievementByCode(studentId, "DIAGNOSTIC_HERO")
        }

        val areaResults = TopicCode.entries.map { topic ->
            val items = records.filter { it.topicCode == topic }
            val total = items.size
            val correct = items.count { it.isCorrect }
            val pct = if (total == 0) 0 else (correct * 100.0 / total).roundToInt()
            val diff = when {
                pct < 60 -> 1
                pct < 85 -> 2
                else -> 3
            }
            DiagnosticAreaResult(
                topicCode = topic,
                total = total,
                correct = correct,
                percentage = pct,
                recommendedDifficulty = diff,
                status = MasteryStatus.fromScore(pct, total)
            )
        }

        val totalQ = records.size
        val totalC = records.count { it.isCorrect }
        val overallPct = if (totalQ == 0) 0 else (totalC * 100.0 / totalQ).roundToInt()

        return DiagnosticSummary(
            totalQuestions = totalQ,
            totalCorrect = totalC,
            overallPercentage = overallPct,
            starsEarned = starsEarned,
            areaResults = areaResults
        )
    }

    suspend fun resetStudentProgress(studentId: Long) {
        db.withTransaction {
            progressDao.resetAllStudentProgress(studentId)
            val resetProgress = TopicCode.entries.map {
                TopicProgressEntity(
                    studentId = studentId,
                    topicCode = it.code,
                    masteryScore = 0,
                    currentDifficulty = 1,
                    totalAnswered = 0,
                    correctAnswered = 0
                )
            }
            progressDao.upsertAllTopicProgress(resetProgress)
            unlockAchievementByCode(studentId, "FIRST_STEPS")
        }
    }

    private suspend fun unlockAchievementByCode(studentId: Long, code: String) {
        val all = achievementDao.getAllAchievements()
        val target = all.firstOrNull { it.code == code } ?: return
        achievementDao.unlockAchievement(
            StudentAchievementEntity(
                studentId = studentId,
                achievementId = target.id
            )
        )
    }
}
