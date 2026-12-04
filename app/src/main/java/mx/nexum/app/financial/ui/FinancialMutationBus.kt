package mx.nexum.app.financial.ui

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Tipo de mutación financiera confirmada por el backend. */
enum class MutationKind { MOVEMENT, INCOME, RECURRING, RECURRING_PAYMENT, GOAL, CONTRIBUTION, BUDGETS, CONNECTIVITY }

/** [source] identifica a la pantalla/ViewModel que originó el cambio para no recargarla innecesariamente. */
data class FinancialMutation(val kind: MutationKind, val source: String)

/**
 * Canal único de propagación de estado financiero. Solo se publica tras una confirmación real del backend
 * (HTTP exitoso); no hay polling. [reset] se invoca al cerrar sesión para descartar eventos de la sesión anterior.
 */
object FinancialMutationBus {
    private var flow = MutableSharedFlow<FinancialMutation>(extraBufferCapacity = 32, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    val events: SharedFlow<FinancialMutation> get() = flow.asSharedFlow()

    fun publish(kind: MutationKind, source: String) {
        flow.tryEmit(FinancialMutation(kind, source))
    }

    fun reset() {
        flow = MutableSharedFlow(extraBufferCapacity = 32, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    }
}
