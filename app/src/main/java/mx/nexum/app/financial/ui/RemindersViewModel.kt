package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.ReminderDto

data class RemindersUiState(
    val reminders: List<ReminderDto> = emptyList(),
    val etags: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val successCount: Int = 0,
    val errorMessage: String? = null,
    val conflictMessage: String? = null
) : UiState

sealed interface RemindersIntent : UiIntent {
    data object LoadReminders : RemindersIntent
    data class CreateReminder(val title: String, val dueAt: String, val frequency: String? = null) : RemindersIntent
    data class EditReminder(val reminderId: String, val version: Int, val title: String, val dueAt: String, val active: Boolean, val frequency: String? = null) : RemindersIntent
    data class DeleteReminder(val reminderId: String) : RemindersIntent
}

sealed interface RemindersEffect : UiEffect {
    data class ShowToast(val message: String) : RemindersEffect
}

@Suppress("unused")
class RemindersViewModel(
    private val financialRepository: FinancialRepository
) : MviViewModel<RemindersUiState, RemindersIntent, RemindersEffect>(RemindersUiState()) {

    var isLoaded = false
        private set

    override fun onIntent(intent: RemindersIntent) {
        when (intent) {
            RemindersIntent.LoadReminders -> loadReminders()
            is RemindersIntent.CreateReminder -> createReminder(intent.title, intent.dueAt, intent.frequency)
            is RemindersIntent.EditReminder -> editReminder(intent.reminderId, intent.title, intent.dueAt, intent.active, intent.frequency)
            is RemindersIntent.DeleteReminder -> deleteReminder(intent.reminderId)
        }
    }

    fun loadReminders() {
        isLoaded = true
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            when (val result = financialRepository.getReminders()) {
                is AuthResult.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            reminders = result.data.items,
                            etags = result.data.items.associate { it.id to "\"v${it.version}\"" }
                        )
                    }
                }
                is AuthResult.Failure -> {
                    setState { copy(isLoading = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    private val pendingKeys = mutableMapOf<String, String>()

    private fun createReminder(title: String, dueAt: String, frequency: String?) {
        if (currentState.isSubmitting) return
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() || cleanTitle.length > 120) {
            setState { copy(errorMessage = "El título debe tener entre 1 y 120 caracteres.") }
            return
        }
        if (runCatching { java.time.Instant.parse(dueAt) }.isFailure) {
            setState { copy(errorMessage = "La fecha del recordatorio no es válida.") }
            return
        }
        viewModelScope.launch {
            setState { copy(isSubmitting = true, errorMessage = null) }
            val signature = "$cleanTitle|$dueAt|$frequency"
            val key = pendingKeys.getOrPut(signature) { "android-rem-" + java.util.UUID.randomUUID().toString() }
            val zone = java.util.TimeZone.getDefault().id
            when (val result = financialRepository.createReminder(cleanTitle, dueAt, zone, frequency, key)) {
                is AuthResult.Success -> {
                    pendingKeys.remove(signature)
                    setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    emitEffect(RemindersEffect.ShowToast("Recordatorio creado."))
                    loadReminders()
                }
                is AuthResult.Failure -> {
                    setState { copy(isSubmitting = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    private fun editReminder(reminderId: String, title: String, dueAt: String, active: Boolean, frequency: String?) {
        if (currentState.isSubmitting) return
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() || cleanTitle.length > 120) {
            setState { copy(errorMessage = "El título debe tener entre 1 y 120 caracteres.") }
            return
        }
        if (runCatching { java.time.Instant.parse(dueAt) }.isFailure) {
            setState { copy(errorMessage = "La fecha del recordatorio no es válida.") }
            return
        }
        viewModelScope.launch {
            val ifMatch = currentState.etags[reminderId]?.takeIf { it.isNotBlank() }
            if (ifMatch == null) {
                loadReminders()
                setState { copy(conflictMessage = "Se cargó la versión vigente. Confirma tu edición para guardar.") }
                return@launch
            }

            setState { copy(isSubmitting = true, errorMessage = null) }
            when (val result = financialRepository.updateReminder(reminderId, ifMatch, cleanTitle, dueAt, active, frequency)) {
                is AuthResult.Success -> {
                    setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    emitEffect(RemindersEffect.ShowToast("Recordatorio actualizado."))
                    loadReminders()
                }
                is AuthResult.Failure -> {
                    if (result.error.kind == AuthErrorKind.CONFLICT || result.error.statusCode == 412) {
                        loadReminders()
                        setState {
                            copy(
                                isSubmitting = false,
                                errorMessage = null,
                                conflictMessage = "El recordatorio fue modificado en el servidor. Se cargó la versión actual; confirma tu edición sobre esa versión."
                            )
                        }
                    } else {
                        setState { copy(isSubmitting = false, errorMessage = result.error.message) }
                    }
                }
            }
        }
    }

    private fun deleteReminder(reminderId: String) {
        if (currentState.isSubmitting) return
        viewModelScope.launch {
            setState { copy(isSubmitting = true, errorMessage = null) }
            when (val result = financialRepository.deleteReminder(reminderId)) {
                is AuthResult.Success -> {
                    setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    emitEffect(RemindersEffect.ShowToast("Recordatorio eliminado."))
                    loadReminders()
                }
                is AuthResult.Failure -> {
                    setState { copy(isSubmitting = false, errorMessage = result.error.message) }
                }
            }
        }
    }
}
