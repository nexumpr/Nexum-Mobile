package mx.nexum.app.financial.data

import mx.nexum.app.financial.data.dto.BootstrapProfileDto
import mx.nexum.app.financial.data.dto.BootstrapResponse
import mx.nexum.app.financial.data.dto.BootstrapSummaryDto
import mx.nexum.app.financial.data.dto.BudgetDto
import mx.nexum.app.financial.data.dto.BudgetUsageDto
import mx.nexum.app.financial.data.dto.CategoryAnalyticDto
import mx.nexum.app.financial.data.dto.CategoryDto
import mx.nexum.app.financial.data.dto.ConsentItemDto
import mx.nexum.app.financial.data.dto.DemoBootstrapResponse
import mx.nexum.app.financial.data.dto.DashboardResponse
import mx.nexum.app.financial.data.dto.EducationTipDto
import mx.nexum.app.financial.data.dto.FaqItemDto
import mx.nexum.app.financial.data.dto.FinancialSummaryOleada3Dto
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.FrequencyDto
import mx.nexum.app.financial.data.dto.GoalDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import mx.nexum.app.financial.data.dto.IncomeDto
import mx.nexum.app.financial.data.dto.InsightDto
import mx.nexum.app.financial.data.dto.MovementDto
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.data.dto.NotificationDto
import mx.nexum.app.financial.data.dto.NotificationPreferencesDto
import mx.nexum.app.financial.data.dto.OnboardingStatusResponse
import mx.nexum.app.financial.data.dto.PageOfBudgetResponse
import mx.nexum.app.financial.data.dto.PageOfBudgetUsageResponse
import mx.nexum.app.financial.data.dto.PageOfCategoryAnalyticResponse
import mx.nexum.app.financial.data.dto.PageOfInsightResponse
import mx.nexum.app.financial.data.dto.PageOfNotificationResponse
import mx.nexum.app.financial.data.dto.PageOfRecommendationResponse
import mx.nexum.app.financial.data.dto.PageOfReminderResponse
import mx.nexum.app.financial.data.dto.PageOfSpendingPatternResponse
import mx.nexum.app.financial.data.dto.PreferencesDto
import mx.nexum.app.financial.data.dto.PrivacyNoticeDto
import mx.nexum.app.financial.data.dto.QuietHours
import mx.nexum.app.financial.data.dto.RecommendationDto
import mx.nexum.app.financial.data.dto.RecurringPaymentDto
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import mx.nexum.app.financial.data.dto.ReminderDto
import mx.nexum.app.financial.data.dto.SavingsStreakDto
import mx.nexum.app.financial.data.dto.SpendingPatternDto
import mx.nexum.app.financial.data.dto.UserProfileDto

object GuestDemoData {
    const val SCOPE = "sandbox"
    const val AS_OF = "2026-11-30T12:00:00Z"
    const val PRIVACY_VERSION = "synthetic-demo-v3"

    val bootstrap: DemoBootstrapResponse = DemoBootstrapResponse(true, SCOPE)

    val bootstrapFull: BootstrapResponse = BootstrapResponse(
        profile = BootstrapProfileDto(
            id = "synthetic_demo_user",
            email = "invitado.demo@nexum.invalid",
            displayName = "Invitado Demo",
            emailVerified = false
        ),
        financialSummary = BootstrapSummaryDto(
            period = "2026-11",
            currency = "MXN",
            income = "24500.00",
            expenses = "11000.00",
            savings = "5000.00",
            net = "8500.00",
            asOf = AS_OF
        ),
        catalogVersion = "synthetic-demo"
    )

    val income: IncomeDto = IncomeDto("24500.00", "monthly", AS_OF, 1)

    val onboarding: OnboardingStatusResponse = OnboardingStatusResponse(
        completedSteps = listOf("profile", "income"),
        done = false,
        version = 1
    )

    val categories: List<CategoryDto> = listOf(
        CategoryDto("synthetic_demo_cat_food", "Comida", "expense", "utensils", true),
        CategoryDto("synthetic_demo_cat_housing", "Vivienda", "expense", "home", true),
        CategoryDto("synthetic_demo_cat_transport", "Transporte", "expense", "car", true),
        CategoryDto("synthetic_demo_cat_services", "Servicios", "expense", "bolt", true),
        CategoryDto("synthetic_demo_cat_income", "Ingresos", "income", "wallet", true)
    )

    val frequencies: List<FrequencyDto> = listOf(
        FrequencyDto("monthly", "Mensual", listOf("recurring")),
        FrequencyDto("weekly", "Semanal", listOf("recurring")),
        FrequencyDto("yearly", "Anual", listOf("recurring"))
    )

