package mx.nexum.app.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.heightIn
import compose.icons.TablerIcons
import compose.icons.tablericons.DeviceMobile
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumEmptyState
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumPill
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.auth.data.UserSession
import mx.nexum.app.ui.theme.NexumTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveSessionsScreen(
    state: SessionsUiState,
    onIntent: (SessionsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sesiones Activas",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onIntent(SessionsIntent.NavigateBack) },
                        modifier = Modifier.semantics { contentDescription = "Regresar a la aplicación" }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onIntent(SessionsIntent.Refresh) },
                        enabled = !state.isRefreshing && !state.isLoading,
                        modifier = Modifier.semantics { contentDescription = "Actualizar sesiones" }
                    ) {
                        if (state.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refrescar lista",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                state.isLoading && state.sessions.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        NexumLoading(label = "Consultando sesiones activas...")
                    }
                }

                state.errorMessage != null && state.sessions.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NexumErrorState(
                            message = state.errorMessage,
                            onRetry = { onIntent(SessionsIntent.LoadSessions) }
                        )
                    }
                }

                state.sessions.isEmpty() -> {
                    NexumEmptyState(
                        icon = TablerIcons.DeviceMobile,
                        title = "Sin sesiones",
                        message = "No se encontraron sesiones activas."
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        state.errorMessage?.let { error ->
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = error,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(
                                            onClick = { onIntent(SessionsIntent.DismissError) },
                                            modifier = Modifier.padding(start = 8.dp)
                                        ) {
                                            Text("Cerrar")
                                        }
                                    }
                                }
                            }
                        }

                        items(state.sessions, key = { it.id }) { session ->
                            SessionCard(
                                session = session,
                                isRevoking = state.revokingSessionId == session.id,
                                onRevokeClick = { onIntent(SessionsIntent.RequestRevoke(session)) }
                            )
                        }

                        if (state.nextCursor != null) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Button(
                                        onClick = { onIntent(SessionsIntent.LoadMore) },
                                        enabled = !state.isLoadingMore,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (state.isLoadingMore) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        } else {
                                            Text(
                                                text = "Cargar más sesiones",
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Diálogo de confirmación de revocación
            state.sessionToRevoke?.let { session ->
                AlertDialog(
                    onDismissRequest = { onIntent(SessionsIntent.DismissRevokeDialog) },
                    title = {
                        Text(
                            text = if (session.isCurrent) "Cerrar sesión actual" else "Cerrar sesión remota",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    text = {
                        Text(
                            text = if (session.isCurrent) {
                                "¿Deseas cerrar tu sesión actual? Se cerrará la sesión en este dispositivo y tendrás que volver a iniciar sesión."
                            } else {
                                "¿Deseas cerrar la sesión de ese dispositivo? Se revocará su acceso y tendrá que iniciar sesión de nuevo."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { onIntent(SessionsIntent.ConfirmRevoke) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Cerrar sesión")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { onIntent(SessionsIntent.DismissRevokeDialog) }
                        ) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SessionCard(
    session: UserSession,
    isRevoking: Boolean,
    onRevokeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NexumCard(
        modifier = modifier,
        accent = if (session.isCurrent) MaterialTheme.colorScheme.primary else null
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NexumIconBadge(
                    icon = TablerIcons.DeviceMobile,
                    tint = if (session.isRevoked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (session.isCurrent) "Este dispositivo" else "Dispositivo conectado",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = session.formattedLastSeenAt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                when {
                    session.isRevoked -> NexumPill("Revocada", MaterialTheme.colorScheme.error)
                    session.isCurrent -> NexumPill("Sesión actual", MaterialTheme.colorScheme.primary)
                    else -> NexumPill("Activa", MaterialTheme.colorScheme.tertiary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = session.formattedCreatedAt,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!session.isRevoked) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onRevokeClick,
                    enabled = !isRevoking,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .semantics {
                            contentDescription = "Cerrar sesión de este dispositivo"
                        }
                ) {
                    if (isRevoking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text("Cerrar sesión", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActiveSessionsScreenPreview() {
    NexumTheme {
        ActiveSessionsScreen(
            state = SessionsUiState(
                sessions = listOf(
                    UserSession(
                        id = "sess_current_mock_99",
                        shortId = "Sesión #sess_cur",
                        formattedCreatedAt = "Iniciada: 19/11/2026 10:00",
                        formattedLastSeenAt = "Última actividad: 19/11/2026 20:00",
                        isCurrent = true,
                        isRevoked = false
                    ),
                    UserSession(
                        id = "sess_mock_other_01",
                        shortId = "Sesión #sess_moc",
                        formattedCreatedAt = "Iniciada: 15/11/2026 08:30",
                        formattedLastSeenAt = "Última actividad: 18/11/2026 14:20",
                        isCurrent = false,
                        isRevoked = false
                    )
                ),
                nextCursor = "cursor_page_2_xyz12345"
            ),
            onIntent = {}
        )
    }
}
