package mx.nexum.app.financial.domain.forecast

import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import mx.nexum.app.financial.ui.FrequencySupport
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Compromiso recurrente (E032) de un periodo, con el movimiento efectivo (E027/E037) que lo cubre si existe. */
data class Commitment(
    val rule: RecurringPaymentOleada2Dto,
    val dueDate: LocalDate,
    val paidMovement: MovementOleada2Dto?
) {
    val isPaid: Boolean get() = paidMovement != null
}

/** Previsión del periodo; los importes nulos significan "dato no disponible", nunca 0. */
data class PeriodForecast(
    val period: YearMonth,
    val habitualIncome: BigDecimal?,
    val registeredIncome: BigDecimal,
    val extraIncome: BigDecimal,
    val pendingFixed: BigDecimal?,
    val paidFixed: BigDecimal,
    val otherExpenses: BigDecimal,
    val savings: BigDecimal,
    val estimatedAvailable: BigDecimal?,
    val commitments: List<Commitment>
)

object PeriodForecastEngine {

    /** Fechas de vencimiento de la regla dentro del periodo, según su frecuencia, inicio y día de pago. */
    fun occurrences(rule: RecurringPaymentOleada2Dto, period: YearMonth): List<LocalDate> {
        val start = parseDate(rule.startDate) ?: parseDate(rule.nextDueDate) ?: return emptyList()
        val first = period.atDay(1)
        val last = period.atEndOfMonth()
        val frequency = rule.frequency.lowercase()
        val dayStep = when (frequency) {
            "weekly" -> 7L
            "fortnightly", "biweekly" -> 14L
            else -> null
        }
        if (dayStep != null) {
            if (start.isAfter(last)) return emptyList()
            var d = start
            if (start.isBefore(first)) {
                val gap = ChronoUnit.DAYS.between(start, first)
                d = start.plusDays(((gap + dayStep - 1) / dayStep) * dayStep)
            }
            val out = mutableListOf<LocalDate>()
            while (!d.isAfter(last)) { out += d; d = d.plusDays(dayStep) }
            return out
        }
        val monthStep = when (frequency) {
            "monthly" -> 1
            "bimonthly" -> 2
            "quarterly" -> 3
            "semiannual" -> 6
            "annual", "yearly" -> 12
            else -> return emptyList()
        }
        val monthsSinceStart = (period.year * 12 + period.monthValue) - (start.year * 12 + start.monthValue)
        if (monthsSinceStart < 0 || monthsSinceStart % monthStep != 0) return emptyList()
        val day = (rule.dueDay ?: start.dayOfMonth).coerceIn(1, period.lengthOfMonth())
        val due = period.atDay(day)
        return if (due.isBefore(start)) emptyList() else listOf(due)
    }

