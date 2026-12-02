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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.RobotMood
import com.example.domain.model.TopicCode
import com.example.domain.model.TopicDashboardItem
import com.example.ui.MainUiState
import com.example.ui.components.MasteryStatusChip
import com.example.ui.components.RobotSpeechCard
import com.example.ui.components.StarCounterPill
import com.example.ui.components.StreakCounterPill
import com.example.ui.components.TopicProgressBar
import com.example.ui.components.topicVisualStyle
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateBlueSoft
import com.example.ui.theme.MateTurquoise
import com.example.ui.theme.MateTurquoiseSoft
import com.example.ui.theme.MateVioletSoft
import com.example.ui.theme.MateYellowSoft

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onOpenTopic: (TopicCode) -> Unit,
    onStartDiagnostic: () -> Unit,
    onStartDailyMix: () -> Unit,
    onOpenParentSection: () -> Unit,
    onEditProfile: () -> Unit,
    onToggleReadingToday: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val student = uiState.student
    val studentName = student?.name ?: "Campeón"
    val avatarId = student?.avatar ?: "robot_azul"
    val diagnosticDone = student?.diagnosticCompleted == true

    val robotMessage = when {
        !diagnosticDone -> "¡Hola, $studentName! Hagamos primero el diagnóstico de 40 preguntas para conocer qué temas ya dominas."
        uiState.topicItems.any { it.needsReinforcement } -> {
            val weak = uiState.topicItems.first { it.needsReinforcement }
            "¡Hola, $studentName! Hoy te recomiendo reforzar ${weak.title.lowercase()}. ¡Paso a paso lo lograrás!"
        }
        else -> "¡Qué alegría verte, $studentName! Puedes practicar ${uiState.priorityTopic.title.lowercase()} o hacer tu reto diario."
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 620.dp)) {
                // Header row with greeting, stars, streak, and parent button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "¡Hola, $studentName!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            IconButton(
                                onClick = onEditProfile,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Cambiar nombre o robot",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "4° grado • Plan de aprendizaje adaptativo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StarCounterPill(stars = student?.stars ?: 0)
                        StreakCounterPill(streakDays = student?.streakDays ?: 1)
                        IconButton(
                            onClick = onOpenParentSection,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("parent_section_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = stringResource(R.string.cd_parent_section),
                                tint = MateBlue
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // MateBot Greeting & Guidance
                RobotSpeechCard(
                    message = robotMessage,
                    title = "MateBot te acompaña",
                    mood = if (diagnosticDone) RobotMood.HAPPY else RobotMood.EXPLAINING,
                    avatarId = avatarId,
                    containerColor = MateBlueSoft
                )
            }
        }

        // Diagnostic & Daily Mix action cards
        item {
            Column(
                modifier = Modifier.widthIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (diagnosticDone) MateTurquoiseSoft else MateYellowSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (diagnosticDone) Icons.Filled.CheckCircle else Icons.Filled.Explore,
                                contentDescription = null,
                                tint = if (diagnosticDone) MateTurquoise else Color(0xFFD98200),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (diagnosticDone) "Diagnóstico inicial completado" else "Diagnóstico inicial (40 preguntas)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (diagnosticDone) {
                                    "Ya tenemos tu nivel en las 5 áreas. Puedes repetirlo cuando quieras."
                                } else {
                                    "10 tablas, 10 multiplicaciones, 10 divisiones, 5 dinero y 5 medidas."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (diagnosticDone) {
                            OutlinedButton(
                                onClick = onStartDiagnostic,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("diagnostic_button")
                            ) {
                                Text("Repetir")
                            }
                        } else {
                            Button(
                                onClick = onStartDiagnostic,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MateBlue),
                                modifier = Modifier.testTag("diagnostic_button")
                            ) {
                                Text("Iniciar")
                            }
                        }
                    }
                }

                // Daily Adaptive Challenge
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MateVioletSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Práctica diaria adaptativa",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "10 ejercicios variados ajustados a tu nivel actual.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onStartDailyMix,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            modifier = Modifier.testTag("daily_mix_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Practicar")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tus 5 módulos de aprendizaje",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        items(uiState.topicItems, key = { it.code.code }) { item ->
            TopicModuleCard(
                item = item,
                isPriority = item.code == uiState.priorityTopic,
                onClick = { onOpenTopic(item.code) },
                modifier = Modifier.widthIn(max = 620.dp)
            )
        }

        // Complementary school recommendation: 15 minutes daily reading
        if (uiState.preferences.readingReminderEnabled) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "Lectura diaria",
                            tint = MateTurquoise,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Consejo escolar: 15 min de lectura hoy",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Comenta lo leído en familia y cuida tu alimentación saludable.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Checkbox(
                            checked = uiState.preferences.readingCompletedToday,
                            onCheckedChange = onToggleReadingToday,
                            colors = CheckboxDefaults.colors(checkedColor = MateTurquoise),
                            modifier = Modifier.testTag("reading_reminder_checkbox")
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun TopicModuleCard(
    item: TopicDashboardItem,
    isPriority: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = topicVisualStyle(item.code)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (isPriority) 1.8.dp else 1.dp,
                color = if (isPriority) visual.accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("topic_card_${item.code.code}"),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(visual.softContainer, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isPriority) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = visual.softContainer
                            ) {
                                Text(
                                    text = "Sugerido",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = visual.accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            TopicProgressBar(
                progressPercent = item.masteryScore,
                accentColor = visual.accent,
                trackColor = visual.softContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MasteryStatusChip(status = item.status, totalAnswered = item.totalAnswered)
                Text(
                    text = if (item.totalAnswered == 0) {
                        "Nivel 1 • Toca para empezar"
                    } else {
                        "${item.masteryScore}% • Nivel ${item.currentDifficulty} (${item.correctAnswered}/${item.totalAnswered})"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
