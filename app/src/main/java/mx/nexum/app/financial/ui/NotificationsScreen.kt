package mx.nexum.app.financial.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.financial.data.dto.NotificationDto
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import compose.icons.TablerIcons
import compose.icons.tablericons.Bell
import compose.icons.tablericons.BellOff
import compose.icons.tablericons.Check
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumEmptyState
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun NotificationsScreen(
    state: NotificationsUiState,
    onIntent: (NotificationsIntent) -> Unit,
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BANDEJA DE NOTIFICACIONES",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Notificaciones",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                if (state.notifications.isNotEmpty()) {
                    TextButton(onClick = { onIntent(NotificationsIntent.MarkAllRead) }) {
                        Text("Marcar leídas", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            state.errorMessage?.let { err ->
                NexumErrorState(
                    message = err,
                    modifier = Modifier.padding(bottom = 12.dp),
                    onRetry = { onIntent(NotificationsIntent.LoadNotifications) }
                )
            }
            if (state.isLoading) {
                NexumLoading(label = "Cargando notificaciones…")
            } else if (state.notifications.isEmpty()) {
                state.preferences?.let { prefs ->
                    NotificationPreferencesCard(state, prefs, onIntent)
                    Spacer(modifier = Modifier.height(12.dp))
                }
                NexumEmptyState(
                    icon = TablerIcons.BellOff,
                    title = "Todo al día",
                    message = "No tienes notificaciones pendientes."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    state.preferences?.let { prefs ->
                        item(key = "preferences") { NotificationPreferencesCard(state, prefs, onIntent) }
                    }
                    items(state.notifications, key = { it.id }) { notification ->
                        NotificationCard(
                            notification = notification,
                            onMarkRead = { onIntent(NotificationsIntent.MarkRead(notification.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationPreferencesCard(
    state: NotificationsUiState,
    prefs: mx.nexum.app.financial.data.dto.NotificationPreferencesDto,
    onIntent: (NotificationsIntent) -> Unit
) {
    fun update(
        push: Boolean = prefs.pushEnabled,
        email: Boolean = prefs.emailEnabled,
        reminders: Boolean = prefs.reminderEnabled,
        budget: Boolean = prefs.budgetAlerts,
        goals: Boolean = prefs.goalUpdates
    ) = onIntent(
        NotificationsIntent.UpdatePreferences(
            pushEnabled = push,
            emailEnabled = email,
            reminderEnabled = reminders,
            budgetAlerts = budget,
            goalUpdates = goals
        )
    )
    NexumCard {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Preferencias de notificación", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            PreferenceSwitch("Notificaciones push", prefs.pushEnabled, !state.isLoading) { update(push = it) }
            PreferenceSwitch("Correo electrónico", prefs.emailEnabled, !state.isLoading) { update(email = it) }
            PreferenceSwitch("Recordatorios", prefs.reminderEnabled, !state.isLoading) { update(reminders = it) }
            PreferenceSwitch("Alertas de presupuesto", prefs.budgetAlerts, !state.isLoading) { update(budget = it) }
            PreferenceSwitch("Avances de metas", prefs.goalUpdates, !state.isLoading) { update(goals = it) }
            state.conflictMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
private fun PreferenceSwitch(label: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        androidx.compose.material3.Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun NotificationCard(
    notification: NotificationDto,
    onMarkRead: () -> Unit
) {
    NexumCard(accent = if (notification.isRead) null else MaterialTheme.colorScheme.primary) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexumIconBadge(
                icon = if (notification.isRead) TablerIcons.BellOff else TablerIcons.Bell,
                tint = if (notification.isRead) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!notification.isRead) {
                IconButton(onClick = onMarkRead) {
                    Icon(TablerIcons.Check, contentDescription = "Marcar como leída", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationsPreview() {
    NexumTheme {
        NotificationsScreen(state = NotificationsUiState(), onIntent = {})
    }
}
