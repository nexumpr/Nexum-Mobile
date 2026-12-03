package mx.nexum.app.financial.data

import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.BootstrapResponse
import mx.nexum.app.financial.data.dto.BudgetReplaceItemDto
import mx.nexum.app.financial.data.dto.CategoryDto
import mx.nexum.app.financial.data.dto.ContributionDto
import mx.nexum.app.financial.data.dto.ContributionPreviewResponse
import mx.nexum.app.financial.data.dto.CreateGoalOleada2Request
import mx.nexum.app.financial.data.dto.CreateGoalRequest
import mx.nexum.app.financial.data.dto.CreateGoalResponse
import mx.nexum.app.financial.data.dto.CreateMovementOleada2Request
import mx.nexum.app.financial.data.dto.CreateMovementRequest
import mx.nexum.app.financial.data.dto.CreateRecurringPaymentOleada2Request
import mx.nexum.app.financial.data.dto.CreateRecurringPaymentRequest
import mx.nexum.app.financial.data.dto.DashboardResponse
import mx.nexum.app.financial.data.dto.DeleteAccountResponse
import mx.nexum.app.financial.data.dto.FinancialSummaryOleada3Dto
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.FrequencyDto
import mx.nexum.app.financial.data.dto.GoalAllocationDto
import mx.nexum.app.financial.data.dto.GoalDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import mx.nexum.app.financial.data.dto.GoalPatch
import mx.nexum.app.financial.data.dto.IncomeDto
import mx.nexum.app.financial.data.dto.MovementDto
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.data.dto.OnboardingStatusResponse
import mx.nexum.app.financial.data.dto.PageOfBudgetResponse
import mx.nexum.app.financial.data.dto.PageOfBudgetUsageResponse
import mx.nexum.app.financial.data.dto.PageOfCategoryAnalyticResponse
import mx.nexum.app.financial.data.dto.PageOfContributionResponse
import mx.nexum.app.financial.data.dto.PageOfInsightResponse
import mx.nexum.app.financial.data.dto.PageOfRecommendationResponse
import mx.nexum.app.financial.data.dto.PageOfSpendingPatternResponse
import mx.nexum.app.financial.data.dto.RecordPaymentResponse
import mx.nexum.app.financial.data.dto.RecurringPaymentDto
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import mx.nexum.app.financial.data.dto.SavingsStreakDto
import mx.nexum.app.financial.data.dto.UpdateMovementRequest
import mx.nexum.app.financial.data.dto.UpdateRecurringPaymentOleada2Request
import mx.nexum.app.financial.data.dto.UpdateRecurringPaymentRequest
import mx.nexum.app.financial.data.dto.UserExportResponse
import mx.nexum.app.financial.data.dto.VoiceParseResponse

