package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.ExerciseType
import com.example.domain.model.RobotMood
import com.example.ui.ActivePracticeState
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.MateKidsTopBar
import com.example.ui.components.RobotAvatarGraphic
import com.example.ui.components.RobotSpeechCard
import com.example.ui.components.VisualSharingDiagram
import com.example.ui.components.topicVisualStyle
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateBlueSoft
import com.example.ui.theme.MateTurquoise
import com.example.ui.theme.MateYellow
import com.example.ui.theme.MateYellowSoft

@Composable
fun PracticeScreen(
    practiceState: ActivePracticeState,
    avatarId: String,
    onSelectOption: (String) -> Unit,
    onUpdateTypedAnswer: (String) -> Unit,
    onToggleStepItem: (String) -> Unit,
    onToggleHint: () -> Unit,
    onCheckAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onFinishAndExit: () -> Unit
) {
    val starsEarned = practiceState.completedStarsEarned

    Scaffold(
        topBar = {
            MateKidsTopBar(
                title = practiceState.title.ifBlank { "Práctica" },
                onBack = onFinishAndExit
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (starsEarned != null) {
            val total = practiceState.records.size
            val correct = practiceState.records.count { it.isCorrect }
            val pct = if (total == 0) 0 else (correct * 100) / total

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        RobotAvatarGraphic(
                            mood = RobotMood.CHEERING,
                            avatarId = avatarId,
                            size = 110.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "¡Sesión completada!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MateBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Respondiste correctamente $correct de $total ejercicios ($pct %).",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MateYellowSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = MateYellow)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "+$starsEarned estrellas por tu esfuerzo",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF7A4B00)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (pct >= 80) {
                                "MateBot dice: ¡Excelente trabajo! Guardamos tu avance y subiremos el reto poco a poco."
                            } else {
                                "MateBot dice: ¡Muy bien por practicar! Seguiremos reforzando este tema juntos."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onFinishAndExit,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MateTurquoise),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("practice_finish_button")
                        ) {
                            Text("Volver", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            return@Scaffold
        }

        val question = practiceState.questions.getOrNull(practiceState.currentIndex)
        if (question == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Preparando ejercicios...", style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }

        val total = practiceState.questions.size
        val progress = (practiceState.currentIndex + 1).toFloat() / total.coerceAtLeast(1)
        val visual = topicVisualStyle(question.topicCode)

        val canCheck = when (question.exerciseType) {
            ExerciseType.NUMERIC_INPUT -> practiceState.typedAnswer.trim().isNotEmpty()
            ExerciseType.ORDER_STEPS -> practiceState.orderedSelection.size == question.options.size
            else -> practiceState.selectedOption.isNotEmpty()
        }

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
                        text = "Ejercicio ${practiceState.currentIndex + 1} de $total",
                        style = MaterialTheme.typography.titleMedium,
                        color = visual.accent
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = visual.softContainer
                    ) {
                        Text(
                            text = "${question.topicCode.shortTitle} • Nivel ${question.difficulty}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = visual.accent,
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
                    color = visual.accent,
                    trackColor = visual.softContainer,
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(14.dp))

                RobotSpeechCard(
                    message = when {
                        practiceState.checked && practiceState.lastAnswerCorrect -> "¡Así se hace! Tu práctica constante da grandes frutos."
                        practiceState.checked -> "¡Buen intento! Lee la explicación para aprender el truco."
                        question.exerciseType == ExerciseType.ORDER_STEPS -> "Toca los pasos en el orden correcto del 1 al 4."
                        else -> "Tómate tu tiempo para pensar la respuesta."
                    },
                    mood = when {
                        practiceState.checked && practiceState.lastAnswerCorrect -> RobotMood.CHEERING
                        practiceState.checked -> RobotMood.ENCOURAGING
                        else -> RobotMood.THINKING
                    },
                    avatarId = avatarId,
                    containerColor = MateBlueSoft
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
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

                        if (question.exerciseType == ExerciseType.VISUAL_SHARING &&
                            question.visualGroups != null &&
                            question.visualTotalItems != null
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            VisualSharingDiagram(
                                groups = question.visualGroups,
                                totalItems = question.visualTotalItems
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        when (question.exerciseType) {
                            ExerciseType.NUMERIC_INPUT -> {
                                OutlinedTextField(
                                    value = practiceState.typedAnswer,
                                    onValueChange = onUpdateTypedAnswer,
                                    enabled = !practiceState.checked,
                                    label = { Text("Escribe tu respuesta numérica") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { if (canCheck && !practiceState.checked) onCheckAnswer() }
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("practice_numeric_input")
                                )
                            }

                            ExerciseType.ORDER_STEPS -> {
                                if (practiceState.orderedSelection.isNotEmpty()) {
                                    Text(
                                        text = "Tu orden seleccionado:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MateBlue
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    practiceState.orderedSelection.forEachIndexed { idx, step ->
                                        Text(
                                            text = "${idx + 1}. $step",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                question.options.forEachIndexed { idx, step ->
                                    val orderPos = practiceState.orderedSelection.indexOf(step)
                                    val isChosen = orderPos >= 0
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !practiceState.checked) { onToggleStepItem(step) }
                                            .border(
                                                1.5.dp,
                                                if (isChosen) MateBlue else MaterialTheme.colorScheme.outline,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .testTag("step_option_$idx"),
                                        color = if (isChosen) MateBlueSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isChosen) "#${orderPos + 1}" else "•",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MateBlue,
                                                modifier = Modifier.width(34.dp)
                                            )
                                            Text(
                                                text = step,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        }
                                    }
                                }
                            }

                            else -> {
                                question.options.forEachIndexed { idx, option ->
                                    val isSelected = practiceState.selectedOption == option
                                    val isCorrectOption = practiceState.checked && option == question.correctAnswer
                                    val isWrongSelected = practiceState.checked && isSelected && option != question.correctAnswer

                                    val bg = when {
                                        isCorrectOption -> Color(0xFFE4F7F4)
                                        isWrongSelected -> Color(0xFFFFECEB)
                                        isSelected -> visual.softContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    }
                                    val borderColor = when {
                                        isCorrectOption -> MateTurquoise
                                        isWrongSelected -> MaterialTheme.colorScheme.error
                                        isSelected -> visual.accent
                                        else -> MaterialTheme.colorScheme.outline
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(enabled = !practiceState.checked) { onSelectOption(option) }
                                            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                                            .testTag("practice_option_$idx"),
                                        color = bg,
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!practiceState.checked) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = onToggleHint) {
                                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = MateYellow)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (practiceState.showHint) "Ocultar pista" else "Ver pista de MateBot")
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
                            .testTag("practice_next_button")
                    ) {
                        Text(
                            text = if (practiceState.currentIndex + 1 >= total) "Terminar y guardar" else "Siguiente ejercicio",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                } else {
                    Button(
                        onClick = onCheckAnswer,
                        enabled = canCheck,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MateBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("practice_check_button")
                    ) {
                        Text("Comprobar", style = MaterialTheme.typography.titleMedium)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
