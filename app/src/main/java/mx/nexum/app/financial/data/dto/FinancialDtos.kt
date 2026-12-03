package mx.nexum.app.financial.data.dto

import com.google.gson.annotations.SerializedName

// NEXUM-E022: Categories Catalog DTOs
data class CategoryDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("type") val type: String? = null,
    @SerializedName("icon") val icon: String? = null,
    @SerializedName("active") val active: Boolean? = null
) {
    val isActive: Boolean get() = active != false
}

data class PageOfCategoryResponse(
    @SerializedName("items") val items: List<CategoryDto>
)

// NEXUM-E023: Frequencies Catalog DTOs
data class FrequencyDto(
    @SerializedName(value = "code", alternate = ["id"]) val code: String,
    @SerializedName("label") val label: String,
    @SerializedName("validFor") val validFor: List<String>?
)

data class PageOfFrequencyResponse(
    @SerializedName("items") val items: List<FrequencyDto>
)

// NEXUM-E021: Bootstrap DTOs (contrato: profile, financialSummary, catalogVersion)
data class BootstrapResponse(
    @SerializedName("profile") val profile: BootstrapProfileDto?,
    @SerializedName("financialSummary") val financialSummary: BootstrapSummaryDto?,
    @SerializedName("catalogVersion") val catalogVersion: String?
)

data class BootstrapProfileDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("emailVerified") val emailVerified: Boolean,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("version") val version: Int? = null
)

data class BootstrapSummaryDto(
    @SerializedName("period") val period: String,
    @SerializedName("currency") val currency: String,
    @SerializedName("income") val income: String,
    @SerializedName("expenses") val expenses: String,
    @SerializedName("savings") val savings: String,
    @SerializedName("net") val net: String,
    @SerializedName("asOf") val asOf: String
)

// Units 360, 370, 380: Income & Financial Summary DTOs
data class IncomeDto(
    @SerializedName("amount") val amount: String,
    @SerializedName("frequency") val frequency: String,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("version") val version: Int? = null
)

data class UpdateIncomeRequest(
    @SerializedName("amount") val amount: String,
    @SerializedName("frequency") val frequency: String,
    @SerializedName("currency") val currency: String = "MXN"
)

/**
 * Resumen financiero. Los campos *Exact provienen literalmente de E026/E051 (decimales exactos como String);
 * los Double heredados solo existen para datos demo y pruebas antiguas y nunca se calculan localmente.
 */
data class FinancialSummaryResponse(
    @SerializedName(value = "income", alternate = ["incomeEquivalent"]) val income: Double = 0.0,
    @SerializedName(value = "fixedExpenses", alternate = ["recurringFixedEstimate"]) val fixedExpenses: Double = 0.0,
    @SerializedName(value = "variableExpenses", alternate = ["antExpenses"]) val variableExpenses: Double = 0.0,
    @SerializedName(value = "savings", alternate = ["goalReservations"]) val savings: Double = 0.0,
    @SerializedName(value = "available", alternate = ["availableEstimate"]) val available: Double = 0.0,
    @SerializedName("currency") val currency: String? = null,
    val period: String? = null,
    val asOf: String? = null,
    val incomeExact: String? = null,
    val expensesExact: String? = null,
    val savingsExact: String? = null,
    val netExact: String? = null
) {
    /** Valor exacto del servidor; null si es inválido (no se sustituye por 0). El legado Double solo aplica si no hay cadena exacta. */
    private fun exact(value: String?, legacy: Double): java.math.BigDecimal? =
        if (value != null) value.toBigDecimalOrNull()
        else if (legacy.isNaN() || legacy.isInfinite()) null
        else java.math.BigDecimal.valueOf(legacy)

    /** Ingresos reales registrados en el periodo (no es el ingreso habitual configurado). */
    val incomeAmount: java.math.BigDecimal? get() = exact(incomeExact, income)
    /** Gastos efectivamente registrados (los pagos programados no pagados no se incluyen). */
    val expensesAmount: java.math.BigDecimal? get() = exact(expensesExact, fixedExpenses + variableExpenses)
    val savingsAmount: java.math.BigDecimal? get() = exact(savingsExact, savings)
    /** Saldo neto del servidor; puede ser negativo. */
    val netAmount: java.math.BigDecimal? get() = exact(netExact, available)
}

