package mx.nexum.app.financial.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceTextModeratorTest {

    @Test
    fun permiteTextoFinancieroNeutral() {
        assertNull(VoiceTextModerator.moderate("Pagar 45 pesos de renta"))
        assertNull(VoiceTextModerator.moderate("Café con leche"))
        assertNull(VoiceTextModerator.moderate("Guardar 200 para vacaciones"))
    }

    @Test
    fun rechazaLenguajeOfensivoSintetico() {
        assertNotNull(VoiceTextModerator.moderate("Ese es un idiota"))
        assertNotNull(VoiceTextModerator.moderate("Qué ESTÚPIDO"))
        assertNotNull(VoiceTextModerator.moderate("imbécil!!!"))
    }

    @Test
    fun rechazaAmenazasSinteticas() {
        assertNotNull(VoiceTextModerator.moderate("Voy a matar al cobrador"))
        assertNotNull(VoiceTextModerator.moderate("Amenazar al vecino"))
        assertNotNull(VoiceTextModerator.moderate("atacar la cuenta"))
    }

    @Test
    fun mensajeDeRechazoNoRepiteContenidoDelUsuario() {
        val message = VoiceTextModerator.moderate("ODYIO, idiota")
        assertNotNull(message)
        assertFalse(message!!.contains("idiota", ignoreCase = true))
        assertFalse(message.contains("odio", ignoreCase = true))
    }
}
