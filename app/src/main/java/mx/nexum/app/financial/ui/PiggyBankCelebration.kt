package mx.nexum.app.financial.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun PiggyBankCelebration(
    celebrationKey: Int,
    modifier: Modifier = Modifier,
    message: String = "¡Aportación confirmada!",
    contentDescription: String = "Aportación confirmada"
) {
    if (celebrationKey == 0) return

    val progress = remember { Animatable(0f) }
    LaunchedEffect(celebrationKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(1400))
    }

    val value = progress.value
    val bounce = abs(sin(value * 3f * Math.PI)).toFloat()
    val scale = 1f + 0.18f * (1f - value) + 0.12f * bounce
    val alpha = (1f - value * value).coerceIn(0f, 1f)
    val bodyColor = MaterialTheme.colorScheme.tertiary
    val coinColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(180.dp)
                .graphicsLayer(scaleX = scale, scaleY = scale, alpha = alpha)
                .semantics { this.contentDescription = contentDescription }
        ) {
            val w = size.width
            val h = size.height

            drawCircle(
                color = bodyColor.copy(alpha = 0.16f),
                radius = w * 0.48f,
                center = Offset(w * 0.5f, h * 0.58f)
            )

            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(w * 0.16f, h * 0.40f),
                size = Size(w * 0.58f, h * 0.36f),
                cornerRadius = CornerRadius(w * 0.17f, h * 0.17f)
            )
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(w * 0.24f, h * 0.70f),
                size = Size(w * 0.11f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(w * 0.56f, h * 0.70f),
                size = Size(w * 0.11f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
            drawCircle(
                color = bodyColor,
                radius = w * 0.18f,
                center = Offset(w * 0.70f, h * 0.52f)
            )
            drawCircle(
                color = outlineColor.copy(alpha = 0.75f),
                radius = w * 0.10f,
                center = Offset(w * 0.78f, h * 0.56f)
            )
            drawCircle(
                color = bodyColor,
                radius = w * 0.045f,
                center = Offset(w * 0.62f, h * 0.47f)
            )
            drawCircle(
                color = coinColor,
                radius = w * 0.10f,
                center = Offset(w * 0.48f, h * (0.08f + 0.20f * value))
            )
            drawLine(
                color = outlineColor.copy(alpha = 0.8f),
                start = Offset(w * 0.36f, h * 0.43f),
                end = Offset(w * 0.53f, h * 0.43f),
                strokeWidth = 3.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawLine(
                color = bodyColor,
                start = Offset(w * 0.12f, h * 0.60f),
                end = Offset(w * 0.20f, h * 0.58f),
                strokeWidth = 4.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawCircle(
                color = outlineColor.copy(alpha = 0.25f),
                radius = w * 0.05f,
                center = Offset(w * 0.47f, h * 0.49f),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Text(
            text = message,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .graphicsLayer(alpha = alpha),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
    }
}
