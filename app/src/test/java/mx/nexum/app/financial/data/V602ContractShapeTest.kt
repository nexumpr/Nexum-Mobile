package mx.nexum.app.financial.data

import com.google.gson.Gson
import com.google.gson.JsonParser
import mx.nexum.app.auth.data.network.AuthApiService
import mx.nexum.app.financial.data.dto.AcceptedDto
import mx.nexum.app.financial.data.dto.GoalPatch
import mx.nexum.app.financial.data.dto.QuietHours
import mx.nexum.app.financial.data.dto.UpdateIncomeRequest
import mx.nexum.app.financial.data.dto.UserExportResponse
import mx.nexum.app.financial.data.network.FinancialApiService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.http.Body
import retrofit2.http.Header
import java.io.File
import java.lang.reflect.Method

class V602ContractShapeTest {
    private val gson = Gson()
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    @Test
    fun mutacionesV602ExigenHeaderIfMatch() {
        val methods = listOf(
            named("updateProfile"),
            named("updateIncome"),
            named("updateMovement"),
            named("updateRecurringPayment"),
            named("updateGoal"),
            named("replaceBudgets"),
            named("updateReminder"),
            named("updatePreferences")
        )

        methods.flatten().forEach { method ->
            assertTrue("${method.name} debe tener If-Match", hasHeader(method, "If-Match"))
        }
    }

    @Test
    fun e058NoExigeIfMatchSegunOpenApi() {
        named("updateNotificationPreferences").forEach { method ->
            assertFalse("${method.name} no debe enviar If-Match (E058 no lo exige)", hasHeader(method, "If-Match"))
        }
    }

    @Test
    fun getsV602DeclaranResponseEnLaFuente() {
        val source = sourceOf("financial/data/network/FinancialApiService.kt")
        listOf(
            "getUserProfile",
            "getIncome",
            "getMovementDetail",
            "getRecurringPaymentDetail",
            "getGoalDetail",
            "getBudgets",
            "getPreferences",
            "getNotificationPreferences"
        ).forEach { name ->
            assertTrue("$name debe devolver Response", declaraResponse(source, name))
        }
    }

    @Test
    fun cuerposVaciosYRespuestas204NoDeserializanJson() {
        val financialNoBody = listOf(named("markNotificationRead"), named("markAllNotificationsRead"))
        val authNoBody = authNamed("logout") + authNamed("requestEmailVerification")

        financialNoBody.forEach { methods -> methods.forEach { assertFalse(hasBody(it)) } }
        authNoBody.forEach { assertFalse(hasBody(it)) }

        val source = sourceOf("financial/data/network/FinancialApiService.kt") +
            sourceOf("auth/data/network/AuthApiService.kt")
        listOf(
            "deleteMovement",
            "deleteRecurringPayment",
            "deleteGoalOleada3",
            "deletePushToken",
            "deleteReminder",
            "markAllNotificationsRead",
            "logout",
            "revokeSession"
        ).forEach { name ->
            assertTrue("$name debe devolver Response", declaraResponse(source, name))
        }
    }

    @Test
    fun goalPatchSoloContieneLosCuatroCamposPermitidos() {
        val json = gson.toJson(GoalPatch("Meta", "1000.00", "2026-12-31", "active"))
        val keys = JsonParser.parseString(json).asJsonObject.keySet()
        assertEquals(setOf("name", "targetAmount", "targetDate", "status"), keys)

        assertThrows(IllegalArgumentException::class.java) {
            GoalPatch(status = "saved")
        }
    }

    @Test
    fun incomeRequestUsaDecimalStringYCurrency() {
        val json = JsonParser.parseString(gson.toJson(UpdateIncomeRequest("12500.00", "monthly"))).asJsonObject
        assertEquals("12500.00", json.get("amount").asString)
        assertEquals("MXN", json.get("currency").asString)
    }

    @Test
    fun quietHoursValidaFormatoHhMmYAcceptedSoloEstadoAceptado() {
        val quiet = QuietHours(enabled = true, start = "22:00", end = "06:30")
        assertEquals("22:00", JsonParser.parseString(gson.toJson(quiet)).asJsonObject.get("start").asString)

        assertThrows(IllegalArgumentException::class.java) { QuietHours(enabled = true, start = "25:00") }
        assertEquals("req-1", AcceptedDto(status = "accepted", requestId = "req-1").requestId)
        assertThrows(IllegalArgumentException::class.java) { AcceptedDto(status = "pending", requestId = "req-2") }
    }

    @Test
    fun exportDtoContieneLasNueveColecciones() {
        val json = """
            {
              "profile": {"id":"u-1"},
              "exportedAt":"2026-11-28T00:00:00Z",
              "movements":[],"goals":[],"consents":[],"contributions":[],
              "budgets":[],"recurringPayments":[],"notifications":[],"reminders":[],"pushDevices":[]
            }
        """.trimIndent()
        val export = gson.fromJson(json, UserExportResponse::class.java)

        assertEquals(0, export.movements.size)
        assertEquals(0, export.goals.size)
        assertEquals(0, export.consents.size)
        assertEquals(0, export.contributions.orEmpty().size)
        assertEquals(0, export.budgets.orEmpty().size)
        assertEquals(0, export.recurringPayments.orEmpty().size)
        assertEquals(0, export.notifications.orEmpty().size)
        assertEquals(0, export.reminders.orEmpty().size)
        assertEquals(0, export.pushDevices.orEmpty().size)
    }

    @Test
    fun eliminacionDeCuentaUsaFormaV602Elegida() {
        val method = named("deleteAccount").single()
        assertTrue(hasBody(method))
        assertTrue(hasHeader(method, "Authorization"))

        val apiSource = sourceOf("financial/data/network/FinancialApiService.kt")
        val dtoSource = sourceOf("financial/data/dto/FinancialDtos.kt")
        val privacySource = sourceOf("core/privacy/PrivacyContracts.kt")
        assertTrue(dtoSource.contains("\"DELETE_MY_ACCOUNT\""))
        assertTrue(dtoSource.contains("currentPassword"))
        assertTrue(apiSource.contains("@HTTP(method = \"DELETE\", path = \"users/me\", hasBody = true)"))
        assertTrue(privacySource.contains("https://nexumpr.github.io/nexum-privacidad/eliminar-cuenta/"))
        assertFalse(dtoSource.contains("deletionRequestId"))
    }

    private fun named(name: String): List<Method> =
        FinancialApiService::class.java.declaredMethods.filter { it.name == name && !it.isSynthetic }

    private fun authNamed(name: String): List<Method> =
        AuthApiService::class.java.declaredMethods.filter { it.name == name && !it.isSynthetic }

    private fun hasHeader(method: Method, value: String): Boolean =
        method.parameterAnnotations.any { annotations ->
            annotations.any { it is Header && it.value == value }
        }

    private fun hasBody(method: Method): Boolean =
        method.parameterAnnotations.any { annotations ->
            annotations.any { it is Body }
        }

    private fun sourceOf(relativePath: String): String =
        File(projectRoot, "app/src/main/java/mx/nexum/app/$relativePath").readText()

    private fun declaraResponse(source: String, name: String): Boolean =
        Regex("suspend fun $name\\([\\s\\S]*?\\):\\s*(?:retrofit2\\.)?Response<").containsMatchIn(source)
}
