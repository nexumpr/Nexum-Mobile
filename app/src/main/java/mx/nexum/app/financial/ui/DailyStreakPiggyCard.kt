package mx.nexum.app.financial.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.R
import mx.nexum.app.financial.domain.streak.PiggyStage
import mx.nexum.app.financial.domain.streak.UserStreak

@Composable
fun DailyStreakPiggyCard(
    streak: UserStreak?,
    modifier: Modifier = Modifier
) {
    val value = streak ?: UserStreak.from(0, 0, false, null)
    val accent = value.stage.accentColor()

    SkeuomorphicCard(
        modifier = modifier,
        accentColor = accent
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    PiggyStageArtwork(
                        stage = value.stage,
                        modifier = Modifier.size(80.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RACHA DIARIA",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = accent
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = value.currentStreak.toString(),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp
                            ),
                            color = accent
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (value.currentStreak == 1) "día" else "días",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = value.stage.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value.stage.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            val nextStage = value.stage.next()
            val daysToNext = value.daysToNextStage
            if (nextStage != null && daysToNext != null) {
                LinearProgressIndicator(
                    progress = { value.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.18f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "A $daysToNext ${if (daysToNext == 1) "día" else "días"} de ${nextStage.title}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "¡Nivel máximo alcanzado!",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        value.completedToday -> "¡Completaste tu registro de hoy!"
                        value.currentStreak > 0 -> "Registra hoy para mantenerla"
                        else -> "Empieza hoy tu racha"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Récord: ${value.longestStreak}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun PiggyStageArtwork(
    stage: PiggyStage,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "PiggyFloat")
    val offset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PiggyOffset"
    )
    Image(
        painter = painterResource(id = stage.iconRes()),
        contentDescription = stage.title,
        modifier = modifier.graphicsLayer { translationY = offset },
        contentScale = ContentScale.Fit
    )
}

@DrawableRes
private fun PiggyStage.iconRes(): Int = when (this) {
    PiggyStage.SLEEPING -> R.drawable.piggy_sleeping_custom
    PiggyStage.BABY -> R.drawable.piggy_baby_custom
    PiggyStage.SAVING -> R.drawable.piggy_saving_custom
    PiggyStage.BRONZE -> R.drawable.piggy_bronze_custom
    PiggyStage.GOLD -> R.drawable.piggy_gold_custom
    PiggyStage.DIAMOND -> R.drawable.piggy_diamond_custom
}

private fun PiggyStage.accentColor(): Color = when (this) {
    PiggyStage.SLEEPING -> Color(0xFF94A3B8)
    PiggyStage.BABY -> Color(0xFFF472B6)
    PiggyStage.SAVING -> Color(0xFF34D399)
    PiggyStage.BRONZE -> Color(0xFFB45309)
    PiggyStage.GOLD -> Color(0xFFFBBF24)
    PiggyStage.DIAMOND -> Color(0xFF38BDF8)
}
