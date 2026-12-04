package mx.nexum.app.financial.ui

import compose.icons.tablericons.Checks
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
                if (state.notifications.isNotEmpty() && (state.unreadCount > 0 || state.notifications.any { !it.isRead })) {
                    mx.nexum.app.core.ui.NexumSecondaryCompactButton(
                        text = "Marcar leídas",
                        icon = TablerIcons.Checks,
                        onClick = { onIntent(NotificationsIntent.MarkAllRead) }
                    )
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(androidx.compose.foundation.rememberScrollState())
                ) {
                    state.preferences?.let { prefs ->
                        NotificationPreferencesCard(state, prefs, onIntent)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    NexumEmptyState(
                        icon = TablerIcons.BellOff,
                        title = "Todo al día",
                        message = "No tienes notificaciones pendientes."
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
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
                    if (state.nextCursor != null) {
                        item(key = "load-more") {
                            androidx.compose.runtime.LaunchedEffect(state.nextCursor) { onIntent(NotificationsIntent.LoadMore) }
                            Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                                androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }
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
        goals: Boolean = prefs.goalUpdates,
        recurring: Boolean = prefs.recurringReminders,
        streak: Boolean = prefs.streakReminders,
        quiet: mx.nexum.app.financial.data.dto.QuietHours? = null
    ) = onIntent(
        NotificationsIntent.UpdatePreferences(
            pushEnabled = push,
            emailEnabled = email,
            reminderEnabled = reminders,
            budgetAlerts = budget,
            goalUpdates = goals,
            recurringReminders = recurring,
            streakReminders = streak,
            quietHours = quiet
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
            PreferenceSwitch("Recordatorios de pagos recurrentes", prefs.recurringReminders, !state.isLoading) { update(recurring = it) }
            PreferenceSwitch("Recordatorios de racha", prefs.streakReminders, !state.isLoading) { update(streak = it) }
            val quiet = prefs.quietHours
            PreferenceSwitch("Horario silencioso", quiet?.enabled == true, !state.isLoading) { enabled ->
                update(quiet = mx.nexum.app.financial.data.dto.QuietHours(enabled, quiet?.start ?: "22:00", quiet?.end ?: "07:00"))
            }
            if (quiet?.enabled == true) {
                var start by androidx.compose.runtime.remember(quiet.start) { androidx.compose.runtime.mutableStateOf(quiet.start ?: "22:00") }
                var timeError by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
                var end by androidx.compose.runtime.remember(quiet.end) { androidx.compose.runtime.mutableStateOf(quiet.end ?: "07:00") }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.OutlinedTextField(
                        value = start, onValueChange = { start = it.take(5) }, label = { Text("Inicio HH:mm") },
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = end, onValueChange = { end = it.take(5) }, label = { Text("Fin HH:mm") },
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                }
                TextButton(
                    onClick = {
                        val hhmm = Regex("^([01][0-9]|2[0-3]):[0-5][0-9]\$")
                        if (hhmm.matches(start.trim()) && hhmm.matches(end.trim())) {
                            update(quiet = mx.nexum.app.financial.data.dto.QuietHours(true, start.trim(), end.trim()))
                        } else {
                            timeError = "Usa el formato HH:mm (por ejemplo 22:00)."
                        }
                    },
                    enabled = !state.isLoading
                ) { Text("Guardar horario") }
            }
            Text(
                "Zona horaria: ${prefs.timeZone ?: java.util.TimeZone.getDefault().id}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Estas preferencias son independientes del permiso de notificaciones de Android.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
