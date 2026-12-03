package mx.nexum.app.financial.data

import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.BootstrapResponse
import mx.nexum.app.financial.data.dto.BudgetReplaceItemDto
import mx.nexum.app.financial.data.dto.CategoryDto
import mx.nexum.app.financial.data.dto.ConsentItemDto
import mx.nexum.app.financial.data.dto.ContributionDto
import mx.nexum.app.financial.data.dto.ContributionPreviewResponse
import mx.nexum.app.financial.data.dto.DashboardResponse
import mx.nexum.app.financial.data.dto.DemoBootstrapResponse
import mx.nexum.app.financial.data.dto.EducationTipDto
import mx.nexum.app.financial.data.dto.FaqItemDto
import mx.nexum.app.financial.data.dto.FinancialSummaryOleada3Dto
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.FrequencyDto
import mx.nexum.app.financial.data.dto.GoalDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import mx.nexum.app.financial.data.dto.IncomeDto
import mx.nexum.app.financial.data.dto.MovementDto
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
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
import mx.nexum.app.financial.data.dto.RecurringPaymentDto
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import mx.nexum.app.financial.data.dto.ReminderDto
import mx.nexum.app.financial.data.dto.SavingsStreakDto
import mx.nexum.app.financial.data.dto.UserProfileDto

