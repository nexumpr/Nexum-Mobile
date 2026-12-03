package mx.nexum.app.financial.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.withLock
import mx.nexum.app.core.network.formatApiErrorDetail
import mx.nexum.app.core.network.parseApiErrorDetail
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.TokenStorage
import mx.nexum.app.financial.data.dto.AcceptedDto
import mx.nexum.app.financial.data.dto.BootstrapResponse
import mx.nexum.app.financial.data.dto.BudgetReplaceItemDto
import mx.nexum.app.financial.data.dto.BudgetReplaceRequest
import mx.nexum.app.financial.data.dto.CategoryDto
import mx.nexum.app.financial.data.dto.ConsentItemDto
import mx.nexum.app.financial.data.dto.ContributionCreateRequest
import mx.nexum.app.financial.data.dto.ContributionDto
import mx.nexum.app.financial.data.dto.ContributionPreviewRequest
import mx.nexum.app.financial.data.dto.ContributionPreviewResponse
import mx.nexum.app.financial.data.dto.CreateGoalOleada2Request
import mx.nexum.app.financial.data.dto.CreateGoalRequest
import mx.nexum.app.financial.data.dto.CreateGoalResponse
import mx.nexum.app.financial.data.dto.CreateMovementOleada2Request
import mx.nexum.app.financial.data.dto.CreateMovementRequest
import mx.nexum.app.financial.data.dto.CreateRecurringPaymentOleada2Request
import mx.nexum.app.financial.data.dto.CreateRecurringPaymentRequest
import mx.nexum.app.financial.data.dto.CreateReminderRequest
import mx.nexum.app.financial.data.dto.DashboardResponse
import mx.nexum.app.financial.data.dto.DeleteAccountRequest
import mx.nexum.app.financial.data.dto.DeleteAccountResponse
import mx.nexum.app.financial.data.dto.DemoBootstrapResponse
import mx.nexum.app.financial.data.dto.EducationTipDto
import mx.nexum.app.financial.data.dto.FaqItemDto
import mx.nexum.app.financial.data.dto.FinancialSummaryOleada3Dto
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.toSummaryResponse
import mx.nexum.app.financial.data.dto.FrequencyDto
import mx.nexum.app.financial.data.dto.GoalAllocationDto
import mx.nexum.app.financial.data.dto.GoalDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import mx.nexum.app.financial.data.dto.GoalPatch
import mx.nexum.app.financial.data.dto.HealthDto
import mx.nexum.app.financial.data.dto.IncomeDto
import mx.nexum.app.financial.data.dto.MovementDto
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.data.dto.MovementPatchRequest
import mx.nexum.app.financial.data.dto.NotificationDto
import mx.nexum.app.financial.data.dto.NotificationPreferencesDto
import mx.nexum.app.financial.data.dto.OnboardingStatusResponse
import mx.nexum.app.financial.data.dto.PageOfBudgetResponse
import mx.nexum.app.financial.data.dto.PageOfBudgetUsageResponse
import mx.nexum.app.financial.data.dto.PageOfCategoryAnalyticResponse
import mx.nexum.app.financial.data.dto.PageOfContributionResponse
import mx.nexum.app.financial.data.dto.PageOfInsightResponse
import mx.nexum.app.financial.data.dto.PageOfNotificationResponse
import mx.nexum.app.financial.data.dto.PageOfRecommendationResponse
import mx.nexum.app.financial.data.dto.PageOfReminderResponse
import mx.nexum.app.financial.data.dto.PageOfSpendingPatternResponse
import mx.nexum.app.financial.data.dto.PreferencesDto
import mx.nexum.app.financial.data.dto.PrivacyNoticeDto
import mx.nexum.app.financial.data.dto.PushDeviceResponse
import mx.nexum.app.financial.data.dto.PushTokenRegisterRequest
import mx.nexum.app.financial.data.dto.ConsentPurpose
import mx.nexum.app.financial.data.dto.RecordConsentRequest
import mx.nexum.app.financial.data.dto.RecordPaymentRequest
import mx.nexum.app.financial.data.dto.RecordPaymentResponse
import mx.nexum.app.financial.data.dto.RecurringPaymentDto
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import mx.nexum.app.financial.data.dto.RecurringPaymentRecordPaymentRequest
import mx.nexum.app.financial.data.dto.ReminderDto
import mx.nexum.app.financial.data.dto.ReverseContributionRequest
import mx.nexum.app.financial.data.dto.SavingsStreakDto
import mx.nexum.app.financial.data.dto.UpdateIncomeRequest
import mx.nexum.app.financial.data.dto.UpdateMovementRequest
import mx.nexum.app.financial.data.dto.UpdateNotificationPreferencesRequest
import mx.nexum.app.financial.data.dto.UpdateOnboardingRequest
import mx.nexum.app.financial.data.dto.UpdatePreferencesRequest
import mx.nexum.app.financial.data.dto.UpdateProfileRequest
import mx.nexum.app.financial.data.dto.UpdateRecurringPaymentOleada2Request
import mx.nexum.app.financial.data.dto.UpdateRecurringPaymentRequest
import mx.nexum.app.financial.data.dto.UpdateReminderRequest
import mx.nexum.app.financial.data.dto.UserExportResponse
import mx.nexum.app.financial.data.dto.UserProfileDto
import mx.nexum.app.financial.data.dto.VoiceParseRequest
import mx.nexum.app.financial.data.dto.VoiceParseResponse
import mx.nexum.app.financial.data.network.FinancialApiService
import java.net.SocketTimeoutException
import java.util.Locale
import java.util.UUID

data class MovementsPage(val items: List<MovementOleada2Dto>, val nextCursor: String?)

/** E034: detalle de un pago recurrente con el ETag vigente. */
data class RecurringDetail(val payment: RecurringPaymentOleada2Dto, val etag: String?)

/** E029: detalle de un movimiento con el ETag vigente para el PATCH de E030. */
data class MovementDetail(val movement: MovementOleada2Dto, val etag: String?)

