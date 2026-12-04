package mx.nexum.app.core.offline

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OfflineStatus(
    /** La API no se pudo alcanzar (sin red o servicio caído); se están mostrando datos guardados. */
    val isOffline: Boolean = false,
    /** Última respuesta real del servidor (milisegundos epoch). */
    val lastLiveSyncMillis: Long? = null,
    /** Alguna consulta no tenía datos guardados mientras no había conexión. */
    val hasMissingData: Boolean = false
)

const val OFFLINE_WRITE_MESSAGE = "Necesitas conexión a Internet para realizar esta operación."
const val OFFLINE_NO_DATA_MESSAGE = "No hay información disponible sin conexión."

class OfflineStateHolder {
    private val mutable = MutableStateFlow(OfflineStatus())
    val status: StateFlow<OfflineStatus> = mutable.asStateFlow()
    private val blocked = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val writeBlocked: SharedFlow<Unit> = blocked.asSharedFlow()

    fun markOffline(missingData: Boolean = false) = mutable.update { it.copy(isOffline = true, hasMissingData = it.hasMissingData || missingData) }
    fun markOnline(nowMillis: Long) = mutable.update { OfflineStatus(isOffline = false, lastLiveSyncMillis = nowMillis, hasMissingData = false) }
    fun notifyWriteBlocked() { blocked.tryEmit(Unit) }
    fun reset() { mutable.value = OfflineStatus() }
}

/** Una escritura que requiere servidor no se intenta ni se simula cuando no hay red. */
class OfflineWriteBlockedException : java.io.IOException(OFFLINE_WRITE_MESSAGE)
