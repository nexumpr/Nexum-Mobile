package mx.nexum.app.financial.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import mx.nexum.app.R
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumNotice
import mx.nexum.app.core.ui.NexumPrimaryButton
import mx.nexum.app.core.ui.NexumSecondaryButton
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.piggy_baby_custom),
                contentDescription = "Mascota de Nexum",
                modifier = Modifier.size(140.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Bienvenido a Nexum",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tus finanzas personales claras, seguras y bajo control.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            NexumCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Configuración Inicial",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Explora tus finanzas, controla pagos recurrentes y alcanza tus metas de ahorro con la máxima seguridad.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Pasos de configuración",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    listOf(
                        "profile" to "Perfil",
                        "income" to "Ingreso habitual",
                        "privacy" to "Aviso de privacidad",
                        "permissions" to "Permisos opcionales"
                    ).forEach { (id, label) ->
                        val ok = id in state.completedSteps
                        Text(
                            text = (if (ok) "✓ " else "○ ") + label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    state.errorMessage?.let { error ->
                        NexumNotice(text = error, color = MaterialTheme.colorScheme.error)
                    }
                    if (state.isLoading) {
                        NexumLoading()
                    } else {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
                            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
                        ) { granted -> onIntent(OnboardingIntent.Complete(notificationsGranted = granted)) }
                        NexumPrimaryButton(
                            text = "Permitir notificaciones y continuar",
                            enabled = !state.isSubmitting,
                            loading = state.isSubmitting,
                            onClick = {
                                if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
                                    onIntent(OnboardingIntent.Complete(notificationsGranted = true))
                                } else if (androidx.core.content.ContextCompat.checkSelfPermission(
                                        context, android.Manifest.permission.POST_NOTIFICATIONS
                                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                ) {
                                    onIntent(OnboardingIntent.Complete(notificationsGranted = true))
                                } else {
                                    launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        )
                        NexumSecondaryButton(
                            text = "Continuar sin notificaciones",
                            onClick = { onIntent(OnboardingIntent.Complete(notificationsGranted = false)) }
                        )
                        NexumSecondaryButton(
                            text = "Ahora no",
                            onClick = { onIntent(OnboardingIntent.Skip) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreview() {
    NexumTheme {
        OnboardingScreen(
            state = OnboardingUiState(),
            onIntent = {}
        )
    }
}
