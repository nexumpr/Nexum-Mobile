package mx.nexum.app.financial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import compose.icons.TablerIcons
import compose.icons.tablericons.ChevronDown
import compose.icons.tablericons.ChevronUp
import compose.icons.tablericons.Download
import compose.icons.tablericons.ShieldCheck
import compose.icons.tablericons.Settings
import mx.nexum.app.auth.ui.EmailVerificationIntent
import mx.nexum.app.auth.ui.EmailVerificationRequestScreen
import mx.nexum.app.auth.ui.EmailVerificationUiState
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumPill
import mx.nexum.app.core.ui.NexumPrimaryButton
import mx.nexum.app.core.ui.NexumSectionTitle
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier,
    emailVerificationState: EmailVerificationUiState = EmailVerificationUiState(userEmail = state.email, isEmailVerified = state.emailVerified),
    onEmailVerificationIntent: (EmailVerificationIntent) -> Unit = {},
    onNavigateToConfirmEmail: () -> Unit = {}
) {
    var preferencesExpanded by remember { mutableStateOf(false) }
    val initial = state.displayName.trim().firstOrNull()?.uppercaseChar()?.toString()
        ?: state.email.firstOrNull()?.uppercaseChar()?.toString()
        ?: "N"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "PERFIL DE USUARIO",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.displayName.ifBlank { "Usuario Nexum" },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = state.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            NexumCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NexumIconBadge(TablerIcons.ShieldCheck, MaterialTheme.colorScheme.primary, size = 36)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Detalles de Identidad",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    MetadataRow(
                        label = "Verificación de Correo",
                        value = if (state.emailVerified) "Verificado" else "Pendiente de verificación",
                        pill = if (state.emailVerified) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                    )
                    MetadataRow(label = "Fecha de Alta", value = if (state.createdAt.length >= 10) state.createdAt.take(10) else "—")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (!state.emailVerified) {
                EmailVerificationRequestScreen(
                    state = emailVerificationState.copy(userEmail = state.email, isEmailVerified = state.emailVerified),
                    onIntent = onEmailVerificationIntent,
                    onNavigateToConfirmVerification = onNavigateToConfirmEmail,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            NexumCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { preferencesExpanded = !preferencesExpanded }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NexumIconBadge(TablerIcons.Settings, MaterialTheme.colorScheme.primary, size = 36)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Configuración y Preferencias",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (preferencesExpanded) TablerIcons.ChevronUp else TablerIcons.ChevronDown,
                            contentDescription = if (preferencesExpanded) "Contraer" else "Expandir",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (preferencesExpanded) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = state.email,
                                onValueChange = {},
                                label = { Text("Correo electrónico (No editable)") },
                                singleLine = true,
                                enabled = false,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = state.displayName,
                                onValueChange = { onIntent(ProfileIntent.DisplayNameChanged(it)) },
                                label = { Text("Nombre mostrado") },
                                singleLine = true,
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = state.language,
                                onValueChange = { onIntent(ProfileIntent.LanguageChanged(it)) },
                                label = { Text("Idioma (ej. es)") },
                                singleLine = true,
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = state.timezone,
                                onValueChange = { onIntent(ProfileIntent.TimezoneChanged(it)) },
                                label = { Text("Zona horaria (ej. America/Mexico_City)") },
                                singleLine = true,
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            state.errorMessage?.let { error ->
                                Text(text = error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            state.successMessage?.let { success ->
                                Text(text = success, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                            }
                            NexumPrimaryButton(
                                text = "Guardar Cambios",
                                onClick = { onIntent(ProfileIntent.SubmitUpdate) },
                                loading = state.isLoading
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            NexumCard(onClick = { onIntent(ProfileIntent.OpenExport) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NexumIconBadge(TablerIcons.Download, MaterialTheme.colorScheme.secondary, size = 36)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Exportar Mis Datos",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Descarga una copia de tu información.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetadataRow(label: String, value: String, pill: androidx.compose.ui.graphics.Color? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(modifier = Modifier.width(12.dp))
        if (pill != null) {
            NexumPill(text = value, color = pill)
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfilePreview() {
    NexumTheme {
        ProfileScreen(
            state = ProfileUiState(email = "usuario@nexum.mx", displayName = "Usuario Nexum", userId = "uuid-1234", emailVerified = true, createdAt = "2026-11-20T18:00:00Z"),
            onIntent = {}
        )
    }
}