    val summary: FinancialSummaryResponse = FinancialSummaryResponse(
        income = 24500.0,
        fixedExpenses = 6800.0,
        variableExpenses = 4200.0,
        savings = 5000.0,
        available = 8500.0,
        currency = "MXN",
        period = "2026-11",
        asOf = AS_OF,
        incomeExact = "24500.00",
        expensesExact = "11000.00",
        savingsExact = "5000.00",
        netExact = "8500.00"
    )

    val summaryOleada3: FinancialSummaryOleada3Dto = FinancialSummaryOleada3Dto(
        period = "2026-11",
        currency = "MXN",
        income = "24500.00",
        expenses = "11000.00",
        savings = "5000.00",
        net = "8500.00",
        asOf = AS_OF
    )

    val movementsLegacy: List<MovementDto> = listOf(
        MovementDto(
            id = "synthetic_demo_mov_income",
            concept = "Nómina sintética",
            amount = 24500.0,
            categoryId = "synthetic_demo_cat_income",
            type = "income",
            frequency = "monthly",
            goalId = null,
            occurredAt = AS_OF,
            version = 1
        ),
        MovementDto(
            id = "synthetic_demo_mov_food",
            concept = "Comida de ejemplo",
            amount = 240.0,
            categoryId = "synthetic_demo_cat_food",
            type = "expense",
            frequency = null,
            goalId = null,
            occurredAt = AS_OF,
            version = 1
        )
    )

    val movements: List<MovementOleada2Dto> = listOf(
        MovementOleada2Dto(
            id = "synthetic_demo_mov_income",
            type = "income",
            amount = "24500.00",
            categoryId = "synthetic_demo_cat_income",
            description = "Ingreso sintético",
            occurredAt = AS_OF,
            version = 1
        ),
        MovementOleada2Dto(
            id = "synthetic_demo_mov_food",
            type = "expense",
            amount = "240.00",
            categoryId = "synthetic_demo_cat_food",
            description = "Comida de ejemplo",
            occurredAt = AS_OF,
            version = 1
        ),
        MovementOleada2Dto(
            id = "synthetic_demo_mov_transport",
            type = "expense",
            amount = "180.00",
            categoryId = "synthetic_demo_cat_transport",
            description = "Transporte de ejemplo",
            occurredAt = AS_OF,
            version = 1
        ),
        MovementOleada2Dto(
            id = "synthetic_demo_mov_services",
            type = "expense",
            amount = "950.00",
            categoryId = "synthetic_demo_cat_services",
            description = "Servicios de ejemplo",
            occurredAt = AS_OF,
            version = 1
        )
    )

    val recurringLegacy: List<RecurringPaymentDto> = listOf(
        RecurringPaymentDto(
            id = "synthetic_demo_rec_rent",
            concept = "Renta sintética",
            amount = 5800.0,
            categoryId = "synthetic_demo_cat_housing",
            type = "fixed",
            frequency = "monthly",
            fixedMonthlyEquivalent = 5800.0,
            active = true,
            version = 1
        ),
        RecurringPaymentDto(
            id = "synthetic_demo_rec_phone",
            concept = "Telefonía sintética",
            amount = 420.0,
            categoryId = "synthetic_demo_cat_services",
            type = "fixed",
            frequency = "monthly",
            fixedMonthlyEquivalent = 420.0,
            active = true,
            version = 1
        )
    )

    val recurring: List<RecurringPaymentOleada2Dto> = listOf(
        RecurringPaymentOleada2Dto(
            id = "synthetic_demo_rec_rent",
            name = "Renta sintética",
            amount = "5800.00",
            frequency = "monthly",
            nextDueDate = "2026-12-01",
            active = true,
            version = 1,
            type = "fixed",
            startDate = "2026-01-01",
            dueDay = 1
        ),
        RecurringPaymentOleada2Dto(
            id = "synthetic_demo_rec_phone",
            name = "Telefonía sintética",
            amount = "420.00",
            frequency = "monthly",
            nextDueDate = "2026-12-05",
            active = true,
            version = 1,
            type = "fixed",
            startDate = "2026-01-05",
            dueDay = 5
        ),
        RecurringPaymentOleada2Dto(
            id = "synthetic_demo_rec_gym",
            name = "Gimnasio sintético",
            amount = "580.00",
            frequency = "monthly",
            nextDueDate = "2026-12-10",
            active = true,
            version = 1,
            type = "fixed",
            startDate = "2026-02-10",
            dueDay = 10
        )
    )