class GatedFinancialRepository(
    private val delegate: FinancialRepository,
    private val gate: DemoModeGate
) : FinancialRepository by delegate {

    private fun <T> blocked(): AuthResult<T> = AuthResult.Failure(
        AuthError(
            kind = AuthErrorKind.UNKNOWN,
            message = "Modo demostración activo: las operaciones financieras están deshabilitadas.",
            retryable = false
        )
    )

    private suspend fun <T> guarded(block: suspend () -> AuthResult<T>): AuthResult<T> =
        if (gate.isBlocked()) blocked() else block()

    override suspend fun getCategories(locale: String?) = guarded { delegate.getCategories(locale) }
    override suspend fun getFrequencies(context: String?) = guarded { delegate.getFrequencies(context) }
    override suspend fun getBootstrap(include: String?): AuthResult<BootstrapResponse> = guarded { delegate.getBootstrap(include) }
    override suspend fun getIncome(): AuthResult<IncomeDto> = guarded { delegate.getIncome() }
    override suspend fun updateIncome(amount: Double, frequency: String): AuthResult<IncomeDto> =
        guarded { delegate.updateIncome(amount, frequency) }
    override suspend fun getFinancialSummary(): AuthResult<FinancialSummaryResponse> =
        guarded { delegate.getFinancialSummary() }
    override suspend fun getMovements(page: Int?, limit: Int?): AuthResult<List<MovementDto>> =
        guarded { delegate.getMovements(page, limit) }
    override suspend fun createMovement(request: CreateMovementRequest): AuthResult<MovementDto> =
        guarded { delegate.createMovement(request) }
    override suspend fun getMovementDetail(movementId: String): AuthResult<MovementDto> =
        guarded { delegate.getMovementDetail(movementId) }
    override suspend fun updateMovement(movementId: String, request: UpdateMovementRequest): AuthResult<MovementDto> =
        guarded { delegate.updateMovement(movementId, request) }
    override suspend fun deleteMovement(movementId: String, ifMatch: String?): AuthResult<Unit> =
        guarded { delegate.deleteMovement(movementId, ifMatch) }
    override suspend fun getRecurringPayments(
        active: Boolean?,
        page: Int?,
        limit: Int?
    ): AuthResult<List<RecurringPaymentDto>> = guarded { delegate.getRecurringPayments(active, page, limit) }
    override suspend fun createRecurringPayment(request: CreateRecurringPaymentRequest): AuthResult<RecurringPaymentDto> =
        guarded { delegate.createRecurringPayment(request) }
    override suspend fun getRecurringPaymentDetail(recurringPaymentId: String): AuthResult<RecurringPaymentDto> =
        guarded { delegate.getRecurringPaymentDetail(recurringPaymentId) }
    override suspend fun updateRecurringPayment(
        recurringPaymentId: String,
        request: UpdateRecurringPaymentRequest
    ): AuthResult<RecurringPaymentDto> = guarded { delegate.updateRecurringPayment(recurringPaymentId, request) }
    override suspend fun deleteRecurringPayment(recurringPaymentId: String): AuthResult<Unit> =
        guarded { delegate.deleteRecurringPayment(recurringPaymentId) }
    override suspend fun recordRecurringPaymentPayment(
        recurringPaymentId: String,
        occurredAt: String,
        amount: Double?,
        idempotencyKey: String?
    ): AuthResult<RecordPaymentResponse> =
        guarded { delegate.recordRecurringPaymentPayment(recurringPaymentId, occurredAt, amount, idempotencyKey) }
    override suspend fun getGoals(status: String?, page: Int?, limit: Int?): AuthResult<List<GoalDto>> =
        guarded { delegate.getGoals(status, page, limit) }
    override suspend fun createGoal(request: CreateGoalRequest): AuthResult<CreateGoalResponse> =
        guarded { delegate.createGoal(request) }
    override suspend fun getGoalDetailOleada2(goalId: String): AuthResult<GoalOleada2Dto> =
        guarded { delegate.getGoalDetailOleada2(goalId) }
    override suspend fun getGoalDetail(goalId: String): AuthResult<GoalDto> =
        guarded { delegate.getGoalDetail(goalId) }
    override suspend fun updateGoal(
        goalId: String,
        patch: GoalPatch,
        ifMatch: String?
    ): AuthResult<GoalOleada2Dto> = guarded { delegate.updateGoal(goalId, patch, ifMatch) }
    override suspend fun getOnboardingStatus(): AuthResult<OnboardingStatusResponse> =
        guarded { delegate.getOnboardingStatus() }
    override suspend fun completeOnboarding(
        completedSteps: List<String>,
        microphone: Boolean?,
        notifications: Boolean?,
        configured: Boolean?
    ): AuthResult<OnboardingStatusResponse> =
        guarded { delegate.completeOnboarding(completedSteps, microphone, notifications, configured) }
    override suspend fun recordConsentDecision(
        noticeVersion: String,
        purpose: String,
        granted: Boolean
    ): AuthResult<mx.nexum.app.financial.data.dto.ConsentItemDto> =
        guarded { delegate.recordConsentDecision(noticeVersion, purpose, granted) }

    override suspend fun deleteAccount(currentPassword: String): AuthResult<DeleteAccountResponse> =
        guarded { delegate.deleteAccount(currentPassword) }
    override suspend fun getMovementsOleada2(
        limit: Int?,
        cursor: String?,
        type: String?,
        from: String?,
        to: String?
    ): AuthResult<List<MovementOleada2Dto>> =
        guarded { delegate.getMovementsOleada2(limit, cursor, type, from, to) }
    override suspend fun updateIncomeExact(amount: String, frequency: String): AuthResult<IncomeDto> =
        guarded { delegate.updateIncomeExact(amount, frequency) }
    override suspend fun getMovementsPage(limit: Int?, cursor: String?, type: String?, from: String?, to: String?): AuthResult<MovementsPage> =
        guarded { delegate.getMovementsPage(limit, cursor, type, from, to) }
    override suspend fun getRecurringPaymentDetailOleada2(recurringPaymentId: String): AuthResult<RecurringDetail> =
        guarded { delegate.getRecurringPaymentDetailOleada2(recurringPaymentId) }
    override suspend fun getMovementDetailOleada2(movementId: String): AuthResult<MovementDetail> =
        guarded { delegate.getMovementDetailOleada2(movementId) }
    override suspend fun updateMovementOleada2(
        movementId: String,
        ifMatch: String,
        patch: mx.nexum.app.financial.data.dto.MovementPatchRequest
    ): AuthResult<mx.nexum.app.financial.data.dto.MovementOleada2Dto> =
        guarded { delegate.updateMovementOleada2(movementId, ifMatch, patch) }
    override suspend fun createMovementOleada2(
        request: CreateMovementOleada2Request,
        idempotencyKey: String?
    ): AuthResult<MovementOleada2Dto> = guarded { delegate.createMovementOleada2(request, idempotencyKey) }
    override suspend fun deleteMovementOleada2(movementId: String): AuthResult<Unit> =
        guarded { delegate.deleteMovementOleada2(movementId) }
    override suspend fun getAllRecurringPaymentsOleada2(active: Boolean?, type: String?) =
        guarded { delegate.getAllRecurringPaymentsOleada2(active, type) }
    override suspend fun getRecurringPaymentsOleada2(
        limit: Int?,
        cursor: String?,
        active: Boolean?,
        type: String?
    ): AuthResult<List<RecurringPaymentOleada2Dto>> =
        guarded { delegate.getRecurringPaymentsOleada2(limit, cursor, active, type) }
    override suspend fun createRecurringPaymentOleada2(
        request: CreateRecurringPaymentOleada2Request,
        idempotencyKey: String?
    ): AuthResult<RecurringPaymentOleada2Dto> =
        guarded { delegate.createRecurringPaymentOleada2(request, idempotencyKey) }
    override suspend fun updateRecurringPaymentOleada2(
        recurringPaymentId: String,
        ifMatch: String,
        request: UpdateRecurringPaymentOleada2Request
    ): AuthResult<RecurringPaymentOleada2Dto> =
        guarded { delegate.updateRecurringPaymentOleada2(recurringPaymentId, ifMatch, request) }
    override suspend fun deleteRecurringPaymentOleada2(recurringPaymentId: String): AuthResult<Unit> =
        guarded { delegate.deleteRecurringPaymentOleada2(recurringPaymentId) }
    override suspend fun getGoalsOleada2(
        limit: Int?,
        cursor: String?,
        status: String?
    ): AuthResult<List<GoalOleada2Dto>> = guarded { delegate.getGoalsOleada2(limit, cursor, status) }
    override suspend fun createGoalOleada2(
        request: CreateGoalOleada2Request,
        idempotencyKey: String?
    ): AuthResult<GoalOleada2Dto> = guarded { delegate.createGoalOleada2(request, idempotencyKey) }

    override suspend fun getUserExport(limit: Int?, cursor: String?): AuthResult<UserExportResponse> =
        guarded { delegate.getUserExport(limit, cursor) }
    override suspend fun getUserExportAll(limit: Int?): AuthResult<UserExportResponse> =
        guarded { delegate.getUserExportAll(limit) }
    override suspend fun getFinancialSummaryOleada3(period: String?): AuthResult<FinancialSummaryOleada3Dto> =
        guarded { delegate.getFinancialSummaryOleada3(period) }
    override suspend fun recordRecurringPaymentPaymentOleada3(
        recurringPaymentId: String,
        paidAt: String,
        amount: String,
        currency: String,
        idempotencyKey: String?
    ): AuthResult<MovementOleada2Dto> =
        guarded { delegate.recordRecurringPaymentPaymentOleada3(recurringPaymentId, paidAt, amount, currency, idempotencyKey) }
    override suspend fun deleteGoalOleada3(goalId: String): AuthResult<Unit> =
        guarded { delegate.deleteGoalOleada3(goalId) }
    override suspend fun previewGoalContribution(
        amount: String,
        currency: String,
        allocations: List<GoalAllocationDto>
    ): AuthResult<ContributionPreviewResponse> =
        guarded { delegate.previewGoalContribution(amount, currency, allocations) }
    override suspend fun createGoalContribution(
        amount: String,
        currency: String,
        allocations: List<GoalAllocationDto>,
        occurredAt: String,
        idempotencyKey: String?
    ): AuthResult<ContributionDto> =
        guarded { delegate.createGoalContribution(amount, currency, allocations, occurredAt, idempotencyKey) }
    override suspend fun getGoalContributions(
        limit: Int?,
        cursor: String?,
        goalId: String?,
        from: String?,
        to: String?,
        status: String?
    ): AuthResult<PageOfContributionResponse> =
        guarded { delegate.getGoalContributions(limit, cursor, goalId, from, to, status) }
    override suspend fun getGoalContributionDetail(contributionId: String): AuthResult<ContributionDto> =
        guarded { delegate.getGoalContributionDetail(contributionId) }
    override suspend fun reverseGoalContribution(
        contributionId: String,
        reason: String,
        idempotencyKey: String?
    ): AuthResult<ContributionDto> =
        guarded { delegate.reverseGoalContribution(contributionId, reason, idempotencyKey) }
    override suspend fun getBudgets(
        limit: Int?,
        cursor: String?,
        period: String?
    ): AuthResult<Pair<PageOfBudgetResponse, String?>> = guarded { delegate.getBudgets(limit, cursor, period) }
    override suspend fun replaceBudgets(
        period: String,
        currency: String,
        budgets: List<BudgetReplaceItemDto>,
        ifMatch: String
    ): AuthResult<Pair<PageOfBudgetResponse, String?>> =
        guarded { delegate.replaceBudgets(period, currency, budgets, ifMatch) }
    override suspend fun getBudgetUsage(period: String?): AuthResult<PageOfBudgetUsageResponse> =
        guarded { delegate.getBudgetUsage(period) }
    override suspend fun getDashboard(period: String?): AuthResult<DashboardResponse> =
        guarded { delegate.getDashboard(period) }
    override suspend fun getInsights(period: String?): AuthResult<PageOfInsightResponse> =
        guarded { delegate.getInsights(period) }
    override suspend fun getCategoryAnalytics(period: String?): AuthResult<PageOfCategoryAnalyticResponse> =
        guarded { delegate.getCategoryAnalytics(period) }
    override suspend fun getSpendingPatterns(period: String?): AuthResult<PageOfSpendingPatternResponse> =
        guarded { delegate.getSpendingPatterns(period) }
    override suspend fun getRecommendations(period: String?): AuthResult<PageOfRecommendationResponse> =
        guarded { delegate.getRecommendations(period) }
    override suspend fun getSavingsStreak(): AuthResult<SavingsStreakDto> =
        guarded { delegate.getSavingsStreak() }

    override suspend fun parseVoice(text: String, locale: String): AuthResult<VoiceParseResponse> =
        guarded { delegate.parseVoice(text, locale) }
}
