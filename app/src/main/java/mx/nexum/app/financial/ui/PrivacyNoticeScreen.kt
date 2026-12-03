package mx.nexum.app.financial.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.financial.data.dto.ConsentPurpose
import mx.nexum.app.financial.data.dto.PrivacyNoticeDto
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import compose.icons.TablerIcons
import compose.icons.tablericons.ShieldCheck
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumNotice
import mx.nexum.app.core.ui.NexumPrimaryButton
import mx.nexum.app.core.ui.NexumSecondaryButton
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun PrivacyNoticeScreen(
    state: PrivacyNoticeUiState,
    onIntent: (PrivacyNoticeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "AVISO DE PRIVACIDAD",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Tu privacidad",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (state.isLoading && state.notice == null) {
                NexumLoading(label = "Cargando aviso…")
            } else if (state.notice == null) {
                NexumErrorState(
                    message = state.errorMessage ?: "No fue posible cargar el aviso de privacidad vigente.",
                    onRetry = { onIntent(PrivacyNoticeIntent.LoadData) }
                )
            } else {
                val notice = state.notice

                NexumCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NexumIconBadge(icon = TablerIcons.ShieldCheck, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = notice.title?.takeIf { it.isNotBlank() } ?: "Aviso de privacidad",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = "Versión: ${notice.version}" + (notice.publishedAt?.takeIf { it.length >= 10 }?.let { " • Vigente desde: ${it.take(10)}" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = (notice.body?.takeIf { it.isNotBlank() } ?: notice.text).orEmpty()
                                .replace("&#10;", "\n").replace("&#13;", "").replace("&amp;", "&").replace("&quot;", "\"").replace("&lt;", "<").replace("&gt;", ">"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        NexumSecondaryButton(
                            text = "Consultar Términos y Condiciones en la Web",
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://nexumpr.github.io/nexum-privacidad/"))
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            }
                        )
                        state.errorMessage?.let { NexumNotice(text = it, color = MaterialTheme.colorScheme.error) }
                        state.successMessage?.let { success ->
                            NexumNotice(text = success, color = MaterialTheme.colorScheme.tertiary)
                        }
                        NexumPrimaryButton(
                            text = "Aceptar Términos de Privacidad",
                            onClick = { onIntent(PrivacyNoticeIntent.AcceptConsent(notice.version)) },
                            enabled = !state.isLoading && state.pendingPurpose == null,
                            loading = state.isLoading
                        )
                    }
                }
                NexumCard {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Tus decisiones de consentimiento",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Son independientes de los permisos de Android y de tus preferencias de notificación.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        listOf(
                            ConsentPurpose.PRIVACY_NOTICE to "Aviso de privacidad",
                            ConsentPurpose.NOTIFICATIONS to "Comunicaciones y notificaciones",
                            ConsentPurpose.ANALYTICS to "Analítica de uso"
                        ).forEach { (purpose, label) ->
                            val latest = state.latestConsent(purpose)
                            val granted = latest?.granted == true
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        text = when {
                                            latest == null -> "Sin decisión registrada"
                                            granted -> "Aceptado · versión ${latest.noticeVersion}"
                                            else -> "Retirado · versión ${latest.noticeVersion}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                androidx.compose.material3.Switch(
                                    checked = granted,
                                    onCheckedChange = { onIntent(PrivacyNoticeIntent.SetConsent(purpose, it)) },
                                    enabled = state.pendingPurpose == null && !state.isLoading
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacyPreview() {
    NexumTheme {
        PrivacyNoticeScreen(
            state = PrivacyNoticeUiState(
                notice = PrivacyNoticeDto("v1.0", "Aviso de Privacidad Nexum", "Protegemos tu información financiera.", "2026-11-01")
            ),
            onIntent = {}
        )
    }
}
