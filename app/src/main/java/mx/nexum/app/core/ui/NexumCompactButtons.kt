package mx.nexum.app.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Acciones compactas compartidas: altura visual ~40 dp con área táctil de 48 dp (los botones de Material
 * ya la garantizan), icono de 18 dp, texto de 13 sp en una sola línea y ancho ajustado al contenido.
 * Primaria = relleno verde; secundaria = borde; terciaria = texto con icono.
 */
private val CompactShape = RoundedCornerShape(12.dp)
private val CompactPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

@Composable
private fun CompactContent(text: String, icon: ImageVector?) {
    if (icon != null) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
    }
    Text(text, fontSize = 13.sp, maxLines = 1, softWrap = false)
}

@Composable
fun NexumPrimaryCompactButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) = Button(
    onClick = onClick, enabled = enabled, shape = CompactShape, contentPadding = CompactPadding,
    modifier = modifier.heightIn(min = 40.dp)
) { CompactContent(text, icon) }

@Composable
fun NexumSecondaryCompactButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.primary
) = OutlinedButton(
    onClick = onClick, enabled = enabled, shape = CompactShape, contentPadding = CompactPadding,
    border = BorderStroke(1.dp, contentColor.copy(alpha = if (enabled) 0.7f else 0.3f)),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
    modifier = modifier.heightIn(min = 40.dp)
) { CompactContent(text, icon) }

@Composable
fun NexumTertiaryCompactButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) = TextButton(
    onClick = onClick, enabled = enabled, shape = CompactShape, contentPadding = CompactPadding,
    modifier = modifier.heightIn(min = 40.dp)
) { CompactContent(text, icon) }
