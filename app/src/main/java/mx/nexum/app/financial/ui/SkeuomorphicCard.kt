package mx.nexum.app.financial.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import mx.nexum.app.core.ui.NexumCard

/**
 * Nombre histórico conservado: ahora renderiza la tarjeta fintech Nexum
 * (superficie limpia, borde sutil y elevación suave) sobre MaterialTheme.colorScheme.surfaceVariant.
 */
@Composable
fun SkeuomorphicCard(
    modifier: Modifier = Modifier,
    accentColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val surface = MaterialTheme.colorScheme.surfaceVariant
    NexumCard(
        modifier = modifier,
        accent = if (accentColor == Color.Unspecified || accentColor == surface) null else accentColor,
        onClick = onClick,
        content = content
    )
}