fun FinancialSummaryOleada3Dto.toSummaryResponse(): FinancialSummaryResponse = FinancialSummaryResponse(
    income = income.toDoubleOrNull() ?: Double.NaN,
    fixedExpenses = expenses.toDoubleOrNull() ?: Double.NaN,
    savings = savings.toDoubleOrNull() ?: Double.NaN,
    available = net.toDoubleOrNull() ?: Double.NaN,
    currency = currency,
    period = period,
    asOf = asOf,
    incomeExact = income,
    expensesExact = expenses,
    savingsExact = savings,
    netExact = net
)

// Units 390, 400, 410, 420, 320: Movements DTOs
data class MovementDto(
    @SerializedName("id") val id: String,
    @SerializedName("concept") val concept: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("type") val type: String,
    @SerializedName("frequency") val frequency: String?,
    @SerializedName("goalId") val goalId: String?,
    @SerializedName("occurredAt") val occurredAt: String,
    @SerializedName("version") val version: Int? = null
)

data class CreateMovementRequest(
    @SerializedName("concept") val concept: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("type") val type: String,
    @SerializedName("frequency") val frequency: String?,
    @SerializedName("goalId") val goalId: String?,
    @SerializedName("occurredAt") val occurredAt: String
)

data class UpdateMovementRequest(
    @SerializedName("concept") val concept: String?,
    @SerializedName("amount") val amount: Double?,
    @SerializedName("categoryId") val categoryId: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("frequency") val frequency: String?,
    @SerializedName("goalId") val goalId: String?,
    @SerializedName("occurredAt") val occurredAt: String?
)

// Units 330, 340: Recurring Payments DTOs
data class RecurringPaymentDto(
    @SerializedName("id") val id: String,
    @SerializedName("concept") val concept: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("type") val type: String,
    @SerializedName("frequency") val frequency: String,
    @SerializedName("fixedMonthlyEquivalent") val fixedMonthlyEquivalent: Double?,
    @SerializedName("active") val active: Boolean,
    @SerializedName("version") val version: Int? = null
)

data class CreateRecurringPaymentRequest(
    @SerializedName("concept") val concept: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("type") val type: String,
    @SerializedName("frequency") val frequency: String
)

data class UpdateRecurringPaymentRequest(
    @SerializedName("concept") val concept: String?,
    @SerializedName("amount") val amount: Double?,
    @SerializedName("categoryId") val categoryId: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("frequency") val frequency: String?
)

data class RecordPaymentRequest(
    @SerializedName("occurredAt") val occurredAt: String,
    @SerializedName("amount") val amount: Double?
)

data class RecordPaymentResponse(
    @SerializedName("movementId") val movementId: String,
    @SerializedName("recurringPaymentId") val recurringPaymentId: String,
    @SerializedName("updatedSummary") val updatedSummary: FinancialSummaryResponse?
)

// Unit 350: Savings Goals DTOs
data class GoalDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("targetAmount") val targetAmount: Double,
    @SerializedName("savedAmount") val savedAmount: Double,
    @SerializedName("initialSaved") val initialSaved: Double,
    @SerializedName("emoji") val emoji: String?,
    @SerializedName("targetDate") val targetDate: String?,
    @SerializedName("status") val status: String,
    @SerializedName("progressPercent") val progressPercent: Double,
    @SerializedName("version") val version: Int? = null
)

data class CreateGoalRequest(
    @SerializedName("name") val name: String,
    @SerializedName("targetAmount") val targetAmount: Double,
    @SerializedName("initialSaved") val initialSaved: Double,
    @SerializedName("emoji") val emoji: String?,
    @SerializedName("targetDate") val targetDate: String?
)

data class CreateGoalResponse(
    @SerializedName("goalId") val goalId: String,
    @SerializedName("savedAmount") val savedAmount: Double,
    @SerializedName("remaining") val remaining: Double,
    @SerializedName("progressPercent") val progressPercent: Double
)

// E018/E019: onboarding canónico
object OnboardingSteps {
    const val PROFILE = "profile"
    const val INCOME = "income"
    const val PRIVACY = "privacy"
    const val PERMISSIONS = "permissions"
    val ALL = listOf(PROFILE, INCOME, PRIVACY, PERMISSIONS)
}

