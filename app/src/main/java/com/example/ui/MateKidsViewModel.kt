package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MateKidsDatabase
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.LessonEntity
import com.example.data.local.entity.StudentAchievementEntity
import com.example.data.local.entity.StudentAnswerEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.StudySessionEntity
import com.example.data.local.entity.StudyWeekEntity
import com.example.data.local.entity.TopicProgressEntity
import com.example.data.preferences.StudyPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.MateKidsRepository
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.AdaptiveRecommendation
import com.example.domain.engine.ExerciseGenerator
import com.example.domain.model.AnswerRecordInput
import com.example.domain.model.DiagnosticSummary
import com.example.domain.model.ExerciseQuestion
import com.example.domain.model.MasteryStatus
import com.example.domain.model.TopicCode
import com.example.domain.model.TopicDashboardItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = true,
    val student: StudentEntity? = null,
    val topicItems: List<TopicDashboardItem> = emptyList(),
    val priorityTopic: TopicCode = TopicCode.TABLES,
    val studyWeeks: List<StudyWeekEntity> = emptyList(),
    val allAchievements: List<AchievementEntity> = emptyList(),
    val unlockedAchievementIds: Set<Long> = emptySet(),
    val sessions: List<StudySessionEntity> = emptyList(),
    val weeklySessions: List<StudySessionEntity> = emptyList(),
    val allAnswers: List<StudentAnswerEntity> = emptyList(),
    val recentMistakes: List<StudentAnswerEntity> = emptyList(),
    val weakFactors: List<Int> = emptyList(),
    val preferences: StudyPreferences = StudyPreferences()
)

data class ActivePracticeState(
    val title: String = "",
    val topicCodeLabel: String = "",
    val sessionType: String = "PRACTICA",
    val questions: List<ExerciseQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String = "",
    val typedAnswer: String = "",
    val orderedSelection: List<String> = emptyList(),
    val showHint: Boolean = false,
    val checked: Boolean = false,
    val lastAnswerCorrect: Boolean = false,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val questionStartMillis: Long = System.currentTimeMillis(),
    val records: List<AnswerRecordInput> = emptyList(),
    val completedStarsEarned: Int? = null,
    val diagnosticSummary: DiagnosticSummary? = null
)

class MateKidsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MateKidsDatabase.getInstance(application)
    private val repository = MateKidsRepository(database)
    private val prefsRepository = UserPreferencesRepository(application)

    private val _isSeedReady = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeedReady.value = true
        }
    }

    private val studentFlow = repository.observePrimaryStudent()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val studentBundleFlow = studentFlow.flatMapLatest { student ->
        if (student == null) {
            flowOf(
                StudentBundle(
                    student = null,
                    progress = emptyList(),
                    sessions = emptyList(),
                    weeklySessions = emptyList(),
                    answers = emptyList(),
                    mistakes = emptyList(),
                    unlocked = emptyList()
                )
            )
        } else {
            combine(
                repository.observeTopicProgress(student.id),
                repository.observeSessions(student.id),
                repository.observeWeeklySessions(student.id),
                repository.observeAllAnswers(student.id),
                repository.observeRecentMistakes(student.id, 15),
                repository.observeStudentAchievements(student.id)
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                StudentBundle(
                    student = student,
                    progress = values[0] as List<TopicProgressEntity>,
                    sessions = values[1] as List<StudySessionEntity>,
                    weeklySessions = values[2] as List<StudySessionEntity>,
                    answers = values[3] as List<StudentAnswerEntity>,
                    mistakes = values[4] as List<StudentAnswerEntity>,
                    unlocked = values[5] as List<StudentAchievementEntity>
                )
            }
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        _isSeedReady,
        studentBundleFlow,
        repository.observeStudyWeeks(),
        repository.observeAllAchievements(),
        prefsRepository.preferences
    ) { ready, bundle, weeks, achievements, prefs ->
        val progressByCode = bundle.progress.associateBy { it.topicCode }
        val dashboardItems = TopicCode.entries.map { code ->
            val p = progressByCode[code.code]
            val total = p?.totalAnswered ?: 0
            val correct = p?.correctAnswered ?: 0
            val score = p?.masteryScore ?: 0
            val status = MasteryStatus.fromScore(score, total)
            TopicDashboardItem(
                code = code,
                title = code.title,
                description = code.subtitle,
                masteryScore = score,
                currentDifficulty = p?.currentDifficulty ?: 1,
                totalAnswered = total,
                correctAnswered = correct,
                status = status,
                needsReinforcement = total > 0 && score < 60
            )
        }
        val priority = AdaptiveEngine.pickPriorityTopic(bundle.progress)
        val weakFactors = AdaptiveEngine.detectWeakFactors(
            bundle.answers.filter { it.topicCode == TopicCode.TABLES.code }.take(30)
        )

        MainUiState(
            isLoading = !ready,
            student = bundle.student,
            topicItems = dashboardItems,
            priorityTopic = priority,
            studyWeeks = weeks,
            allAchievements = achievements,
            unlockedAchievementIds = bundle.unlocked.map { it.achievementId }.toSet(),
            sessions = bundle.sessions,
            weeklySessions = bundle.weeklySessions,
            allAnswers = bundle.answers,
            recentMistakes = bundle.mistakes,
            weakFactors = weakFactors,
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    private val _practiceState = MutableStateFlow(ActivePracticeState())
    val practiceState: StateFlow<ActivePracticeState> = _practiceState

    private val _selectedTopicLessons = MutableStateFlow<List<LessonEntity>>(emptyList())
    val selectedTopicLessons: StateFlow<List<LessonEntity>> = _selectedTopicLessons

    private val _topicRecommendation = MutableStateFlow<AdaptiveRecommendation?>(null)
    val topicRecommendation: StateFlow<AdaptiveRecommendation?> = _topicRecommendation

    fun saveStudentProfile(name: String, avatar: String, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createOrUpdateStudent(name, avatar)
            onSaved()
        }
    }

    fun loadTopicContent(topicCode: TopicCode) {
        viewModelScope.launch {
            repository.observeLessonsByTopic(topicCode.code).collect { lessons ->
                _selectedTopicLessons.value = lessons
            }
        }
        viewModelScope.launch {
            val studentId = uiState.value.student?.id ?: return@launch
            val progress = repository.getTopicProgress(studentId, topicCode.code)
            val recent = repository.getRecentAnswersForTopic(studentId, topicCode.code, 25)
            _topicRecommendation.value = AdaptiveEngine.buildTopicRecommendation(
                topicCode = topicCode,
                progress = progress,
                recentAnswers = recent
            )
        }
    }

    fun startDiagnostic40() {
        val questions = ExerciseGenerator.generateDiagnostic40Questions()
        val now = System.currentTimeMillis()
        _practiceState.value = ActivePracticeState(
            title = "Diagnóstico inicial (40 preguntas)",
            topicCodeLabel = "DIAGNOSTIC",
            sessionType = "DIAGNOSTICO",
            questions = questions,
            startedAtMillis = now,
            questionStartMillis = now
        )
    }

    fun startTopicPractice(topicCode: TopicCode, questionCount: Int = 8, sessionType: String = "PRACTICA") {
        viewModelScope.launch {
            val studentId = uiState.value.student?.id
            val progress = if (studentId != null) repository.getTopicProgress(studentId, topicCode.code) else null
            val recent = if (studentId != null) repository.getRecentAnswersForTopic(studentId, topicCode.code, 20) else emptyList()
            val pool = repository.getExercisesByTopic(topicCode.code)
            val recommendation = AdaptiveEngine.buildTopicRecommendation(topicCode, progress, recent)
            val questions = ExerciseGenerator.generatePracticeSession(
                topicCode = topicCode,
                difficulty = recommendation.targetDifficulty,
                count = questionCount,
                weakFactors = recommendation.weakFactors,
                recentMistakes = recent.filter { !it.isCorrect },
                preloadedPool = pool
            )
            val now = System.currentTimeMillis()
            _practiceState.value = ActivePracticeState(
                title = if (sessionType == "EVALUACION") "Evaluación: ${topicCode.shortTitle}" else "Práctica: ${topicCode.shortTitle}",
                topicCodeLabel = topicCode.code,
                sessionType = sessionType,
                questions = questions,
                startedAtMillis = now,
                questionStartMillis = now
            )
        }
    }

    fun startDailyAdaptiveMix() {
        val items = uiState.value.topicItems
        val diffs = items.associate { it.code to it.currentDifficulty }
        val questions = ExerciseGenerator.generateMixedDailySession(
            difficultiesByTopic = diffs,
            weakFactors = uiState.value.weakFactors,
            count = 10
        )
        val now = System.currentTimeMillis()
        _practiceState.value = ActivePracticeState(
            title = "Reto diario adaptativo",
            topicCodeLabel = "MIXED",
            sessionType = "PRACTICA",
            questions = questions,
            startedAtMillis = now,
            questionStartMillis = now
        )
    }

    fun selectOption(option: String) {
        val current = _practiceState.value
        if (current.checked) return
        _practiceState.value = current.copy(selectedOption = option)
    }

    fun updateTypedAnswer(text: String) {
        val current = _practiceState.value
        if (current.checked) return
        _practiceState.value = current.copy(typedAnswer = text)
    }

    fun toggleStepOrderItem(step: String) {
        val current = _practiceState.value
        if (current.checked) return
        val updated = current.orderedSelection.toMutableList()
        if (updated.contains(step)) {
            updated.remove(step)
        } else {
            updated.add(step)
        }
        _practiceState.value = current.copy(orderedSelection = updated)
    }

    fun toggleHint() {
        _practiceState.value = _practiceState.value.copy(showHint = !_practiceState.value.showHint)
    }

    fun checkCurrentAnswer() {
        val state = _practiceState.value
        val question = state.questions.getOrNull(state.currentIndex) ?: return
        if (state.checked) return

        val given = when (question.exerciseType) {
            com.example.domain.model.ExerciseType.NUMERIC_INPUT -> state.typedAnswer
            com.example.domain.model.ExerciseType.ORDER_STEPS -> state.orderedSelection.joinToString("|")
            else -> state.selectedOption
        }
        if (given.isBlank()) return

        val isCorrect = ExerciseGenerator.validateAnswer(question, given)
        val elapsedSec = ((System.currentTimeMillis() - state.questionStartMillis) / 1000L)
            .toInt()
            .coerceAtLeast(1)

        val record = AnswerRecordInput(
            exerciseId = question.id.takeIf { it > 0 },
            topicCode = question.topicCode,
            questionText = question.question,
            givenAnswer = given,
            correctAnswer = question.correctAnswer,
            isCorrect = isCorrect,
            timeSeconds = elapsedSec,
            difficulty = question.difficulty
        )

        _practiceState.value = state.copy(
            checked = true,
            lastAnswerCorrect = isCorrect,
            records = state.records + record
        )
    }

    fun nextQuestionOrFinish() {
        val state = _practiceState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx < state.questions.size) {
            _practiceState.value = state.copy(
                currentIndex = nextIdx,
                selectedOption = "",
                typedAnswer = "",
                orderedSelection = emptyList(),
                showHint = false,
                checked = false,
                questionStartMillis = System.currentTimeMillis()
            )
            return
        }

        // Guardar toda la sesión en Room
        val studentId = uiState.value.student?.id ?: return
        viewModelScope.launch {
            if (state.sessionType == "DIAGNOSTICO") {
                val summary = repository.saveDiagnosticSession(
                    studentId = studentId,
                    startedAt = state.startedAtMillis,
                    records = state.records
                )
                _practiceState.value = state.copy(
                    diagnosticSummary = summary,
                    completedStarsEarned = summary.starsEarned
                )
            } else {
                val stars = repository.saveCompletedPracticeSession(
                    studentId = studentId,
                    topicCodeLabel = state.topicCodeLabel,
                    sessionType = state.sessionType,
                    startedAt = state.startedAtMillis,
                    records = state.records
                )
                _practiceState.value = state.copy(completedStarsEarned = stars)
            }
        }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch { prefsRepository.setDailyGoalMinutes(minutes) }
    }

    fun setReadingReminderEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setReadingReminderEnabled(enabled) }
    }

    fun setReadingCompletedToday(done: Boolean) {
        viewModelScope.launch { prefsRepository.setReadingCompletedToday(done) }
    }

    fun resetProgress() {
        val studentId = uiState.value.student?.id ?: return
        viewModelScope.launch {
            repository.resetStudentProgress(studentId)
        }
    }

    private data class StudentBundle(
        val student: StudentEntity?,
        val progress: List<TopicProgressEntity>,
        val sessions: List<StudySessionEntity>,
        val weeklySessions: List<StudySessionEntity>,
        val answers: List<StudentAnswerEntity>,
        val mistakes: List<StudentAnswerEntity>,
        val unlocked: List<StudentAchievementEntity>
    )
}
