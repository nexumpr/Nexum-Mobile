package mx.nexum.app.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import compose.icons.TablerIcons
import compose.icons.tablericons.Check
import compose.icons.tablericons.Logout
import compose.icons.tablericons.Mail
import compose.icons.tablericons.Refresh
import mx.nexum.app.core.ui.NexumAuthLayout
import mx.nexum.app.core.ui.NexumPrimaryCompactButton
import mx.nexum.app.core.ui.NexumSecondaryCompactButton
import mx.nexum.app.core.ui.NexumTertiaryCompactButton

/** Comprobación inicial del acceso (E012): ninguna pantalla privada se muestra mientras tanto. */
@Composable
fun AccessCheckingScreen(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text("Comprobando tu cuenta…", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Fallo temporal al consultar E012: se puede reintentar sin asumir nada ni cerrar la sesión. */
@Composable
fun AccessCheckFailedScreen(
    message: String?,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    NexumAuthLayout(
        title = "No pudimos comprobar tu cuenta",
        subtitle = message ?: "Revisa tu conexión e inténtalo de nuevo.",
        modifier = modifier
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NexumPrimaryCompactButton(text = "Reintentar", icon = TablerIcons.Refresh, onClick = onRetry)
            NexumTertiaryCompactButton(text = "Cerrar sesión", icon = TablerIcons.Logout, onClick = onSignOut)
        }
    }
}

@Composable
fun VerifyEmailScreen(
    state: EmailAccessState,
    onTokenChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onResend: () -> Unit,
    onRecheck: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    NexumAuthLayout(title = "Verifica tu correo", subtitle = null, showBrand = false, modifier = modifier) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(56.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(TablerIcons.Mail, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Verifica tu correo", style = MaterialTheme.typography.headlineSmall)
        if (state.email.isNotBlank()) {
            Text("Enviamos un código a", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(state.email, style = MaterialTheme.typography.titleSmall)
        }
        Text(
            "Pega el código tal como lo recibiste para activar tu cuenta. Vence en 30 minutos. Si no lo ves, revisa la carpeta de spam.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = state.token,
            onValueChange = onTokenChanged,
            label = { Text("Código de verificación") },
            singleLine = true,
            enabled = !state.isConfirming,
            isError = state.tokenRejected,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            modifier = Modifier.fillMaxWidth()
        )
        state.message?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            NexumPrimaryCompactButton(
                text = if (state.isConfirming) "Verificando…" else "Verificar correo",
                icon = TablerIcons.Check,
                onClick = onConfirm,
                enabled = state.canConfirm
            )
            NexumSecondaryCompactButton(
                text = if (state.cooldownSeconds > 0) "Reenviar (${state.cooldownSeconds}s)" else if (state.isResending) "Enviando…" else "Reenviar código",
                icon = TablerIcons.Refresh,
                onClick = onResend,
                enabled = state.cooldownSeconds == 0 && !state.isResending && !state.isConfirming
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 4.dp)) {
            NexumTertiaryCompactButton(text = "Ya verifiqué", onClick = onRecheck)
            NexumTertiaryCompactButton(text = "Cerrar sesión", icon = TablerIcons.Logout, onClick = onSignOut)
        }
    }
}
