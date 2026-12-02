package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.MasteryStatus
import com.example.domain.model.TopicCode
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateBlueSoft
import com.example.ui.theme.MateCoral
import com.example.ui.theme.MateCoralSoft
import com.example.ui.theme.MateTurquoise
import com.example.ui.theme.MateTurquoiseSoft
import com.example.ui.theme.MateViolet
import com.example.ui.theme.MateVioletSoft
import com.example.ui.theme.MateYellow
import com.example.ui.theme.MateYellowSoft

data class TopicVisualStyle(
    val accent: Color,
    val softContainer: Color,
    val icon: ImageVector
)

fun topicVisualStyle(topicCode: TopicCode): TopicVisualStyle {
    return when (topicCode) {
        TopicCode.TABLES -> TopicVisualStyle(MateBlue, MateBlueSoft, Icons.Filled.GridOn)
        TopicCode.MULTIPLICATION -> TopicVisualStyle(MateTurquoise, MateTurquoiseSoft, Icons.Filled.Calculate)
        TopicCode.DIVISION -> TopicVisualStyle(MateViolet, MateVioletSoft, Icons.Filled.PieChart)
        TopicCode.MONEY -> TopicVisualStyle(MateYellow, MateYellowSoft, Icons.Filled.AttachMoney)
        TopicCode.MEASURES -> TopicVisualStyle(MateCoral, MateCoralSoft, Icons.Filled.Straighten)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateKidsTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun StarCounterPill(stars: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MateYellowSoft,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = stringResource(R.string.cd_stars_icon),
                tint = MateYellow,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$stars",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF7A4B00)
            )
        }
    }
}

@Composable
fun StreakCounterPill(streakDays: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MateTurquoiseSoft
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = "Racha de días",
                tint = MateTurquoise,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$streakDays d",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF0E685D)
            )
        }
    }
}

@Composable
fun MasteryStatusChip(status: MasteryStatus, totalAnswered: Int) {
    val (bg, fg, label) = when {
        totalAnswered == 0 -> Triple(MateBlueSoft, MateBlue, "Por iniciar")
        status == MasteryStatus.NEEDS_REINFORCEMENT -> Triple(MateCoralSoft, Color(0xFFB33E37), status.label)
        status == MasteryStatus.IN_PROGRESS -> Triple(MateYellowSoft, Color(0xFF8C5A00), status.label)
        status == MasteryStatus.GOOD_MASTERY -> Triple(MateTurquoiseSoft, Color(0xFF137D70), status.label)
        else -> Triple(MateVioletSoft, Color(0xFF533D99), status.label)
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TopicProgressBar(
    progressPercent: Int,
    accentColor: Color,
    trackColor: Color
) {
    LinearProgressIndicator(
        progress = { (progressPercent.coerceIn(0, 100)) / 100f },
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50)),
        color = accentColor,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualSharingDiagram(
    groups: Int,
    totalItems: Int,
    modifier: Modifier = Modifier
) {
    val perGroup = if (groups > 0) totalItems / groups else 0
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MateVioletSoft
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Ayuda visual: $totalItems estrellitas en $groups grupos iguales",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF533D99)
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(groups.coerceAtMost(6)) { groupIdx ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        modifier = Modifier.border(1.dp, MateViolet.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Grupo ${groupIdx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(perGroup.coerceAtMost(9)) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = MateYellow,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeedbackBanner(
    isCorrect: Boolean,
    explanation: String,
    hint: String
) {
    val bg = if (isCorrect) MateTurquoiseSoft else MateCoralSoft
    val accent = if (isCorrect) Color(0xFF137D70) else Color(0xFF9C3630)
    val title = if (isCorrect) "¡Muy bien! ¡Respuesta correcta!" else "¡Buen intento! Veamos cómo resolverlo:"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                    contentDescription = if (isCorrect) "Correcto" else "Por mejorar",
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!isCorrect && hint.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Pista de MateBot: $hint",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
            }
        }
    }
}
