package mx.nexum.app.financial.ui

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import compose.icons.TablerIcons
import compose.icons.tablericons.Trash
import compose.icons.tablericons.Pencil
import compose.icons.tablericons.Plus
import compose.icons.tablericons.History
import compose.icons.tablericons.Coin
import compose.icons.tablericons.Target
import mx.nexum.app.core.ui.NexumEmptyState
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumHeroCard
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumPill
import mx.nexum.app.core.ui.NexumCloseOnSuccess
import mx.nexum.app.core.ui.NexumProgressBar
import mx.nexum.app.core.ui.formatMoney
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun GoalsScreen(
    state: GoalsUiState,
    onIntent: (GoalsIntent) -> Unit,
    celebrationKey: Int = 0,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var targetInput by remember { mutableStateOf("") }
    var initialSavedInput by remember { mutableStateOf("") }
    var targetDateInput by remember { mutableStateOf(java.time.LocalDate.now().plusYears(1).toString()) }
    var editingGoal by remember { mutableStateOf<GoalOleada2Dto?>(null) }
    var deletingGoal by remember { mutableStateOf<GoalOleada2Dto?>(null) }
    var reversing by remember { mutableStateOf<mx.nexum.app.financial.data.dto.ContributionDto?>(null) }
    var reasonInput by remember { mutableStateOf("") }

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
                    text = "METAS DE AHORRO",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Metas",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.height(8.dp))
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mx.nexum.app.core.ui.NexumPrimaryCompactButton(
                    text = "Aporte múltiple",
                    icon = TablerIcons.Plus,
                    onClick = { onIntent(GoalsIntent.OpenMultiContributionDialog) },
                    modifier = Modifier.semantics { contentDescription = "Aportar a varias metas" }
                )
                mx.nexum.app.core.ui.NexumSecondaryCompactButton(
                    text = "Historial",
                    icon = TablerIcons.History,
                    onClick = { onIntent(GoalsIntent.OpenHistory) },
                    modifier = Modifier.semantics { contentDescription = "Historial de aportaciones" }
                )
            }
            Spacer(Modifier.height(10.dp))

            state.errorMessage?.let { err ->
                NexumErrorState(
                    message = err,
                    modifier = Modifier.padding(bottom = 12.dp),
                    onRetry = { onIntent(GoalsIntent.LoadGoals) }
                )
            }

            if (state.isLoading) {
                NexumLoading(label = "Cargando metas…")
            } else if (state.goals.isEmpty()) {
                NexumEmptyState(
                    icon = TablerIcons.Target,
                    title = "Aún no tienes metas",
                    message = "No tienes metas de ahorro registradas. Toca el botón + para crear tu primera meta."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    item(key = "goals-total") { GoalsTotalCard(state.goals) }
                    items(state.goals, key = { it.id }) { goal ->
                        GoalCard(
                            goal = goal,
                            onContribute = { goalId -> onIntent(GoalsIntent.OpenContributionDialog(goalId)) },
                            onEdit = { editingGoal = goal },
                            onDelete = { deletingGoal = goal },
                            onOpen = { onIntent(GoalsIntent.OpenGoalDetail(goal.id)) }
                        )
                    }
                }
            }
        }

        // FAB to add real goal
        FloatingActionButton(
            onClick = { showAddDialog = true },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nueva Meta de Ahorro")
        }

        if (showAddDialog) {
            NexumCloseOnSuccess(state.successCount) {
                showAddDialog = false
                nameInput = ""
                targetInput = ""
                initialSavedInput = ""
                targetDateInput = java.time.LocalDate.now().plusYears(1).toString()
            }
            AlertDialog(
                onDismissRequest = { if (!state.isCreating) showAddDialog = false },
                title = { Text("Nueva Meta de Ahorro", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Nombre de la meta") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = targetInput,
                            onValueChange = { targetInput = it },
                            label = { Text("Monto Objetivo (ej. 12000.00)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = initialSavedInput,
                            onValueChange = { initialSavedInput = it },
                            label = { Text("Ahorro Inicial (ej. 500.00)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = targetDateInput,
                            onValueChange = { targetDateInput = it },
                            label = { Text("Fecha objetivo (AAAA-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isCreating && nameInput.isNotBlank() && targetInput.isNotBlank(),
                        onClick = {
                            onIntent(GoalsIntent.CreateGoal(nameInput.trim(), targetInput.trim(), initialSavedInput.trim(), targetDateInput.trim()))
                        }
                    ) {
                        Text(if (state.isCreating) "Creando…" else "Crear meta")
                    }
                },
                dismissButton = {
                    TextButton(enabled = !state.isCreating, onClick = { showAddDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        editingGoal?.let { goal ->
            var editName by remember(goal.id) { mutableStateOf(goal.name) }
            var editTarget by remember(goal.id) { mutableStateOf(goal.targetAmount) }
            var editDate by remember(goal.id) { mutableStateOf(mx.nexum.app.core.ui.DateFormats.formatCalendarDate(goal.targetDate)) }
            NexumCloseOnSuccess(state.successCount) { editingGoal = null }
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) editingGoal = null },
                title = { Text("Editar meta", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                        OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Nombre de la meta") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(
                            value = editTarget,
                            onValueChange = { editTarget = it },
                            label = { Text("Monto objetivo") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(value = editDate, onValueChange = { editDate = it }, label = { Text("Fecha objetivo (AAAA-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting && editName.isNotBlank() && editTarget.isNotBlank(),
                        onClick = { onIntent(GoalsIntent.EditGoal(goal.id, editName, editTarget, editDate)) }
                    ) { Text(if (state.isSubmitting) "Guardando…" else "Guardar cambios") }
                },
                dismissButton = { TextButton(enabled = !state.isSubmitting, onClick = { editingGoal = null }) { Text("Cancelar") } }
            )
        }

        deletingGoal?.let { goal ->
            NexumCloseOnSuccess(state.successCount) { deletingGoal = null }
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) deletingGoal = null },
                title = { Text("Eliminar meta", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("¿Eliminar la meta «${goal.name}»? Esta acción no se puede deshacer.")
                        state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = { onIntent(GoalsIntent.DeleteGoal(goal.id)) }
                    ) { Text(if (state.isSubmitting) "Eliminando…" else "Eliminar", color = MaterialTheme.colorScheme.onError) }
                },
                dismissButton = { TextButton(enabled = !state.isSubmitting, onClick = { deletingGoal = null }) { Text("Cancelar") } }
            )
        }

        if (state.showHistory) {
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) onIntent(GoalsIntent.CloseHistory) },
                title = { Text("Historial de aportaciones", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                        when {
                            state.historyLoading -> Text("Cargando…", style = MaterialTheme.typography.bodySmall)
                            state.historyError != null -> Text(state.historyError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            state.contributions.isEmpty() -> Text("Aún no tienes aportaciones registradas.", style = MaterialTheme.typography.bodySmall)
                            else -> state.contributions.forEach { c ->
                                ContributionHistoryCard(
                                    c = c,
                                    goals = state.goals,
                                    onDetail = { onIntent(GoalsIntent.OpenContributionDetail(c.id)) },
                                    onReverse = { reversing = c; reasonInput = "" }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Row {
                        if (state.historyNextCursor != null) {
                            TextButton(enabled = !state.historyLoadingMore, onClick = { onIntent(GoalsIntent.LoadMoreHistory) }) {
                                Text(if (state.historyLoadingMore) "Cargando…" else "Cargar más")
                            }
                        }
                        TextButton(onClick = { onIntent(GoalsIntent.CloseHistory) }) { Text("Cerrar") }
                    }
                }
            )
        }

        state.detailGoal?.let { goal ->
            AlertDialog(
                onDismissRequest = { onIntent(GoalsIntent.CloseGoalDetail) },
                title = { Text(goal.name, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Ahorrado: ${goal.savedAmount.toBigDecimalOrNull()?.let { formatMoney(it) } ?: goal.savedAmount}")
                        Text("Meta: ${goal.targetAmount.toBigDecimalOrNull()?.let { formatMoney(it) } ?: goal.targetAmount} · para el ${mx.nexum.app.core.ui.DateFormats.formatCalendarDate(goal.targetDate)}")
                        Text("Estado: ${when (goal.status.lowercase()) { "active" -> "Activa"; "completed" -> "Completada"; "cancelled", "canceled" -> "Cancelada"; "paused" -> "Pausada"; else -> goal.status }}", style = MaterialTheme.typography.bodySmall)
                        if (state.goalDetailLoading) Text("Actualizando…", style = MaterialTheme.typography.bodySmall)
                        state.goalDetailError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { onIntent(GoalsIntent.OpenGoalHistory(goal.id)) }) { Text("Ver aportaciones") }
                },
                dismissButton = { TextButton(onClick = { onIntent(GoalsIntent.CloseGoalDetail) }) { Text("Cerrar") } }
            )
        }

        state.contributionDetail?.let { c ->
            AlertDialog(
                onDismissRequest = { onIntent(GoalsIntent.CloseContributionDetail) },
                title = { Text("Aportación", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Monto: ${c.amount.toBigDecimalOrNull()?.let { formatMoney(it) } ?: c.amount}")
                        Text("Fecha: ${mx.nexum.app.core.ui.DateFormats.formatInstantDateTime(c.occurredAt)} · ${if (c.status == "reversed") "Revertida" else "Aplicada"}", style = MaterialTheme.typography.bodySmall)
                        c.allocations.forEach { a ->
                            val name = contributionGoalName(state.goals, a.goalId)
                            Text("• $name: ${a.amount.toBigDecimalOrNull()?.let { formatMoney(it) } ?: a.amount}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (state.contributionDetailLoading) Text("Actualizando…", style = MaterialTheme.typography.bodySmall)
                        state.contributionDetailError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    if (c.status != "reversed") TextButton(onClick = { reversing = c; reasonInput = ""; onIntent(GoalsIntent.CloseContributionDetail) }) { Text("Revertir") }
                },
                dismissButton = { TextButton(onClick = { onIntent(GoalsIntent.CloseContributionDetail) }) { Text("Cerrar") } }
            )
        }

        reversing?.let { c ->
            NexumCloseOnSuccess(state.successCount) { reversing = null }
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) reversing = null },
                title = { Text("Revertir aportación", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Se revertirá la aportación de ${mx.nexum.app.core.ui.moneyOrDash(c.amount)} y se corregirá el saldo de tus metas.")
                        OutlinedTextField(value = reasonInput, onValueChange = { reasonInput = it }, label = { Text("Motivo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting && reasonInput.isNotBlank(),
                        onClick = { onIntent(GoalsIntent.ReverseContribution(c.id, reasonInput)) }
                    ) { Text(if (state.isSubmitting) "Revirtiendo…" else "Revertir") }
                },
                dismissButton = { TextButton(enabled = !state.isSubmitting, onClick = { reversing = null }) { Text("Cancelar") } }
            )
        }

        if (state.showContributionDialog) {
            AlertDialog(
                onDismissRequest = { onIntent(GoalsIntent.CloseContributionDialog) },
                title = { Text(if (state.multiContribution) "Aportar a varias metas" else "Aportación a metas", fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (state.multiContribution) {
                            val eligible = state.goals.filter { it.status.equals("active", ignoreCase = true) }
                            state.contributionRows.forEach { row ->
                                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ContributionGoalSelector(
                                            goals = eligible.filter { g ->
                                                g.id == row.goalId || state.contributionRows.none { it.rowId != row.rowId && it.goalId == g.id }
                                            },
                                            loading = state.isLoading,
                                            loadError = state.errorMessage,
                                            selectedGoalId = row.goalId.ifBlank { null },
                                            enabled = !state.isCommitting,
                                            onSelect = { onIntent(GoalsIntent.SelectRowGoal(row.rowId, it)) },
                                            onRetry = { onIntent(GoalsIntent.LoadGoals) }
                                        )
                                        OutlinedTextField(
                                            value = row.amount,
                                            onValueChange = {
                                                onIntent(GoalsIntent.UpdateRowAmount(row.rowId, mx.nexum.app.core.ui.MoneyInput.sanitizeTyping(it)))
                                            },
                                            label = { Text("Importe (MXN)") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            enabled = !state.isCommitting,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (state.contributionRows.size > 1) {
                                            TextButton(
                                                onClick = { onIntent(GoalsIntent.RemoveContributionRow(row.rowId)) },
                                                enabled = !state.isCommitting
                                            ) { Text("Quitar esta meta", maxLines = 1, softWrap = false) }
                                        }
                                    }
                                }
                            }
                            if (state.contributionRows.size < MAX_ALLOCATIONS &&
                                state.contributionRows.size < eligible.size
                            ) {
                                OutlinedButton(
                                    onClick = { onIntent(GoalsIntent.AddContributionRow) },
                                    enabled = !state.isCommitting,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Agregar otra meta", maxLines = 1, softWrap = false) }
                            }
                            PreviewLine(
                                "Total de la aportación",
                                if (state.contributionAmount.isBlank()) "—" else formatMoney(state.contributionAmount.toBigDecimal())
                            )
                        } else {
                            ContributionGoalSelector(
                                goals = state.goals,
                                loading = state.isLoading,
                                loadError = state.errorMessage,
                                selectedGoalId = state.contributionAllocations.keys.singleOrNull(),
                                enabled = !state.isCommitting,
                                onSelect = { onIntent(GoalsIntent.SelectContributionGoal(it)) },
                                onRetry = { onIntent(GoalsIntent.LoadGoals) }
                            )
                            OutlinedTextField(
                                value = state.contributionAmount,
                                onValueChange = {
                                    onIntent(GoalsIntent.UpdateContributionAmount(mx.nexum.app.core.ui.MoneyInput.sanitizeTyping(it)))
                                },
                                label = { Text("Monto (ej. 500 o 100.50)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                enabled = !state.isCommitting,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        state.contributionValidationError?.let { error ->
                            Text(
                                text = "Validación: $error",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        state.contributionError?.let { error ->
                            Text(
                                text = "Error: $error",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        state.contributionPreview?.let { preview ->
                            ContributionPreviewCard(preview = preview, goals = state.goals)
                        }
                        if (state.isPreviewing || state.isCommitting) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onIntent(GoalsIntent.ConfirmContribution) },
                        enabled = state.canConfirmContribution
                    ) {
                        Text(if (state.isCommitting) "Confirmando..." else "Confirmar aportación")
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = { onIntent(GoalsIntent.PreviewContribution) },
                            enabled = !state.isPreviewing && !state.isCommitting
                        ) {
                            Text("Previsualizar")
                        }
                        TextButton(
                            onClick = { onIntent(GoalsIntent.CloseContributionDialog) },
                            enabled = !state.isCommitting
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            )
        }

        PiggyBankCelebration(celebrationKey = celebrationKey)
    }
}

@Composable
private fun GoalsTotalCard(goals: List<GoalOleada2Dto>) {
    val saved = sumExact(goals.map { it.savedAmount })
    val target = sumExact(goals.map { it.targetAmount })
    val progress = if (saved != null && target != null && target.signum() > 0) saved.divide(target, 6, java.math.RoundingMode.HALF_UP).toFloat() else 0f
    NexumHeroCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "AHORRADO EN TUS METAS",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.72f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = saved?.let(::formatMoney) ?: "—",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            NexumProgressBar(progress = progress, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${(progress.coerceIn(0f, 1f) * 100).toInt()}% de ${target?.let(::formatMoney) ?: "—"} en ${goals.size} ${if (goals.size == 1) "meta" else "metas"}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun GoalCard(goal: GoalOleada2Dto, onContribute: (String) -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, onOpen: () -> Unit = {}) {
    val saved = goal.savedAmount.toBigDecimalOrNull()
    val target = goal.targetAmount.toBigDecimalOrNull()
    val rawProgress = if (saved != null && target != null && target.signum() > 0) saved.divide(target, 6, java.math.RoundingMode.HALF_UP).toFloat() else 0f
    val clampedProgress = rawProgress.coerceIn(0f, 1f)
    val displayPercent = (clampedProgress * 100).toInt()

    SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.tertiary, onClick = onOpen) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexumIconBadge(icon = TablerIcons.Target, tint = MaterialTheme.colorScheme.tertiary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (goal.targetDate.isNotBlank()) {
                        Text(
                            text = "Para el ${mx.nexum.app.core.ui.DateFormats.formatCalendarDate(goal.targetDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                NexumPill(text = "$displayPercent%", color = MaterialTheme.colorScheme.tertiary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            NexumProgressBar(progress = clampedProgress, color = MaterialTheme.colorScheme.tertiary, height = 10)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ahorro: ${saved?.let(::formatMoney) ?: "—"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Meta: ${target?.let(::formatMoney) ?: "—"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                mx.nexum.app.core.ui.NexumPrimaryCompactButton(
                    text = "Aportar",
                    icon = TablerIcons.Plus,
                    onClick = { onContribute(goal.id) }
                )
                Spacer(Modifier.weight(1f))
                androidx.compose.material3.IconButton(onClick = onEdit) {
                    Icon(TablerIcons.Pencil, contentDescription = "Editar meta ${goal.name}", tint = MaterialTheme.colorScheme.primary)
                }
                androidx.compose.material3.IconButton(onClick = onDelete) {
                    Icon(TablerIcons.Trash, contentDescription = "Eliminar meta ${goal.name}", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GoalsPreview() {
    NexumTheme {
        GoalsScreen(
            state = GoalsUiState(),
            onIntent = {}
        )
    }
}

/** Suma exacta; null si algún monto es inválido (no se inventa 0). */
internal fun sumExact(values: List<String>): java.math.BigDecimal? {
    var total = java.math.BigDecimal.ZERO
    for (v in values) total = total.add(v.toBigDecimalOrNull() ?: return null)
    return total
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ContributionGoalSelector(
    goals: List<GoalOleada2Dto>,
    loading: Boolean,
    loadError: String?,
    selectedGoalId: String?,
    enabled: Boolean,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    when {
        goals.isEmpty() && loading -> Text("Cargando metas…", style = MaterialTheme.typography.bodySmall)
        goals.isEmpty() && loadError != null -> Column {
            Text(loadError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onRetry) { Text("Reintentar") }
        }
        goals.isEmpty() -> Text("Aún no tienes metas. Crea una para poder aportar.", style = MaterialTheme.typography.bodySmall)
        else -> androidx.compose.material3.ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it && enabled },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = goals.firstOrNull { it.id == selectedGoalId }?.name.orEmpty(),
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                enabled = enabled,
                label = { Text("Meta de destino") },
                placeholder = { Text("Selecciona una meta") },
                trailingIcon = { androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(androidx.compose.material3.ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                goals.forEach { goal ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(goal.name) },
                        onClick = {
                            onSelect(goal.id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContributionPreviewCard(
    preview: mx.nexum.app.financial.data.dto.ContributionPreviewResponse,
    goals: List<GoalOleada2Dto>
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Vista previa", fontWeight = FontWeight.Bold)
            preview.allocations.forEach { allocation ->
                val goal = goals.firstOrNull { it.id == allocation.goalId }
                val projection = goal?.let {
                    mx.nexum.app.financial.domain.goals.ContributionProjection.of(it.targetAmount, it.savedAmount, allocation.amount)
                }
                Text(goal?.name ?: "Meta", fontWeight = FontWeight.SemiBold)
                if (projection == null) {
                    Text("Nueva aportación: ${mx.nexum.app.core.ui.moneyOrDash(allocation.amount)}")
                } else {
                    PreviewLine("Objetivo", formatMoney(projection.target))
                    PreviewLine("Ahorrado actualmente", formatMoney(projection.saved))
                    PreviewLine("Nueva aportación", formatMoney(projection.contribution))
                    PreviewLine("Total ahorrado después", formatMoney(projection.savedAfter))
                    PreviewLine(
                        "Faltante para completar",
                        if (projection.completesGoal) "¡Meta completada!" else formatMoney(projection.remainingAfter)
                    )
                    LinearProgressIndicator(
                        progress = { projection.progressAfterPercent / 100f },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
                    Text(
                        "Progreso proyectado: ${projection.progressAfterPercent}% (hoy ${projection.progressBeforePercent}%)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            PreviewLine("Total de la aportación", mx.nexum.app.core.ui.moneyOrDash(preview.amount))
            val unassigned = preview.remaining.toBigDecimalOrNull()
            if (unassigned != null && unassigned.signum() != 0) {
                PreviewLine("Importe sin asignar", formatMoney(unassigned))
            }
        }
    }
}

@Composable
private fun PreviewLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}


/** Nombre real de la meta; si ya no está disponible no se inventa ninguno. */
internal fun contributionGoalName(goals: List<GoalOleada2Dto>, goalId: String): String =
    goals.firstOrNull { it.id == goalId }?.name ?: "Meta no disponible"

@Composable
private fun ContributionHistoryCard(
    c: mx.nexum.app.financial.data.dto.ContributionDto,
    goals: List<GoalOleada2Dto>,
    onDetail: () -> Unit,
    onReverse: () -> Unit
) {
    val reversed = c.status == "reversed"
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(TablerIcons.Coin, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        mx.nexum.app.core.ui.moneyOrDash(c.amount),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        textDecoration = if (reversed) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                    )
                    Text(
                        mx.nexum.app.core.ui.DateFormats.formatInstantDateTime(c.occurredAt),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = if (reversed) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        if (reversed) "Revertida" else "Aplicada",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false,
                        color = if (reversed) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            c.allocations.forEach { a ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(contributionGoalName(goals, a.goalId), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    if (c.allocations.size > 1) Text(mx.nexum.app.core.ui.moneyOrDash(a.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDetail, modifier = Modifier.weight(1f).heightIn(min = 44.dp), shape = RoundedCornerShape(12.dp)) {
                    Text("Ver detalle", maxLines = 1, softWrap = false)
                }
                if (!reversed) {
                    OutlinedButton(
                        onClick = onReverse,
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Revertir", maxLines = 1, softWrap = false) }
                }
            }
        }
    }
}
