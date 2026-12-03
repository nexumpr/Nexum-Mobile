package mx.nexum.app.financial.data.network

import mx.nexum.app.financial.data.dto.AcceptedDto
import mx.nexum.app.financial.data.dto.BootstrapResponse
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
import mx.nexum.app.financial.data.dto.FrequencyDto
import mx.nexum.app.financial.data.dto.GoalDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import mx.nexum.app.financial.data.dto.GoalPatch
import mx.nexum.app.financial.data.dto.GoalsListResponse
import mx.nexum.app.financial.data.dto.HealthDto
import mx.nexum.app.financial.data.dto.IncomeDto
import mx.nexum.app.financial.data.dto.MovementDto
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.data.dto.MovementPatchRequest
import mx.nexum.app.financial.data.dto.MovementsListResponse
import mx.nexum.app.financial.data.dto.NotificationDto
import mx.nexum.app.financial.data.dto.NotificationPreferencesDto
import mx.nexum.app.financial.data.dto.OnboardingStatusResponse
import mx.nexum.app.financial.data.dto.PageOfConsentResponse
import mx.nexum.app.financial.data.dto.PageOfCategoryResponse
import mx.nexum.app.financial.data.dto.PageOfFaqResponse
import mx.nexum.app.financial.data.dto.PageOfFrequencyResponse
import mx.nexum.app.financial.data.dto.PageOfTipResponse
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
import mx.nexum.app.financial.data.dto.RecordConsentRequest
import mx.nexum.app.financial.data.dto.RecordPaymentRequest
import mx.nexum.app.financial.data.dto.RecordPaymentResponse
import mx.nexum.app.financial.data.dto.RecurringPaymentDto
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import mx.nexum.app.financial.data.dto.RecurringPaymentRecordPaymentRequest
import mx.nexum.app.financial.data.dto.RecurringPaymentsListResponse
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
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface FinancialApiService {

    @GET("catalogs/categories")
    suspend fun getCategories(
        @Query("locale") locale: String? = null
    ): PageOfCategoryResponse

    @GET("catalogs/frequencies")
    suspend fun getFrequencies(
        @Query("context") context: String? = null
    ): PageOfFrequencyResponse

    @GET("bootstrap")
    suspend fun getBootstrap(
        @Header("Authorization") authorization: String,
        @Query("include") include: String? = null
    ): BootstrapResponse

    @GET("income")
    suspend fun getIncome(
        @Header("Authorization") authorization: String
    ): retrofit2.Response<IncomeDto>

    @PUT("income")
    suspend fun updateIncome(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Body request: UpdateIncomeRequest
    ): retrofit2.Response<IncomeDto>

    @GET("financial-summary")
    suspend fun getFinancialSummary(
        @Header("Authorization") authorization: String
    ): FinancialSummaryResponse

    @GET("movements")
    suspend fun getMovements(
        @Header("Authorization") authorization: String,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): List<MovementDto>

    @POST("movements")
    suspend fun createMovement(
        @Header("Authorization") authorization: String,
        @Body request: CreateMovementRequest
    ): MovementDto

    @GET("movements/{movementId}")
    suspend fun getMovementDetail(
        @Header("Authorization") authorization: String,
        @Path("movementId") movementId: String
    ): retrofit2.Response<MovementDto>

    @PATCH("movements/{movementId}")
    suspend fun updateMovement(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Path("movementId") movementId: String,
        @Body request: UpdateMovementRequest
    ): retrofit2.Response<MovementDto>

    @DELETE("movements/{movementId}")
    suspend fun deleteMovement(
        @Header("Authorization") authorization: String,
        @Path("movementId") movementId: String,
        @Header("If-Match") ifMatch: String? = null
    ): retrofit2.Response<Unit>

    @GET("recurring-payments")
    suspend fun getRecurringPayments(
        @Header("Authorization") authorization: String,
        @Query("active") active: Boolean? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): List<RecurringPaymentDto>

    @POST("recurring-payments")
    suspend fun createRecurringPayment(
        @Header("Authorization") authorization: String,
        @Body request: CreateRecurringPaymentRequest
    ): RecurringPaymentDto

    @GET("recurring-payments/{recurringPaymentId}")
    suspend fun getRecurringPaymentDetailOleada2(
        @Header("Authorization") authorization: String,
        @Path("recurringPaymentId") recurringPaymentId: String
    ): retrofit2.Response<RecurringPaymentOleada2Dto>

    @GET("recurring-payments/{recurringPaymentId}")
    suspend fun getRecurringPaymentDetail(
        @Header("Authorization") authorization: String,
        @Path("recurringPaymentId") recurringPaymentId: String
    ): retrofit2.Response<RecurringPaymentDto>

    @PATCH("recurring-payments/{recurringPaymentId}")
    suspend fun updateRecurringPayment(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Path("recurringPaymentId") recurringPaymentId: String,
        @Body request: UpdateRecurringPaymentRequest
    ): retrofit2.Response<RecurringPaymentDto>

    @DELETE("recurring-payments/{recurringPaymentId}")
    suspend fun deleteRecurringPayment(
        @Header("Authorization") authorization: String,
        @Path("recurringPaymentId") recurringPaymentId: String
    ): retrofit2.Response<Unit>

    @POST("recurring-payments/{recurringPaymentId}/payments")
    suspend fun recordRecurringPaymentPayment(
        @Header("Authorization") authorization: String,
        @Path("recurringPaymentId") recurringPaymentId: String,
        @Body request: RecordPaymentRequest,
        @Header("Idempotency-Key") idempotencyKey: String? = null
    ): RecordPaymentResponse

    @GET("goals")
    suspend fun getGoals(
        @Header("Authorization") authorization: String,
        @Query("status") status: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): List<GoalDto>

    @POST("goals")
    suspend fun createGoal(
        @Header("Authorization") authorization: String,
        @Body request: CreateGoalRequest
    ): CreateGoalResponse

    @GET("goals/{goalId}")
    suspend fun getGoalDetail(
        @Header("Authorization") authorization: String,
        @Path("goalId") goalId: String
    ): retrofit2.Response<GoalDto>

    @GET("goals/{goalId}")
    suspend fun getGoalDetailOleada2(
        @Header("Authorization") authorization: String,
        @Path("goalId") goalId: String
    ): retrofit2.Response<GoalOleada2Dto>

    @PATCH("goals/{goalId}")
    suspend fun updateGoal(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Path("goalId") goalId: String,
        @Body request: GoalPatch
    ): retrofit2.Response<GoalOleada2Dto>

    @GET("users/me/onboarding")
    suspend fun getOnboardingStatus(
        @Header("Authorization") authorization: String
    ): OnboardingStatusResponse

    @PATCH("users/me/onboarding")
    suspend fun updateOnboardingStatus(
        @Header("Authorization") authorization: String,
        @Body request: UpdateOnboardingRequest
    ): OnboardingStatusResponse

    // Oleada 1 Endpoints (E012, E013, E015, E016, E017, E068, E069, E070, E071)
    @GET("users/me")
    suspend fun getUserProfile(
        @Header("Authorization") authorization: String
    ): retrofit2.Response<UserProfileDto>

    @PATCH("users/me")
    suspend fun updateProfile(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Body request: UpdateProfileRequest
    ): retrofit2.Response<UserProfileDto>

    @GET("privacy/notices/current")
    suspend fun getCurrentPrivacyNotice(
        @Query("locale") locale: String? = null
    ): PrivacyNoticeDto

    @GET("users/me/consents")
    suspend fun getUserConsents(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null
    ): PageOfConsentResponse

    @POST("users/me/consents")
    suspend fun recordConsent(
        @Header("Authorization") authorization: String,
        @Body request: RecordConsentRequest
    ): ConsentItemDto

    @GET("users/me/preferences")
    suspend fun getPreferences(
        @Header("Authorization") authorization: String
    ): retrofit2.Response<PreferencesDto>

    @PATCH("users/me/preferences")
    suspend fun updatePreferences(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Body request: UpdatePreferencesRequest
    ): retrofit2.Response<PreferencesDto>

    @GET("help/faq")
    suspend fun getFaq(
        @Query("locale") locale: String? = null
    ): PageOfFaqResponse

    @GET("education/tips")
    suspend fun getEducationTips(
        @Query("locale") locale: String? = null
    ): PageOfTipResponse

    // Oleada 2 (E014, E027–E041)
    @HTTP(method = "DELETE", path = "users/me", hasBody = true)
    suspend fun deleteAccount(
        @Header("Authorization") authorization: String,
        @Body request: DeleteAccountRequest
    ): DeleteAccountResponse

    @GET("movements")
    suspend fun getMovementsOleada2(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
        @Query("type") type: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): MovementsListResponse

    @POST("movements")
    suspend fun createMovementOleada2(
        @Header("Authorization") authorization: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateMovementOleada2Request
    ): MovementOleada2Dto

    @GET("movements/{movementId}")
    suspend fun getMovementDetailOleada2(
        @Header("Authorization") authorization: String,
        @Path("movementId") movementId: String
    ): retrofit2.Response<MovementOleada2Dto>

    @PATCH("movements/{movementId}")
    suspend fun patchMovementOleada2(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Path("movementId") movementId: String,
        @Body request: MovementPatchRequest
    ): retrofit2.Response<MovementOleada2Dto>

    @DELETE("movements/{movementId}")
    suspend fun deleteMovementOleada2(
        @Header("Authorization") authorization: String,
        @Path("movementId") movementId: String
    ): retrofit2.Response<Unit>

    @GET("recurring-payments")
    suspend fun getRecurringPaymentsOleada2(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
        @Query("active") active: Boolean? = null,
        @Query("type") type: String? = null
    ): RecurringPaymentsListResponse

    @POST("recurring-payments")
    suspend fun createRecurringPaymentOleada2(
        @Header("Authorization") authorization: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateRecurringPaymentOleada2Request
    ): RecurringPaymentOleada2Dto

    @PATCH("recurring-payments/{recurringPaymentId}")
    suspend fun updateRecurringPaymentOleada2(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Path("recurringPaymentId") recurringPaymentId: String,
        @Body request: UpdateRecurringPaymentOleada2Request
    ): RecurringPaymentOleada2Dto

    @DELETE("recurring-payments/{recurringPaymentId}")
    suspend fun deleteRecurringPaymentOleada2(
        @Header("Authorization") authorization: String,
        @Path("recurringPaymentId") recurringPaymentId: String
    ): retrofit2.Response<Unit>

    @GET("goals")
    suspend fun getGoalsOleada2(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
        @Query("status") status: String? = null
    ): GoalsListResponse

    @POST("goals")
    suspend fun createGoalOleada2(
        @Header("Authorization") authorization: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateGoalOleada2Request
    ): GoalOleada2Dto

    // Oleada 3 Endpoints (E020, E026, E037, E042–E051)
    @GET("users/me/export")
    suspend fun getUserExport(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null
    ): UserExportResponse

    @GET("financial-summary")
    suspend fun getFinancialSummaryOleada3(
        @Header("Authorization") authorization: String,
        @Query("period") period: String? = null
    ): FinancialSummaryOleada3Dto

    @POST("recurring-payments/{recurringPaymentId}/payments")
    suspend fun recordRecurringPaymentPaymentOleada3(
        @Header("Authorization") authorization: String,
        @Path("recurringPaymentId") recurringPaymentId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: RecurringPaymentRecordPaymentRequest
    ): MovementOleada2Dto

    @DELETE("goals/{goalId}")
    suspend fun deleteGoalOleada3(
        @Header("Authorization") authorization: String,
        @Path("goalId") goalId: String
    ): retrofit2.Response<Unit>

    @POST("goal-contributions/preview")
    suspend fun previewGoalContribution(
        @Header("Authorization") authorization: String,
        @Body request: ContributionPreviewRequest
    ): ContributionPreviewResponse

    @POST("goal-contributions")
    suspend fun createGoalContribution(
        @Header("Authorization") authorization: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: ContributionCreateRequest
    ): ContributionDto

    @GET("goal-contributions")
    suspend fun getGoalContributions(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
        @Query("goalId") goalId: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("status") status: String? = null
    ): PageOfContributionResponse

    @GET("goal-contributions/{contributionId}")
    suspend fun getGoalContributionDetail(
        @Header("Authorization") authorization: String,
        @Path("contributionId") contributionId: String
    ): ContributionDto

    @POST("goal-contributions/{contributionId}/reverse")
    suspend fun reverseGoalContribution(
        @Header("Authorization") authorization: String,
        @Path("contributionId") contributionId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: ReverseContributionRequest
    ): ContributionDto

    @GET("budgets")
    suspend fun getBudgets(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
        @Query("period") period: String? = null
    ): retrofit2.Response<PageOfBudgetResponse>

    @PUT("budgets")
    suspend fun replaceBudgets(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Body request: BudgetReplaceRequest
    ): retrofit2.Response<PageOfBudgetResponse>

    @GET("budgets/usage")
    suspend fun getBudgetUsage(
        @Header("Authorization") authorization: String,
        @Query("period") period: String? = null
    ): PageOfBudgetUsageResponse

    @GET("dashboard")
    suspend fun getDashboard(
        @Header("Authorization") authorization: String,
        @Query("period") period: String? = null
    ): DashboardResponse

    // Oleadas 4 & 5 Endpoints (E021, E052–E067, E072–E075)

    @GET("analytics/insights")
    suspend fun getInsights(
        @Header("Authorization") authorization: String,
        @Query("period") period: String? = null
    ): PageOfInsightResponse

    @GET("analytics/categories")
    suspend fun getCategoryAnalytics(
        @Header("Authorization") authorization: String,
        @Query("period") period: String? = null
    ): PageOfCategoryAnalyticResponse

    @GET("analytics/spending-patterns")
    suspend fun getSpendingPatterns(
        @Header("Authorization") authorization: String,
        @Query("period") period: String? = null
    ): PageOfSpendingPatternResponse

    @GET("analytics/recommendations")
    suspend fun getRecommendations(
        @Header("Authorization") authorization: String,
        @Query("period") period: String? = null
    ): PageOfRecommendationResponse

    @GET("analytics/savings-streak")
    suspend fun getSavingsStreak(
        @Header("Authorization") authorization: String
    ): SavingsStreakDto

    @GET("notification-preferences")
    suspend fun getNotificationPreferences(
        @Header("Authorization") authorization: String
    ): retrofit2.Response<NotificationPreferencesDto>

    @PUT("notification-preferences")
    suspend fun updateNotificationPreferences(
        @Header("Authorization") authorization: String,
        @Body request: UpdateNotificationPreferencesRequest
    ): retrofit2.Response<NotificationPreferencesDto>

    @POST("devices/push-tokens")
    suspend fun registerPushToken(
        @Header("Authorization") authorization: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: PushTokenRegisterRequest
    ): PushDeviceResponse

    @DELETE("devices/push-tokens/{deviceRegistrationId}")
    suspend fun deletePushToken(
        @Header("Authorization") authorization: String,
        @Path("deviceRegistrationId") deviceRegistrationId: String
    ): retrofit2.Response<Unit>

    @GET("notifications")
    suspend fun getNotifications(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
        @Query("isRead") isRead: Boolean? = null,
        @Query("type") type: String? = null
    ): PageOfNotificationResponse

    @PATCH("notifications/{notificationId}/read")
    suspend fun markNotificationRead(
        @Header("Authorization") authorization: String,
        @Path("notificationId") notificationId: String
    ): NotificationDto

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(
        @Header("Authorization") authorization: String
    ): retrofit2.Response<AcceptedDto>

    @GET("reminders")
    suspend fun getReminders(
        @Header("Authorization") authorization: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
        @Query("active") active: Boolean? = null
    ): PageOfReminderResponse

    @POST("reminders")
    suspend fun createReminder(
        @Header("Authorization") authorization: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateReminderRequest
    ): ReminderDto

    @PATCH("reminders/{reminderId}")
    suspend fun updateReminder(
        @Header("Authorization") authorization: String,
        @Header("If-Match") ifMatch: String,
        @Path("reminderId") reminderId: String,
        @Body request: UpdateReminderRequest
    ): ReminderDto

    @DELETE("reminders/{reminderId}")
    suspend fun deleteReminder(
        @Header("Authorization") authorization: String,
        @Path("reminderId") reminderId: String
    ): retrofit2.Response<Unit>

    @GET("health/live")
    suspend fun getHealthLive(): HealthDto

    @GET("health/ready")
    suspend fun getHealthReady(): HealthDto

    @GET("demo/bootstrap")
    suspend fun getDemoBootstrap(
        @Header("Authorization") authorization: String
    ): DemoBootstrapResponse

    @POST("voice/parse")
    suspend fun parseVoice(
        @Header("Authorization") authorization: String,
        @Body request: VoiceParseRequest
    ): VoiceParseResponse
}
