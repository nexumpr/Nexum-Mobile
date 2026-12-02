package mx.nexum.app.financial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import compose.icons.TablerIcons
import compose.icons.tablericons.Bell
import compose.icons.tablericons.ChevronRight
import compose.icons.tablericons.DeviceMobile
import compose.icons.tablericons.Download
import compose.icons.tablericons.FileText
import compose.icons.tablericons.Help
import compose.icons.tablericons.Lock
import compose.icons.tablericons.Logout
import compose.icons.tablericons.Moon
import compose.icons.tablericons.Sun
import compose.icons.tablericons.Trash
import mx.nexum.app.core.privacy.PrivacyPolicyConfig
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumNotice
import mx.nexum.app.core.ui.NexumPasswordToggle
import mx.nexum.app.core.ui.NexumPill
import mx.nexum.app.core.ui.NexumPrimaryButton
import mx.nexum.app.core.ui.NexumSectionTitle
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    var passwordsVisible by remember { mutableStateOf(false) }
    val passwordTransformation: VisualTransformation =
        if (passwordsVisible) VisualTransformation.None else PasswordVisualTransformation()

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
            Column(modifier = Modifier.padding(end = 56.dp)) {
                Text(
                    text = "CONFIGURACIÓN Y SEGURIDAD",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ajustes",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Apariencia y entorno
            NexumCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NexumIconBadge(
                            icon = if (state.isDarkTheme) TablerIcons.Moon else TablerIcons.Sun,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Apariencia",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (state.isDarkTheme) "Modo oscuro" else "Modo claro",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.isDarkTheme,
                            onCheckedChange = { onIntent(SettingsIntent.ToggleTheme(it)) }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    NexumPill(
                        text = "Entorno: ${state.demoScope.uppercase()}",
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    if (state.demoBootstrapEnabled) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onIntent(SettingsIntent.OpenDemo) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Demo")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            NexumSectionTitle("Información y ayuda")
            NexumCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp, horizontal = 8.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsRow(
                        icon = TablerIcons.FileText,
                        title = "Aviso de Privacidad y Consentimientos",
                        onClick = { onIntent(SettingsIntent.OpenPrivacy) }
                    )
                    SettingsRow(
                        icon = TablerIcons.Help,
                        title = "Ayuda, FAQ y Consejos Educativos",
                        onClick = { onIntent(SettingsIntent.OpenHelp) }
                    )
                    SettingsRow(
                        icon = TablerIcons.Bell,
                        title = "Recordatorios",
                        onClick = { onIntent(SettingsIntent.OpenReminders) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            NexumSectionTitle("Seguridad y datos")
            NexumCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp, horizontal = 8.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsRow(
                        icon = TablerIcons.DeviceMobile,
                        title = "Dispositivos y Sesiones Activas",
                        onClick = { onIntent(SettingsIntent.NavigateToActiveSessions) }
                    )
                    SettingsRow(
                        icon = TablerIcons.Download,
                        title = "Exportar Mis Datos",
                        onClick = { onIntent(SettingsIntent.OpenExport) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            NexumSectionTitle("Cambiar contraseña")
            NexumCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = state.currentPassword,
                        onValueChange = { onIntent(SettingsIntent.CurrentPasswordChanged(it)) },
                        label = { Text("Contraseña actual") },
                        singleLine = true,
                        visualTransformation = passwordTransformation,
                        trailingIcon = {
                            NexumPasswordToggle(visible = passwordsVisible, onToggle = { passwordsVisible = !passwordsVisible })
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.newPassword,
                        onValueChange = { onIntent(SettingsIntent.NewPasswordChanged(it)) },
                        label = { Text("Nueva contraseña (mín. 8 caracteres)") },
                        singleLine = true,
                        visualTransformation = passwordTransformation,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.confirmPassword,
                        onValueChange = { onIntent(SettingsIntent.ConfirmPasswordChanged(it)) },
                        label = { Text("Confirmar nueva contraseña") },
                        singleLine = true,
                        visualTransformation = passwordTransformation,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    state.errorMessage?.let { error ->
                        NexumNotice(text = error, color = MaterialTheme.colorScheme.error)
                    }
                    state.successMessage?.let { success ->
                        NexumNotice(text = success, color = MaterialTheme.colorScheme.tertiary)
                    }
                    NexumPrimaryButton(
                        text = "Actualizar Contraseña",
                        onClick = { onIntent(SettingsIntent.SubmitChangePassword) },
                        loading = state.isLoading
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            NexumSectionTitle("Sesión y cuenta")
            NexumCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onIntent(SettingsIntent.RequestLogout) },
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(TablerIcons.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cerrar Sesión", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onIntent(SettingsIntent.ShowDeleteAccountDialog) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(TablerIcons.Trash, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar Cuenta", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (state.showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { onIntent(SettingsIntent.DismissLogoutDialog) },
                title = { Text("¿Cerrar sesión?", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "Se cerrará la sesión local y se revocará el dispositivo push si hay conectividad.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { onIntent(SettingsIntent.ConfirmLogout) },
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(if (state.isLoading) "Cerrando..." else "Cerrar sesión", color = MaterialTheme.colorScheme.onError)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { onIntent(SettingsIntent.DismissLogoutDialog) },
                        enabled = !state.isLoading
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Delete Account Confirmation Dialog
        if (state.showDeleteAccountDialog) {
            AlertDialog(
                onDismissRequest = { onIntent(SettingsIntent.DismissDeleteAccountDialog) },
                title = { Text("Eliminar cuenta definitivamente", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        Text("Esta acción programará la eliminación definitiva de tu cuenta. Perderás historial financiero, presupuestos y metas. Se revocarán todas tus sesiones y no podrás recuperar la cuenta. Escribe exactamente 'DELETE_MY_ACCOUNT' e ingresa tu contraseña actual para confirmar.")
                        Text(
                            text = PrivacyPolicyConfig.DELETE_ACCOUNT_INFO_URL,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier.clickable {
                                val url = PrivacyPolicyConfig.DELETE_ACCOUNT_INFO_URL
                                if (PrivacyPolicyConfig.isUrlSecure(url)) uriHandler.openUri(url)
                            }
                        )
                        OutlinedTextField(
                            value = state.deleteAccountConfirmationText,
                            onValueChange = { onIntent(SettingsIntent.DeleteAccountConfirmationTextChanged(it)) },
                            label = { Text("Confirmación (DELETE_MY_ACCOUNT)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = state.deleteAccountPassword,
                            onValueChange = { onIntent(SettingsIntent.DeleteAccountPasswordChanged(it)) },
                            label = { Text("Contraseña actual") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        state.deleteAccountError?.let { err ->
                            Text(text = err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onIntent(SettingsIntent.ConfirmDeleteAccount) },
                        enabled = !state.isLoading &&
                            state.deleteAccountConfirmationText == "DELETE_MY_ACCOUNT" &&
                            state.deleteAccountPassword.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Confirmar y programar borrado", color = MaterialTheme.colorScheme.onError)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { onIntent(SettingsIntent.DismissDeleteAccountDialog) }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NexumIconBadge(icon = icon, tint = MaterialTheme.colorScheme.primary, size = 36)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = TablerIcons.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    NexumTheme {
        SettingsScreen(state = SettingsUiState(), onIntent = {})
    }
}