data class OnboardingStatusResponse(
    @SerializedName("completedSteps") val completedSteps: List<String> = emptyList(),
    @SerializedName("done") val done: Boolean = false,
    @SerializedName("version") val version: Int = 1,
    @SerializedName("microphone") val microphone: Boolean? = null,
    @SerializedName("notifications") val notifications: Boolean? = null,
    @SerializedName("configured") val configured: Boolean? = null,
    @SerializedName("completedAt") val completedAt: String? = null
)

data class UpdateOnboardingRequest(
    @SerializedName("completedSteps") val completedSteps: List<String>,
    @SerializedName("microphone") val microphone: Boolean? = null,
    @SerializedName("notifications") val notifications: Boolean? = null,
    @SerializedName("configured") val configured: Boolean? = null
)

// Oleada 1 DTOs (E012, E013, E015, E016, E017, E068, E069, E070, E071)
data class UserProfileDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName(value = "displayName", alternate = ["name"]) val displayName: String? = null,
    @SerializedName("emailVerified") val emailVerified: Boolean? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("version") val version: Int? = null
)

data class UpdateProfileRequest(
    @SerializedName("displayName") val displayName: String
)

/** Contrato PrivacyNotice: version, effectiveAt, text, url, content (opcional), requiresAcceptance. */
data class PrivacyNoticeDto(
    @SerializedName("version") val version: String,
    @SerializedName("title") val title: String? = null,
    @SerializedName(value = "body", alternate = ["content"]) val body: String? = null,
    @SerializedName(value = "publishedAt", alternate = ["effectiveAt"]) val publishedAt: String? = null,
    @SerializedName("text") val text: String? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("requiresAcceptance") val requiresAcceptance: Boolean? = null
)

object ConsentPurpose {
    const val PRIVACY_NOTICE = "privacyNotice"
    const val NOTIFICATIONS = "notifications"
    const val ANALYTICS = "analytics"
}

data class ConsentItemDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("noticeVersion") val noticeVersion: String,
    @SerializedName("purpose") val purpose: String,
    @SerializedName("granted") val granted: Boolean,
    @SerializedName("recordedAt") val recordedAt: String
)

data class PageOfConsentResponse(
    @SerializedName("items") val items: List<ConsentItemDto> = emptyList(),
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class RecordConsentRequest(
    @SerializedName("noticeVersion") val noticeVersion: String,
    @SerializedName("purpose") val purpose: String,
    @SerializedName("granted") val granted: Boolean
)

data class PreferencesDto(
    @SerializedName("locale") val locale: String? = null,
    @SerializedName("language") val language: String? = null,
    @SerializedName("timezone") val timezone: String? = null,
    @SerializedName("version") val version: Int? = null
) {
    fun resolvedLanguage(default: String): String = locale ?: language ?: default

    fun resolvedTimezone(default: String): String = timezone ?: default
}

data class UpdatePreferencesRequest(
    @SerializedName("locale") val locale: String?,
    @SerializedName("timezone") val timezone: String?
)

data class FaqItemDto(
    @SerializedName("id") val id: String,
    @SerializedName("question") val question: String,
    @SerializedName("answer") val answer: String
)

data class PageOfFaqResponse(
    @SerializedName("items") val items: List<FaqItemDto>
)

data class EducationTipDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName(value = "content", alternate = ["text"]) val content: String? = null,
    @SerializedName("category") val category: String? = null
)

data class PageOfTipResponse(
    @SerializedName("items") val items: List<EducationTipDto>
)

// Oleada 2 DTOs (E014, E027–E041)
data class DeleteAccountRequest(
    @SerializedName("confirmation") val confirmation: String = "DELETE_MY_ACCOUNT",
    @SerializedName("currentPassword") val currentPassword: String
)

data class DeleteAccountResponse(
    @SerializedName("requestId") val requestId: String,
    @SerializedName("status") val status: String,
    @SerializedName("requestedAt") val requestedAt: String,
    @SerializedName("sessionsRevoked") val sessionsRevoked: Boolean
)

data class MovementOleada2Dto(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("description") val description: String,
    @SerializedName("occurredAt") val occurredAt: String,
    @SerializedName("version") val version: Int,
    @SerializedName("contributionId") val contributionId: String? = null,
    @SerializedName("recurringPaymentId") val recurringPaymentId: String? = null
)

/** E030: solo categoryId, description y occurredAt son editables; monto, moneda y tipo no se envían. */
data class MovementPatchRequest(
    @SerializedName("categoryId") val categoryId: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("occurredAt") val occurredAt: String? = null
)

