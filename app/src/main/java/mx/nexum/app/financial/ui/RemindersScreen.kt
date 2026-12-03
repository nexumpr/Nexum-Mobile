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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.financial.data.dto.ReminderDto
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.style.TextOverflow
import compose.icons.TablerIcons
import compose.icons.tablericons.Bell
import compose.icons.tablericons.Edit
import compose.icons.tablericons.BellOff
import compose.icons.tablericons.Plus
import compose.icons.tablericons.Trash
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumCloseOnSuccess
import mx.nexum.app.core.ui.NexumEmptyState
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumPill
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun RemindersScreen(
    state: RemindersUiState,
    onIntent: (RemindersIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var timeInput by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf<mx.nexum.app.financial.data.dto.ReminderDto?>(null) }
    var frequencyInput by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<mx.nexum.app.financial.data.dto.ReminderDto?>(null) }
    var dueDateInput by remember { mutableStateOf(java.time.LocalDate.now().plusDays(1).toString()) }
    val dateValid = remember(dueDateInput) {
        runCatching { java.time.LocalDate.parse(dueDateInput.trim()) }.isSuccess
    }
    val timeValid = remember(timeInput) { timeInput.isNotBlank() && runCatching { java.time.LocalTime.parse(timeInput.trim()) }.isSuccess }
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
            Text(
                text = "RECORDATORIOS FINANCIEROS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Recordatorios",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))
            state.errorMessage?.let { err ->
                NexumErrorState(
                    message = err,
                    modifier = Modifier.padding(bottom = 12.dp),
                    onRetry = { onIntent(RemindersIntent.LoadReminders) }
                )
            }
            if (state.isLoading) {
                NexumLoading(label = "Cargando recordatorios…")
            } else if (state.reminders.isEmpty()) {
                NexumEmptyState(
                    icon = TablerIcons.Bell,
                    title = "Sin recordatorios",
                    message = "No tienes recordatorios configurados. Toca el botón + para agregar uno nuevo."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(state.reminders, key = { it.id }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            busy = state.isSubmitting,
                            onToggleActive = {
                                onIntent(
                                    RemindersIntent.EditReminder(
                                        reminderId = reminder.id,
                                        version = reminder.version,
                                        title = reminder.title,
                                        dueAt = reminder.dueAt,
                                        active = !reminder.active
                                    )
                                )
                            },
                            onDelete = { deleting = reminder },
                            onEdit = { editing = reminder }
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAddDialog = true },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(TablerIcons.Plus, contentDescription = "Nuevo Recordatorio")
        }
        deleting?.let { target ->
            AlertDialog(
                onDismissRequest = { deleting = null },
                title = { Text("Eliminar recordatorio", fontWeight = FontWeight.Bold) },
                text = { Text("¿Eliminar «${target.title}»? Esta acción no se puede deshacer.") },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        onClick = {
                            onIntent(RemindersIntent.DeleteReminder(target.id))
                            deleting = null
                        }
                    ) { Text("Eliminar") }
                },
                dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }
            )
        }
        editing?.let { target ->
            EditReminderDialog(target, state, onDismiss = { editing = null }, onIntent = onIntent)
        }
        if (showAddDialog) {
            NexumCloseOnSuccess(state.successCount) {
                showAddDialog = false
                titleInput = ""
            }
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) showAddDialog = false },
                title = { Text("Nuevo Recordatorio", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Título del recordatorio") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ReminderDateTimePickers(
                            date = dueDateInput,
                            time = timeInput,
                            onDate = { dueDateInput = it },
                            onTime = { timeInput = it }
                        )
                        ReminderFrequencyChips(frequencyInput) { frequencyInput = it }
                        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = titleInput.isNotBlank() && dateValid && timeValid && !state.isSubmitting,
                        onClick = {
                            val dueAt = java.time.LocalDate.parse(dueDateInput.trim())
                                .atTime(java.time.LocalTime.parse(timeInput.trim()))
                                .atZone(java.time.ZoneId.systemDefault())
                                .toInstant()
                                .toString()
                            onIntent(RemindersIntent.CreateReminder(titleInput.trim(), dueAt, frequencyInput))
                        }
                    ) {
                        Text(if (state.isSubmitting) "Guardando…" else "Crear Recordatorio")
                    }
                },
                dismissButton = {
                    TextButton(enabled = !state.isSubmitting, onClick = { showAddDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun ReminderCard(
    reminder: ReminderDto,
    busy: Boolean,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit = {}
) {
    NexumCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexumIconBadge(
                icon = if (reminder.active) TablerIcons.Bell else TablerIcons.BellOff,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Vence: " + reminderLocalText(reminder) + (reminder.frequency?.let { " · " + reminderFrequencyLabel(it) } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NexumPill(
                        text = if (reminder.active) "Activo" else "Inactivo",
                        color = if (reminder.active) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            androidx.compose.material3.Switch(
                checked = reminder.active,
                onCheckedChange = { onToggleActive() },
                enabled = !busy
            )
            IconButton(enabled = !busy, onClick = onEdit) {
                Icon(TablerIcons.Edit, contentDescription = "Editar recordatorio ${reminder.title}", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(enabled = !busy, onClick = onDelete) {
                Icon(TablerIcons.Trash, contentDescription = "Eliminar recordatorio ${reminder.title}", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun reminderZone(reminder: mx.nexum.app.financial.data.dto.ReminderDto): java.time.ZoneId =
    runCatching { java.time.ZoneId.of(reminder.timezone) }.getOrDefault(java.time.ZoneId.systemDefault())

private fun reminderLocalText(reminder: mx.nexum.app.financial.data.dto.ReminderDto): String =
    runCatching {
        val local = java.time.Instant.parse(reminder.dueAt).atZone(reminderZone(reminder))
        "${local.toLocalDate()} ${local.toLocalTime().withSecond(0).withNano(0)}"
    }.getOrDefault(reminder.dueAt.take(10))

private fun reminderFrequencyLabel(raw: String) = when (raw) {
    "daily" -> "Diario"
    "weekly" -> "Semanal"
    "monthly" -> "Mensual"
    else -> raw
}

@Composable
private fun ReminderFrequencyChips(selected: String?, onSelect: (String?) -> Unit) {
    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf<String?>(null, "daily", "weekly", "monthly").forEach { value ->
            androidx.compose.material3.FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(if (value == null) "Sin cambio/única" else reminderFrequencyLabel(value), style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}

@Composable
private fun EditReminderDialog(
    reminder: mx.nexum.app.financial.data.dto.ReminderDto,
    state: RemindersUiState,
    onDismiss: () -> Unit,
    onIntent: (RemindersIntent) -> Unit
) {
    val zone = reminderZone(reminder)
    val localStart = remember(reminder.id, reminder.version) { runCatching { java.time.Instant.parse(reminder.dueAt).atZone(zone) }.getOrNull() }
    var title by remember(reminder.id, reminder.version) { mutableStateOf(reminder.title) }
    var date by remember(reminder.id, reminder.version) { mutableStateOf(localStart?.toLocalDate()?.toString().orEmpty()) }
    var time by remember(reminder.id, reminder.version) { mutableStateOf(localStart?.toLocalTime()?.withSecond(0)?.withNano(0)?.toString().orEmpty()) }
    var frequency by remember(reminder.id, reminder.version) { mutableStateOf(reminder.frequency) }
    var active by remember(reminder.id, reminder.version) { mutableStateOf(reminder.active) }
    val parsedDate = runCatching { java.time.LocalDate.parse(date.trim()) }.getOrNull()
    val parsedTime = runCatching { java.time.LocalTime.parse(time.trim()) }.getOrNull()
    NexumCloseOnSuccess(state.successCount) { onDismiss() }
    AlertDialog(
        onDismissRequest = { if (!state.isSubmitting) onDismiss() },
        title = { Text("Editar recordatorio", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it.take(10) }, label = { Text("Fecha (AAAA-MM-DD)") }, singleLine = true, isError = parsedDate == null, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = time, onValueChange = { time = it.take(5) }, label = { Text("Hora (HH:mm, ${reminder.timezone})") }, singleLine = true, isError = parsedTime == null, modifier = Modifier.fillMaxWidth())
                ReminderFrequencyChips(frequency) { frequency = it }
                androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Activo")
                    androidx.compose.material3.Switch(checked = active, onCheckedChange = { active = it })
                }
                state.conflictMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                enabled = !state.isSubmitting && title.isNotBlank() && parsedDate != null && parsedTime != null,
                onClick = {
                    val dueAt = parsedDate!!.atTime(parsedTime!!).atZone(zone).toInstant().toString()
                    onIntent(RemindersIntent.EditReminder(reminder.id, reminder.version, title.trim(), dueAt, active, frequency))
                }
            ) { Text(if (state.isSubmitting) "Guardando…" else "Guardar cambios") }
        },
        dismissButton = { TextButton(enabled = !state.isSubmitting, onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Preview(showBackground = true)
@Composable
private fun RemindersPreview() {
    NexumTheme {
        RemindersScreen(state = RemindersUiState(), onIntent = {})
    }
}


/** Selectores nativos de fecha y hora (sin hora fija arbitraria: la hora la elige la persona). */
@Composable
internal fun ReminderDateTimePickers(date: String, time: String, onDate: (String) -> Unit, onTime: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        TextButton(
            modifier = Modifier.weight(1f),
            onClick = {
                val d = runCatching { java.time.LocalDate.parse(date.trim()) }.getOrDefault(java.time.LocalDate.now())
                android.app.DatePickerDialog(context, { _, y, m, day -> onDate(java.time.LocalDate.of(y, m + 1, day).toString()) }, d.year, d.monthValue - 1, d.dayOfMonth).show()
            }
        ) { Text(if (date.isBlank()) "Elegir fecha" else "Fecha: $date") }
        TextButton(
            modifier = Modifier.weight(1f),
            onClick = {
                val t = runCatching { java.time.LocalTime.parse(time.trim()) }.getOrDefault(java.time.LocalTime.now())
                android.app.TimePickerDialog(context, { _, h, min -> onTime(java.time.LocalTime.of(h, min).toString()) }, t.hour, t.minute, true).show()
            }
        ) { Text(if (time.isBlank()) "Elegir hora" else "Hora: $time") }
    }
}
