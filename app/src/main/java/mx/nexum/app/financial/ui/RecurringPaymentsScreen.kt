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

    var conceptInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var nextDueDate by remember { mutableStateOf(startDate) }
    var datePickerTarget by remember { mutableStateOf<RecurringDateField?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Ambient Cyber Glow
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomStart)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 80.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PAGOS RECURRENTES",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            state.errorMessage?.let { err ->
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = "Error: $err",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (state.payments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No tienes pagos programados.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Toca el botón + para agregar tu primer pago recurrente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.payments) { payment ->
                        RecurringPaymentCard(
                            payment = payment,
                            onRecordPayment = { onIntent(RecurringPaymentsIntent.RecordPayment(payment.id, payment.amount)) },
                            onEdit = { editingPayment = payment },
                            onDelete = { deletingPaymentId = payment.id }
                        )
                    }
                }
            }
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
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Nuevo Pago Recurrente", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            modifier = Modifier.fillMaxWidth()
                        )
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
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (conceptInput.isNotBlank() && amountInput.isNotBlank() && !nextDueDate.isBefore(startDate)) {
                                onIntent(
                                    RecurringPaymentsIntent.CreatePayment(
                                        name = conceptInput.trim(),
                                        amount = amountInput.trim(),
                                        startDate = formatRecurringDate(startDate),
                                        nextDueDate = formatRecurringDate(nextDueDate)
                                    )
                                )
                            }
                            showAddDialog = false
                            conceptInput = ""
                            amountInput = ""
                            startDate = LocalDate.now()
                            nextDueDate = startDate
                        }
                    ) {
                        Text("Crear en Servidor")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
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

            AlertDialog(
                onDismissRequest = { editingPayment = null },
                title = { Text("Editar Pago Recurrente", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editDueDate,
                            onValueChange = { editDueDate = it },
                            label = { Text("Próximo Vencimiento (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editName.isNotBlank() && editAmount.isNotBlank()) {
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
                            editingPayment = null
                        }
                    ) {
                        Text("Guardar Cambios (PATCH)")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingPayment = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        deletingPaymentId?.let { targetId ->
            AlertDialog(
                onDismissRequest = { deletingPaymentId = null },
                title = { Text("Desactivar Pago Programado", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
                text = { Text("¿Estás seguro que deseas desactivar esta regla de pago recurrente? Conservará tu historial de pagos pasados.") },
                confirmButton = {
                    Button(
                        onClick = {
                            onIntent(RecurringPaymentsIntent.DeletePayment(targetId))
                            deletingPaymentId = null
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Desactivar", color = MaterialTheme.colorScheme.onError)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deletingPaymentId = null }) {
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
    onRecordPayment: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.primary) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(0.68f)) {
                    Text(
                        text = payment.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${payment.type.uppercase()} • ${payment.frequency}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "$${payment.amount}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
                TextButton(onClick = onRecordPayment) {
                    Text(text = "✓", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.headlineSmall)
                }
                TextButton(onClick = onEdit) {
                    Text(text = "✎", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = onDelete) {
                    Text(text = "×", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
    }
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
