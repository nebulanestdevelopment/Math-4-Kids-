package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.MasteryStatus
import com.example.ui.MainUiState
import com.example.ui.components.MasteryStatusChip
import com.example.ui.components.TopicProgressBar
import com.example.ui.components.topicVisualStyle
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateBlueSoft
import com.example.ui.theme.MateTurquoise
import com.example.ui.theme.MateTurquoiseSoft
import com.example.ui.theme.MateVioletSoft
import com.example.ui.theme.MateYellow
import com.example.ui.theme.MateYellowSoft

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    modifier: Modifier = Modifier
) {
    val totalAnswered = uiState.topicItems.sumOf { it.totalAnswered }
    val totalCorrect = uiState.topicItems.sumOf { it.correctAnswered }
    val accuracy = if (totalAnswered == 0) 0 else (totalCorrect * 100) / totalAnswered
    val totalSeconds = uiState.allAnswers.sumOf { it.timeSeconds }
    val minutesPracticed = (totalSeconds / 60).coerceAtLeast(if (totalAnswered > 0) 1 else 0)

    val reinforcementTopics = uiState.topicItems.filter { it.status == MasteryStatus.NEEDS_REINFORCEMENT && it.totalAnswered > 0 }
    val masteredTopics = uiState.topicItems.filter {
        it.totalAnswered > 0 && (it.status == MasteryStatus.GOOD_MASTERY || it.status == MasteryStatus.PROVISIONAL_MASTERY)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 620.dp)) {
                Text(
                    text = "Tu progreso",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Cada ejercicio cuenta para aprender mejor.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Summary KPI Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricCard(
                        label = "Ejercicios",
                        value = "$totalAnswered",
                        icon = Icons.Filled.TaskAlt,
                        bg = MateBlueSoft,
                        accent = MateBlue,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        label = "Aciertos",
                        value = "$accuracy%",
                        icon = Icons.Filled.Verified,
                        bg = MateTurquoiseSoft,
                        accent = MateTurquoise,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        label = "Tiempo",
                        value = "$minutesPracticed min",
                        icon = Icons.Filled.Schedule,
                        bg = MateYellowSoft,
                        accent = Color(0xFFB36B00),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Mastery Bar Chart (Native Compose Canvas)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Dominio por tema (%)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (totalAnswered == 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = MateBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Completa el diagnóstico o una práctica para ver tu gráfica.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        val barItems = uiState.topicItems.map {
                            Triple(it.code.shortTitle, it.masteryScore, topicVisualStyle(it.code).accent)
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        ) {
                            val barCount = barItems.size.coerceAtLeast(1)
                            val slotW = size.width / barCount
                            val barW = slotW * 0.48f
                            val maxH = size.height - 16.dp.toPx()

                            barItems.forEachIndexed { idx, (_, score, color) ->
                                val x = idx * slotW + (slotW - barW) / 2f
                                // Background track
                                drawRoundRect(
                                    color = color.copy(alpha = 0.14f),
                                    topLeft = Offset(x, 8.dp.toPx()),
                                    size = Size(barW, maxH),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                val fillH = (maxH * (score.coerceIn(0, 100) / 100f)).coerceAtLeast(8.dp.toPx())
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(x, 8.dp.toPx() + (maxH - fillH)),
                                    size = Size(barW, fillH),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            uiState.topicItems.forEach { item ->
                                Text(
                                    text = "${item.code.shortTitle}\n${item.masteryScore}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reinforcement vs Mastered highlight
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MateVioletSoft,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Resumen de fortalezas y refuerzos",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (masteredTopics.isEmpty()) {
                            "Temas con dominio demostrado: aún en construcción."
                        } else {
                            "Temas con buen dominio: ${masteredTopics.joinToString { it.title }}."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (reinforcementTopics.isEmpty()) {
                            "Temas que requieren refuerzo: ninguno por ahora."
                        } else {
                            "Temas para reforzar con calma: ${reinforcementTopics.joinToString { it.title }}."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Text(
                text = "Detalle por módulo",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            )
        }

        items(uiState.topicItems, key = { it.code.code }) { item ->
            val style = topicVisualStyle(item.code)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = null,
                                tint = style.accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                        }
                        MasteryStatusChip(item.status, item.totalAnswered)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TopicProgressBar(item.masteryScore, style.accent, style.softContainer)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Respondidos: ${item.totalAnswered} • Correctas: ${item.correctAnswered} • Porcentaje: ${item.masteryScore}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Text(
                text = "Logros y medallas (${uiState.unlockedAchievementIds.size}/${uiState.allAchievements.size})",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            )
        }

        items(uiState.allAchievements, key = { it.id }) { achievement ->
            val unlocked = uiState.unlockedAchievementIds.contains(achievement.id)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (unlocked) MateYellowSoft else Color.White,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (unlocked) MateYellow else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val achievementIcon = when (achievement.iconName) {
                        "rocket" -> Icons.Filled.RocketLaunch
                        "explore" -> Icons.Filled.Explore
                        "grid" -> Icons.Filled.GridOn
                        "multiply" -> Icons.Filled.Calculate
                        "divide" -> Icons.Filled.PieChart
                        "money" -> Icons.Filled.AttachMoney
                        "measure" -> Icons.Filled.Straighten
                        "star" -> Icons.Filled.Star
                        else -> Icons.Filled.EmojiEvents
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                if (unlocked) Color.White else MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (unlocked) achievementIcon else Icons.Filled.Lock,
                            contentDescription = if (unlocked) "Logro desbloqueado" else "Logro por desbloquear",
                            tint = if (unlocked) MateYellow else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = achievement.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = achievement.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (unlocked) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = MateYellow)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