data class MovementsListResponse(
    @SerializedName("items") val items: List<MovementOleada2Dto>,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class CreateMovementOleada2Request(
    @SerializedName("type") val type: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("description") val description: String,
    @SerializedName("occurredAt") val occurredAt: String
)

data class UpdateMovementOleada2Request(
    @SerializedName("categoryId") val categoryId: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("occurredAt") val occurredAt: String? = null
)

data class RecurringPaymentOleada2Dto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("frequency") val frequency: String,
    @SerializedName("nextDueDate") val nextDueDate: String,
    @SerializedName("active") val active: Boolean,
    @SerializedName("version") val version: Int,
    @SerializedName("type") val type: String,
    @SerializedName("startDate") val startDate: String,
    @SerializedName("dueDay") val dueDay: Int? = null
)

data class RecurringPaymentsListResponse(
    @SerializedName("items") val items: List<RecurringPaymentOleada2Dto>,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class CreateRecurringPaymentOleada2Request(
    @SerializedName("name") val name: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("frequency") val frequency: String,
    @SerializedName("nextDueDate") val nextDueDate: String,
    @SerializedName("type") val type: String,
    @SerializedName("startDate") val startDate: String,
    @SerializedName("dueDay") val dueDay: Int? = null
)

data class UpdateRecurringPaymentOleada2Request(
    @SerializedName("name") val name: String? = null,
    @SerializedName("amount") val amount: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("nextDueDate") val nextDueDate: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("startDate") val startDate: String? = null,
    @SerializedName("dueDay") val dueDay: Int? = null
)

data class GoalOleada2Dto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("targetAmount") val targetAmount: String,
    @SerializedName("savedAmount") val savedAmount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("targetDate") val targetDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("version") val version: Int,
    @SerializedName("openingSaved") val openingSaved: String? = null
)

data class GoalTotalsDto(
    @SerializedName("activeCount") val activeCount: Int,
    @SerializedName("saved") val saved: String
)

