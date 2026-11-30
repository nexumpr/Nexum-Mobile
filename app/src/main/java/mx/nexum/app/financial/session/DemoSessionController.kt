package mx.nexum.app.financial.session

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import mx.nexum.app.core.di.DefaultAppContainer
import mx.nexum.app.financial.data.DemoModeGate

data class DemoSessionState(
    val active: Boolean = false,
    val guest: Boolean = false,
    val scope: String = "sandbox"
)

enum class DemoExitTarget { LOGIN, REGISTER }

class DemoSessionController {
    private val mutableState = MutableStateFlow(DemoSessionState())
    val state: StateFlow<DemoSessionState> = mutableState.asStateFlow()

    private var boundGate: DemoModeGate? = null

    val isActive: Boolean get() = mutableState.value.active
    val isGuest: Boolean get() = mutableState.value.guest

    fun bindGate(gate: DemoModeGate) {
        boundGate = gate
        if (mutableState.value.active) gate.activate() else gate.deactivate()
    }

    fun startGuestDemo() {
        mutableState.value = DemoSessionState(active = true, guest = true)
        boundGate?.activate()
    }

    fun startSettingsDemo() {
        mutableState.value = DemoSessionState(active = true, guest = false)
        boundGate?.activate()
    }

    fun exit(requestedTarget: DemoExitTarget? = DemoExitTarget.LOGIN): DemoExitTarget? {
        val wasGuest = mutableState.value.guest
        boundGate?.deactivate()
        mutableState.value = DemoSessionState()
        return if (wasGuest) requestedTarget ?: DemoExitTarget.LOGIN else null
    }
}

@Composable
fun rememberDemoSession(context: Context): DemoSessionController = remember {
    (context.applicationContext as? DefaultAppContainer)?.demoSession ?: DemoSessionController()
}
