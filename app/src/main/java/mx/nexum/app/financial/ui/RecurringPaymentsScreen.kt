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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType
import compose.icons.TablerIcons
import compose.icons.tablericons.Check
import compose.icons.tablericons.Pencil
import compose.icons.tablericons.Repeat
import compose.icons.tablericons.Trash
import mx.nexum.app.core.ui.NexumCloseOnSuccess
import mx.nexum.app.core.ui.NexumEmptyState
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.formatMoney
import mx.nexum.app.ui.theme.NexumTheme
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringPaymentsScreen(
    state: RecurringPaymentsUiState,
    onIntent: (RecurringPaymentsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingPayment by remember { mutableStateOf<RecurringPaymentOleada2Dto?>(null) }
    var deletingPaymentId by remember { mutableStateOf<String?>(null) }
    var recordingPayment by remember { mutableStateOf<RecurringPaymentOleada2Dto?>(null) }

    var conceptInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var frequencyInput by remember { mutableStateOf("monthly") }
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var nextDueDate by remember { mutableStateOf(startDate) }
    var datePickerTarget by remember { mutableStateOf<RecurringDateField?>(null) }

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
            Column(modifier = Modifier) {
                Text(
                    text = "PAGOS RECURRENTES",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Pagos",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            state.errorMessage?.let { err ->
                NexumErrorState(
                    message = err,
                    modifier = Modifier.padding(bottom = 12.dp),
                    onRetry = { onIntent(RecurringPaymentsIntent.LoadPayments) }
                )
            }
            if (state.isLoading) {
                NexumLoading(label = "Cargando pagos…")
            } else if (state.payments.isEmpty()) {
                NexumEmptyState(
                    icon = TablerIcons.Repeat,
                    title = "Sin pagos programados",
                    message = "No tienes pagos programados. Toca el botón + para agregar tu primer pago recurrente."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(state.payments, key = { it.id }) { payment ->
                        RecurringPaymentCard(
                            payment = payment,
                            onOpen = { onIntent(RecurringPaymentsIntent.OpenDetail(payment.id)) },
                            onRecordPayment = { recordingPayment = payment },
                            onEdit = { editingPayment = payment },
                            onDelete = { deletingPaymentId = payment.id }
                        )
                    }
                }
            }
        }

        state.detail?.let { d ->
            AlertDialog(
                onDismissRequest = { onIntent(RecurringPaymentsIntent.CloseDetail) },
                title = { Text(d.name, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("Importe: ${mx.nexum.app.core.ui.moneyOrDash(d.amount)} ${d.currency}", style = MaterialTheme.typography.bodyMedium)
                        Text("Frecuencia: ${recurringFrequencyLabel(d.frequency)}", style = MaterialTheme.typography.bodyMedium)
                        FrequencySupport.monthlyEquivalent(d.amount, d.frequency)?.let { Text("Equivalente mensual estimado: ${formatMoney(it)}", style = MaterialTheme.typography.bodyMedium) }
                        Text("Tipo: ${recurringTypeLabel(d.type)}", style = MaterialTheme.typography.bodyMedium)
                        Text("Inicio: ${d.startDate}", style = MaterialTheme.typography.bodySmall)
                        Text("Próximo vencimiento: ${d.nextDueDate}", style = MaterialTheme.typography.bodySmall)
                        Text(if (d.active) "Estado: activo" else "Estado: pausado", style = MaterialTheme.typography.bodySmall)
                        if (state.detailLoading) Text("Consultando versión vigente…", style = MaterialTheme.typography.bodySmall)
                        state.detailError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    Button(enabled = !state.detailLoading, onClick = { onIntent(RecurringPaymentsIntent.CloseDetail); recordingPayment = d }) { Text("Registrar pago") }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = { onIntent(RecurringPaymentsIntent.CloseDetail); editingPayment = d }) { Text("Editar") }
                        TextButton(onClick = { onIntent(RecurringPaymentsIntent.CloseDetail) }) { Text("Cerrar") }
                    }
                }
            )
        }

        recordingPayment?.let { target ->
            NexumCloseOnSuccess(state.successCount) { recordingPayment = null }
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) recordingPayment = null },
                title = { Text("Registrar pago", fontWeight = FontWeight.Bold) },
                text = { Column { Text("¿Registrar el pago de «${target.name}» por ${mx.nexum.app.core.ui.moneyOrDash(target.amount)}? Se creará un movimiento y se actualizará el próximo vencimiento.")
                    state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) } } },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        onClick = { onIntent(RecurringPaymentsIntent.RecordPayment(target.id, target.amount)) }
                    ) { Text(if (state.isSubmitting) "Registrando…" else "Registrar") }
                },
                dismissButton = { TextButton(enabled = !state.isSubmitting, onClick = { recordingPayment = null }) { Text("Cancelar") } }
            )
        }

        // FAB to add real recurring payment
        FloatingActionButton(
            onClick = { showAddDialog = true },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nuevo Pago Programado")
        }

        // Create Dialog
        if (showAddDialog) {
            NexumCloseOnSuccess(state.successCount) {
                showAddDialog = false
                conceptInput = ""
                amountInput = ""
                frequencyInput = "monthly"
                startDate = LocalDate.now()
                nextDueDate = startDate
            }
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) showAddDialog = false },
                title = { Text("Nuevo Pago Recurrente", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                        OutlinedTextField(
                            value = conceptInput,
                            onValueChange = { conceptInput = it },
                            label = { Text("Nombre del pago") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it },
                            label = { Text("Monto (ej. 3500.00)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        NexumFrequencyChips(
                            catalog = state.frequencies,
                            selected = frequencyInput,
                            onSelect = { frequencyInput = it },
                            enabled = !state.isSubmitting
                        )
                        FrequencySupport.monthlyEquivalent(canonicalMoney(amountInput) ?: "", frequencyInput)?.let { eq ->
                            Text("Equivalente mensual estimado: ${formatMoney(eq)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        RecurringReadOnlyDateField(
                            label = "Fecha de inicio (YYYY-MM-DD)",
                            date = startDate,
                            onClick = { datePickerTarget = RecurringDateField.START }
                        )
                        RecurringReadOnlyDateField(
                            label = "Próximo vencimiento (YYYY-MM-DD)",
                            date = nextDueDate,
                            onClick = { datePickerTarget = RecurringDateField.NEXT_DUE }
                        )
                        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting && conceptInput.isNotBlank() && amountInput.isNotBlank(),
                        onClick = {
                            onIntent(
                                RecurringPaymentsIntent.CreatePayment(
                                    name = conceptInput.trim(),
                                    amount = amountInput.trim(),
                                    startDate = formatRecurringDate(startDate),
                                    nextDueDate = formatRecurringDate(nextDueDate),
                                    frequency = frequencyInput
                                )
                            )
                        }
                    ) {
                        Text(if (state.isSubmitting) "Guardando…" else "Crear pago")
                    }
                },
                dismissButton = {
                    TextButton(enabled = !state.isSubmitting, onClick = { showAddDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        datePickerTarget?.let { target ->
            RecurringDatePickerDialog(
                initialDate = if (target == RecurringDateField.START) startDate else nextDueDate,
                minDate = if (target == RecurringDateField.NEXT_DUE) startDate else null,
                onDismiss = { datePickerTarget = null },
                onDateSelected = { selected ->
                    if (target == RecurringDateField.START) {
                        startDate = selected
                        if (nextDueDate.isBefore(selected)) nextDueDate = selected
                    } else {
                        nextDueDate = selected
                    }
                    datePickerTarget = null
                }
            )
        }

        // Edit Dialog
        editingPayment?.let { paymentToEdit ->
            var editName by remember { mutableStateOf(paymentToEdit.name) }
            var editAmount by remember { mutableStateOf(paymentToEdit.amount) }
            var editDueDate by remember { mutableStateOf(paymentToEdit.nextDueDate) }

            NexumCloseOnSuccess(state.successCount) { editingPayment = null }
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) editingPayment = null },
                title = { Text("Editar Pago Recurrente", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Nombre del pago") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editAmount,
                            onValueChange = { editAmount = it },
                            label = { Text("Monto ($)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editDueDate,
                            onValueChange = { editDueDate = it },
                            label = { Text("Próximo vencimiento (AAAA-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting && editName.isNotBlank() && editAmount.isNotBlank(),
                        onClick = {
                            onIntent(
                                RecurringPaymentsIntent.EditPayment(
                                    paymentId = paymentToEdit.id,
                                    name = editName.trim(),
                                    amount = editAmount.trim(),
                                    nextDueDate = editDueDate.trim(),
                                    version = paymentToEdit.version
                                )
                            )
                        }
                    ) {
                        Text(if (state.isSubmitting) "Guardando…" else "Guardar Cambios")
                    }
                },
                dismissButton = {
                    TextButton(enabled = !state.isSubmitting, onClick = { editingPayment = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        deletingPaymentId?.let { targetId ->
            NexumCloseOnSuccess(state.successCount) { deletingPaymentId = null }
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) deletingPaymentId = null },
                title = { Text("Desactivar Pago Programado", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
                text = { Text("¿Estás seguro que deseas desactivar esta regla de pago recurrente? Conservará tu historial de pagos pasados.") },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        onClick = { onIntent(RecurringPaymentsIntent.DeletePayment(targetId)) },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Desactivar", color = MaterialTheme.colorScheme.onError)
                    }
                },
                dismissButton = {
                    TextButton(enabled = !state.isSubmitting, onClick = { deletingPaymentId = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun RecurringPaymentCard(
    payment: RecurringPaymentOleada2Dto,
    onOpen: () -> Unit,
    onRecordPayment: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.primary, onClick = onOpen) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexumIconBadge(icon = TablerIcons.Repeat, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(0.68f)) {
                    Text(
                        text = payment.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${recurringTypeLabel(payment.type)} • ${recurringFrequencyLabel(payment.frequency)}" +
                            (FrequencySupport.monthlyEquivalent(payment.amount, payment.frequency)?.let { " • ≈ ${formatMoney(it)}/mes" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (payment.nextDueDate.isNotBlank()) {
                        Text(
                            text = "Próximo: ${payment.nextDueDate.take(10)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = mx.nexum.app.core.ui.moneyOrDash(payment.amount),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(0.32f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onRecordPayment) {
                    Icon(TablerIcons.Check, contentDescription = "Registrar pago de ${payment.name}", tint = MaterialTheme.colorScheme.tertiary)
                }
                IconButton(onClick = onEdit) {
                    Icon(TablerIcons.Pencil, contentDescription = "Editar ${payment.name}", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(TablerIcons.Trash, contentDescription = "Desactivar ${payment.name}", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private fun recurringFrequencyLabel(raw: String): String = when (raw.lowercase()) {
    "daily" -> "Diario"
    "weekly" -> "Semanal"
    "fortnightly", "biweekly" -> "Quincenal"
    "bimonthly" -> "Bimestral"
    "semiannual" -> "Semestral"
    "monthly" -> "Mensual"
    "quarterly" -> "Trimestral"
    "yearly", "annual" -> "Anual"
    else -> raw.replaceFirstChar { it.uppercase() }
}

private fun recurringTypeLabel(raw: String): String = when (raw.lowercase()) {
    "expense" -> "Gasto"
    "income" -> "Ingreso"
    "saving" -> "Ahorro"
    else -> raw.replaceFirstChar { it.uppercase() }
}

private enum class RecurringDateField {
    START,
    NEXT_DUE
}

@Composable
private fun RecurringReadOnlyDateField(
    label: String,
    date: LocalDate,
    onClick: () -> Unit
) {
    OutlinedTextField(
        value = formatRecurringDate(date),
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        singleLine = true,
        trailingIcon = {
            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Seleccionar fecha"
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecurringDatePickerDialog(
    initialDate: LocalDate,
    minDate: LocalDate?,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    val selectedDate = state.selectedDateMillis?.let(::datePickerMillisToLocalDate)
    val canConfirm = minDate == null || selectedDate == null || !selectedDate.isBefore(minDate)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { selectedDate?.let(onDateSelected) },
                enabled = canConfirm
            ) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    ) {
        DatePicker(state = state)
    }
}

@Preview(showBackground = true)
@Composable
private fun RecurringPreview() {
    NexumTheme {
        RecurringPaymentsScreen(
            state = RecurringPaymentsUiState(),
            onIntent = {}
        )
    }
}