class GuestDemoFinancialRepository(
    private val delegate: FinancialRepository,
    private val gate: DemoModeGate,
    private val data: GuestDemoData = GuestDemoData
) : FinancialRepository by delegate {

    private fun <T> blocked(): AuthResult<T> = AuthResult.Failure(
        AuthError(
            kind = AuthErrorKind.UNKNOWN,
            message = "Modo Demo: esta acción no está disponible.",
            retryable = false
        )
    )

    private suspend fun <T> read(
        demo: () -> AuthResult<T>,
        remote: suspend () -> AuthResult<T>
    ): AuthResult<T> = if (gate.isBlocked()) demo() else remote()

    private suspend fun <T> write(remote: suspend () -> AuthResult<T>): AuthResult<T> =
        if (gate.isBlocked()) blocked() else remote()

    override suspend fun getCategories(locale: String?): AuthResult<List<CategoryDto>> =
        read({ AuthResult.Success(data.categories) }) { delegate.getCategories(locale) }

    override suspend fun getFrequencies(context: String?): AuthResult<List<FrequencyDto>> =
        read({ AuthResult.Success(data.frequencies) }) { delegate.getFrequencies(context) }

    override suspend fun getBootstrap(include: String?): AuthResult<BootstrapResponse> =
        read({ AuthResult.Success(data.bootstrapFull) }) { delegate.getBootstrap(include) }

    override suspend fun getIncome(): AuthResult<IncomeDto> =
        read({ AuthResult.Success(data.income) }) { delegate.getIncome() }

    override suspend fun getFinancialSummary(): AuthResult<FinancialSummaryResponse> =
        read({ AuthResult.Success(data.summary) }) { delegate.getFinancialSummary() }

    override suspend fun getMovements(page: Int?, limit: Int?): AuthResult<List<MovementDto>> =
        read({ AuthResult.Success(data.movementsLegacy) }) { delegate.getMovements(page, limit) }

    override suspend fun getMovementDetail(movementId: String): AuthResult<MovementDto> = read(
        {
            data.movementsLegacy.firstOrNull { it.id == movementId }
                ?.let { AuthResult.Success(it) } ?: blocked()
        }
    ) { delegate.getMovementDetail(movementId) }

    override suspend fun getRecurringPayments(
        active: Boolean?,
        page: Int?,
        limit: Int?
    ): AuthResult<List<RecurringPaymentDto>> =
        read({ AuthResult.Success(data.recurringLegacy) }) { delegate.getRecurringPayments(active, page, limit) }

    override suspend fun getRecurringPaymentDetail(recurringPaymentId: String): AuthResult<RecurringPaymentDto> = read(
        {
            data.recurringLegacy.firstOrNull { it.id == recurringPaymentId }
                ?.let { AuthResult.Success(it) } ?: blocked()
        }
    ) { delegate.getRecurringPaymentDetail(recurringPaymentId) }

    override suspend fun getGoals(status: String?, page: Int?, limit: Int?): AuthResult<List<GoalDto>> =
        read({ AuthResult.Success(data.goalsLegacy) }) { delegate.getGoals(status, page, limit) }

    override suspend fun getGoalDetailOleada2(goalId: String): AuthResult<GoalOleada2Dto> = read(
        { data.goals.firstOrNull { it.id == goalId }?.let { AuthResult.Success(it) } ?: blocked() }
    ) { delegate.getGoalDetailOleada2(goalId) }

    override suspend fun getGoalDetail(goalId: String): AuthResult<GoalDto> = read(
        {
            data.goalsLegacy.firstOrNull { it.id == goalId }
                ?.let { AuthResult.Success(it) } ?: blocked()
        }
    ) { delegate.getGoalDetail(goalId) }

    override suspend fun getOnboardingStatus(): AuthResult<OnboardingStatusResponse> =
        read({ AuthResult.Success(data.onboarding) }) { delegate.getOnboardingStatus() }

    override suspend fun completeOnboarding(
        completedSteps: List<String>,
        microphone: Boolean?,
        notifications: Boolean?,
        configured: Boolean?
    ): AuthResult<OnboardingStatusResponse> =
        write { delegate.completeOnboarding(completedSteps, microphone, notifications, configured) }

    override suspend fun recordConsentDecision(
        noticeVersion: String,
        purpose: String,
        granted: Boolean
    ): AuthResult<ConsentItemDto> =
        write { delegate.recordConsentDecision(noticeVersion, purpose, granted) }

    override suspend fun getUserProfile(): AuthResult<UserProfileDto> =
        read({ AuthResult.Success(data.profile) }) { delegate.getUserProfile() }

    override suspend fun updateProfile(displayName: String, ifMatch: String?): AuthResult<UserProfileDto> =
        write { delegate.updateProfile(displayName, ifMatch) }

    override suspend fun getCurrentPrivacyNotice(locale: String?): AuthResult<PrivacyNoticeDto> =
        read({ AuthResult.Success(data.privacyNotice) }) { delegate.getCurrentPrivacyNotice(locale) }

    override suspend fun getUserConsents(): AuthResult<List<ConsentItemDto>> =
        read({ AuthResult.Success(data.consents) }) { delegate.getUserConsents() }

    override suspend fun recordConsent(noticeVersion: String, idempotencyKey: String?): AuthResult<ConsentItemDto> =
        write { delegate.recordConsent(noticeVersion, idempotencyKey) }

    override suspend fun getPreferences(): AuthResult<PreferencesDto> =
        read({ AuthResult.Success(data.preferences) }) { delegate.getPreferences() }

    override suspend fun updatePreferences(
        language: String?,
        timezone: String?,
        ifMatch: String?
    ): AuthResult<PreferencesDto> = write { delegate.updatePreferences(language, timezone, ifMatch) }

    override suspend fun getFaq(locale: String?): AuthResult<List<FaqItemDto>> =
        read({ AuthResult.Success(data.faq) }) { delegate.getFaq(locale) }

    override suspend fun getEducationTips(locale: String?): AuthResult<List<EducationTipDto>> =
        read({ AuthResult.Success(data.educationTips) }) { delegate.getEducationTips(locale) }

    override suspend fun getMovementsOleada2(
        limit: Int?,
        cursor: String?,
        type: String?,
        from: String?,
        to: String?
    ): AuthResult<List<MovementOleada2Dto>> =
        read({ AuthResult.Success(data.movements) }) { delegate.getMovementsOleada2(limit, cursor, type, from, to) }

    override suspend fun getMovementsPage(limit: Int?, cursor: String?, type: String?, from: String?, to: String?): AuthResult<MovementsPage> =
        read({ AuthResult.Success(MovementsPage(data.movements.filter { type == null || it.type.equals(type, ignoreCase = true) }, null)) }) {
            delegate.getMovementsPage(limit, cursor, type, from, to)
        }

    override suspend fun getRecurringPaymentDetailOleada2(recurringPaymentId: String): AuthResult<RecurringDetail> =
        read({ data.recurring.firstOrNull { it.id == recurringPaymentId }?.let { AuthResult.Success(RecurringDetail(it, "\"v${it.version}\"")) } ?: AuthResult.Failure(mx.nexum.app.auth.data.AuthError(mx.nexum.app.auth.data.AuthErrorKind.NOT_FOUND, "Pago demo no encontrado.")) }) {
            delegate.getRecurringPaymentDetailOleada2(recurringPaymentId)
        }

    override suspend fun getMovementDetailOleada2(movementId: String): AuthResult<MovementDetail> =
        read({ data.movements.firstOrNull { it.id == movementId }?.let { AuthResult.Success(MovementDetail(it, "\"v${it.version}\"")) } ?: AuthResult.Failure(mx.nexum.app.auth.data.AuthError(mx.nexum.app.auth.data.AuthErrorKind.NOT_FOUND, "Movimiento demo no encontrado.")) }) {
            delegate.getMovementDetailOleada2(movementId)
        }

    override suspend fun updateMovementOleada2(
        movementId: String,
        ifMatch: String,
        patch: mx.nexum.app.financial.data.dto.MovementPatchRequest
    ): AuthResult<MovementOleada2Dto> = write { delegate.updateMovementOleada2(movementId, ifMatch, patch) }

    override suspend fun getMovementsForStreak(
        pageSize: Int,
        maxPages: Int
    ): AuthResult<List<MovementOleada2Dto>> =
        read({ AuthResult.Success(data.movements) }) { delegate.getMovementsForStreak(pageSize, maxPages) }

    override suspend fun getAllRecurringPaymentsOleada2(active: Boolean?, type: String?): AuthResult<List<RecurringPaymentOleada2Dto>> =
        read({ AuthResult.Success(data.recurring) }) { delegate.getAllRecurringPaymentsOleada2(active, type) }

    override suspend fun getRecurringPaymentsOleada2(
        limit: Int?,
        cursor: String?,
        active: Boolean?,
        type: String?
    ): AuthResult<List<RecurringPaymentOleada2Dto>> =
        read({ AuthResult.Success(data.recurring) }) { delegate.getRecurringPaymentsOleada2(limit, cursor, active, type) }

    override suspend fun getGoalsOleada2(
        limit: Int?,
        cursor: String?,
        status: String?
    ): AuthResult<List<GoalOleada2Dto>> =
        read({ AuthResult.Success(data.goals) }) { delegate.getGoalsOleada2(limit, cursor, status) }

    override suspend fun getFinancialSummaryOleada3(period: String?): AuthResult<FinancialSummaryOleada3Dto> =
        read({ AuthResult.Success(data.summaryOleada3) }) { delegate.getFinancialSummaryOleada3(period) }

    override suspend fun getGoalContributions(
        limit: Int?,
        cursor: String?,
        goalId: String?,
        from: String?,
        to: String?,
        status: String?
    ): AuthResult<PageOfContributionResponse> = read(
        { AuthResult.Success(PageOfContributionResponse(emptyList())) }
    ) { delegate.getGoalContributions(limit, cursor, goalId, from, to, status) }

    override suspend fun getGoalContributionDetail(contributionId: String): AuthResult<ContributionDto> = read(
        { blocked() }
    ) { delegate.getGoalContributionDetail(contributionId) }

    override suspend fun getBudgets(
        limit: Int?,
        cursor: String?,
        period: String?
    ): AuthResult<Pair<PageOfBudgetResponse, String?>> = read(
        { AuthResult.Success(data.budgets to "\"b2026-11-demo\"") }
    ) { delegate.getBudgets(limit, cursor, period) }

    override suspend fun replaceBudgets(
        period: String,
        currency: String,
        budgets: List<BudgetReplaceItemDto>,
        ifMatch: String
    ): AuthResult<Pair<PageOfBudgetResponse, String?>> =
        write { delegate.replaceBudgets(period, currency, budgets, ifMatch) }

    override suspend fun getBudgetUsage(period: String?): AuthResult<PageOfBudgetUsageResponse> =
        read({ AuthResult.Success(data.budgetUsage) }) { delegate.getBudgetUsage(period) }

    override suspend fun getDashboard(period: String?): AuthResult<DashboardResponse> =
        read({ AuthResult.Success(data.dashboard) }) { delegate.getDashboard(period) }

    override suspend fun getInsights(period: String?): AuthResult<PageOfInsightResponse> =
        read({ AuthResult.Success(data.insights) }) { delegate.getInsights(period) }

    override suspend fun getCategoryAnalytics(period: String?): AuthResult<PageOfCategoryAnalyticResponse> =
        read({ AuthResult.Success(data.categoryAnalytics) }) { delegate.getCategoryAnalytics(period) }

    override suspend fun getSpendingPatterns(period: String?): AuthResult<PageOfSpendingPatternResponse> =
        read({ AuthResult.Success(data.spendingPatterns) }) { delegate.getSpendingPatterns(period) }

    override suspend fun getRecommendations(period: String?): AuthResult<PageOfRecommendationResponse> =
        read({ AuthResult.Success(data.recommendations) }) { delegate.getRecommendations(period) }

    override suspend fun getSavingsStreak(): AuthResult<SavingsStreakDto> =
        read({ AuthResult.Success(data.savingsStreak) }) { delegate.getSavingsStreak() }

    override suspend fun getNotificationPreferences(): AuthResult<NotificationPreferencesDto> =
        read({ AuthResult.Success(data.notificationPreferences) }) { delegate.getNotificationPreferences() }

    override suspend fun updateNotificationPreferences(
        request: mx.nexum.app.financial.data.dto.UpdateNotificationPreferencesRequest
    ): AuthResult<NotificationPreferencesDto> = write { delegate.updateNotificationPreferences(request) }

    override suspend fun registerPushToken(
        token: String,
        deviceLabel: String,
        idempotencyKey: String?
    ): AuthResult<PushDeviceResponse> = write { delegate.registerPushToken(token, deviceLabel, idempotencyKey) }

    override suspend fun deletePushToken(deviceRegistrationId: String): AuthResult<Unit> =
        write { delegate.deletePushToken(deviceRegistrationId) }

    override suspend fun getNotifications(
        limit: Int?,
        cursor: String?,
        isRead: Boolean?,
        type: String?
    ): AuthResult<PageOfNotificationResponse> =
        read({ AuthResult.Success(data.notifications) }) { delegate.getNotifications(limit, cursor, isRead, type) }

    override suspend fun markNotificationRead(notificationId: String): AuthResult<NotificationDto> =
        write { delegate.markNotificationRead(notificationId) }

    override suspend fun markAllNotificationsRead(): AuthResult<Unit> =
        write { delegate.markAllNotificationsRead() }

    override suspend fun getReminders(
        limit: Int?,
        cursor: String?,
        active: Boolean?
    ): AuthResult<PageOfReminderResponse> =
        read({ AuthResult.Success(data.reminders) }) { delegate.getReminders(limit, cursor, active) }

    override suspend fun createReminder(
        title: String,
        dueAt: String,
        timezone: String,
        frequency: String?,
        idempotencyKey: String?
    ): AuthResult<ReminderDto> = write { delegate.createReminder(title, dueAt, timezone, frequency, idempotencyKey) }

    override suspend fun updateReminder(
        reminderId: String,
        ifMatch: String,
        title: String?,
        dueAt: String?,
        active: Boolean?,
        frequency: String?
    ): AuthResult<ReminderDto> =
        write { delegate.updateReminder(reminderId, ifMatch, title, dueAt, active, frequency) }

    override suspend fun deleteReminder(reminderId: String): AuthResult<Unit> =
        write { delegate.deleteReminder(reminderId) }

    override suspend fun getDemoBootstrap(): AuthResult<DemoBootstrapResponse> =
        read({ AuthResult.Success(data.bootstrap) }) { delegate.getDemoBootstrap() }
}
