package mx.nexum.app.financial.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.nexum.app.R
import kotlin.math.abs
import kotlin.math.sin

/** Celebración con la mascota cerdito existente (arte personalizado) sobre una tarjeta flotante. */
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
    val scale = 1f + 0.12f * (1f - value) + 0.10f * bounce
    val alpha = (1f - value * value).coerceIn(0f, 1f)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .graphicsLayer(scaleX = scale, scaleY = scale, alpha = alpha)
                .semantics { this.contentDescription = contentDescription },
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.piggy_gold_custom),
                    contentDescription = null,
                    modifier = Modifier.size(132.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
