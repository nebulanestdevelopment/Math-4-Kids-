package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.DiagnosticSummary
import com.example.domain.model.RobotMood
import com.example.ui.ActivePracticeState
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.MasteryStatusChip
import com.example.ui.components.MateKidsTopBar
import com.example.ui.components.RobotSpeechCard
import com.example.ui.components.TopicProgressBar
import com.example.ui.components.topicVisualStyle
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateBlueSoft
import com.example.ui.theme.MateTurquoise
import com.example.ui.theme.MateYellow
import com.example.ui.theme.MateYellowSoft

@Composable
fun DiagnosticScreen(
    practiceState: ActivePracticeState,
    avatarId: String,
    onSelectOption: (String) -> Unit,
    onToggleHint: () -> Unit,
    onCheckAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onBack: () -> Unit
) {
    val summary = practiceState.diagnosticSummary

    Scaffold(
        topBar = {
            MateKidsTopBar(
                title = if (summary != null) "Resultado del diagnóstico" else "Diagnóstico inicial",
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (summary != null) {
            DiagnosticSummaryView(
                summary = summary,
                avatarId = avatarId,
                onFinish = onBack,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            val question = practiceState.questions.getOrNull(practiceState.currentIndex)
            if (question == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Preparando las 40 preguntas...", style = MaterialTheme.typography.titleMedium)
                }
                return@Scaffold
            }

            val total = practiceState.questions.size
            val progress = (practiceState.currentIndex + 1).toFloat() / total.coerceAtLeast(1)
            val topicStyle = topicVisualStyle(question.topicCode)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pregunta ${practiceState.currentIndex + 1} de $total",
                            style = MaterialTheme.typography.titleMedium,
                            color = MateBlue
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = topicStyle.softContainer
                        ) {
                            Text(
                                text = question.topicCode.shortTitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = topicStyle.accent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MateTurquoise,
                        trackColor = MateBlueSoft,
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    RobotSpeechCard(
                        message = if (practiceState.checked) {
                            if (practiceState.lastAnswerCorrect) "¡Genial! Sigamos con calma." else "¡No pasa nada! Esto nos ayuda a saber qué reforzar."
                        } else {
                            "Lee con tranquilidad. No es un examen de nota, solo una guía para ayudarte mejor."
                        },
                        mood = when {
                            practiceState.checked && practiceState.lastAnswerCorrect -> RobotMood.CHEERING
                            practiceState.checked -> RobotMood.ENCOURAGING
                            else -> RobotMood.HAPPY
                        },
                        avatarId = avatarId,
                        containerColor = MateBlueSoft
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            question.options.forEachIndexed { idx, option ->
                                val isSelected = practiceState.selectedOption == option
                                val isCorrectOption = practiceState.checked && option == question.correctAnswer
                                val isWrongSelected = practiceState.checked && isSelected && option != question.correctAnswer

                                val bg = when {
                                    isCorrectOption -> Color(0xFFE4F7F4)
                                    isWrongSelected -> Color(0xFFFFECEB)
                                    isSelected -> MateBlueSoft
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                }
                                val borderColor = when {
                                    isCorrectOption -> MateTurquoise
                                    isWrongSelected -> MaterialTheme.colorScheme.error
                                    isSelected -> MateBlue
                                    else -> MaterialTheme.colorScheme.outline
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(enabled = !practiceState.checked) { onSelectOption(option) }
                                        .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                                        .testTag("diagnostic_option_$idx"),
                                    color = bg,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                    )
                                }
                            }

                            if (!practiceState.checked) {
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(onClick = onToggleHint) {
                                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = MateYellow)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (practiceState.showHint) "Ocultar pista" else "Pedir una pista a MateBot"
                                    )
                                }
                                if (practiceState.showHint) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MateYellowSoft,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = question.hint,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (practiceState.checked) {
                        FeedbackBanner(
                            isCorrect = practiceState.lastAnswerCorrect,
                            explanation = question.explanation,
                            hint = question.hint
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onNextQuestion,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MateTurquoise),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("diagnostic_next_button")
                        ) {
                            Text(
                                text = if (practiceState.currentIndex + 1 >= total) "Ver mi resultado" else "Siguiente pregunta",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    } else {
                        Button(
                            onClick = onCheckAnswer,
                            enabled = practiceState.selectedOption.isNotBlank(),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MateBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("diagnostic_check_button")
                        ) {
                            Text(
                                text = "Comprobar respuesta",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun DiagnosticSummaryView(
    summary: DiagnosticSummary,
    avatarId: String,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                RobotSpeechCard(
                    message = "¡Felicidades por terminar las ${summary.totalQuestions} preguntas! Ganaste ${summary.starsEarned} estrellas por tu gran esfuerzo.",
                    title = "¡Diagnóstico completado!",
                    mood = RobotMood.CHEERING,
                    avatarId = avatarId,
                    containerColor = MateYellowSoft
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = MateYellow,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Resultado general: ${summary.totalCorrect} de ${summary.totalQuestions} (${summary.overallPercentage}%)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "MateBot ajustó automáticamente tu nivel inicial en cada módulo.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        items(summary.areaResults) { area ->
            val style = topicVisualStyle(area.topicCode)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = area.topicCode.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        MasteryStatusChip(status = area.status, totalAnswered = area.total)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TopicProgressBar(
                        progressPercent = area.percentage,
                        accentColor = style.accent,
                        trackColor = style.softContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${area.correct}/${area.total} aciertos (${area.percentage}%) • Nivel inicial recomendado: ${area.recommendedDifficulty}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onFinish,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("diagnostic_done_button")
            ) {
                Text("Ir a mi panel principal", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
