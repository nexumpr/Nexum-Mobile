package mx.nexum.app.financial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.financial.data.dto.BudgetUsageDto
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import compose.icons.TablerIcons
import compose.icons.tablericons.AlertCircle
import compose.icons.tablericons.BuildingBank
import compose.icons.tablericons.Pencil
import compose.icons.tablericons.Plus
import compose.icons.tablericons.Trash
import compose.icons.tablericons.Wallet
import mx.nexum.app.core.ui.NexumEmptyState
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumHeroCard
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumProgressBar
import mx.nexum.app.core.ui.formatMoney
import mx.nexum.app.ui.theme.NexumAmber
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun BudgetsScreen(
    state: BudgetsUiState,
    onIntent: (BudgetsIntent) -> Unit,
    onCreateMovement: (categoryId: String, description: String, amount: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var customCategoryInput by remember { mutableStateOf("") }
    var selectedChipCategory by remember { mutableStateOf("comida") }
    var limitInput by remember { mutableStateOf("") }

    var addingExpenseBudgetCategory by remember { mutableStateOf<String?>(null) }
    var expenseConcept by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }

    var editingBudgetCategory by remember { mutableStateOf<String?>(null) }
    var deletingBudgetCategory by remember { mutableStateOf<String?>(null) }
    var editLimitInput by remember { mutableStateOf("") }

    val currentPeriod = remember { java.time.YearMonth.now().toString() }
    val periods = remember(state.period, currentPeriod) {
        val now = java.time.YearMonth.now()
        (listOf(now.toString(), now.minusMonths(1).toString(), now.minusMonths(2).toString()) + state.period).distinct()
    }
    val canonicalCategories = listOf("comida", "servicios", "transporte", "vivienda", "salud", "otros")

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
                    text = "PRESUPUESTOS Y CONSUMO",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Presupuestos",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Period Selector Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                periods.forEach { period ->
                    val isSelected = state.period == period
                    FilterChip(
                        selected = isSelected,
                        onClick = { onIntent(BudgetsIntent.PeriodChanged(period)) },
                        label = {
                            Text(
                                text = if (period == currentPeriod) "$period (Actual)" else period,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            state.errorMessage?.let { err ->
                NexumErrorState(
                    message = err,
                    modifier = Modifier.padding(bottom = 12.dp),
                    onRetry = { onIntent(BudgetsIntent.PeriodChanged(state.period)) }
                )
            }

            if (state.isLoading) {
                NexumLoading(label = "Cargando presupuestos…")
            } else if (state.budgetUsageItems.isEmpty()) {
                NexumEmptyState(
                    icon = TablerIcons.BuildingBank,
                    title = "Sin presupuestos en ${state.period}",
                    message = "No tienes presupuestos configurados para ${state.period}. Toca el botón + para configurar un límite de presupuesto."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    item(key = "total") { BudgetTotalCard(state.budgetUsageItems) }
                    items(state.budgetUsageItems, key = { it.categoryId }) { usage ->
                        BudgetUsageCard(
                            usage = usage,
                            onAddExpense = { addingExpenseBudgetCategory = usage.categoryId },
                            onEditBudget = {
                                editingBudgetCategory = usage.categoryId
                                editLimitInput = usage.limitAmount
                            },
                            onDeleteBudget = { deletingBudgetCategory = usage.categoryId }
                        )
                    }
                }
            }
        }

        deletingBudgetCategory?.let { delCat ->
            AlertDialog(
                onDismissRequest = { deletingBudgetCategory = null },
                title = { Text("Borrar presupuesto", fontWeight = FontWeight.Bold) },
                text = { Text("¿Borrar el presupuesto de ${CategoryLabelFormatter.format(delCat)} en ${state.period}?") },
                confirmButton = {
                    Button(onClick = {
                        onIntent(BudgetsIntent.DeleteBudget(delCat))
                        deletingBudgetCategory = null
                    }) { Text("Borrar") }
                },
                dismissButton = { TextButton(onClick = { deletingBudgetCategory = null }) { Text("Cancelar") } }
            )
        }

        // FAB to add budget limit
        FloatingActionButton(
            onClick = { showAddDialog = true },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nuevo Presupuesto")
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Configurar Presupuesto (${state.period})", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "1. Selecciona la Categoría del Catálogo:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            canonicalCategories.forEach { cat ->
                                val isSelected = customCategoryInput.isBlank() && selectedChipCategory == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedChipCategory = cat
                                        customCategoryInput = ""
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

                        Text(
                            text = "2. O asigna un Nombre Personalizado:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        OutlinedTextField(
                            value = customCategoryInput,
                            onValueChange = { customCategoryInput = it },
                            label = { Text("Nombre / Alias (ej. PC de Miku, Gym)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = limitInput,
                            onValueChange = { limitInput = it },
                            label = { Text("Monto Límite MXN (ej. 1000.00)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val limitVal = limitInput.replace("$", "").trim().toDoubleOrNull() ?: 0.0
                            val formattedLimit = String.format(java.util.Locale.US, "%.2f", limitVal)
                            val finalCat = customCategoryInput.trim().ifBlank { selectedChipCategory.trim().lowercase() }
                            if (finalCat.isNotBlank() && limitVal > 0.0) {
                                onIntent(BudgetsIntent.SaveBudget(finalCat, formattedLimit))
                            }
                            showAddDialog = false
                            customCategoryInput = ""
                            limitInput = ""
                        }
                    ) {
                        Text("Guardar Presupuesto")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Edit Budget Dialog
        editingBudgetCategory?.let { editCat ->
            AlertDialog(
                onDismissRequest = { editingBudgetCategory = null },
                title = { Text("Editar Presupuesto: ${CategoryLabelFormatter.format(editCat)}", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = editLimitInput,
                            onValueChange = { editLimitInput = it },
                            label = { Text("Nuevo Monto Límite MXN (ej. 1500.00)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val lim = editLimitInput.replace("$", "").trim().toDoubleOrNull() ?: 0.0
                            val formatted = String.format(java.util.Locale.US, "%.2f", lim)
                            if (lim > 0.0) {
                                onIntent(BudgetsIntent.SaveBudget(editCat, formatted))
                            }
                            editingBudgetCategory = null
                            editLimitInput = ""
                        }
                    ) {
                        Text("Guardar Cambios")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingBudgetCategory = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Direct Expense Addition Dialog for a Specific Budget
        addingExpenseBudgetCategory?.let { targetCat ->
            AlertDialog(
                onDismissRequest = { addingExpenseBudgetCategory = null },
                title = { Text("Añadir Gasto a: ${CategoryLabelFormatter.format(targetCat)}", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = expenseConcept,
                            onValueChange = { expenseConcept = it },
                            label = { Text("Concepto o Descripción (ej. Piezas de PC)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = expenseAmount,
                            onValueChange = { expenseAmount = it },
                            label = { Text("Monto (ej. 250.00)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (expenseConcept.isNotBlank() && expenseAmount.isNotBlank()) {
                                onCreateMovement(targetCat, expenseConcept.trim(), expenseAmount.trim())
                            }
                            addingExpenseBudgetCategory = null
                            expenseConcept = ""
                            expenseAmount = ""
                        }
                    ) {
                        Text("Registrar Gasto")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { addingExpenseBudgetCategory = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun BudgetTotalCard(items: List<BudgetUsageDto>) {
    val used = items.sumOf { it.usedAmount.toDoubleOrNull() ?: 0.0 }
    val limit = items.sumOf { it.limitAmount.toDoubleOrNull() ?: 0.0 }
    val progress = if (limit > 0) (used / limit).toFloat() else 0f
    NexumHeroCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "TOTAL PRESUPUESTADO",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.72f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatMoney(limit),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            NexumProgressBar(progress = progress, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Consumido ${formatMoney(used)} · Disponible ${formatMoney((limit - used).coerceAtLeast(0.0))}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun BudgetUsageCard(
    usage: BudgetUsageDto,
    onAddExpense: () -> Unit,
    onEditBudget: () -> Unit,
    onDeleteBudget: () -> Unit
) {
    val used = usage.usedAmount.toDoubleOrNull() ?: 0.0
    val limit = usage.limitAmount.toDoubleOrNull() ?: 1.0
    val isExceeded = used > limit
    val rawProgress = if (limit > 0) (used / limit).toFloat() else 0f
    val progress = rawProgress.coerceIn(0f, 1f)
    val displayPercent = String.format(java.util.Locale.US, "%.1f", rawProgress * 100)
    val barColor = when {
        isExceeded || progress >= 0.9f -> MaterialTheme.colorScheme.error
        progress >= 0.7f -> NexumAmber
        else -> MaterialTheme.colorScheme.primary
    }

    SkeuomorphicCard(accentColor = if (isExceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isExceeded) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = TablerIcons.AlertCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Presupuesto excedido en ${formatMoney(used - limit)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NexumIconBadge(icon = TablerIcons.Wallet, tint = barColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CategoryLabelFormatter.format(usage.categoryId),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Consumo: ${formatMoney(used)} de ${formatMoney(limit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = barColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "$displayPercent%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = barColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            NexumProgressBar(progress = progress, color = barColor, height = 10)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onAddExpense,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(TablerIcons.Plus, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gasto", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onEditBudget,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(TablerIcons.Pencil, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Editar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onDeleteBudget,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(TablerIcons.Trash, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Borrar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BudgetsPreview() {
    NexumTheme {
        BudgetsScreen(state = BudgetsUiState(), onIntent = {})
    }
}
