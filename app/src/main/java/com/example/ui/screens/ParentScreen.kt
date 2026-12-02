package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.MasteryStatus
import com.example.ui.MainUiState
import com.example.ui.components.MateKidsTopBar
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateBlueSoft
import com.example.ui.theme.MateCoral
import com.example.ui.theme.MateCoralSoft
import com.example.ui.theme.MateTurquoiseSoft
import kotlin.math.roundToInt

@Composable
fun ParentScreen(
    uiState: MainUiState,
    onSetDailyGoal: (Int) -> Unit,
    onSetReadingReminder: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    // Barrera sencilla de acceso adulto
    val factorA = remember { 14 }
    val factorB = remember { 6 }
    val expectedGate = (factorA * factorB).toString()

    var unlocked by remember { mutableStateOf(false) }
    var gateInput by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val totalSeconds = uiState.allAnswers.sumOf { it.timeSeconds }
    val weeklySeconds = uiState.weeklySessions.sumOf { session ->
        val end = session.completedAt ?: session.startedAt
        ((end - session.startedAt) / 1000L).toInt().coerceIn(0, 3600)
    }
    val weeklyMinutes = (weeklySeconds / 60).coerceAtLeast(if (uiState.weeklySessions.isNotEmpty()) 1 else 0)
    val totalMinutes = (totalSeconds / 60).coerceAtLeast(if (uiState.allAnswers.isNotEmpty()) 1 else 0)

    val difficultiesDetected = uiState.topicItems.filter {
        it.totalAnswered > 0 && (it.status == MasteryStatus.NEEDS_REINFORCEMENT || it.status == MasteryStatus.IN_PROGRESS)
    }
    val masteredTopics = uiState.topicItems.filter {
        it.totalAnswered > 0 && (it.status == MasteryStatus.GOOD_MASTERY || it.status == MasteryStatus.PROVISIONAL_MASTERY)
    }

    Scaffold(
        topBar = {
            MateKidsTopBar(
                title = "Sección para padres",
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (!unlocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MateBlue,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "Acceso para adultos",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Para proteger el historial y la configuración, resuelve esta operación: ¿cuánto es $factorA × $factorB?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = gateInput,
                            onValueChange = {
                                gateInput = it
                                gateError = false
                            },
                            label = { Text("Respuesta") },
                            singleLine = true,
                            isError = gateError,
                            supportingText = if (gateError) {
                                { Text("Respuesta incorrecta, intenta de nuevo (14 × 6)") }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_gate_input")
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                if (gateInput.trim() == expectedGate) {
                                    unlocked = true
                                } else {
                                    gateError = true
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MateBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("parent_unlock_button")
                        ) {
                            Icon(Icons.Filled.LockOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Entrar a reportes")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MateBlueSoft,
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = MateBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Resumen de estudio de ${uiState.student?.name ?: "Estudiante"}",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Text("• Tiempo total acumulado: $totalMinutes minutos", style = MaterialTheme.typography.bodyLarge)
                            Text("• Tiempo en los últimos 7 días: $weeklyMinutes minutos (${uiState.weeklySessions.size} sesiones)", style = MaterialTheme.typography.bodyLarge)
                            Text("• Racha actual: ${uiState.student?.streakDays ?: 1} día(s)", style = MaterialTheme.typography.bodyLarge)
                            Text("• Diagnóstico inicial: ${if (uiState.student?.diagnosticCompleted == true) "Completado" else "Pendiente"}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Analytics, contentDescription = null, tint = MateBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Análisis pedagógico y recomendaciones",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = if (masteredTopics.isEmpty()) {
                                    "Temas dominados: aún sin datos suficientes (se requieren prácticas continuas)."
                                } else {
                                    "Temas dominados: ${masteredTopics.joinToString { "${it.title} (${it.masteryScore}%)" }}."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = if (difficultiesDetected.isEmpty()) {
                                    "Dificultades detectadas: sin rezagos marcados en las sesiones completadas."
                                } else {
                                    "Temas para acompañar: ${difficultiesDetected.joinToString { "${it.title} (${it.masteryScore}%)" }}."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (uiState.weakFactors.isNotEmpty()) {
                                Text(
                                    text = "Tablas con más errores recientes: tabla del ${uiState.weakFactors.joinToString(", ")}. Se recomienda practicar tarjetas visuales de estas tablas.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MateCoral
                                )
                            }
                            Text(
                                text = "Sugerencia: mantener sesiones breves de ${uiState.preferences.dailyGoalMinutes} minutos sin presionar la velocidad, priorizando la comprensión.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (uiState.recentMistakes.isNotEmpty()) {
                    item {
                        Text(
                            text = "Últimos ejercicios por reforzar",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .widthIn(max = 620.dp)
                                .fillMaxWidth()
                        )
                    }
                    items(uiState.recentMistakes.take(5), key = { it.id }) { mistake ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MateCoralSoft,
                            modifier = Modifier
                                .widthIn(max = 620.dp)
                                .fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(mistake.questionText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Respondió: ${mistake.givenAnswer} • Correcta: ${mistake.correctAnswer}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // Preferencias locales
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = MateBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Preferencias de estudio", style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Meta diaria: ${uiState.preferences.dailyGoalMinutes} minutos")
                            Slider(
                                value = uiState.preferences.dailyGoalMinutes.toFloat(),
                                onValueChange = { onSetDailyGoal(it.roundToInt()) },
                                valueRange = 15f..60f,
                                steps = 8
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Recordatorio de 15 min de lectura",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = uiState.preferences.readingReminderEnabled,
                                    onCheckedChange = onSetReadingReminder
                                )
                            }
                        }
                    }
                }

                // Reiniciar progreso protegido
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MateTurquoiseSoft.copy(alpha = 0.4f),
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.PrivacyTip,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Privacidad familiar y uso sin conexión",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "MateKids 4° no recopila ni transmite datos personales, no incluye anuncios ni compras y funciona 100 % en este dispositivo.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { showResetConfirm = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reset_progress_button")
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = MateCoral)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reiniciar progreso del estudiante", color = MateCoral)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("¿Reiniciar progreso?") },
            text = { Text("Se borrarán las respuestas, estrellas y niveles para comenzar desde cero, manteniendo el nombre del estudiante.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    }
                ) {
                    Text("Sí, reiniciar", color = MateCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
