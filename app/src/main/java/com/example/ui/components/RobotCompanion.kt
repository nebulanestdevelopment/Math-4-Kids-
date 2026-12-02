package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.RobotMood
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateBlueSoft
import com.example.ui.theme.MateCoral
import com.example.ui.theme.MateTurquoise
import com.example.ui.theme.MateViolet
import com.example.ui.theme.MateYellow

enum class RobotAvatarStyle(
    val id: String,
    val label: String,
    val primaryBody: Color,
    val accentColor: Color
) {
    AZUL("robot_azul", "MateBot Azul", MateBlue, MateYellow),
    TURQUESA("robot_turquesa", "MateBot Menta", MateTurquoise, MateYellow),
    VIOLETA("robot_violeta", "MateBot Violeta", MateViolet, MateTurquoise),
    DORADO("robot_dorado", "MateBot Sol", MateYellow, MateBlue);

    companion object {
        fun fromId(id: String): RobotAvatarStyle =
            entries.firstOrNull { it.id == id } ?: AZUL
    }
}

@Composable
fun RobotAvatarGraphic(
    mood: RobotMood = RobotMood.HAPPY,
    avatarId: String = "robot_azul",
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val style = RobotAvatarStyle.fromId(avatarId)
    val bounceScale by animateFloatAsState(
        targetValue = if (mood == RobotMood.CHEERING) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "robotBounce"
    )
    val cd = stringResource(R.string.cd_robot_avatar)

    Canvas(
        modifier = modifier
            .size(size)
            .scale(bounceScale)
            .semantics { contentDescription = cd }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Soft ambient halo behind robot
        drawCircle(
            color = style.primaryBody.copy(alpha = 0.14f),
            radius = w * 0.46f,
            center = Offset(w * 0.5f, h * 0.54f)
        )

        // Antenna stem
        drawLine(
            color = style.primaryBody,
            start = Offset(w * 0.5f, h * 0.24f),
            end = Offset(w * 0.5f, h * 0.11f),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )

        // Antenna bulb
        val bulbColor = when (mood) {
            RobotMood.CHEERING -> MateYellow
            RobotMood.THINKING, RobotMood.ENCOURAGING -> MateCoral
            else -> style.accentColor
        }
        drawCircle(
            color = bulbColor,
            radius = w * 0.075f,
            center = Offset(w * 0.5f, h * 0.095f)
        )

        // Ear headphones
        drawRoundRect(
            color = style.accentColor,
            topLeft = Offset(w * 0.09f, h * 0.41f),
            size = Size(w * 0.10f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            color = style.accentColor,
            topLeft = Offset(w * 0.81f, h * 0.41f),
            size = Size(w * 0.10f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        // Main rounded head
        drawRoundRect(
            color = style.primaryBody,
            topLeft = Offset(w * 0.17f, h * 0.23f),
            size = Size(w * 0.66f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )

        // Visor screen
        drawRoundRect(
            color = Color(0xFF1E324A),
            topLeft = Offset(w * 0.23f, h * 0.32f),
            size = Size(w * 0.54f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )

        // Eyes by mood
        val eyeColor = Color(0xFF68E8D8)
        when (mood) {
            RobotMood.CHEERING -> {
                // Happy ^ ^ eyes
                val leftArc = Path().apply {
                    moveTo(w * 0.32f, h * 0.47f)
                    quadraticTo(w * 0.38f, h * 0.39f, w * 0.44f, h * 0.47f)
                }
                val rightArc = Path().apply {
                    moveTo(w * 0.56f, h * 0.47f)
                    quadraticTo(w * 0.62f, h * 0.39f, w * 0.68f, h * 0.47f)
                }
                drawPath(leftArc, eyeColor, style = Stroke(width = w * 0.045f, cap = StrokeCap.Round))
                drawPath(rightArc, eyeColor, style = Stroke(width = w * 0.045f, cap = StrokeCap.Round))
            }
            RobotMood.THINKING -> {
                drawCircle(eyeColor, radius = w * 0.055f, center = Offset(w * 0.38f, h * 0.45f))
                drawRoundRect(
                    color = eyeColor,
                    topLeft = Offset(w * 0.56f, h * 0.43f),
                    size = Size(w * 0.12f, h * 0.04f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )
            }
            else -> {
                drawCircle(eyeColor, radius = w * 0.058f, center = Offset(w * 0.38f, h * 0.45f))
                drawCircle(eyeColor, radius = w * 0.058f, center = Offset(w * 0.62f, h * 0.45f))
                // Eye sparkle
                drawCircle(Color.White, radius = w * 0.018f, center = Offset(w * 0.40f, h * 0.43f))
                drawCircle(Color.White, radius = w * 0.018f, center = Offset(w * 0.64f, h * 0.43f))
            }
        }

        // Friendly mouth
        val mouthPath = Path().apply {
            when (mood) {
                RobotMood.THINKING -> {
                    moveTo(w * 0.43f, h * 0.57f)
                    lineTo(w * 0.57f, h * 0.57f)
                }
                else -> {
                    moveTo(w * 0.40f, h * 0.55f)
                    quadraticTo(w * 0.50f, h * 0.63f, w * 0.60f, h * 0.55f)
                }
            }
        }
        drawPath(
            path = mouthPath,
            color = MateYellow,
            style = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
        )

        // Shoulders / body base
        drawRoundRect(
            color = style.primaryBody.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.30f, h * 0.79f),
            size = Size(w * 0.40f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
    }
}

@Composable
fun RobotSpeechCard(
    message: String,
    title: String = "MateBot te dice:",
    mood: RobotMood = RobotMood.HAPPY,
    avatarId: String = "robot_azul",
    containerColor: Color = MateBlueSoft,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
                    .padding(6.dp)
            ) {
                RobotAvatarGraphic(
                    mood = mood,
                    avatarId = avatarId,
                    size = 64.dp
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
