package mx.nexum.app.financial.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import mx.nexum.app.financial.data.dto.VoiceParseResponse

@Composable
fun VoiceAssistantDialog(
    state: RegisterMovementUiState,
    onDismiss: () -> Unit,
    onParseVoice: (String, (VoiceParseResponse?, String?) -> Unit) -> Unit,
    onIntent: (RegisterMovementIntent) -> Unit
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

                            val selectedCategory = state.categories.firstOrNull { it.id == state.categoryId }
                            Button(
                                onClick = { categoryMenuExpanded = true },
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(selectedCategory?.name ?: "Selecciona categoría")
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
                                            categoryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                            state.fieldErrors[MovementField.CATEGORY]?.let {
                                FieldError(it)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("expense", "income", "saving").forEach { type ->
                                    OutlinedButton(
                                        onClick = { onIntent(RegisterMovementIntent.TypeChanged(type)) },
                                        enabled = !state.isSaving,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = when (type) {
                                                "income" -> "Ingreso"
                                                "saving" -> "Ahorro"
                                                else -> "Gasto"
                                            },
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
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
