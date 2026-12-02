package mx.nexum.app.financial.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import mx.nexum.app.financial.data.dto.CategoryDto
import mx.nexum.app.financial.data.dto.VoiceParseResponse

@Composable
fun VoiceAssistantDialog(
    state: RegisterMovementUiState,
    onDismiss: () -> Unit,
    onParseVoice: (String, (VoiceParseResponse?, String?) -> Unit) -> Unit,
    onIntent: (RegisterMovementIntent) -> Unit,
    configuredBudgets: List<String> = emptyList()
) {
    var voiceText by remember { mutableStateOf("") }
    var isParsing by remember { mutableStateOf(false) }
    var parseError by remember { mutableStateOf<String?>(null) }
    var voiceFallbackVisible by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val speechAvailable = remember(context) {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .resolveActivity(context.packageManager) != null
    }
    val showSpeechUnavailable = !speechAvailable || voiceFallbackVisible

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) {
                voiceText = results[0]
                parseError = null
                voiceFallbackVisible = false
                return@rememberLauncherForActivityResult
            }
        }
        voiceFallbackVisible = true
        parseError = "Dictado cancelado o no disponible; escribe el texto manualmente."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Asistente de voz",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (showSpeechUnavailable) {
                        "Micrófono no disponible o permiso denegado: escribe el texto manualmente; la app sigue utilizable."
                    } else {
                        "Presiona 'Hablar ahora' para dictar en es-MX o escribe el texto manualmente."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = voiceText,
                    onValueChange = {
                        voiceText = it
                        parseError = null
                    },
                    label = { Text("Texto transcrito (1–500 caracteres)") },
                    singleLine = false,
                    maxLines = 3,
                    enabled = !isParsing && !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Dicta tu movimiento financiero...")
                            }
                            try {
                                speechRecognizerLauncher.launch(intent)
                            } catch (_: Exception) {
                                voiceFallbackVisible = true
                                parseError = "Dictado cancelado o no disponible; escribe el texto manualmente."
                            }
                        },
                        enabled = speechAvailable && !isParsing && !state.isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Hablar ahora")
                    }
                }

                if (isParsing || state.isSaving) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (isParsing) " Interpretando texto..." else " Guardando movimiento...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                parseError?.let { error ->
                    Text(
                        text = "Error: $error",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (state.isVoiceDraft) {
                    state.voiceNotice?.let { notice ->
                        Text(
                            text = notice,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Revisión editable", fontWeight = FontWeight.Bold)

                            OutlinedTextField(
                                value = state.description,
                                onValueChange = { onIntent(RegisterMovementIntent.DescriptionChanged(it)) },
                                label = { Text("Descripción (1–120)") },
                                singleLine = true,
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            )
                            state.fieldErrors[MovementField.DESCRIPTION]?.let {
                                FieldError(it)
                            }

                            OutlinedTextField(
                                value = state.amount,
                                onValueChange = { onIntent(RegisterMovementIntent.AmountChanged(it)) },
                                label = { Text("Monto MXN (0.00)") },
                                singleLine = true,
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            )
                            state.fieldErrors[MovementField.AMOUNT]?.let {
                                FieldError(it)
                            }

                            // 1. Independent Section: Presupuesto Creado (Opcional)
                            if (configuredBudgets.isNotEmpty()) {
                                Text(
                                    text = "1. Presupuesto Creado (Opcional):",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    val isNone = !configuredBudgets.contains(state.categoryId)
                                    FilterChip(
                                        selected = isNone,
                                        onClick = { onIntent(RegisterMovementIntent.CategoryChanged("comida")) },
                                        label = { Text("Ninguno", style = MaterialTheme.typography.labelSmall) }
                                    )
                                    configuredBudgets.forEach { budgetId ->
                                        val isSelected = CategoryNormalizer.normalize(state.categoryId) == CategoryNormalizer.normalize(budgetId)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                val normBud = CategoryNormalizer.normalize(budgetId)
                                                onIntent(RegisterMovementIntent.CategoryChanged(normBud))
                                                onIntent(RegisterMovementIntent.TypeChanged("expense"))
                                            },
                                            label = {
                                                Text(
                                                    text = "📌 ${CategoryLabelFormatter.format(budgetId)}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            // 2. Independent Section: Categoría del Catálogo
                            Text(
                                text = "2. Categoría Independiente (Catálogo):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                val canonicalCategories = listOf("comida", "servicios", "transporte", "vivienda", "salud", "otros")
                                canonicalCategories.forEach { cat ->
                                    val isSelected = CategoryNormalizer.normalize(state.categoryId) == cat
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            onIntent(RegisterMovementIntent.CategoryChanged(cat))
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

                            // 3. Independent Section: Tipo de Movimiento
                            Text(
                                text = "3. Tipo de Movimiento:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { onIntent(RegisterMovementIntent.TypeChanged("expense")) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (state.type == "expense") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Gasto", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = { onIntent(RegisterMovementIntent.TypeChanged("income")) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (state.type == "income") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Ingreso", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = { onIntent(RegisterMovementIntent.TypeChanged("saving")) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (state.type == "saving") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Ahorro", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            val selectedCategory = state.categories.firstOrNull { CategoryNormalizer.normalize(it.id) == CategoryNormalizer.normalize(state.categoryId) }
                            Button(
                                onClick = { categoryMenuExpanded = true },
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(selectedCategory?.name ?: "Catálogo Completo: ${CategoryLabelFormatter.format(state.categoryId).uppercase()}")
                            }
                            DropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false }
                            ) {
                                state.categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text("${category.name} · ${category.id}") },
                                        onClick = {
                                            onIntent(RegisterMovementIntent.CategoryChanged(category.id))
                                            onIntent(
                                                RegisterMovementIntent.TypeChanged(
                                                    movementTypeForCategory(category)
                                                )
                                            )
                                            categoryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                            state.fieldErrors[MovementField.CATEGORY]?.let {
                                FieldError(it)
                            }

                            state.fieldErrors[MovementField.TYPE]?.let {
                                FieldError(it)
                            }

                            OutlinedTextField(
                                value = state.occurredAt,
                                onValueChange = { onIntent(RegisterMovementIntent.OccurredAtChanged(it)) },
                                label = { Text("Fecha RFC3339 UTC") },
                                singleLine = true,
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            )
                            state.fieldErrors[MovementField.OCCURRED_AT]?.let {
                                FieldError(it)
                            }

                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Ningún movimiento se guarda hasta que confirmes explícitamente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (state.isVoiceDraft) {
                Button(
                    onClick = { onIntent(RegisterMovementIntent.Save) },
                    enabled = state.canConfirmMovement,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Confirmar y guardar", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = {
                        val validationError = VoiceTextValidator.validate(voiceText)
                            ?: VoiceTextModerator.moderate(voiceText)
                        if (validationError != null) {
                            parseError = validationError
                            return@Button
                        }
                        isParsing = true
                        parseError = null
                        val text = voiceText.trim()
                        onParseVoice(text) { response, error ->
                            isParsing = false
                            if (response != null) {
                                onIntent(
                                    RegisterMovementIntent.ApplyVoiceDraft(
                                        response = response,
                                        sourceText = text
                                    )
                                )
                            } else {
                                parseError = error ?: "No fue posible interpretar el texto."
                            }
                        }
                    },
                    enabled = !isParsing && !state.isSaving
                ) {
                    Text("Interpretar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun FieldError(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall
    )
}

internal fun movementTypeForCategory(category: CategoryDto): String {
    val declared = category.type?.trim()?.lowercase()
    if (declared == "income" || declared == "saving" || declared == "expense") return declared
    val name = category.name.trim().lowercase()
    return when {
        name == "ingreso" || name == "ingresos" ||
            category.id.contains("income", ignoreCase = true) -> "income"

        name == "ahorro" || name == "ahorros" ||
            category.id.contains("saving", ignoreCase = true) -> "saving"

        else -> "expense"
    }
}