data class GoalsListResponse(
    @SerializedName("items") val items: List<GoalOleada2Dto>,
    @SerializedName("totals") val totals: GoalTotalsDto? = null,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class CreateGoalOleada2Request(
    @SerializedName("name") val name: String,
    @SerializedName("targetAmount") val targetAmount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("targetDate") val targetDate: String,
    @SerializedName("initialSavedAmount") val initialSavedAmount: String? = null
)

data class UpdateGoalOleada2Request(
    @SerializedName("name") val name: String? = null,
    @SerializedName("targetAmount") val targetAmount: String? = null,
    @SerializedName("targetDate") val targetDate: String? = null,
    @SerializedName("status") val status: String? = null
)

data class GoalPatch(
    @SerializedName("name") val name: String? = null,
    @SerializedName("targetAmount") val targetAmount: String? = null,
    @SerializedName("targetDate") val targetDate: String? = null,
    @SerializedName("status") val status: String? = null
) {
    init {
        require(status == null || status in setOf("active", "achieved", "archived")) {
            "status debe ser active, achieved o archived"
        }
    }
}

// Oleada 3 DTOs (E020, E026, E037, E042–E051)
data class UserExportResponse(
    @SerializedName("profile") val profile: UserProfileDto,
    @SerializedName("exportedAt") val exportedAt: String,
    @SerializedName("movements") val movements: List<MovementOleada2Dto>,
    @SerializedName("goals") val goals: List<GoalOleada2Dto>,
    @SerializedName("consents") val consents: List<ConsentItemDto>,
    @SerializedName("contributions") val contributions: List<ContributionDto>? = null,
    @SerializedName("budgets") val budgets: List<BudgetDto>? = null,
    @SerializedName("recurringPayments") val recurringPayments: List<RecurringPaymentOleada2Dto>? = null,
    @SerializedName("notifications") val notifications: List<NotificationDto>? = null,
    @SerializedName("reminders") val reminders: List<ReminderDto>? = null,
    @SerializedName("pushDevices") val pushDevices: List<PushDeviceResponse>? = null,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class FinancialSummaryOleada3Dto(
    @SerializedName("period") val period: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("income") val income: String,
    @SerializedName("expenses") val expenses: String,
    @SerializedName("savings") val savings: String,
    @SerializedName("net") val net: String,
    @SerializedName("asOf") val asOf: String
)

data class RecurringPaymentRecordPaymentRequest(
    @SerializedName("paidAt") val paidAt: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN"
)

data class GoalAllocationDto(
    @SerializedName("goalId") val goalId: String,
    @SerializedName("amount") val amount: String
)

data class ContributionPreviewRequest(
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("allocations") val allocations: List<GoalAllocationDto>
)

data class ContributionPreviewResponse(
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("allocations") val allocations: List<GoalAllocationDto>,
    @SerializedName("remaining") val remaining: String,
    @SerializedName("canCommit") val canCommit: Boolean
)

data class ContributionCreateRequest(
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("allocations") val allocations: List<GoalAllocationDto>,
    @SerializedName("occurredAt") val occurredAt: String
)

data class ContributionDto(
    @SerializedName("id") val id: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("allocations") val allocations: List<GoalAllocationDto>,
    @SerializedName("occurredAt") val occurredAt: String,
    @SerializedName("status") val status: String,
    @SerializedName("version") val version: Int
)

data class PageOfContributionResponse(
    @SerializedName("items") val items: List<ContributionDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class ReverseContributionRequest(
    @SerializedName("reason") val reason: String
)

data class BudgetDto(
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("period") val period: String,
    @SerializedName("limitAmount") val limitAmount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("version") val version: Int
)

data class PageOfBudgetResponse(
    @SerializedName("items") val items: List<BudgetDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class BudgetReplaceItemDto(
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("limitAmount") val limitAmount: String
)

data class BudgetReplaceRequest(
    @SerializedName("period") val period: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("budgets") val budgets: List<BudgetReplaceItemDto>
)

data class BudgetUsageDto(
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("period") val period: String,
    @SerializedName("usedAmount") val usedAmount: String,
    @SerializedName("limitAmount") val limitAmount: String,
    @SerializedName("currency") val currency: String = "MXN"
)

data class PageOfBudgetUsageResponse(
    @SerializedName("items") val items: List<BudgetUsageDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class DashboardResponse(
    @SerializedName("period") val period: String,
    @SerializedName("summary") val summary: FinancialSummaryOleada3Dto,
    @SerializedName("goals") val goals: List<GoalOleada2Dto>,
    @SerializedName("latestMovements") val latestMovements: List<MovementOleada2Dto>,
    @SerializedName("asOf") val asOf: String
)

// Oleadas 4 & 5 DTOs (E021, E052–E067, E072–E075)

// E052: Insights
data class InsightDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("explanation") val explanation: String,
    @SerializedName("period") val period: String,
    @SerializedName("evidenceCount") val evidenceCount: Int,
    @SerializedName("modelVersion") val modelVersion: String
)

data class PageOfInsightResponse(
    @SerializedName("items") val items: List<InsightDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null,
    @SerializedName("enoughData") val enoughData: Boolean = true,
    @SerializedName("minimumSamples") val minimumSamples: Int = 1
)

// E053: Category Analytics
data class CategoryAnalyticDto(
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("period") val period: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("percentage") val percentage: Int
)

data class PageOfCategoryAnalyticResponse(
    @SerializedName("items") val items: List<CategoryAnalyticDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

// E054: Spending Patterns
data class SpendingPatternDto(
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("description") val description: String,
    @SerializedName("sampleSize") val sampleSize: Int,
    @SerializedName("period") val period: String
)

data class PageOfSpendingPatternResponse(
    @SerializedName("items") val items: List<SpendingPatternDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

// E055: Recommendations
data class RecommendationDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("reason") val reason: String,
    @SerializedName("disclaimer") val disclaimer: String,
    @SerializedName("modelVersion") val modelVersion: String
)

data class PageOfRecommendationResponse(
    @SerializedName("items") val items: List<RecommendationDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null,
    @SerializedName("hasEnoughData") val hasEnoughData: Boolean = true
)

// E056: Savings Streak
data class SavingsStreakDto(
    @SerializedName("days") val days: Int,
    @SerializedName("timezone") val timezone: String,
    @SerializedName("asOfDate") val asOfDate: String
)

// E057 & E058: Notification Preferences
data class QuietHours(
    @SerializedName("enabled") val enabled: Boolean,
    @SerializedName("start") val start: String? = null,
    @SerializedName("end") val end: String? = null
) {
    init {
        listOfNotNull(start, end).forEach { value ->
            require(value.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$"))) {
                "start/end deben tener formato HH:mm"
            }
        }
    }
}

data class NotificationPreferencesDto(
    @SerializedName("pushEnabled") val pushEnabled: Boolean,
    @SerializedName("emailEnabled") val emailEnabled: Boolean,
    @SerializedName("reminderEnabled") val reminderEnabled: Boolean,
    @SerializedName("version") val version: Int,
    @SerializedName("budgetAlerts") val budgetAlerts: Boolean = true,
    @SerializedName("goalUpdates") val goalUpdates: Boolean = true,
    @SerializedName("recurringReminders") val recurringReminders: Boolean = true,
    @SerializedName("streakReminders") val streakReminders: Boolean = false,
    @SerializedName("timeZone") val timeZone: String? = null,
    @SerializedName("quietHours") val quietHours: QuietHours? = null
)

data class UpdateNotificationPreferencesRequest(
    @SerializedName("pushEnabled") val pushEnabled: Boolean,
    @SerializedName("emailEnabled") val emailEnabled: Boolean,
    @SerializedName("reminderEnabled") val reminderEnabled: Boolean,
    @SerializedName("budgetAlerts") val budgetAlerts: Boolean = true,
    @SerializedName("goalUpdates") val goalUpdates: Boolean = true,
    @SerializedName("recurringReminders") val recurringReminders: Boolean = true,
    @SerializedName("streakReminders") val streakReminders: Boolean = false,
    @SerializedName("timeZone") val timeZone: String? = null,
    @SerializedName("quietHours") val quietHours: QuietHours? = null
)

// E059: FCM Push Token Register
data class PushTokenRegisterRequest(
    @SerializedName("provider") val provider: String = "fcm",
    @SerializedName("token") val token: String,
    @SerializedName("deviceLabel") val deviceLabel: String = "Android"
)

data class PushDeviceResponse(
    @SerializedName("id") val id: String,
    @SerializedName("provider") val provider: String,
    @SerializedName("deviceLabel") val deviceLabel: String,
    @SerializedName("registeredAt") val registeredAt: String
)

// E061: Notifications
data class NotificationDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("isRead") val isRead: Boolean,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("unreadCount") val unreadCount: Int? = null
)

data class PageOfNotificationResponse(
    @SerializedName("items") val items: List<NotificationDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null,
    @SerializedName("unreadCount") val unreadCount: Int = 0
)

data class AcceptedDto(
    @SerializedName("status") val status: String,
    @SerializedName("requestId") val requestId: String
) {
    init {
        require(status == "accepted") { "status debe ser accepted" }
    }
}

// E064-E067: Reminders
data class ReminderDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("dueAt") val dueAt: String,
    @SerializedName("timezone") val timezone: String,
    @SerializedName("active") val active: Boolean,
    @SerializedName("version") val version: Int,
    @SerializedName("frequency") val frequency: String? = null
)

data class PageOfReminderResponse(
    @SerializedName("items") val items: List<ReminderDto>,
    @SerializedName("nextCursor") val nextCursor: String? = null
)

data class CreateReminderRequest(
    @SerializedName("title") val title: String,
    @SerializedName("dueAt") val dueAt: String,
    @SerializedName("timezone") val timezone: String,
    @SerializedName("frequency") val frequency: String? = null
)

data class UpdateReminderRequest(
    @SerializedName("title") val title: String? = null,
    @SerializedName("dueAt") val dueAt: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("frequency") val frequency: String? = null
)

// E072 & E073: Health
data class HealthDto(
    @SerializedName("status") val status: String,
    @SerializedName("service") val service: String,
    @SerializedName("timestamp") val timestamp: String
)

// E074: Demo Bootstrap
data class DemoBootstrapResponse(
    @SerializedName("enabled") val enabled: Boolean,
    @SerializedName("scope") val scope: String
)

// E075: Voice Assistant Parse
data class VoiceParseRequest(
    @SerializedName("text") val text: String,
    @SerializedName("locale") val locale: String = "es-MX"
)

data class VoiceParseResponse(
    @SerializedName("intent") val intent: String,
    @SerializedName("requiresConfirmation") val requiresConfirmation: Boolean,
    @SerializedName("parsedAmount") val parsedAmount: String,
    @SerializedName("currency") val currency: String = "MXN"
)