interface FinancialRepository {
    suspend fun getCategories(locale: String? = null): AuthResult<List<CategoryDto>>
    suspend fun getFrequencies(context: String? = null): AuthResult<List<FrequencyDto>>
    suspend fun getBootstrap(include: String? = null): AuthResult<BootstrapResponse>
    suspend fun getIncome(): AuthResult<IncomeDto>
    suspend fun updateIncome(amount: Double, frequency: String): AuthResult<IncomeDto>
    suspend fun getFinancialSummary(): AuthResult<FinancialSummaryResponse>
    /** E025 con importe decimal exacto (sin pasar por Double). */
    suspend fun updateIncomeExact(amount: String, frequency: String): AuthResult<IncomeDto> =
        amount.toDoubleOrNull()?.let { updateIncome(it, frequency) }
            ?: AuthResult.Failure(mx.nexum.app.auth.data.AuthError(mx.nexum.app.auth.data.AuthErrorKind.VALIDATION, "El importe no es válido."))
    suspend fun getMovements(page: Int? = null, limit: Int? = null): AuthResult<List<MovementDto>>
    suspend fun createMovement(request: CreateMovementRequest): AuthResult<MovementDto>
    suspend fun getMovementDetail(movementId: String): AuthResult<MovementDto>
    suspend fun updateMovement(movementId: String, request: UpdateMovementRequest): AuthResult<MovementDto>
    suspend fun deleteMovement(movementId: String, ifMatch: String? = null): AuthResult<Unit>
    suspend fun getRecurringPayments(active: Boolean? = null, page: Int? = null, limit: Int? = null): AuthResult<List<RecurringPaymentDto>>
    suspend fun createRecurringPayment(request: CreateRecurringPaymentRequest): AuthResult<RecurringPaymentDto>
    suspend fun getRecurringPaymentDetail(recurringPaymentId: String): AuthResult<RecurringPaymentDto>
    suspend fun updateRecurringPayment(recurringPaymentId: String, request: UpdateRecurringPaymentRequest): AuthResult<RecurringPaymentDto>
    suspend fun deleteRecurringPayment(recurringPaymentId: String): AuthResult<Unit>
    suspend fun recordRecurringPaymentPayment(recurringPaymentId: String, occurredAt: String, amount: Double?, idempotencyKey: String? = null): AuthResult<RecordPaymentResponse>
    suspend fun getGoals(status: String? = null, page: Int? = null, limit: Int? = null): AuthResult<List<GoalDto>>
    suspend fun createGoal(request: CreateGoalRequest): AuthResult<CreateGoalResponse>
    suspend fun getGoalDetail(goalId: String): AuthResult<GoalDto>
    suspend fun updateGoal(
        goalId: String,
        patch: GoalPatch,
        ifMatch: String? = null
    ): AuthResult<GoalOleada2Dto> = AuthResult.Failure(
        AuthError(AuthErrorKind.UNKNOWN, "Actualización de meta no disponible en esta implementación.")
    )
    suspend fun getOnboardingStatus(): AuthResult<OnboardingStatusResponse>
    suspend fun completeOnboarding(
        completedSteps: List<String>,
        microphone: Boolean? = null,
        notifications: Boolean? = null,
        configured: Boolean? = null
    ): AuthResult<OnboardingStatusResponse>

    // Oleada 1 Methods (E012, E013, E015, E016, E017, E068, E069, E070, E071)
    suspend fun getUserProfile(): AuthResult<UserProfileDto>
    suspend fun updateProfile(displayName: String, ifMatch: String? = null): AuthResult<UserProfileDto>
    suspend fun getCurrentPrivacyNotice(locale: String? = null): AuthResult<PrivacyNoticeDto>
    suspend fun getUserConsents(): AuthResult<List<ConsentItemDto>>
    suspend fun recordConsent(noticeVersion: String, idempotencyKey: String? = null): AuthResult<ConsentItemDto>
    /** E017: decisión explícita por finalidad (privacyNotice, notifications, analytics), con granted true o false. */
    suspend fun recordConsentDecision(noticeVersion: String, purpose: String, granted: Boolean): AuthResult<ConsentItemDto> =
        throw UnsupportedOperationException("recordConsentDecision no implementado")
    suspend fun getPreferences(): AuthResult<PreferencesDto>
    suspend fun updatePreferences(language: String?, timezone: String?, ifMatch: String? = null): AuthResult<PreferencesDto>
    suspend fun getFaq(locale: String? = null): AuthResult<List<FaqItemDto>>
    suspend fun getEducationTips(locale: String? = null): AuthResult<List<EducationTipDto>>

    // Oleada 2 Methods (E014, E027–E041)
    suspend fun deleteAccount(currentPassword: String): AuthResult<DeleteAccountResponse>
    suspend fun getMovementsOleada2(limit: Int? = null, cursor: String? = null, type: String? = null, from: String? = null, to: String? = null): AuthResult<List<MovementOleada2Dto>>

    suspend fun getMovementsForStreak(pageSize: Int = 100, maxPages: Int = 12): AuthResult<List<MovementOleada2Dto>> =
        getMovementsOleada2(limit = pageSize)

    /** Página de movimientos con cursor real del backend (E027). */
    suspend fun getMovementsPage(limit: Int? = null, cursor: String? = null, type: String? = null, from: String? = null, to: String? = null): AuthResult<MovementsPage> =
        when (val result = getMovementsOleada2(limit = limit, cursor = cursor, type = type)) {
            is AuthResult.Success -> AuthResult.Success(MovementsPage(result.data, null))
            is AuthResult.Failure -> AuthResult.Failure(result.error)
        }

    suspend fun createMovementOleada2(request: CreateMovementOleada2Request, idempotencyKey: String? = null): AuthResult<MovementOleada2Dto>
    /** E034 */
    suspend fun getRecurringPaymentDetailOleada2(recurringPaymentId: String): AuthResult<RecurringDetail> =
        throw UnsupportedOperationException("getRecurringPaymentDetailOleada2 no implementado")
    /** E029 */
    suspend fun getMovementDetailOleada2(movementId: String): AuthResult<MovementDetail> =
        throw UnsupportedOperationException("getMovementDetailOleada2 no implementado")
    /** E030: PATCH con If-Match; 412 se informa como conflicto sin reintento automático. */
    suspend fun updateMovementOleada2(movementId: String, ifMatch: String, patch: MovementPatchRequest): AuthResult<MovementOleada2Dto> =
        throw UnsupportedOperationException("updateMovementOleada2 no implementado")
    suspend fun deleteMovementOleada2(movementId: String): AuthResult<Unit>

