package mx.nexum.app.financial.data

import kotlin.jvm.Volatile

class DemoModeGate {
    @Volatile
    private var active: Boolean = false

    suspend fun isBlocked(): Boolean = active

    fun activate() {
        active = true
    }

    fun deactivate() {
        active = false
    }

    fun clear() {
        deactivate()
    }
}
