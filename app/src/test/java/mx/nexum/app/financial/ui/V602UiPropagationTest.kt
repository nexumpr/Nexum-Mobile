package mx.nexum.app.financial.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class V602UiPropagationTest {

    private val dispatcher = StandardTestDispatcher()

    private class FakeFinancialRepository : FinancialRepository {
        var budgets: (Int?, String?, String?) -> AuthResult<Pair<PageOfBudgetResponse, String?>> =
            { _, _, _ -> throw NotImplementedError() }
        var replaceBudgetsFn: (String, String, List<BudgetReplaceItemDto>, String) -> AuthResult<Pair<PageOfBudgetResponse, String?>> =
            { _, _, _, _ -> throw NotImplementedError() }
        var budgetUsage: (String?) -> AuthResult<PageOfBudgetUsageResponse> =
            { throw NotImplementedError() }
        var recurringList: (Int?, String?, Boolean?, String?) -> AuthResult<List<RecurringPaymentOleada2Dto>> =
            { _, _, _, _ -> throw NotImplementedError() }
        var recurringDetail: (String) -> AuthResult<RecurringPaymentDto> =
            { throw NotImplementedError() }
        var recurringUpdate: (String, String, UpdateRecurringPaymentOleada2Request) -> AuthResult<RecurringPaymentOleada2Dto> =
            { _, _, _ -> throw NotImplementedError() }
        var remindersList: (Int?, String?, Boolean?) -> AuthResult<PageOfReminderResponse> =
            { _, _, _ -> throw NotImplementedError() }
        var reminderUpdate: (String, String, String?, String?, Boolean?, String?) -> AuthResult<ReminderDto> =
            { _, _, _, _, _, _ -> throw NotImplementedError() }
        var notificationPreferences: () -> AuthResult<NotificationPreferencesDto> =
            { throw NotImplementedError() }
        var notificationPreferencesUpdate: (UpdateNotificationPreferencesRequest, String?) -> AuthResult<NotificationPreferencesDto> =
            { _, _ -> throw NotImplementedError() }
        var notifications: (Int?, String?, Boolean?, String?) -> AuthResult<PageOfNotificationResponse> =
            { _, _, _, _ -> throw NotImplementedError() }
        var markAllAccepted: () -> AuthResult<AcceptedDto> =
            { throw NotImplementedError() }
        var profile: () -> AuthResult<UserProfileDto> =
            { throw NotImplementedError() }
        var preferences: () -> AuthResult<PreferencesDto> =
            { throw NotImplementedError() }
        var profileUpdate: (String, String?) -> AuthResult<UserProfileDto> =
            { _, _ -> throw NotImplementedError() }
        var preferencesUpdate: (String?, String?, String?) -> AuthResult<PreferencesDto> =
            { _, _, _ -> throw NotImplementedError() }
        var exportAll: (Int?) -> AuthResult<UserExportResponse> =
            { throw NotImplementedError() }

        override suspend fun getCategories(locale: String?): AuthResult<List<CategoryDto>> = throw NotImplementedError()
        override suspend fun getFrequencies(context: String?): AuthResult<List<FrequencyDto>> = throw NotImplementedError()
        override suspend fun getBootstrap(include: String?): AuthResult<BootstrapResponse> = throw NotImplementedError()
        override suspend fun getIncome(): AuthResult<IncomeDto> = throw NotImplementedError()
        override suspend fun updateIncome(amount: Double, frequency: String): AuthResult<IncomeDto> = throw NotImplementedError()
        override suspend fun getFinancialSummary(): AuthResult<FinancialSummaryResponse> = throw NotImplementedError()
        override suspend fun getMovements(page: Int?, limit: Int?): AuthResult<List<MovementDto>> = throw NotImplementedError()
        override suspend fun createMovement(request: CreateMovementRequest): AuthResult<MovementDto> = throw NotImplementedError()
        override suspend fun getMovementDetail(movementId: String): AuthResult<MovementDto> = throw NotImplementedError()
        override suspend fun updateMovement(movementId: String, request: UpdateMovementRequest): AuthResult<MovementDto> = throw NotImplementedError()
        override suspend fun deleteMovement(movementId: String, ifMatch: String?): AuthResult<Unit> = throw NotImplementedError()
        override suspend fun getRecurringPayments(active: Boolean?, page: Int?, limit: Int?): AuthResult<List<RecurringPaymentDto>> = throw NotImplementedError()
        override suspend fun createRecurringPayment(request: CreateRecurringPaymentRequest): AuthResult<RecurringPaymentDto> = throw NotImplementedError()
        override suspend fun getRecurringPaymentDetail(recurringPaymentId: String): AuthResult<RecurringPaymentDto> = recurringDetail(recurringPaymentId)
        override suspend fun updateRecurringPayment(recurringPaymentId: String, request: UpdateRecurringPaymentRequest): AuthResult<RecurringPaymentDto> = throw NotImplementedError()
        override suspend fun deleteRecurringPayment(recurringPaymentId: String): AuthResult<Unit> = throw NotImplementedError()
        override suspend fun recordRecurringPaymentPayment(recurringPaymentId: String, occurredAt: String, amount: Double?, idempotencyKey: String?): AuthResult<RecordPaymentResponse> = throw NotImplementedError()
        override suspend fun getGoals(status: String?, page: Int?, limit: Int?): AuthResult<List<GoalDto>> = throw NotImplementedError()
        override suspend fun createGoal(request: CreateGoalRequest): AuthResult<CreateGoalResponse> = throw NotImplementedError()
        override suspend fun getGoalDetail(goalId: String): AuthResult<GoalDto> = throw NotImplementedError()
        override suspend fun updateGoal(goalId: String, patch: GoalPatch, ifMatch: String?): AuthResult<GoalOleada2Dto> = throw NotImplementedError()
        override suspend fun getOnboardingStatus(): AuthResult<OnboardingStatusResponse> = throw NotImplementedError()
        override suspend fun completeOnboarding(limitedMode: Boolean): AuthResult<OnboardingStatusResponse> = throw NotImplementedError()
        override suspend fun getUserProfile(): AuthResult<UserProfileDto> = profile()
        override suspend fun updateProfile(displayName: String, ifMatch: String?): AuthResult<UserProfileDto> = profileUpdate(displayName, ifMatch)
        override suspend fun getCurrentPrivacyNotice(locale: String?): AuthResult<PrivacyNoticeDto> = throw NotImplementedError()
        override suspend fun getUserConsents(): AuthResult<List<ConsentItemDto>> = throw NotImplementedError()
        override suspend fun recordConsent(noticeVersion: String, idempotencyKey: String?): AuthResult<ConsentItemDto> = throw NotImplementedError()
        override suspend fun getPreferences(): AuthResult<PreferencesDto> = preferences()
        override suspend fun updatePreferences(language: String?, timezone: String?, ifMatch: String?): AuthResult<PreferencesDto> = preferencesUpdate(language, timezone, ifMatch)
        override suspend fun getFaq(locale: String?): AuthResult<List<FaqItemDto>> = throw NotImplementedError()
        override suspend fun getEducationTips(locale: String?): AuthResult<List<EducationTipDto>> = throw NotImplementedError()
        override suspend fun deleteAccount(currentPassword: String): AuthResult<DeleteAccountResponse> = throw NotImplementedError()
        override suspend fun getMovementsOleada2(limit: Int?, cursor: String?, type: String?, from: String?, to: String?): AuthResult<List<MovementOleada2Dto>> = throw NotImplementedError()
        override suspend fun createMovementOleada2(request: CreateMovementOleada2Request, idempotencyKey: String?): AuthResult<MovementOleada2Dto> = throw NotImplementedError()
        override suspend fun deleteMovementOleada2(movementId: String): AuthResult<Unit> = throw NotImplementedError()
        override suspend fun getRecurringPaymentsOleada2(limit: Int?, cursor: String?, active: Boolean?, type: String?): AuthResult<List<RecurringPaymentOleada2Dto>> = recurringList(limit, cursor, active, type)
        override suspend fun createRecurringPaymentOleada2(request: CreateRecurringPaymentOleada2Request, idempotencyKey: String?): AuthResult<RecurringPaymentOleada2Dto> = throw NotImplementedError()
        override suspend fun updateRecurringPaymentOleada2(recurringPaymentId: String, ifMatch: String, request: UpdateRecurringPaymentOleada2Request): AuthResult<RecurringPaymentOleada2Dto> = recurringUpdate(recurringPaymentId, ifMatch, request)
        override suspend fun deleteRecurringPaymentOleada2(recurringPaymentId: String): AuthResult<Unit> = throw NotImplementedError()
        override suspend fun getGoalsOleada2(limit: Int?, cursor: String?, status: String?): AuthResult<List<GoalOleada2Dto>> = throw NotImplementedError()
        override suspend fun createGoalOleada2(request: CreateGoalOleada2Request, idempotencyKey: String?): AuthResult<GoalOleada2Dto> = throw NotImplementedError()
        override suspend fun getUserExport(limit: Int?, cursor: String?): AuthResult<UserExportResponse> = throw NotImplementedError()
        override suspend fun getUserExportAll(limit: Int?): AuthResult<UserExportResponse> = exportAll(limit)
        override suspend fun getFinancialSummaryOleada3(period: String?): AuthResult<FinancialSummaryOleada3Dto> = throw NotImplementedError()
        override suspend fun recordRecurringPaymentPaymentOleada3(recurringPaymentId: String, paidAt: String, amount: String, currency: String, idempotencyKey: String?): AuthResult<MovementOleada2Dto> = throw NotImplementedError()
        override suspend fun deleteGoalOleada3(goalId: String): AuthResult<Unit> = throw NotImplementedError()
        override suspend fun previewGoalContribution(amount: String, currency: String, allocations: List<GoalAllocationDto>): AuthResult<ContributionPreviewResponse> = throw NotImplementedError()
        override suspend fun createGoalContribution(amount: String, currency: String, allocations: List<GoalAllocationDto>, occurredAt: String, idempotencyKey: String?): AuthResult<ContributionDto> = throw NotImplementedError()
        override suspend fun getGoalContributions(limit: Int?, cursor: String?, goalId: String?, from: String?, to: String?, status: String?): AuthResult<PageOfContributionResponse> = throw NotImplementedError()
        override suspend fun getGoalContributionDetail(contributionId: String): AuthResult<ContributionDto> = throw NotImplementedError()
        override suspend fun reverseGoalContribution(contributionId: String, reason: String, idempotencyKey: String?): AuthResult<ContributionDto> = throw NotImplementedError()
        override suspend fun getBudgets(limit: Int?, cursor: String?, period: String?): AuthResult<Pair<PageOfBudgetResponse, String?>> = budgets(limit, cursor, period)
        override suspend fun replaceBudgets(period: String, currency: String, budgets: List<BudgetReplaceItemDto>, ifMatch: String): AuthResult<Pair<PageOfBudgetResponse, String?>> = replaceBudgetsFn(period, currency, budgets, ifMatch)
        override suspend fun getBudgetUsage(period: String?): AuthResult<PageOfBudgetUsageResponse> = budgetUsage(period)
        override suspend fun getDashboard(period: String?): AuthResult<DashboardResponse> = throw NotImplementedError()
        override suspend fun getInsights(period: String?): AuthResult<PageOfInsightResponse> = throw NotImplementedError()
        override suspend fun getCategoryAnalytics(period: String?): AuthResult<PageOfCategoryAnalyticResponse> = throw NotImplementedError()
        override suspend fun getSpendingPatterns(period: String?): AuthResult<PageOfSpendingPatternResponse> = throw NotImplementedError()
        override suspend fun getRecommendations(period: String?): AuthResult<PageOfRecommendationResponse> = throw NotImplementedError()
        override suspend fun getSavingsStreak(): AuthResult<SavingsStreakDto> = throw NotImplementedError()
        override suspend fun getNotificationPreferences(): AuthResult<NotificationPreferencesDto> = notificationPreferences()
        override suspend fun updateNotificationPreferences(request: UpdateNotificationPreferencesRequest, ifMatch: String?): AuthResult<NotificationPreferencesDto> = notificationPreferencesUpdate(request, ifMatch)
        override suspend fun registerPushToken(token: String, deviceLabel: String, idempotencyKey: String?): AuthResult<PushDeviceResponse> = throw NotImplementedError()
        override suspend fun deletePushToken(deviceRegistrationId: String): AuthResult<Unit> = throw NotImplementedError()
        override suspend fun getNotifications(limit: Int?, cursor: String?, isRead: Boolean?, type: String?): AuthResult<PageOfNotificationResponse> = notifications(limit, cursor, isRead, type)
        override suspend fun markNotificationRead(notificationId: String): AuthResult<NotificationDto> = throw NotImplementedError()
        override suspend fun markAllNotificationsRead(): AuthResult<Unit> = throw NotImplementedError()
        override suspend fun markAllNotificationsReadAccepted(): AuthResult<AcceptedDto> = markAllAccepted()
        override suspend fun getReminders(limit: Int?, cursor: String?, active: Boolean?): AuthResult<PageOfReminderResponse> = remindersList(limit, cursor, active)
        override suspend fun createReminder(title: String, dueAt: String, timezone: String, frequency: String?, idempotencyKey: String?): AuthResult<ReminderDto> = throw NotImplementedError()
        override suspend fun updateReminder(reminderId: String, ifMatch: String, title: String?, dueAt: String?, active: Boolean?, frequency: String?): AuthResult<ReminderDto> = reminderUpdate(reminderId, ifMatch, title, dueAt, active, frequency)
        override suspend fun deleteReminder(reminderId: String): AuthResult<Unit> = throw NotImplementedError()
        override suspend fun getHealthLive(): AuthResult<HealthDto> = throw NotImplementedError()
        override suspend fun getHealthReady(): AuthResult<HealthDto> = throw NotImplementedError()
        override suspend fun getDemoBootstrap(): AuthResult<DemoBootstrapResponse> = throw NotImplementedError()
        override suspend fun parseVoice(text: String, locale: String): AuthResult<VoiceParseResponse> = throw NotImplementedError()
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun budgetsDescargaTodasLasPaginasYUsaEtagSinFallback() = runTest {
        val repository = FakeFinancialRepository()
        val periods = mutableListOf<String?>()
        val cursors = mutableListOf<String?>()
        var capturedEtag: String? = null
        var capturedBudgets: List<BudgetReplaceItemDto> = emptyList()
        repository.budgetUsage = { AuthResult.Success(PageOfBudgetUsageResponse(emptyList())) }
        repository.budgets = { _, cursor, period ->
            periods.add(period)
            cursors.add(cursor)
            when (cursor) {
                null -> AuthResult.Success(
                    Pair(
                        PageOfBudgetResponse(listOf(budget("food", "100.00"), budget("transport", "200.00")), "cursor-2"),
                        "\"b2026-11-3\""
                    )
                )
                else -> AuthResult.Success(
                    Pair(
                        PageOfBudgetResponse(listOf(budget("health", "300.00"))),
                        "\"b2026-11-4\""
                    )
                )
            }
        }
        repository.replaceBudgetsFn = { _, _, budgets, ifMatch ->
            capturedBudgets = budgets
            capturedEtag = ifMatch
            AuthResult.Success(Pair(PageOfBudgetResponse(emptyList()), "\"b2026-11-5\""))
        }
        val viewModel = BudgetsViewModel(repository)

        viewModel.onIntent(BudgetsIntent.LoadBudgets)
        advanceUntilIdle()
        viewModel.onIntent(BudgetsIntent.SaveBudget("food", "150.00"))
        advanceUntilIdle()

        assertEquals(listOf("food", "transport", "health"), capturedBudgets.map { it.categoryId })
        assertEquals("150.00", capturedBudgets.first { it.categoryId == "food" }.limitAmount)
        assertEquals("\"b2026-11-3\"", capturedEtag)
        val currentPeriod = java.time.YearMonth.now().toString()
        assertTrue(periods.isNotEmpty() && periods.all { it == currentPeriod })
        assertEquals("cursor-2", cursors.firstOrNull { it != null })
        assertFalse(viewModel.uiState.value.etag.isNullOrBlank())
    }

    @Test
    fun budgetsAnte412RecargaYNoReintentaSilenciosamente() = runTest {
        val repository = FakeFinancialRepository()
        var getCalls = 0
        var replaceCalls = 0
        repository.budgetUsage = { AuthResult.Success(PageOfBudgetUsageResponse(emptyList())) }
        repository.budgets = { _, _, _ ->
            getCalls++
            AuthResult.Success(Pair(PageOfBudgetResponse(listOf(budget("food", "100.00"))), "\"b2026-11-8\""))
        }
        repository.replaceBudgetsFn = { _, _, _, _ ->
            replaceCalls++
            conflict()
        }
        val viewModel = BudgetsViewModel(repository)
        viewModel.onIntent(BudgetsIntent.LoadBudgets)
        advanceUntilIdle()

        viewModel.onIntent(BudgetsIntent.SaveBudget("food", "150.00"))
        advanceUntilIdle()

        assertEquals(1, replaceCalls)
        assertEquals(2, getCalls)
        assertNotNull(viewModel.uiState.value.conflictMessage)
        assertTrue(viewModel.uiState.value.conflictMessage!!.contains("confirma"))
    }

    @Test
    fun profilePropagaVersionesYRecargaEnConflicto() = runTest {
        val repository = FakeFinancialRepository()
        val profileEtags = mutableListOf<String?>()
        val preferenceEtags = mutableListOf<String?>()
        var getCalls = 0
        repository.profile = { AuthResult.Success(UserProfileDto(displayName = "Usuario", version = 7)) }
        repository.preferences = {
            getCalls++
            AuthResult.Success(PreferencesDto(locale = "es-MX", version = 4))
        }
        repository.profileUpdate = { _, ifMatch ->
            profileEtags.add(ifMatch)
            conflict()
        }
        repository.preferencesUpdate = { _, _, ifMatch ->
            preferenceEtags.add(ifMatch)
            AuthResult.Success(PreferencesDto(version = 4))
        }
        val viewModel = ProfileViewModel(repository)
        advanceUntilIdle()

        viewModel.onIntent(ProfileIntent.SubmitUpdate)
        advanceUntilIdle()

        assertEquals("\"v7\"", profileEtags.single())
        assertEquals("\"v4\"", preferenceEtags.single())
        assertEquals(2, getCalls)
        assertNotNull(viewModel.uiState.value.conflictMessage)
    }

    @Test
    fun notificationPreferencesConservanLosNueveCamposYValidanHorario() = runTest {
        val repository = FakeFinancialRepository()
        val base = NotificationPreferencesDto(
            pushEnabled = false,
            emailEnabled = true,
            reminderEnabled = true,
            version = 5,
            budgetAlerts = false,
            goalUpdates = true,
            recurringReminders = false,
            streakReminders = true,
            timeZone = "America/Mexico_City",
            quietHours = QuietHours(true, "22:00", "06:30")
        )
        var captured: UpdateNotificationPreferencesRequest? = null
        var capturedEtag: String? = null
        repository.notificationPreferences = { AuthResult.Success(base) }
        repository.notifications = { _, _, _, _ -> AuthResult.Success(PageOfNotificationResponse(emptyList())) }
        repository.notificationPreferencesUpdate = { request, ifMatch ->
            captured = request
            capturedEtag = ifMatch
            AuthResult.Success(base.copy(pushEnabled = request.pushEnabled, emailEnabled = request.emailEnabled))
        }
        val viewModel = NotificationsViewModel(repository)
        viewModel.onIntent(NotificationsIntent.LoadNotifications)
        advanceUntilIdle()

        viewModel.onIntent(NotificationsIntent.UpdatePreferences(pushEnabled = true, emailEnabled = false))
        advanceUntilIdle()

        val request = requireNotNull(captured)
        assertEquals("\"v5\"", capturedEtag)
        assertTrue(request.pushEnabled)
        assertFalse(request.emailEnabled)
        assertEquals(base.reminderEnabled, request.reminderEnabled)
        assertEquals(base.budgetAlerts, request.budgetAlerts)
        assertEquals(base.goalUpdates, request.goalUpdates)
        assertEquals(base.recurringReminders, request.recurringReminders)
        assertEquals(base.streakReminders, request.streakReminders)
        assertEquals(base.timeZone, request.timeZone)
        assertEquals(base.quietHours, request.quietHours)

        viewModel.onIntent(
            NotificationsIntent.UpdatePreferences(
                pushEnabled = true,
                emailEnabled = false,
                quietHours = QuietHours(true, "22:00", "22:00")
            )
        )
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.errorMessage!!.contains("distintos"))
    }

    @Test
    fun markAllReadHacePollingAcotadoHastaUnreadCero() = runTest {
        val repository = FakeFinancialRepository()
        var polls = 0
        repository.markAllAccepted = { AuthResult.Success(AcceptedDto("accepted", "req-1")) }
        repository.notifications = { _, _, _, _ ->
            polls++
            val unread = if (polls < 2) 2 else 0
            AuthResult.Success(PageOfNotificationResponse(emptyList(), unreadCount = unread))
        }
        repository.notificationPreferences = { AuthResult.Success(NotificationPreferencesDto(false, false, false, 1)) }
        val viewModel = NotificationsViewModel(repository)

        viewModel.onIntent(NotificationsIntent.MarkAllRead)
        advanceUntilIdle()

        assertTrue(polls in 2..3)
        assertEquals(0, viewModel.uiState.value.unreadCount)
        assertFalse(viewModel.uiState.value.isSyncing)
    }

    @Test
    fun recurringYRemindersUsanEtagDelGetAunqueLaIntentTengaVersion() = runTest {
        val repository = FakeFinancialRepository()
        var recurringEtag: String? = null
        var reminderEtag: String? = null
        repository.recurringList = { _, _, _, _ ->
            AuthResult.Success(
                listOf(
                    RecurringPaymentOleada2Dto(
                        id = "rec-1", name = "Renta", amount = "1000.00", currency = "MXN",
                        frequency = "monthly", nextDueDate = "2026-12-01", active = true,
                        version = 9, type = "expense", startDate = "2026-11-01"
                    )
                )
            )
        }
        repository.recurringDetail = { throw IllegalStateException("no debe consultar detalle") }
        repository.recurringUpdate = { _, ifMatch, _ ->
            recurringEtag = ifMatch
            AuthResult.Success(
                RecurringPaymentOleada2Dto(
                    id = "rec-1", name = "Renta", amount = "1000.00", currency = "MXN",
                    frequency = "monthly", nextDueDate = "2026-12-01", active = true,
                    version = 10, type = "expense", startDate = "2026-11-01"
                )
            )
        }
        repository.remindersList = { _, _, _ ->
            AuthResult.Success(
                PageOfReminderResponse(
                    listOf(ReminderDto("rem-1", "Pagar", "2026-12-01T10:00:00Z", "America/Mexico_City", true, 6))
                )
            )
        }
        repository.reminderUpdate = { _, ifMatch, _, _, _, _ ->
            reminderEtag = ifMatch
            AuthResult.Success(ReminderDto("rem-1", "Pagar", "2026-12-01T10:00:00Z", "America/Mexico_City", true, 7))
        }

        val recurringViewModel = RecurringPaymentsViewModel(repository)
        advanceUntilIdle()
        recurringViewModel.onIntent(
            RecurringPaymentsIntent.EditPayment("rec-1", "Renta", "1000.00", "2026-12-01", 1)
        )
        advanceUntilIdle()

        val remindersViewModel = RemindersViewModel(repository)
        remindersViewModel.onIntent(RemindersIntent.LoadReminders)
        advanceUntilIdle()
        remindersViewModel.onIntent(
            RemindersIntent.EditReminder("rem-1", 1, "Pagar", "2026-12-01T10:00:00Z", true)
        )
        advanceUntilIdle()

        assertEquals("\"v9\"", recurringEtag)
        assertEquals("\"v6\"", reminderEtag)
    }

    @Test
    fun exportacionUsaFlujoPaginadoYCancelacionNoDejaCargaActiva() = runTest {
        val repository = FakeFinancialRepository()
        var exportCalls = 0
        repository.exportAll = {
            exportCalls++
            AuthResult.Success(
                UserExportResponse(
                    profile = UserProfileDto(id = "usr_synthetic_120"),
                    exportedAt = "2026-11-28T00:00:00Z",
                    movements = emptyList(),
                    goals = emptyList(),
                    consents = emptyList()
                )
            )
        }
        val viewModel = ProfileViewModel(repository)
        advanceUntilIdle()

        viewModel.onIntent(ProfileIntent.OpenExport)
        advanceUntilIdle()
        assertEquals(1, exportCalls)
        assertNotNull(viewModel.uiState.value.exportData)

        viewModel.onIntent(ProfileIntent.OpenExport)
        viewModel.onIntent(ProfileIntent.CancelExport)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isExportLoading)
    }

    private fun budget(categoryId: String, limitAmount: String) =
        BudgetDto(categoryId, "2026-11", limitAmount, "MXN", 1)

    private fun conflict() = AuthResult.Failure(
        AuthError(AuthErrorKind.CONFLICT, "conflicto sintético", retryable = false, statusCode = 412)
    )
}