    suspend fun getRecurringPaymentsOleada2(limit: Int? = null, cursor: String? = null, active: Boolean? = null, type: String? = null): AuthResult<List<RecurringPaymentOleada2Dto>>
    /** Todas las páginas de E032 (cursor contractual, tope de seguridad de 20 páginas). */
    suspend fun getAllRecurringPaymentsOleada2(active: Boolean? = null, type: String? = null): AuthResult<List<RecurringPaymentOleada2Dto>> =
        getRecurringPaymentsOleada2(active = active, type = type)
    suspend fun createRecurringPaymentOleada2(request: CreateRecurringPaymentOleada2Request, idempotencyKey: String? = null): AuthResult<RecurringPaymentOleada2Dto>
    suspend fun updateRecurringPaymentOleada2(recurringPaymentId: String, ifMatch: String, request: UpdateRecurringPaymentOleada2Request): AuthResult<RecurringPaymentOleada2Dto>
    suspend fun deleteRecurringPaymentOleada2(recurringPaymentId: String): AuthResult<Unit>

    suspend fun getGoalsOleada2(limit: Int? = null, cursor: String? = null, status: String? = null): AuthResult<List<GoalOleada2Dto>>
    suspend fun createGoalOleada2(request: CreateGoalOleada2Request, idempotencyKey: String? = null): AuthResult<GoalOleada2Dto>

    // Oleada 3 Methods (E020, E026, E037, E042–E051)
    suspend fun getUserExport(limit: Int? = null, cursor: String? = null): AuthResult<UserExportResponse>
    suspend fun getUserExportAll(limit: Int? = null): AuthResult<UserExportResponse> = getUserExport(limit, null)
    suspend fun getFinancialSummaryOleada3(period: String? = null): AuthResult<FinancialSummaryOleada3Dto>
    suspend fun recordRecurringPaymentPaymentOleada3(recurringPaymentId: String, paidAt: String, amount: String, currency: String = "MXN", idempotencyKey: String? = null): AuthResult<MovementOleada2Dto>
    suspend fun deleteGoalOleada3(goalId: String): AuthResult<Unit>
    /** E040 con el contrato canónico (importes como String decimal). */
    suspend fun getGoalDetailOleada2(goalId: String): AuthResult<GoalOleada2Dto> =
        throw UnsupportedOperationException("getGoalDetailOleada2 no implementado")
    suspend fun previewGoalContribution(amount: String, currency: String = "MXN", allocations: List<GoalAllocationDto>): AuthResult<ContributionPreviewResponse>
    suspend fun createGoalContribution(amount: String, currency: String = "MXN", allocations: List<GoalAllocationDto>, occurredAt: String, idempotencyKey: String? = null): AuthResult<ContributionDto>
    suspend fun getGoalContributions(limit: Int? = null, cursor: String? = null, goalId: String? = null, from: String? = null, to: String? = null, status: String? = null): AuthResult<PageOfContributionResponse>
    suspend fun getGoalContributionDetail(contributionId: String): AuthResult<ContributionDto>
    suspend fun reverseGoalContribution(contributionId: String, reason: String, idempotencyKey: String? = null): AuthResult<ContributionDto>
    suspend fun getBudgets(limit: Int? = null, cursor: String? = null, period: String? = null): AuthResult<Pair<PageOfBudgetResponse, String?>>
    suspend fun replaceBudgets(period: String, currency: String = "MXN", budgets: List<BudgetReplaceItemDto>, ifMatch: String): AuthResult<Pair<PageOfBudgetResponse, String?>>
    suspend fun getBudgetUsage(period: String? = null): AuthResult<PageOfBudgetUsageResponse>
    suspend fun getDashboard(period: String? = null): AuthResult<DashboardResponse>

    // Oleadas 4 & 5 Methods (E021, E052–E067, E072–E075)
    suspend fun getInsights(period: String? = null): AuthResult<PageOfInsightResponse>
    suspend fun getCategoryAnalytics(period: String? = null): AuthResult<PageOfCategoryAnalyticResponse>
    suspend fun getSpendingPatterns(period: String? = null): AuthResult<PageOfSpendingPatternResponse>
    suspend fun getRecommendations(period: String? = null): AuthResult<PageOfRecommendationResponse>
    suspend fun getSavingsStreak(): AuthResult<SavingsStreakDto>
    suspend fun getNotificationPreferences(): AuthResult<NotificationPreferencesDto>
    /** E058 reemplaza el conjunto completo y no exige If-Match (OpenAPI y handler); la serialización de escrituras es local. */
    suspend fun updateNotificationPreferences(request: UpdateNotificationPreferencesRequest): AuthResult<NotificationPreferencesDto>
    suspend fun registerPushToken(token: String, deviceLabel: String = "Android", idempotencyKey: String? = null): AuthResult<PushDeviceResponse>
    suspend fun deletePushToken(deviceRegistrationId: String): AuthResult<Unit>
    suspend fun getNotifications(limit: Int? = null, cursor: String? = null, isRead: Boolean? = null, type: String? = null): AuthResult<PageOfNotificationResponse>
    suspend fun markNotificationRead(notificationId: String): AuthResult<NotificationDto>
    suspend fun markAllNotificationsRead(): AuthResult<Unit>
    suspend fun markAllNotificationsReadAccepted(): AuthResult<AcceptedDto> = AuthResult.Failure(
        AuthError(AuthErrorKind.UNKNOWN, "Operación no disponible en esta implementación.")
    )
    suspend fun getReminders(limit: Int? = null, cursor: String? = null, active: Boolean? = null): AuthResult<PageOfReminderResponse>
    suspend fun createReminder(title: String, dueAt: String, timezone: String = java.util.TimeZone.getDefault().id, frequency: String? = null, idempotencyKey: String? = null): AuthResult<ReminderDto>
    suspend fun updateReminder(reminderId: String, ifMatch: String, title: String? = null, dueAt: String? = null, active: Boolean? = null, frequency: String? = null): AuthResult<ReminderDto>
    suspend fun deleteReminder(reminderId: String): AuthResult<Unit>
    suspend fun getHealthLive(): AuthResult<HealthDto>
    suspend fun getHealthReady(): AuthResult<HealthDto>
    suspend fun getDemoBootstrap(): AuthResult<DemoBootstrapResponse>
    suspend fun parseVoice(text: String, locale: String = "es-MX"): AuthResult<VoiceParseResponse>

