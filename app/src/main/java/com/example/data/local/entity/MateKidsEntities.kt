package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val grade: Int = 4,
    val avatar: String = "robot_azul",
    val stars: Int = 0,
    val streakDays: Int = 1,
    val lastStudyEpochDay: Long = 0,
    val diagnosticCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "study_plans",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId")]
)
data class StudyPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val name: String,
    val startDate: Long,
    val status: String
)

@Entity(
    tableName = "study_weeks",
    foreignKeys = [
        ForeignKey(
            entity = StudyPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId")]
)
data class StudyWeekEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val weekNumber: Int,
    val title: String,
    val focusSummary: String
)

@Entity(
    tableName = "topics",
    indices = [Index(value = ["code"], unique = true)]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val title: String,
    val description: String,
    val icon: String,
    val sortOrder: Int
)

@Entity(
    tableName = "lessons",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("topicId"), Index("topicCode")]
)
data class LessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: Long,
    val topicCode: String,
    val title: String,
    val explanation: String,
    val workedExample: String,
    val guidedQuestion: String,
    val guidedOptionsJson: String,
    val guidedAnswer: String,
    val guidedHint: String,
    val summary: String,
    val difficulty: Int,
    val sortOrder: Int
)

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("lessonId"), Index("topicCode"), Index("difficulty")]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: Long,
    val topicCode: String,
    val exerciseType: String,
    val question: String,
    val correctAnswer: String,
    val optionsJson: String,
    val explanation: String,
    val hint: String,
    val difficulty: Int
)

@Entity(
    tableName = "study_sessions",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("startedAt")]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val topicCode: String,
    val startedAt: Long,
    val completedAt: Long?,
    val sessionType: String,
    val totalQuestions: Int = 0,
    val correctCount: Int = 0,
    val starsEarned: Int = 0
)

@Entity(
    tableName = "student_answers",
    foreignKeys = [
        ForeignKey(
            entity = StudySessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("studentId"), Index("topicCode"), Index("answeredAt")]
)
data class StudentAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val studentId: Long,
    val exerciseId: Long?,
    val topicCode: String,
    val questionText: String,
    val givenAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val timeSeconds: Int,
    val difficulty: Int,
    val answeredAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "topic_progress",
    primaryKeys = ["studentId", "topicCode"],
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("topicCode")]
)
data class TopicProgressEntity(
    val studentId: Long,
    val topicCode: String,
    val masteryScore: Int,
    val currentDifficulty: Int,
    val totalAnswered: Int,
    val correctAnswered: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "achievements",
    indices = [Index(value = ["code"], unique = true)]
)
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val description: String,
    val iconName: String
)

@Entity(
    tableName = "student_achievements",
    primaryKeys = ["studentId", "achievementId"],
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AchievementEntity::class,
            parentColumns = ["id"],
            childColumns = ["achievementId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("achievementId")]
)
data class StudentAchievementEntity(
    val studentId: Long,
    val achievementId: Long,
    val earnedAt: Long = System.currentTimeMillis()
)
