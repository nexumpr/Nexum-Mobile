package mx.nexum.app.financial.session

import kotlinx.coroutines.runBlocking
import mx.nexum.app.financial.data.DemoModeGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoSessionControllerTest {

    @Test
    fun inicioInvitadoActivaGateEnlazado() = runBlocking {
        val controller = DemoSessionController()
        val gate = DemoModeGate()
        controller.bindGate(gate)
        assertFalse(controller.isActive)
        assertFalse(controller.isGuest)
        assertFalse(gate.isBlocked())

        controller.startGuestDemo()

        assertTrue(controller.isActive)
        assertTrue(controller.isGuest)
        assertTrue(gate.isBlocked())
        assertEquals("sandbox", controller.state.value.scope)
    }

    @Test
    fun inicioDesdeAjustesNoMarcaInvitado() = runBlocking {
        val controller = DemoSessionController()
        val gate = DemoModeGate()
        controller.bindGate(gate)

        controller.startSettingsDemo()

        assertTrue(controller.isActive)
        assertFalse(controller.isGuest)
        assertTrue(gate.isBlocked())
    }

    @Test
    fun salidaDesactivaGateYDevuelveDestinoSoloParaInvitado() = runBlocking {
        val controller = DemoSessionController()
        val gate = DemoModeGate()
        controller.bindGate(gate)

        controller.startGuestDemo()
        assertEquals(DemoExitTarget.REGISTER, controller.exit(DemoExitTarget.REGISTER))

        assertFalse(controller.isActive)
        assertFalse(controller.isGuest)
        assertFalse(gate.isBlocked())

        controller.startSettingsDemo()
        assertNull(controller.exit())
        assertFalse(gate.isBlocked())
    }
}