    companion object {
        @Suppress("unused")
        fun create(
            api: FinancialApiService,
            tokenStorage: TokenStorage,
            onAccountDeletionCleanup: suspend () -> Unit = {}
        ): FinancialRepository = FinancialRepositoryImpl(api, tokenStorage, onAccountDeletionCleanup)
    }
}

@Suppress("unused")
class FinancialRepositoryImpl(
    private val api: FinancialApiService,
    private val tokenStorage: TokenStorage,
    private val onAccountDeletionCleanup: suspend () -> Unit = {}
) : FinancialRepository {

    private fun authHeader(): String = "Bearer ${tokenStorage.current()?.accessToken ?: ""}"

    private fun buildETag(headerValue: String?, version: Int?): String? {
        val header = headerValue?.takeIf { it.isNotBlank() }
        if (header != null) {
            return if (header.startsWith("\"") && header.endsWith("\"")) header else "\"$header\""
        }
        return version?.let { "\"v$it\"" }
    }

    private fun <T> retrofit2.Response<T>.etag(versionOf: (T) -> Int?): String? =
        buildETag(headers()["ETag"], body()?.let(versionOf))

    private fun <T> responseResult(
        response: retrofit2.Response<T>,
        errorMessage: String
    ): AuthResult<T> {
        if (response.code() == 412) {
            return AuthResult.Failure(
                AuthError(
                    kind = AuthErrorKind.CONFLICT,
                    message = "El recurso cambió en el servidor. Recarga los datos antes de reintentar.",
                    retryable = false,
                    statusCode = 412
                )
            )
        }
        val body = response.body()
        if (response.isSuccessful && body != null) return AuthResult.Success(body)
        if (response.isSuccessful && response.code() == 204) {
            @Suppress("UNCHECKED_CAST")
            return AuthResult.Success(Unit as T)
        }
        return AuthResult.Failure(
            AuthError(
                kind = AuthErrorKind.UNKNOWN,
                message = errorMessage,
                retryable = response.code() >= 500,
                statusCode = response.code()
            )
        )
    }

    private fun missingETag(): AuthResult<Nothing> = AuthResult.Failure(
        AuthError(
            kind = AuthErrorKind.CONFLICT,
            message = "No se obtuvo ETag del recurso. Recarga los datos antes de reintentar.",
            retryable = false
        )
    )

    private suspend fun resolveIfMatch(
        supplied: String?,
        reload: suspend () -> String?
    ): String? = supplied?.takeIf { it.isNotBlank() } ?: reload()

    private suspend fun <T> withConflictReload(
        reload: suspend () -> Unit,
        block: suspend () -> AuthResult<T>
    ): AuthResult<T> {
        val result = block()
        if (result is AuthResult.Failure && result.error.kind == AuthErrorKind.CONFLICT) {
            try {
                reload()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Throwable) {
            }
            return AuthResult.Failure(
                result.error.copy(
                    message = "El recurso cambió en el servidor. Se recargó el estado; revisa los datos antes de reintentar."
                )
            )
        }
        return result
    }

    private fun validBudgetETag(value: String?, period: String): Boolean {
        if (value == null) return false
        val prefix = "\"b$period-"
        return value.startsWith(prefix) && value.endsWith("\"") && value.length > prefix.length + 1
    }

    override suspend fun getCategories(locale: String?): AuthResult<List<CategoryDto>> =
        try {
            val categories = api.getCategories(locale).items
            AuthResult.Success(categories)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getFrequencies(context: String?): AuthResult<List<FrequencyDto>> =
        try {
            val frequencies = api.getFrequencies(context).items
            AuthResult.Success(frequencies)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getBootstrap(include: String?): AuthResult<BootstrapResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val authHeader = "Bearer $token"
            val response = api.getBootstrap(authHeader, null)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getIncome(): AuthResult<IncomeDto> =
        try {
            responseResult(api.getIncome(authHeader()), "Error al consultar el ingreso.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updateIncomeExact(amount: String, frequency: String): AuthResult<IncomeDto> =
        withConflictReload(
            reload = { getIncome() }
        ) {
            try {
                val ifMatch = api.getIncome(authHeader()).etag { it.version }
                    ?: return@withConflictReload missingETag()
                val request = UpdateIncomeRequest(amount = amount, frequency = frequency)
                responseResult(api.updateIncome(authHeader(), ifMatch, request), "Error al actualizar el ingreso.")
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun updateIncome(amount: Double, frequency: String): AuthResult<IncomeDto> =
        withConflictReload(
            reload = { getIncome() }
        ) {
            try {
                val ifMatch = api.getIncome(authHeader()).etag { it.version }
                    ?: return@withConflictReload missingETag()
                val formattedAmount = String.format(Locale.US, "%.2f", amount)
                val request = UpdateIncomeRequest(amount = formattedAmount, frequency = frequency)
                responseResult(api.updateIncome(authHeader(), ifMatch, request), "Error al actualizar el ingreso.")
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    /** E026 sin reconstrucción local: income, expenses, savings y net se devuelven tal como los calcula el servidor. */
    override suspend fun getFinancialSummary(): AuthResult<FinancialSummaryResponse> =
        try {
            AuthResult.Success(api.getFinancialSummaryOleada3(authHeader(), null).toSummaryResponse())
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getMovements(page: Int?, limit: Int?): AuthResult<List<MovementDto>> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getMovements("Bearer $token", page, limit)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun createMovement(request: CreateMovementRequest): AuthResult<MovementDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.createMovement("Bearer $token", request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getMovementDetail(movementId: String): AuthResult<MovementDto> =
        try {
            responseResult(api.getMovementDetail(authHeader(), movementId), "Error al consultar el movimiento.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updateMovement(movementId: String, request: UpdateMovementRequest): AuthResult<MovementDto> =
        withConflictReload(
            reload = { getMovementDetail(movementId) }
        ) {
            try {
                val ifMatch = api.getMovementDetail(authHeader(), movementId).etag { it.version }
                    ?: return@withConflictReload missingETag()
                responseResult(api.updateMovement(authHeader(), ifMatch, movementId, request), "Error al actualizar el movimiento.")
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun deleteMovement(movementId: String, ifMatch: String?): AuthResult<Unit> =
        withConflictReload(
            reload = { getMovementDetail(movementId) }
        ) {
            try {
                val resolved = resolveIfMatch(ifMatch) {
                    api.getMovementDetail(authHeader(), movementId).etag { it.version }
                } ?: return@withConflictReload missingETag()
                responseResult(api.deleteMovement(authHeader(), movementId, resolved), "Error al eliminar el movimiento.")
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun getRecurringPayments(active: Boolean?, page: Int?, limit: Int?): AuthResult<List<RecurringPaymentDto>> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getRecurringPayments("Bearer $token", active, page, limit)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun createRecurringPayment(request: CreateRecurringPaymentRequest): AuthResult<RecurringPaymentDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.createRecurringPayment("Bearer $token", request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getRecurringPaymentDetail(recurringPaymentId: String): AuthResult<RecurringPaymentDto> =
        try {
            responseResult(
                api.getRecurringPaymentDetail(authHeader(), recurringPaymentId),
                "Error al consultar el pago recurrente."
            )
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updateRecurringPayment(recurringPaymentId: String, request: UpdateRecurringPaymentRequest): AuthResult<RecurringPaymentDto> =
        withConflictReload(
            reload = { getRecurringPaymentDetail(recurringPaymentId) }
        ) {
            try {
                val ifMatch = api.getRecurringPaymentDetail(authHeader(), recurringPaymentId).etag { it.version }
                    ?: return@withConflictReload missingETag()
                responseResult(
                    api.updateRecurringPayment(authHeader(), ifMatch, recurringPaymentId, request),
                    "Error al actualizar el pago recurrente."
                )
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun deleteRecurringPayment(recurringPaymentId: String): AuthResult<Unit> =
        try {
            responseResult(
                api.deleteRecurringPayment(authHeader(), recurringPaymentId),
                "Error al eliminar el pago recurrente."
            )
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun recordRecurringPaymentPayment(recurringPaymentId: String, occurredAt: String, amount: Double?, idempotencyKey: String?): AuthResult<RecordPaymentResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val request = RecordPaymentRequest(occurredAt, amount)
            val response = api.recordRecurringPaymentPayment("Bearer $token", recurringPaymentId, request, idempotencyKey)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getGoals(status: String?, page: Int?, limit: Int?): AuthResult<List<GoalDto>> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getGoals("Bearer $token", status, page, limit)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun createGoal(request: CreateGoalRequest): AuthResult<CreateGoalResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.createGoal("Bearer $token", request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getGoalDetail(goalId: String): AuthResult<GoalDto> =
        try {
            responseResult(api.getGoalDetail(authHeader(), goalId), "Error al consultar la meta.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updateGoal(goalId: String, patch: GoalPatch, ifMatch: String?): AuthResult<GoalOleada2Dto> =
        withConflictReload(
            reload = { getGoalDetail(goalId) }
        ) {
            try {
                val resolved = resolveIfMatch(ifMatch) {
                    api.getGoalDetailOleada2(authHeader(), goalId).etag { it.version }
                } ?: return@withConflictReload missingETag()
                responseResult(api.updateGoal(authHeader(), resolved, goalId, patch), "Error al actualizar la meta.")
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun getOnboardingStatus(): AuthResult<OnboardingStatusResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getOnboardingStatus("Bearer $token")
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun completeOnboarding(
        completedSteps: List<String>,
        microphone: Boolean?,
        notifications: Boolean?,
        configured: Boolean?
    ): AuthResult<OnboardingStatusResponse> =
        try {
            val request = UpdateOnboardingRequest(
                completedSteps = completedSteps.distinct(),
                microphone = microphone,
                notifications = notifications,
                configured = configured
            )
            AuthResult.Success(api.updateOnboardingStatus(authHeader(), request))
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getUserProfile(): AuthResult<UserProfileDto> =
        try {
            responseResult(api.getUserProfile(authHeader()), "Error al consultar el perfil.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updateProfile(displayName: String, ifMatch: String?): AuthResult<UserProfileDto> =
        withConflictReload(
            reload = { getUserProfile() }
        ) {
            try {
                val resolved = resolveIfMatch(ifMatch) {
                    api.getUserProfile(authHeader()).etag { it.version }
                } ?: return@withConflictReload missingETag()
                val request = UpdateProfileRequest(displayName)
                responseResult(api.updateProfile(authHeader(), resolved, request), "Error al actualizar el perfil.")
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun getCurrentPrivacyNotice(locale: String?): AuthResult<PrivacyNoticeDto> =
        try {
            val response = api.getCurrentPrivacyNotice(locale)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getUserConsents(): AuthResult<List<ConsentItemDto>> =
        try {
            val all = mutableListOf<ConsentItemDto>()
            var cursor: String? = null
            var pages = 0
            do {
                val page = api.getUserConsents(authHeader(), limit = 100, cursor = cursor)
                all += page.items
                cursor = page.nextCursor?.takeIf { it.isNotBlank() }
                pages++
            } while (cursor != null && pages < 20)
            AuthResult.Success(all.toList())
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun recordConsent(noticeVersion: String, idempotencyKey: String?): AuthResult<ConsentItemDto> =
        recordConsentDecision(noticeVersion, ConsentPurpose.PRIVACY_NOTICE, true)

    override suspend fun recordConsentDecision(
        noticeVersion: String,
        purpose: String,
        granted: Boolean
    ): AuthResult<ConsentItemDto> =
        try {
            AuthResult.Success(api.recordConsent(authHeader(), RecordConsentRequest(noticeVersion, purpose, granted)))
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getPreferences(): AuthResult<PreferencesDto> =
        try {
            responseResult(api.getPreferences(authHeader()), "Error al consultar las preferencias.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updatePreferences(language: String?, timezone: String?, ifMatch: String?): AuthResult<PreferencesDto> =
        withConflictReload(
            reload = { getPreferences() }
        ) {
            try {
                val resolved = resolveIfMatch(ifMatch) {
                    api.getPreferences(authHeader()).etag { it.version }
                } ?: return@withConflictReload missingETag()
                val request = UpdatePreferencesRequest(locale = language, timezone = timezone)
                responseResult(api.updatePreferences(authHeader(), resolved, request), "Error al actualizar las preferencias.")
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun getFaq(locale: String?): AuthResult<List<FaqItemDto>> =
        try {
            val response = api.getFaq(locale).items
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getEducationTips(locale: String?): AuthResult<List<EducationTipDto>> =
        try {
            val response = api.getEducationTips(locale).items
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    // Oleada 2 Implementation (E014, E027–E041)
    override suspend fun deleteAccount(currentPassword: String): AuthResult<DeleteAccountResponse> {
        var result: AuthResult<DeleteAccountResponse>? = null
        var shouldPurge = false
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val request = DeleteAccountRequest(confirmation = "DELETE_MY_ACCOUNT", currentPassword = currentPassword)
            val response = api.deleteAccount("Bearer $token", request)
            result = if (response.status == "scheduled") {
                shouldPurge = true
                AuthResult.Success(response)
            } else {
                AuthResult.Failure(
                    AuthError(
                        kind = AuthErrorKind.UNKNOWN,
                        message = "La respuesta de eliminación no confirma status 'scheduled'.",
                        retryable = false
                    )
                )
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            if (error is SocketTimeoutException) shouldPurge = true
            result = AuthResult.Failure(error.toFinancialError())
        } finally {
            if (shouldPurge) {
                try {
                    onAccountDeletionCleanup()
                } finally {
                    tokenStorage.clear()
                }
            }
        }
        return result ?: AuthResult.Failure(
            AuthError(AuthErrorKind.UNKNOWN, "No se pudo completar la eliminación de cuenta.", retryable = false)
        )
    }

    override suspend fun getMovementsOleada2(limit: Int?, cursor: String?, type: String?, from: String?, to: String?): AuthResult<List<MovementOleada2Dto>> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getMovementsOleada2("Bearer $token", limit, cursor, type, from, to)
            AuthResult.Success(response.items)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getAllRecurringPaymentsOleada2(active: Boolean?, type: String?): AuthResult<List<RecurringPaymentOleada2Dto>> =
        try {
            val all = mutableListOf<RecurringPaymentOleada2Dto>()
            var cursor: String? = null
            var pages = 0
            do {
                val page = api.getRecurringPaymentsOleada2(authHeader(), 100, cursor, active, type)
                all += page.items
                cursor = page.nextCursor?.takeIf { it.isNotBlank() }
                pages++
            } while (cursor != null && pages < 20)
            AuthResult.Success(all.toList())
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getRecurringPaymentDetailOleada2(recurringPaymentId: String): AuthResult<RecurringDetail> =
        try {
            val response = api.getRecurringPaymentDetailOleada2(authHeader(), recurringPaymentId)
            when (val result = responseResult(response, "Error al consultar el pago recurrente.")) {
                is AuthResult.Success -> AuthResult.Success(RecurringDetail(result.data, response.etag { it.version }))
                is AuthResult.Failure -> AuthResult.Failure(result.error)
            }
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getMovementDetailOleada2(movementId: String): AuthResult<MovementDetail> =
        try {
            val response = api.getMovementDetailOleada2(authHeader(), movementId)
            when (val result = responseResult(response, "Error al consultar el movimiento.")) {
                is AuthResult.Success -> AuthResult.Success(MovementDetail(result.data, response.etag { it.version }))
                is AuthResult.Failure -> AuthResult.Failure(result.error)
            }
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updateMovementOleada2(movementId: String, ifMatch: String, patch: MovementPatchRequest): AuthResult<MovementOleada2Dto> =
        try {
            responseResult(api.patchMovementOleada2(authHeader(), ifMatch, movementId, patch), "Error al actualizar el movimiento.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getMovementsPage(limit: Int?, cursor: String?, type: String?, from: String?, to: String?): AuthResult<MovementsPage> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getMovementsOleada2("Bearer $token", limit, cursor, type, from, to)
            AuthResult.Success(MovementsPage(response.items, response.nextCursor))
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getMovementsForStreak(pageSize: Int, maxPages: Int): AuthResult<List<MovementOleada2Dto>> {
        val collected = mutableListOf<MovementOleada2Dto>()
        var cursor: String? = null
        var page = 0
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            while (page < maxPages) {
                val response = api.getMovementsOleada2("Bearer $token", pageSize, cursor, null, null, null)
                collected += response.items
                cursor = response.nextCursor
                page++
                if (cursor == null || response.items.isEmpty()) break
            }
            return AuthResult.Success(collected)
        } catch (error: Throwable) {
            return if (collected.isNotEmpty()) {
                AuthResult.Success(collected)
            } else {
                AuthResult.Failure(error.toFinancialError())
            }
        }
    }

    override suspend fun createMovementOleada2(request: CreateMovementOleada2Request, idempotencyKey: String?): AuthResult<MovementOleada2Dto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val key = idempotencyKey ?: ("android-mov-" + UUID.randomUUID().toString())
            val response = api.createMovementOleada2("Bearer $token", key, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun deleteMovementOleada2(movementId: String): AuthResult<Unit> =
        try {
            responseResult(api.deleteMovementOleada2(authHeader(), movementId), "Error al eliminar el movimiento.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getRecurringPaymentsOleada2(limit: Int?, cursor: String?, active: Boolean?, type: String?): AuthResult<List<RecurringPaymentOleada2Dto>> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getRecurringPaymentsOleada2("Bearer $token", limit, cursor, active, type)
            AuthResult.Success(response.items)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun createRecurringPaymentOleada2(request: CreateRecurringPaymentOleada2Request, idempotencyKey: String?): AuthResult<RecurringPaymentOleada2Dto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val key = idempotencyKey ?: ("android-rec-" + UUID.randomUUID().toString())
            val response = api.createRecurringPaymentOleada2("Bearer $token", key, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updateRecurringPaymentOleada2(recurringPaymentId: String, ifMatch: String, request: UpdateRecurringPaymentOleada2Request): AuthResult<RecurringPaymentOleada2Dto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.updateRecurringPaymentOleada2("Bearer $token", ifMatch, recurringPaymentId, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun deleteRecurringPaymentOleada2(recurringPaymentId: String): AuthResult<Unit> =
        try {
            responseResult(
                api.deleteRecurringPaymentOleada2(authHeader(), recurringPaymentId),
                "Error al eliminar el pago recurrente."
            )
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getGoalsOleada2(limit: Int?, cursor: String?, status: String?): AuthResult<List<GoalOleada2Dto>> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getGoalsOleada2("Bearer $token", limit, cursor, status)
            AuthResult.Success(response.items)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun createGoalOleada2(request: CreateGoalOleada2Request, idempotencyKey: String?): AuthResult<GoalOleada2Dto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val key = idempotencyKey ?: ("android-goal-" + UUID.randomUUID().toString())
            val response = api.createGoalOleada2("Bearer $token", key, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    // Oleada 3 Implementation (E020, E026, E037, E042–E051)
    override suspend fun getUserExport(limit: Int?, cursor: String?): AuthResult<UserExportResponse> =
        try {
            AuthResult.Success(api.getUserExport(authHeader(), limit, cursor))
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getUserExportAll(limit: Int?): AuthResult<UserExportResponse> =
        try {
            var cursor: String? = null
            val visitedCursors = mutableSetOf<String>()
            var aggregate: UserExportResponse? = null
            while (true) {
                val page = when (val result = getUserExport(limit, cursor)) {
                    is AuthResult.Success -> result.data
                    is AuthResult.Failure -> return result
                }
                aggregate = if (aggregate == null) {
                    page
                } else {
                    aggregate.copy(
                        movements = aggregate.movements + page.movements.orEmpty(),
                        goals = aggregate.goals + page.goals.orEmpty(),
                        consents = aggregate.consents + page.consents.orEmpty(),
                        contributions = aggregate.contributions.orEmpty() + page.contributions.orEmpty(),
                        budgets = aggregate.budgets.orEmpty() + page.budgets.orEmpty(),
                        recurringPayments = aggregate.recurringPayments.orEmpty() + page.recurringPayments.orEmpty(),
                        notifications = aggregate.notifications.orEmpty() + page.notifications.orEmpty(),
                        reminders = aggregate.reminders.orEmpty() + page.reminders.orEmpty(),
                        pushDevices = aggregate.pushDevices.orEmpty() + page.pushDevices.orEmpty(),
                        nextCursor = page.nextCursor
                    )
                }
                val next = page.nextCursor
                if (next == null || !visitedCursors.add(next)) break
                cursor = next
            }
            AuthResult.Success(requireNotNull(aggregate).copy(nextCursor = null))
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getFinancialSummaryOleada3(period: String?): AuthResult<FinancialSummaryOleada3Dto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getFinancialSummaryOleada3("Bearer $token", period)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun recordRecurringPaymentPaymentOleada3(recurringPaymentId: String, paidAt: String, amount: String, currency: String, idempotencyKey: String?): AuthResult<MovementOleada2Dto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val key = idempotencyKey ?: ("android-pay-" + UUID.randomUUID().toString())
            val request = RecurringPaymentRecordPaymentRequest(paidAt, amount, currency)
            val response = api.recordRecurringPaymentPaymentOleada3("Bearer $token", recurringPaymentId, key, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun deleteGoalOleada3(goalId: String): AuthResult<Unit> =
        try {
            responseResult(api.deleteGoalOleada3(authHeader(), goalId), "Error al eliminar la meta.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun previewGoalContribution(amount: String, currency: String, allocations: List<GoalAllocationDto>): AuthResult<ContributionPreviewResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val request = ContributionPreviewRequest(amount, currency, allocations)
            val response = api.previewGoalContribution("Bearer $token", request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun createGoalContribution(amount: String, currency: String, allocations: List<GoalAllocationDto>, occurredAt: String, idempotencyKey: String?): AuthResult<ContributionDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val key = idempotencyKey ?: ("android-contrib-" + UUID.randomUUID().toString())
            val request = ContributionCreateRequest(amount, currency, allocations, occurredAt)
            val response = api.createGoalContribution("Bearer $token", key, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getGoalContributions(limit: Int?, cursor: String?, goalId: String?, from: String?, to: String?, status: String?): AuthResult<PageOfContributionResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getGoalContributions("Bearer $token", limit, cursor, goalId, from, to, status)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getGoalDetailOleada2(goalId: String): AuthResult<GoalOleada2Dto> =
        try {
            responseResult(api.getGoalDetailOleada2(authHeader(), goalId), "Error al consultar la meta.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getGoalContributionDetail(contributionId: String): AuthResult<ContributionDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getGoalContributionDetail("Bearer $token", contributionId)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun reverseGoalContribution(contributionId: String, reason: String, idempotencyKey: String?): AuthResult<ContributionDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val key = idempotencyKey ?: ("android-rev-" + UUID.randomUUID().toString())
            val request = ReverseContributionRequest(reason)
            val response = api.reverseGoalContribution("Bearer $token", contributionId, key, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getBudgets(limit: Int?, cursor: String?, period: String?): AuthResult<Pair<PageOfBudgetResponse, String?>> {
        return try {
            val response = api.getBudgets(authHeader(), limit, cursor, period)
            if (response.code() == 412) {
                AuthResult.Failure(
                    AuthError(AuthErrorKind.CONFLICT, "El recurso cambió en el servidor.", retryable = false, statusCode = 412)
                )
            } else {
                val body = response.body()
                val etag = response.headers()["ETag"]?.let { buildETag(it, null) }
                if (response.isSuccessful && body != null) {
                    AuthResult.Success(Pair(body, etag))
                } else {
                    AuthResult.Failure(
                        AuthError(
                            kind = AuthErrorKind.UNKNOWN,
                            message = "Error al consultar presupuestos.",
                            retryable = response.code() >= 500,
                            statusCode = response.code()
                        )
                    )
                }
            }
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }
    }

    override suspend fun replaceBudgets(period: String, currency: String, budgets: List<BudgetReplaceItemDto>, ifMatch: String): AuthResult<Pair<PageOfBudgetResponse, String?>> =
        withConflictReload(
            reload = { getBudgets(period = period) }
        ) {
            try {
                val resolved = if (validBudgetETag(ifMatch, period)) {
                    ifMatch
                } else {
                    val reloaded = api.getBudgets(authHeader(), period = period)
                    val header = reloaded.headers()["ETag"]
                    if (!reloaded.isSuccessful || header == null) return@withConflictReload missingETag()
                    buildETag(header, null) ?: return@withConflictReload missingETag()
                }
                val request = BudgetReplaceRequest(period, currency, budgets)
                val response = api.replaceBudgets(authHeader(), resolved, request)
                if (response.code() == 412) return@withConflictReload AuthResult.Failure(
                    AuthError(AuthErrorKind.CONFLICT, "El recurso cambió en el servidor.", retryable = false, statusCode = 412)
                )
                val body = response.body()
                val etag = response.headers()["ETag"]?.let { buildETag(it, null) }
                if (response.isSuccessful && body != null) {
                    AuthResult.Success(Pair(body, etag))
                } else {
                    AuthResult.Failure(
                        AuthError(
                            kind = AuthErrorKind.UNKNOWN,
                            message = "Error al guardar presupuestos.",
                            retryable = response.code() >= 500,
                            statusCode = response.code()
                        )
                    )
                }
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun getBudgetUsage(period: String?): AuthResult<PageOfBudgetUsageResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getBudgetUsage("Bearer $token", period)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getDashboard(period: String?): AuthResult<DashboardResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getDashboard("Bearer $token", period)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    // Oleadas 4 & 5 Implementation (E021, E052–E067, E072–E075)

    override suspend fun getInsights(period: String?): AuthResult<PageOfInsightResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getInsights("Bearer $token", period)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getCategoryAnalytics(period: String?): AuthResult<PageOfCategoryAnalyticResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getCategoryAnalytics("Bearer $token", period)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getSpendingPatterns(period: String?): AuthResult<PageOfSpendingPatternResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getSpendingPatterns("Bearer $token", period)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getRecommendations(period: String?): AuthResult<PageOfRecommendationResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getRecommendations("Bearer $token", period)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getSavingsStreak(): AuthResult<SavingsStreakDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getSavingsStreak("Bearer $token")
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getNotificationPreferences(): AuthResult<NotificationPreferencesDto> =
        try {
            responseResult(api.getNotificationPreferences(authHeader()), "Error al consultar preferencias de notificación.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    private val notificationPreferencesWriteLock = kotlinx.coroutines.sync.Mutex()

    override suspend fun updateNotificationPreferences(request: UpdateNotificationPreferencesRequest): AuthResult<NotificationPreferencesDto> =
        notificationPreferencesWriteLock.withLock {
            try {
                responseResult(
                    api.updateNotificationPreferences(authHeader(), request),
                    "Error al actualizar preferencias de notificación."
                )
            } catch (error: Throwable) {
                AuthResult.Failure(error.toFinancialError())
            }
        }

    override suspend fun registerPushToken(token: String, deviceLabel: String, idempotencyKey: String?): AuthResult<PushDeviceResponse> =
        try {
            val authToken = tokenStorage.current()?.accessToken ?: ""
            val key = idempotencyKey ?: ("android-fcm-" + UUID.randomUUID().toString())
            val request = PushTokenRegisterRequest(token = token, deviceLabel = deviceLabel)
            val response = api.registerPushToken("Bearer $authToken", key, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun deletePushToken(deviceRegistrationId: String): AuthResult<Unit> =
        try {
            responseResult(
                api.deletePushToken(authHeader(), deviceRegistrationId),
                "Error al eliminar el token push."
            )
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getNotifications(limit: Int?, cursor: String?, isRead: Boolean?, type: String?): AuthResult<PageOfNotificationResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getNotifications("Bearer $token", limit, cursor, isRead, type)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun markNotificationRead(notificationId: String): AuthResult<NotificationDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.markNotificationRead("Bearer $token", notificationId)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun markAllNotificationsRead(): AuthResult<Unit> =
        when (val result = markAllNotificationsReadAccepted()) {
            is AuthResult.Success -> AuthResult.Success(Unit)
            is AuthResult.Failure -> result
        }

    override suspend fun markAllNotificationsReadAccepted(): AuthResult<AcceptedDto> =
        try {
            responseResult(
                api.markAllNotificationsRead(authHeader()),
                "Error al marcar todas las notificaciones como leídas."
            )
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getReminders(limit: Int?, cursor: String?, active: Boolean?): AuthResult<PageOfReminderResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getReminders("Bearer $token", limit, cursor, active)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun createReminder(title: String, dueAt: String, timezone: String, frequency: String?, idempotencyKey: String?): AuthResult<ReminderDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val key = idempotencyKey ?: ("android-rem-" + UUID.randomUUID().toString())
            val request = CreateReminderRequest(title, dueAt, timezone, frequency)
            val response = api.createReminder("Bearer $token", key, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun updateReminder(reminderId: String, ifMatch: String, title: String?, dueAt: String?, active: Boolean?, frequency: String?): AuthResult<ReminderDto> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val request = UpdateReminderRequest(title, dueAt, active, frequency)
            val response = api.updateReminder("Bearer $token", ifMatch, reminderId, request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun deleteReminder(reminderId: String): AuthResult<Unit> =
        try {
            responseResult(api.deleteReminder(authHeader(), reminderId), "Error al eliminar el recordatorio.")
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getHealthLive(): AuthResult<HealthDto> =
        try {
            val response = api.getHealthLive()
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getHealthReady(): AuthResult<HealthDto> =
        try {
            val response = api.getHealthReady()
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun getDemoBootstrap(): AuthResult<DemoBootstrapResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val response = api.getDemoBootstrap("Bearer $token")
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    override suspend fun parseVoice(text: String, locale: String): AuthResult<VoiceParseResponse> =
        try {
            val token = tokenStorage.current()?.accessToken ?: ""
            val request = VoiceParseRequest(text, locale)
            val response = api.parseVoice("Bearer $token", request)
            AuthResult.Success(response)
        } catch (error: Throwable) {
            AuthResult.Failure(error.toFinancialError())
        }

    private fun Throwable.toFinancialError(): AuthError = when (this) {
        is CancellationException -> throw this
        is retrofit2.HttpException -> {
            if (code() == 412) {
                AuthError(
                    kind = AuthErrorKind.CONFLICT,
                    message = "El recurso cambió en el servidor. Recarga los datos antes de reintentar.",
                    retryable = false,
                    statusCode = 412
                )
            } else {
                val errorBody = response()?.errorBody()?.string()
                val detail = parseApiErrorDetail(json = errorBody)
                val errorMessage = formatApiErrorDetail(detail)
                    ?: "Error del servidor (${code()})"
                val kind = if (code() == 400 || code() == 422) {
                    AuthErrorKind.VALIDATION
                } else {
                    AuthErrorKind.UNKNOWN
                }
                AuthError(kind, errorMessage, retryable = code() >= 500, statusCode = code())
            }
        }
        else -> AuthError(AuthErrorKind.UNKNOWN, "Error de red: ${localizedMessage ?: "desconocido"}", retryable = true)
    }
}