    fun compute(
        period: YearMonth,
        zone: ZoneId,
        configuredIncomeAmount: String?,
        configuredIncomeFrequency: String?,
        rules: List<RecurringPaymentOleada2Dto>,
        movements: List<MovementOleada2Dto>
    ): PeriodForecast {
        val inPeriod = movements.filter { localDate(it.occurredAt, zone)?.let(YearMonth::from) == period }
        val habitual = if (configuredIncomeAmount != null && configuredIncomeFrequency != null)
            FrequencySupport.monthlyEquivalent(configuredIncomeAmount, configuredIncomeFrequency) else null

        var invalid = false
        fun amountOf(m: MovementOleada2Dto): BigDecimal {
            val v = m.amount.toBigDecimalOrNull()
            if (v == null) invalid = true
            return v ?: BigDecimal.ZERO
        }

        val incomes = inPeriod.filter { it.type.equals("income", true) }
        val registeredIncome = incomes.fold(BigDecimal.ZERO) { a, m -> a + amountOf(m) }
        // El contrato (E027) no distingue el salario de otros ingresos: todo ingreso registrado se trata como adicional
        // al ingreso habitual configurado. Sin heurísticas por nombre o importe; si el usuario registra también su
        // salario como movimiento, este se sumará (limitación contractual documentada).
        val extraIncome = registeredIncome

        val expenses = inPeriod.filter { it.type.equals("expense", true) }
        val paidFixedMovements = expenses.filter { it.recurringPaymentId != null }
        val paidFixed = paidFixedMovements.fold(BigDecimal.ZERO) { a, m -> a + amountOf(m) }
        val otherExpenses = expenses.filter { it.recurringPaymentId == null }.fold(BigDecimal.ZERO) { a, m -> a + amountOf(m) }
        val savings = inPeriod.filter { it.type.contains("sav", true) }.fold(BigDecimal.ZERO) { a, m -> a + amountOf(m) }

        // Compromisos: cada movimiento vinculado a la regla cubre la ocurrencia pendiente más antigua.
        val commitments = mutableListOf<Commitment>()
        for (rule in rules.filter { it.active }) {
            val due = occurrences(rule, period).sorted()
            val payments = inPeriod.filter { it.recurringPaymentId == rule.id }
                .sortedBy { localDate(it.occurredAt, zone) }
            due.forEachIndexed { i, d -> commitments += Commitment(rule, d, payments.getOrNull(i)) }
        }
        val expenseCommitments = commitments.filter { it.rule.type.equals("expense", true) && !it.isPaid }
        var pending: BigDecimal? = BigDecimal.ZERO
        for (c in expenseCommitments) {
            val v = c.rule.amount.toBigDecimalOrNull()
            pending = if (v == null || pending == null) null else pending + v
        }

        val estimated = if (habitual == null || pending == null || invalid) null
        else habitual + extraIncome - pending - paidFixed - otherExpenses - savings
        return PeriodForecast(
            period = period,
            habitualIncome = habitual,
            registeredIncome = registeredIncome,
            extraIncome = extraIncome,
            pendingFixed = pending,
            paidFixed = paidFixed,
            otherExpenses = otherExpenses,
            savings = savings,
            estimatedAvailable = estimated,
            commitments = commitments.sortedBy { it.dueDate }
        )
    }

    fun localDate(iso: String, zone: ZoneId): LocalDate? =
        runCatching { Instant.parse(iso).atZone(zone).toLocalDate() }.getOrNull() ?: parseDate(iso.take(10))

    private fun parseDate(raw: String?): LocalDate? = raw?.takeIf { it.length >= 10 }?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }

    /** Carga rules (E032) y movimientos (E027) del periodo con la información real de los endpoints. */
    suspend fun load(
        repository: FinancialRepository,
        period: YearMonth,
        zone: ZoneId,
        configuredIncomeAmount: String?,
        configuredIncomeFrequency: String?
    ): AuthResult<PeriodForecast> {
        val rulesResult = repository.getAllRecurringPaymentsOleada2()
        val rules = when (rulesResult) {
            is AuthResult.Success -> rulesResult.data
            is AuthResult.Failure -> return rulesResult
        }
        val from = period.atDay(1).atStartOfDay(zone).toInstant().toString()
        val to = period.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().minusSeconds(1).toString()
        val all = mutableListOf<MovementOleada2Dto>()
        var cursor: String? = null
        var pages = 0
        do {
            when (val page = repository.getMovementsPage(limit = 100, cursor = cursor, type = null, from = from, to = to)) {
                is AuthResult.Success -> { all += page.data.items; cursor = page.data.nextCursor }
                is AuthResult.Failure -> return page
            }
            pages++
        } while (cursor != null && pages < 30)
        // Un historial truncado daría un disponible falso: se reporta como dato no disponible.
        if (cursor != null) return AuthResult.Failure(mx.nexum.app.auth.data.AuthError(mx.nexum.app.auth.data.AuthErrorKind.UNKNOWN, "No se pudo leer todo el historial del periodo."))
        return AuthResult.Success(compute(period, zone, configuredIncomeAmount, configuredIncomeFrequency, rules, all))
    }
}
