package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY id ASC LIMIT 1")
    fun observePrimaryStudent(): Flow<StudentEntity?>

    @Query("SELECT * FROM students ORDER BY id ASC LIMIT 1")
    suspend fun getPrimaryStudent(): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Query("UPDATE students SET name = :name, avatar = :avatar WHERE id = :studentId")
    suspend fun updateProfile(studentId: Long, name: String, avatar: String)

    @Query("UPDATE students SET stars = stars + :delta WHERE id = :studentId")
    suspend fun addStars(studentId: Long, delta: Int)

    @Query("UPDATE students SET diagnosticCompleted = :completed WHERE id = :studentId")
    suspend fun setDiagnosticCompleted(studentId: Long, completed: Boolean)

    @Query("DELETE FROM students")
    suspend fun deleteAllStudents()
}

@Dao
interface CurriculumDao {
    @Query("SELECT * FROM topics ORDER BY sortOrder ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics ORDER BY sortOrder ASC")
    suspend fun getTopics(): List<TopicEntity>

    @Query("SELECT * FROM topics WHERE code = :code LIMIT 1")
    suspend fun getTopicByCode(code: String): TopicEntity?

    @Query("SELECT * FROM lessons WHERE topicCode = :topicCode ORDER BY sortOrder ASC")
    fun observeLessonsByTopic(topicCode: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE topicCode = :topicCode ORDER BY sortOrder ASC")
    suspend fun getLessonsByTopic(topicCode: String): List<LessonEntity>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: Long): LessonEntity?

    @Query("SELECT * FROM exercises WHERE topicCode = :topicCode ORDER BY difficulty ASC, id ASC")
    suspend fun getExercisesByTopic(topicCode: String): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE lessonId = :lessonId ORDER BY difficulty ASC, id ASC")
    suspend fun getExercisesByLesson(lessonId: Long): List<ExerciseEntity>

    @Query("SELECT * FROM study_weeks ORDER BY weekNumber ASC")
    fun observeStudyWeeks(): Flow<List<StudyWeekEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlan(plan: StudyPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyWeeks(weeks: List<StudyWeekEntity>)

    @Query("SELECT COUNT(*) FROM topics")
    suspend fun countTopics(): Int
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM topic_progress WHERE studentId = :studentId")
    fun observeTopicProgress(studentId: Long): Flow<List<TopicProgressEntity>>

    @Query("SELECT * FROM topic_progress WHERE studentId = :studentId AND topicCode = :topicCode LIMIT 1")
    suspend fun getTopicProgress(studentId: Long, topicCode: String): TopicProgressEntity?

    @Query("SELECT * FROM topic_progress WHERE studentId = :studentId")
    suspend fun getAllTopicProgress(studentId: Long): List<TopicProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopicProgress(progress: TopicProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllTopicProgress(progressList: List<TopicProgressEntity>)

    @Query("SELECT * FROM study_sessions WHERE studentId = :studentId ORDER BY startedAt DESC")
    fun observeSessions(studentId: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE studentId = :studentId AND startedAt >= :sinceMillis ORDER BY startedAt DESC")
    fun observeSessionsSince(studentId: Long, sinceMillis: Long): Flow<List<StudySessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long

    @Query("SELECT * FROM student_answers WHERE studentId = :studentId ORDER BY answeredAt DESC")
    fun observeAnswers(studentId: Long): Flow<List<StudentAnswerEntity>>

    @Query("SELECT * FROM student_answers WHERE studentId = :studentId AND topicCode = :topicCode ORDER BY answeredAt DESC LIMIT :limit")
    suspend fun getRecentAnswersForTopic(studentId: Long, topicCode: String, limit: Int): List<StudentAnswerEntity>

    @Query("SELECT * FROM student_answers WHERE studentId = :studentId AND isCorrect = 0 ORDER BY answeredAt DESC LIMIT :limit")
    fun observeRecentMistakes(studentId: Long, limit: Int): Flow<List<StudentAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswers(answers: List<StudentAnswerEntity>)

    @Query("DELETE FROM topic_progress WHERE studentId = :studentId")
    suspend fun resetTopicProgress(studentId: Long)

    @Query("DELETE FROM student_answers WHERE studentId = :studentId")
    suspend fun resetAnswers(studentId: Long)

    @Query("DELETE FROM study_sessions WHERE studentId = :studentId")
    suspend fun resetSessions(studentId: Long)

    @Query("DELETE FROM student_achievements WHERE studentId = :studentId")
    suspend fun resetStudentAchievements(studentId: Long)

    @Query("UPDATE students SET stars = 0, streakDays = 1, diagnosticCompleted = 0 WHERE id = :studentId")
    suspend fun resetStudentStats(studentId: Long)

    @Transaction
    suspend fun resetAllStudentProgress(studentId: Long) {
        resetAnswers(studentId)
        resetSessions(studentId)
        resetTopicProgress(studentId)
        resetStudentAchievements(studentId)
        resetStudentStats(studentId)
    }
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY id ASC")
    fun observeAllAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements ORDER BY id ASC")
    suspend fun getAllAchievements(): List<AchievementEntity>

    @Query("SELECT * FROM student_achievements WHERE studentId = :studentId")
    fun observeStudentAchievements(studentId: Long): Flow<List<StudentAchievementEntity>>

    @Query("SELECT * FROM student_achievements WHERE studentId = :studentId")
    suspend fun getStudentAchievements(studentId: Long): List<StudentAchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockAchievement(studentAchievement: StudentAchievementEntity)

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun countAchievements(): Int
}
