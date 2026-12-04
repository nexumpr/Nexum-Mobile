package mx.nexum.app.financial.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.KeyboardType
import compose.icons.TablerIcons
import compose.icons.tablericons.Microphone
import mx.nexum.app.core.ui.NexumIconBadge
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
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NexumIconBadge(icon = TablerIcons.Microphone, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text(
                        text = "Asistente de voz",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Dicta o escribe tu movimiento",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (showSpeechUnavailable) {
                        "Micrófono no disponible o permiso denegado: escribe el texto manualmente; la app sigue utilizable."
                    } else {
                        "Presiona 'Hablar ahora' para dictar en es-MX o escribe el texto manualmente."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!state.isVoiceDraft) {
                    val micEnabled = speechAvailable && !isParsing && !state.isSaving
                    val pulse = rememberInfiniteTransition(label = "MicPulse")
                    val pulseScale by pulse.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.18f,
                        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
                        label = "MicPulseScale"
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(104.dp)) {
                            if (micEnabled) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .graphicsLayer { scaleX = pulseScale; scaleY = pulseScale }
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                )
                            }
                            Surface(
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
                                enabled = micEnabled,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shadowElevation = 6.dp,
                                modifier = Modifier.size(68.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = TablerIcons.Microphone,
                                        contentDescription = "Hablar ahora",
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Hablar ahora",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (micEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Ejemplo: «Gasté 250 pesos en comida» (la categoría la eliges tú)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = voiceText,
                    onValueChange = {
                        voiceText = it
                        parseError = null
                        onIntent(RegisterMovementIntent.VoiceTextChanged(it))
                    },
                    label = { Text("Texto transcrito") },
                    singleLine = false,
                    maxLines = 3,
                    enabled = !isParsing && !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )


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
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Revisa y confirma", fontWeight = FontWeight.Bold)

                            OutlinedTextField(
                                value = state.description,
                                onValueChange = { onIntent(RegisterMovementIntent.DescriptionChanged(it)) },
                                label = { Text("Descripción") },
                                supportingText = { Text("Puedes editarla (máx. 120 caracteres)") },
                                singleLine = true,
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            )
                            state.fieldErrors[MovementField.DESCRIPTION]?.let { FieldError(it) }

                            OutlinedTextField(
                                value = state.amount,
                                onValueChange = {
                                    onIntent(RegisterMovementIntent.AmountChanged(mx.nexum.app.core.ui.MoneyInput.sanitizeTyping(it)))
                                },
                                label = { Text("Monto en MXN") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            )
                            state.fieldErrors[MovementField.AMOUNT]?.let { FieldError(it) }

                            Text("Tipo de movimiento", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf("expense" to "Gasto", "income" to "Ingreso", "saving" to "Ahorro").forEach { (value, label) ->
                                    FilterChip(
                                        selected = state.type == value,
                                        onClick = { onIntent(RegisterMovementIntent.TypeChanged(value)) },
                                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            state.fieldErrors[MovementField.TYPE]?.let { FieldError(it) }

                            val compatibleCategories = state.categories.filter {
                                it.isActive && (it.type == null || it.type.equals(state.type, ignoreCase = true))
                            }
                            ReviewDropdown(
                                label = "Categoría",
                                selectedText = compatibleCategories.firstOrNull { it.id == state.categoryId }?.name.orEmpty(),
                                placeholder = if (compatibleCategories.isEmpty()) "No hay categorías disponibles" else "Selecciona una categoría",
                                options = compatibleCategories.map { it.id to it.name },
                                enabled = !state.isSaving && compatibleCategories.isNotEmpty(),
                                onSelect = { id ->
                                    val category = compatibleCategories.first { it.id == id }
                                    if (category.type != null) {
                                        onIntent(RegisterMovementIntent.TypeChanged(movementTypeForCategory(category)))
                                    }
                                    onIntent(RegisterMovementIntent.CategoryChanged(category.id))
                                }
                            )
                            state.fieldErrors[MovementField.CATEGORY]?.let { FieldError(it) }

                            // El presupuesto se asocia por su categoría (contrato vigente): solo aplica a gastos.
                            if (state.type == "expense" && configuredBudgets.isNotEmpty()) {
                                val budgetOptions = listOf("" to "Ninguno") + configuredBudgets.map { id ->
                                    id to (state.categories.firstOrNull { it.id == id }?.name ?: CategoryLabelFormatter.format(id))
                                }
                                val selectedBudget = configuredBudgets.firstOrNull { it == state.categoryId }.orEmpty()
                                ReviewDropdown(
                                    label = "Presupuesto",
                                    selectedText = budgetOptions.first { it.first == selectedBudget }.second,
                                    placeholder = "Ninguno",
                                    options = budgetOptions,
                                    enabled = !state.isSaving,
                                    onSelect = { id ->
                                        if (id.isNotEmpty()) {
                                            onIntent(RegisterMovementIntent.TypeChanged("expense"))
                                            onIntent(RegisterMovementIntent.CategoryChanged(id))
                                        } else if (selectedBudget.isNotEmpty()) {
                                            onIntent(RegisterMovementIntent.CategoryChanged(""))
                                        }
                                    }
                                )
                            }

                            Text(
                                text = "No se guarda nada hasta que confirmes.",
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
                    shape = RoundedCornerShape(14.dp),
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
                    enabled = !isParsing && !state.isSaving,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Interpretar", fontWeight = FontWeight.Bold)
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

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ReviewDropdown(
    label: String,
    selectedText: String,
    placeholder: String,
    options: List<Pair<String, String>>,
    enabled: Boolean,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.material3.ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it && enabled },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            enabled = enabled,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            trailingIcon = { androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(androidx.compose.material3.ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (id, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onSelect(id); expanded = false })
            }
        }
    }
}
