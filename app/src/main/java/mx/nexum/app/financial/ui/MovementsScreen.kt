package mx.nexum.app.financial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import compose.icons.TablerIcons
import compose.icons.tablericons.ArrowDownRight
import compose.icons.tablericons.Coin
import compose.icons.tablericons.Receipt
import compose.icons.tablericons.Trash
import compose.icons.tablericons.TrendingUp
import mx.nexum.app.core.ui.NexumEmptyState
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.formatMoney
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.ui.theme.NexumTheme

private enum class MovementFilter(val label: String, val type: String?) {
    ALL("Todos", null),
    INCOME("Ingresos", "income"),
    EXPENSE("Gastos", "expense"),
    SAVING("Ahorros", "saving")
}

@Composable
fun MovementsScreen(
    state: MovementsListUiState,
    onIntent: (MovementsListIntent) -> Unit,
    configuredBudgets: List<String> = emptyList(),
    requestAddMovement: Boolean = false,
    onAddMovementConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<MovementOleada2Dto?>(null) }
    var filter by remember { mutableStateOf(MovementFilter.ALL) }

    LaunchedEffect(requestAddMovement) {
        if (requestAddMovement) {
            showAddDialog = true
            onAddMovementConsumed()
        }
    }
    var conceptInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var selectedBudgetInput by remember { mutableStateOf<String?>(null) }
    var categoryInput by remember { mutableStateOf("comida") }
    var typeInput by remember { mutableStateOf("expense") }

    val canonicalCategories = listOf("comida", "servicios", "transporte", "vivienda", "salud", "otros")
    val visible = state.movements.filter { filter.type == null || it.type.lowercase() == filter.type }
    val grouped = visible.groupBy { it.occurredAt.take(10) }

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
            Column(modifier = Modifier.padding(end = 56.dp)) {
                Text(
                    text = "HISTORIAL DE MOVIMIENTOS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Movimientos",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                MovementFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            state.errorMessage?.let { err ->
                NexumErrorState(
                    message = err,
                    modifier = Modifier.padding(bottom = 12.dp),
                    onRetry = { onIntent(MovementsListIntent.LoadMovements) }
                )
            }

            if (state.isLoading) {
                NexumLoading(label = "Cargando movimientos…")
            } else if (visible.isEmpty()) {
                NexumEmptyState(
                    icon = TablerIcons.Receipt,
                    title = if (state.movements.isEmpty()) "Aún no tienes movimientos" else "Sin resultados en este filtro",
                    message = if (state.movements.isEmpty()) {
                        "No tienes movimientos registrados. Toca el botón + para agregar tu primer movimiento."
                    } else {
                        "Prueba con otro filtro para ver tus movimientos."
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    grouped.forEach { (day, dayMovements) ->
                        item(key = "day-$day") {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(dayMovements, key = { it.id }) { movement ->
                            MovementItemCard(
                                movement = movement,
                                onDelete = { pendingDelete = movement }
                            )
                        }
                    }
                }
            }
        }

        // FAB to add real movement
        FloatingActionButton(
            onClick = { showAddDialog = true },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nuevo Movimiento")
        }

        pendingDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { pendingDelete = null },
                title = { Text("Eliminar movimiento", fontWeight = FontWeight.Bold) },
                text = { Text("¿Eliminar «${target.description}»? Esta acción actualizará tus saldos.") },
                confirmButton = {
                    Button(onClick = {
                        onIntent(MovementsListIntent.DeleteMovement(target.id))
                        pendingDelete = null
                    }) { Text("Eliminar") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") }
                }
            )
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Nuevo Movimiento", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        OutlinedTextField(
                            value = conceptInput,
                            onValueChange = { conceptInput = it },
                            label = { Text("Concepto o Descripción") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it },
                            label = { Text("Monto (ej. 125.50)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // 1. Independent Budget Selector (Optional)
                        if (configuredBudgets.isNotEmpty()) {
                            Text(
                                text = "1. Presupuesto Creado (Opcional):",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                val noneSelected = selectedBudgetInput == null
                                FilterChip(
                                    selected = noneSelected,
                                    onClick = { selectedBudgetInput = null },
                                    label = { Text("Ninguno", style = MaterialTheme.typography.labelSmall) }
                                )
                                configuredBudgets.forEach { budgetId ->
                                    val isSelected = selectedBudgetInput == budgetId
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            selectedBudgetInput = budgetId
                                            categoryInput = CategoryNormalizer.normalize(budgetId)
                                        },
                                        label = {
                                            Text(
                                                text = CategoryLabelFormatter.format(budgetId),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        // 2. Independent Catalog Category Selector
                        Text(
                            text = "2. Categoría Independiente (Catálogo):",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            canonicalCategories.forEach { cat ->
                                val isSelected = categoryInput == cat && selectedBudgetInput == null
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        categoryInput = cat
                                        selectedBudgetInput = null
                                    },
                                    label = {
                                        Text(
                                            text = CategoryLabelFormatter.format(cat),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = typeInput == "income",
                                onClick = { typeInput = "income" },
                                label = { Text("Ingreso") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = typeInput == "expense",
                                onClick = { typeInput = "expense" },
                                label = { Text("Gasto") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSaving,
                        onClick = {
                            if (conceptInput.isNotBlank() && amountInput.isNotBlank()) {
                                val targetCat = selectedBudgetInput?.ifBlank { null } ?: categoryInput.trim().lowercase().ifBlank { "otros" }
                                onIntent(MovementsListIntent.CreateMovement(conceptInput.trim(), amountInput.trim(), targetCat, typeInput))
                            }
                            showAddDialog = false
                            conceptInput = ""
                            amountInput = ""
                            selectedBudgetInput = null
                        }
                    ) {
                        Text("Registrar en Servidor")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

private data class MovementAmountStyle(val accent: Color, val prefix: String)

private fun movementIcon(type: String): ImageVector = when (type.lowercase()) {
    "income" -> TablerIcons.TrendingUp
    "expense" -> TablerIcons.ArrowDownRight
    "saving" -> TablerIcons.Coin
    else -> TablerIcons.Receipt
}

@Composable
private fun MovementItemCard(
    movement: MovementOleada2Dto,
    onDelete: () -> Unit
) {
    val style = when (movement.type.lowercase()) {
        "income" -> MovementAmountStyle(MaterialTheme.colorScheme.tertiary, "+")
        "expense" -> MovementAmountStyle(MaterialTheme.colorScheme.error, "-")
        "saving" -> MovementAmountStyle(MaterialTheme.colorScheme.secondary, "")
        else -> MovementAmountStyle(MaterialTheme.colorScheme.onSurfaceVariant, "")
    }
    val amountText = movement.amount.toDoubleOrNull()?.let { formatMoney(it) } ?: "$${movement.amount}"
    SkeuomorphicCard(accentColor = style.accent) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexumIconBadge(icon = movementIcon(movement.type), tint = style.accent)
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movement.description,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${CategoryLabelFormatter.format(movement.categoryId)} • ${movement.occurredAt.take(10)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "${style.prefix}$amountText",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = style.accent,
                maxLines = 1
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = TablerIcons.Trash,
                    contentDescription = "Eliminar movimiento",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MovementsPreview() {
    NexumTheme {
        MovementsScreen(
            state = MovementsListUiState(),
            onIntent = {}
        )
    }
}
