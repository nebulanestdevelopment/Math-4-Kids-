package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.AchievementDao
import com.example.data.local.dao.CurriculumDao
import com.example.data.local.dao.ProgressDao
import com.example.data.local.dao.StudentDao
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

@Database(
    entities = [
        StudentEntity::class,
        StudyPlanEntity::class,
        StudyWeekEntity::class,
        TopicEntity::class,
        LessonEntity::class,
        ExerciseEntity::class,
        StudySessionEntity::class,
        StudentAnswerEntity::class,
        TopicProgressEntity::class,
        AchievementEntity::class,
        StudentAchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MateKidsDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun curriculumDao(): CurriculumDao
    abstract fun progressDao(): ProgressDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile
        private var INSTANCE: MateKidsDatabase? = null

        fun getInstance(context: Context): MateKidsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MateKidsDatabase::class.java,
                    "matekids4_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
