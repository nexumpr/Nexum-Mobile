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
    var editLimitInput by remember { mutableStateOf("") }

    val periods = listOf("2026-12", "2026-11", "2026-10")
    val canonicalCategories = listOf("comida", "servicios", "transporte", "vivienda", "salud", "otros")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Ambient Cyber Glow
        Box(
            modifier = Modifier
                .size(350.dp)
                .align(Alignment.TopStart)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PRESUPUESTOS Y CONSUMO",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Period Selector Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                periods.forEach { period ->
                    val isSelected = state.period == period
                    FilterChip(
                        selected = isSelected,
                        onClick = { onIntent(BudgetsIntent.PeriodChanged(period)) },
                        label = {
                            Text(
                                text = if (period == "2026-12") "$period (Actual)" else period,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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
            } else if (state.budgetUsageItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No tienes presupuestos configurados para ${state.period}.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Toca el botón + para configurar un límite de presupuesto.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(state.budgetUsageItems) { usage ->
                        BudgetUsageCard(
                            usage = usage,
                            onAddExpense = { addingExpenseBudgetCategory = usage.categoryId },
                            onEditBudget = {
                                editingBudgetCategory = usage.categoryId
                                editLimitInput = usage.limitAmount
                            },
                            onDeleteBudget = { onIntent(BudgetsIntent.DeleteBudget(usage.categoryId)) }
                        )
                    }
                }
            }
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

    SkeuomorphicCard(accentColor = if (isExceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isExceeded) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "⚠️ ¡PRESUPUESTO EXCEDIDO EN $${String.format(java.util.Locale.US, "%.2f", used - limit)} MXN!",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CategoryLabelFormatter.format(usage.categoryId).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Consumo: $${usage.usedAmount} de $${usage.limitAmount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isExceeded || progress >= 0.9f) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$displayPercent%",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isExceeded || progress >= 0.9f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = if (isExceeded || progress >= 0.9f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row (Clear & Prominent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onAddExpense,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("➕ Gasto", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onEditBudget,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("✏️ Editar", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onDeleteBudget,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("🗑️ Borrar", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