    val goalsLegacy: List<GoalDto> = listOf(
        GoalDto(
            id = "synthetic_demo_goal_emergency",
            name = "Fondo de emergencia",
            targetAmount = 30000.0,
            savedAmount = 10500.0,
            initialSaved = 9000.0,
            emoji = null,
            targetDate = "2027-03-31",
            status = "active",
            progressPercent = 35.0,
            version = 1
        )
    )

    val goals: List<GoalOleada2Dto> = listOf(
        GoalOleada2Dto(
            id = "synthetic_demo_goal_emergency",
            name = "Fondo de emergencia",
            targetAmount = "30000.00",
            savedAmount = "10500.00",
            targetDate = "2027-03-31",
            status = "active",
            version = 1,
            openingSaved = "9000.00"
        ),
        GoalOleada2Dto(
            id = "synthetic_demo_goal_laptop",
            name = "Laptop de ejemplo",
            targetAmount = "18000.00",
            savedAmount = "7200.00",
            targetDate = "2027-01-31",
            status = "active",
            version = 1,
            openingSaved = "5000.00"
        ),
        GoalOleada2Dto(
            id = "synthetic_demo_goal_trip",
            name = "Viaje sintético",
            targetAmount = "12000.00",
            savedAmount = "3000.00",
            targetDate = "2027-06-30",
            status = "active",
            version = 1,
            openingSaved = "1000.00"
        )
    )

    val budgets: PageOfBudgetResponse = PageOfBudgetResponse(
        items = listOf(
            BudgetDto("synthetic_demo_cat_food", "2026-11", "4500.00", "MXN", 1),
            BudgetDto("synthetic_demo_cat_transport", "2026-11", "2500.00", "MXN", 1),
            BudgetDto("synthetic_demo_cat_services", "2026-11", "3000.00", "MXN", 1)
        ),
        nextCursor = null
    )

    val budgetUsage: PageOfBudgetUsageResponse = PageOfBudgetUsageResponse(
        items = listOf(
            BudgetUsageDto("synthetic_demo_cat_food", "2026-11", "3120.00", "4500.00", "MXN"),
            BudgetUsageDto("synthetic_demo_cat_transport", "2026-11", "980.00", "2500.00", "MXN"),
            BudgetUsageDto("synthetic_demo_cat_services", "2026-11", "1100.00", "3000.00", "MXN")
        ),
        nextCursor = null
    )

    val dashboard: DashboardResponse = DashboardResponse(
        period = "2026-11",
        summary = summaryOleada3,
        goals = goals,
        latestMovements = movements.take(3),
        asOf = AS_OF
    )

    val insights: PageOfInsightResponse = PageOfInsightResponse(
        items = listOf(
            InsightDto(
                id = "synthetic_demo_insight_food",
                title = "Comida estable",
                explanation = "Gasto sintético de comida dentro del presupuesto de ejemplo.",
                period = "2026-11",
                evidenceCount = 12,
                modelVersion = "synthetic-demo-1"
            ),
            InsightDto(
                id = "synthetic_demo_insight_savings",
                title = "Ahorro constante",
                explanation = "Aportaciones sintéticas continuas a metas de ejemplo.",
                period = "2026-11",
                evidenceCount = 9,
                modelVersion = "synthetic-demo-1"
            )
        ),
        nextCursor = null,
        enoughData = true,
        minimumSamples = 1
    )

    val categoryAnalytics: PageOfCategoryAnalyticResponse = PageOfCategoryAnalyticResponse(
        items = listOf(
            CategoryAnalyticDto("synthetic_demo_cat_food", "2026-11", "3120.00", "MXN", 28),
            CategoryAnalyticDto("synthetic_demo_cat_housing", "2026-11", "5800.00", "MXN", 53),
            CategoryAnalyticDto("synthetic_demo_cat_transport", "2026-11", "980.00", "MXN", 9),
            CategoryAnalyticDto("synthetic_demo_cat_services", "2026-11", "1100.00", "MXN", 10)
        ),
        nextCursor = null
    )

    val spendingPatterns: PageOfSpendingPatternResponse = PageOfSpendingPatternResponse(
        items = listOf(
            SpendingPatternDto(
                "synthetic_demo_cat_food",
                "Compras de comida recurrentes en datos sintéticos.",
                12,
                "2026-11"
            ),
            SpendingPatternDto(
                "synthetic_demo_cat_transport",
                "Transporte frecuente en datos sintéticos.",
                8,
                "2026-11"
            )
        ),
        nextCursor = null
    )

