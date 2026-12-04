package mx.nexum.app.financial.domain.forecast

import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class PeriodForecastEngineTest {
    private val zone = ZoneId.of("America/Mexico_City")
    private val dec = YearMonth.of(2026, 12)

    private fun rule(id: String, amount: String, freq: String, start: String, type: String = "expense", dueDay: Int? = null, active: Boolean = true) =
        RecurringPaymentOleada2Dto(id = id, name = "R$id", amount = amount, frequency = freq, nextDueDate = start, active = active, version = 1, type = type, startDate = start, dueDay = dueDay)

    private fun mov(id: String, type: String, amount: String, date: String, rule: String? = null) =
        MovementOleada2Dto(id = id, type = type, amount = amount, categoryId = "c", description = "d", occurredAt = "${date}T18:00:00Z", version = 1, recurringPaymentId = rule)

    @Test fun weeklyAndFortnightlyOccurrences() {
        assertEquals(5, PeriodForecastEngine.occurrences(rule("a", "10.00", "weekly", "2026-12-02"), dec).size)
        assertEquals(
            listOf(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 24)),
            PeriodForecastEngine.occurrences(rule("a", "10.00", "fortnightly", "2026-11-12"), dec)
        )
    }

    @Test fun monthlyFamilyFollowsStartMonthAndDueDay() {
        assertEquals(listOf(LocalDate.of(2026, 12, 5)), PeriodForecastEngine.occurrences(rule("a", "1.00", "monthly", "2026-01-20", dueDay = 5), dec))
        assertTrue(PeriodForecastEngine.occurrences(rule("a", "1.00", "bimonthly", "2026-11-01"), dec).isEmpty())
        assertEquals(1, PeriodForecastEngine.occurrences(rule("a", "1.00", "bimonthly", "2026-10-01"), dec).size)
        assertEquals(1, PeriodForecastEngine.occurrences(rule("a", "1.00", "quarterly", "2026-09-15"), dec).size)
        assertEquals(1, PeriodForecastEngine.occurrences(rule("a", "1.00", "semiannual", "2026-06-10"), dec).size)
        assertEquals(1, PeriodForecastEngine.occurrences(rule("a", "1.00", "annual", "2025-12-28"), dec).size)
        assertTrue(PeriodForecastEngine.occurrences(rule("a", "1.00", "annual", "2026-03-01"), dec).isEmpty())
        // no hay ocurrencias antes del inicio
        assertTrue(PeriodForecastEngine.occurrences(rule("a", "1.00", "monthly", "2027-01-05"), dec).isEmpty())
    }

    @Test fun monthEndIsClamped() {
        assertEquals(LocalDate.of(2026, 2, 28), PeriodForecastEngine.occurrences(rule("a", "1.00", "monthly", "2026-01-31"), YearMonth.of(2026, 2)).single())
    }

    @Test fun pendingCommitmentsReduceAvailableAndPaymentIsNotCountedTwice() {
        val rules = listOf(rule("r1", "6000.00", "monthly", "2026-12-02"))
        val before = PeriodForecastEngine.compute(dec, zone, "20000.00", "monthly", rules, emptyList())
        assertEquals(BigDecimal("14000.00"), before.estimatedAvailable)
        assertEquals(BigDecimal("6000.00"), before.pendingFixed)

        val paid = listOf(mov("m1", "expense", "6000.00", "2026-12-03", "r1"))
        val after = PeriodForecastEngine.compute(dec, zone, "20000.00", "monthly", rules, paid)
        assertEquals(BigDecimal.ZERO, after.pendingFixed)
        assertEquals(BigDecimal("6000.00"), after.paidFixed)
        assertEquals(BigDecimal("14000.00"), after.estimatedAvailable) // sin doble descuento
        assertTrue(after.commitments.single().isPaid)
    }

    @Test fun everyRegisteredIncomeIsAdditional_noHeuristicByAmount() {
        // Limitación contractual: E027 no distingue el salario; un ingreso igual al habitual se suma como adicional.
        val movs = listOf(mov("i1", "income", "20000.00", "2026-12-01"), mov("i2", "income", "1200.00", "2026-12-04"))
        val f = PeriodForecastEngine.compute(dec, zone, "20000.00", "monthly", emptyList(), movs)
        assertEquals(BigDecimal("21200.00"), f.extraIncome)
        assertEquals(BigDecimal("41200.00"), f.estimatedAvailable)
    }

    @Test fun salaryWithoutMovementsIsTheBaseOfThePeriod() {
        val f = PeriodForecastEngine.compute(dec, zone, "20000.00", "monthly", emptyList(), emptyList())
        assertEquals(BigDecimal("20000.00"), f.estimatedAvailable)
    }

    @Test fun referenceScenario_pendingThenPaidFixedKeepsAvailableAndNextMonthIsFourteenThousand() {
        val fixed = listOf(rule("fx", "6000.00", "monthly", "2026-12-10"))
        val base = listOf(
            mov("i2", "income", "2000.00", "2026-12-03"),
            mov("e1", "expense", "500.00", "2026-12-04"),
            mov("s1", "saving", "1000.00", "2026-12-05")
        )
        val pending = PeriodForecastEngine.compute(dec, zone, "20000.00", "monthly", fixed, base)
        assertEquals(BigDecimal("14500.00"), pending.estimatedAvailable)
        assertEquals(BigDecimal("6000.00"), pending.pendingFixed)

        val paidMovement = mov("p1", "expense", "6000.00", "2026-12-10", rule = "fx")
        val paid = PeriodForecastEngine.compute(dec, zone, "20000.00", "monthly", fixed, base + paidMovement)
        assertEquals(BigDecimal("14500.00"), paid.estimatedAvailable) // sin doble descuento
        assertEquals(BigDecimal("0.00").compareTo(paid.pendingFixed!!), 0)
        assertEquals(BigDecimal("6000.00"), paid.paidFixed)

        val next = PeriodForecastEngine.compute(java.time.YearMonth.of(2027, 1), zone, "20000.00", "monthly", fixed, emptyList())
        assertEquals(BigDecimal("14000.00"), next.estimatedAvailable) // gasto variable y ahorro no se trasladan
    }

    @Test fun contributionCountsOnceAndReversalRestoresAvailable() {
        val withContribution = listOf(mov("s1", "saving", "1000.00", "2026-12-05"))
        assertEquals(BigDecimal("19000.00"), PeriodForecastEngine.compute(dec, zone, "20000.00", "monthly", emptyList(), withContribution).estimatedAvailable)
        // Tras E047 el movimiento efectivo desaparece (o se compensa): el disponible vuelve a la base.
        assertEquals(BigDecimal("20000.00"), PeriodForecastEngine.compute(dec, zone, "20000.00", "monthly", emptyList(), emptyList()).estimatedAvailable)
    }

    @Test fun variableExpenseAndAdditionalIncomeMoveAvailableInOppositeDirections() {
        val e = PeriodForecastEngine.compute(dec, zone, "1000.00", "monthly", emptyList(), listOf(mov("e1", "expense", "100.00", "2026-12-02")))
        val i = PeriodForecastEngine.compute(dec, zone, "1000.00", "monthly", emptyList(), listOf(mov("i1", "income", "250.00", "2026-12-02")))
        assertEquals(BigDecimal("900.00"), e.estimatedAvailable)
        assertEquals(BigDecimal("1250.00"), i.estimatedAvailable)
    }

    @Test fun nonMonthlyFrequenciesCountEveryOccurrenceInThePeriod() {
        val weekly = listOf(rule("w", "100.00", "weekly", "2026-12-01"))
        val quarterly = listOf(rule("q", "900.00", "quarterly", "2026-10-15"))
        // 1, 8, 15, 22, 29 de diciembre = 5 vencimientos
        assertEquals(BigDecimal("500.00"), PeriodForecastEngine.compute(dec, zone, "1000.00", "monthly", weekly, emptyList()).pendingFixed)
        assertEquals(BigDecimal("900.00"), PeriodForecastEngine.compute(java.time.YearMonth.of(2027, 1), zone, "1000.00", "monthly", quarterly, emptyList()).pendingFixed)
        // En diciembre (fuera del ciclo trimestral oct/ene) no vence nada.
        assertEquals(0, BigDecimal.ZERO.compareTo(PeriodForecastEngine.compute(dec, zone, "1000.00", "monthly", quarterly, emptyList()).pendingFixed!!))
    }

    @Test fun otherExpensesSavingsAndIgnoredInactiveRules() {
        val rules = listOf(rule("r1", "500.00", "monthly", "2026-12-10"), rule("r2", "900.00", "monthly", "2026-12-10", active = false), rule("r3", "300.00", "monthly", "2026-12-10", type = "saving"))
        val movs = listOf(mov("e1", "expense", "100.50", "2026-12-05"), mov("s1", "saving", "250.00", "2026-12-05"))
        val f = PeriodForecastEngine.compute(dec, zone, "1000.00", "monthly", rules, movs)
        assertEquals(BigDecimal("500.00"), f.pendingFixed) // solo gasto activo; el ahorro programado no descuenta
        assertEquals(BigDecimal("100.50"), f.otherExpenses)
        assertEquals(BigDecimal("250.00"), f.savings)
        assertEquals(BigDecimal("149.50"), f.estimatedAvailable)
    }

    @Test fun invalidAmountsNeverBecomeZero() {
        val f = PeriodForecastEngine.compute(dec, zone, "1000.00", "monthly", listOf(rule("r1", "abc", "monthly", "2026-12-10")), emptyList())
        assertNull(f.pendingFixed)
        assertNull(f.estimatedAvailable)
        assertNull(PeriodForecastEngine.compute(dec, zone, null, null, emptyList(), emptyList()).estimatedAvailable)
    }

    @Test fun movementsOutsidePeriodAreIgnored() {
        val f = PeriodForecastEngine.compute(dec, zone, "1000.00", "monthly", emptyList(), listOf(mov("e1", "expense", "400.00", "2026-11-20")))
        assertEquals(BigDecimal.ZERO, f.otherExpenses)
    }
}
