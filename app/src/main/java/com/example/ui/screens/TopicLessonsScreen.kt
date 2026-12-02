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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.data.local.entity.LessonEntity
import com.example.domain.engine.AdaptiveRecommendation
import com.example.domain.model.RobotMood
import com.example.domain.model.TopicCode
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.MateKidsTopBar
import com.example.ui.components.RobotSpeechCard
import com.example.ui.components.topicVisualStyle
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateTurquoise
import com.example.ui.theme.MateTurquoiseSoft
import com.example.ui.theme.MateYellowSoft

@Composable
fun TopicLessonsScreen(
    topicCode: TopicCode,
    lessons: List<LessonEntity>,
    recommendation: AdaptiveRecommendation?,
    avatarId: String,
    onStartPractice: (questionCount: Int) -> Unit,
    onStartEvaluation: () -> Unit,
    onBack: () -> Unit
) {
    val visual = topicVisualStyle(topicCode)
    var expandedLessonId by remember(lessons) { mutableStateOf(lessons.firstOrNull()?.id) }
    val guidedSelections = remember { mutableStateMapOf<Long, String>() }
    val guidedChecked = remember { mutableStateMapOf<Long, Boolean>() }

    Scaffold(
        topBar = {
            MateKidsTopBar(
                title = topicCode.title,
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 620.dp)) {
                    RobotSpeechCard(
                        message = recommendation?.robotAdvice
                            ?: "Revisa la explicación y el ejemplo resuelto antes de comenzar tu práctica.",
                        title = "MateBot • Nivel ${recommendation?.targetDifficulty ?: 1}",
                        mood = if (recommendation?.shouldReviewExplanationFirst == true) RobotMood.EXPLAINING else RobotMood.HAPPY,
                        avatarId = avatarId,
                        containerColor = visual.softContainer
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onStartPractice(8) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = visual.accent),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("start_topic_practice_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Practicar (8)", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onStartEvaluation,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("start_topic_eval_button")
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (topicCode == TopicCode.TABLES) "Evaluar (20)" else "Evaluar (15)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Lecciones paso a paso",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                )
            }

            itemsIndexed(lessons, key = { _, l -> l.id }) { index, lesson ->
                val isExpanded = expandedLessonId == lesson.id
                val options = remember(lesson.guidedOptionsJson) {
                    SeedData.jsonToOptions(lesson.guidedOptionsJson)
                }
                val selected = guidedSelections[lesson.id].orEmpty()
                val isChecked = guidedChecked[lesson.id] == true
                val isCorrect = selected == lesson.guidedAnswer

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    expandedLessonId = if (isExpanded) null else lesson.id
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(visual.softContainer, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = null,
                                    tint = visual.accent
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lección ${index + 1} • Nivel ${lesson.difficulty}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = visual.accent
                                )
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (isExpanded) "Contraer" else "Expandir"
                            )
                        }

                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(12.dp))

                            // 1. Explicación breve
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MateBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "1. Explicación",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MateBlue
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lesson.explanation,
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 2. Ejemplo resuelto
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MateYellowSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            tint = Color(0xFF8C5A00),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "2. Ejemplo resuelto",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFF8C5A00)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = lesson.workedExample,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 3. Ejercicio guiado
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.TouchApp,
                                    contentDescription = null,
                                    tint = MateTurquoise,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "3. Ejercicio guiado",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MateTurquoise
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lesson.guidedQuestion,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                options.forEach { opt ->
                                    val chosen = selected == opt
                                    val optBg = when {
                                        isChecked && opt == lesson.guidedAnswer -> MateTurquoiseSoft
                                        chosen -> visual.softContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !isChecked) {
                                                guidedSelections[lesson.id] = opt
                                            }
                                            .border(
                                                width = if (chosen) 1.8.dp else 1.dp,
                                                color = if (chosen) visual.accent else MaterialTheme.colorScheme.outline,
                                                shape = RoundedCornerShape(14.dp)
                                            ),
                                        color = optBg,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (!isChecked) {
                                Button(
                                    onClick = { guidedChecked[lesson.id] = true },
                                    enabled = selected.isNotEmpty(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MateBlue),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Comprobar ejercicio guiado")
                                }
                            } else {
                                FeedbackBanner(
                                    isCorrect = isCorrect,
                                    explanation = if (isCorrect) {
                                        lesson.summary
                                    } else {
                                        "La respuesta correcta es ${lesson.guidedAnswer}. ${lesson.summary}"
                                    },
                                    hint = lesson.guidedHint
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // 6. Resumen de lo aprendido
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MateTurquoiseSoft.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MateTurquoise,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Resumen: ${lesson.summary}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