    val recommendations: PageOfRecommendationResponse = PageOfRecommendationResponse(
        items = listOf(
            RecommendationDto(
                id = "synthetic_demo_rec_food",
                title = "Revisa tu presupuesto de comida",
                reason = "El ejemplo muestra un 69% del límite sintético usado.",
                disclaimer = "Recomendación demostrativa con datos sintéticos.",
                modelVersion = "synthetic-demo-1"
            ),
            RecommendationDto(
                id = "synthetic_demo_rec_goal",
                title = "Mantén tu meta de emergencia",
                reason = "La meta sintética conserva aportaciones mensuales.",
                disclaimer = "Recomendación demostrativa con datos sintéticos.",
                modelVersion = "synthetic-demo-1"
            )
        ),
        nextCursor = null,
        hasEnoughData = true
    )

    val savingsStreak: SavingsStreakDto = SavingsStreakDto(
        days = 12,
        timezone = "America/Mexico_City",
        asOfDate = "2026-11-30"
    )

    val profile: UserProfileDto = UserProfileDto(
        id = "synthetic_demo_user",
        email = "invitado.demo@nexum.invalid",
        displayName = "Invitado Demo",
        emailVerified = false,
        createdAt = AS_OF,
        version = 1
    )

    val preferences: PreferencesDto = PreferencesDto(
        locale = "es-MX",
        language = "es",
        timezone = "America/Mexico_City",
        version = 1
    )

    val privacyNotice: PrivacyNoticeDto = PrivacyNoticeDto(
        version = PRIVACY_VERSION,
        title = "Aviso de privacidad sintético",
        body = "Este aviso es un ejemplo para la demostración; no describe tratamiento real de datos.",
        publishedAt = AS_OF
    )

    val consents: List<ConsentItemDto> = listOf(
        ConsentItemDto("synthetic_demo_consent", PRIVACY_VERSION, "privacyNotice", true, AS_OF)
    )

    val faq: List<FaqItemDto> = listOf(
        FaqItemDto(
            "synthetic_demo_faq_demo",
            "¿Qué es el modo Demo?",
            "Es un entorno aislado con datos sintéticos; no mueve dinero ni consulta tu cuenta real."
        ),
        FaqItemDto(
            "synthetic_demo_faq_mutations",
            "¿Puedo registrar movimientos?",
            "No. Las operaciones de escritura están deshabilitadas en la demostración."
        )
    )

    val educationTips: List<EducationTipDto> = listOf(
        EducationTipDto(
            "synthetic_demo_tip_budget",
            "Presupuesto de ejemplo",
            "Separa necesidades, gustos y ahorro usando cifras sintéticas.",
            "presupuesto"
        ),
        EducationTipDto(
            "synthetic_demo_tip_goal",
            "Meta de ejemplo",
            "Divide una meta grande en aportaciones mensuales alcanzables.",
            "ahorro"
        )
    )

    val notificationPreferences: NotificationPreferencesDto = NotificationPreferencesDto(
        pushEnabled = false,
        emailEnabled = false,
        reminderEnabled = true,
        version = 1,
        budgetAlerts = true,
        goalUpdates = true,
        recurringReminders = true,
        streakReminders = false,
        timeZone = "America/Mexico_City",
        quietHours = QuietHours(true, "22:00", "07:00")
    )

    val notifications: PageOfNotificationResponse = PageOfNotificationResponse(
        items = listOf(
            NotificationDto(
                id = "synthetic_demo_notification_budget",
                title = "Presupuesto sintético",
                message = "Tu ejemplo de comida está dentro del límite.",
                isRead = false,
                createdAt = AS_OF,
                unreadCount = 1
            ),
            NotificationDto(
                id = "synthetic_demo_notification_goal",
                title = "Meta sintética",
                message = "El fondo de emergencia avanzó este mes.",
                isRead = true,
                createdAt = AS_OF,
                unreadCount = null
            )
        ),
        nextCursor = null,
        unreadCount = 1
    )

    val reminders: PageOfReminderResponse = PageOfReminderResponse(
        items = listOf(
            ReminderDto(
                id = "synthetic_demo_reminder_rent",
                title = "Revisar renta sintética",
                dueAt = "2026-12-01T09:00:00Z",
                timezone = "America/Mexico_City",
                active = true,
                version = 1,
                frequency = "monthly"
            ),
            ReminderDto(
                id = "synthetic_demo_reminder_goal",
                title = "Aportar a meta sintética",
                dueAt = "2026-12-15T09:00:00Z",
                timezone = "America/Mexico_City",
                active = true,
                version = 1,
                frequency = "monthly"
            )
        ),
        nextCursor = null
    )
}
