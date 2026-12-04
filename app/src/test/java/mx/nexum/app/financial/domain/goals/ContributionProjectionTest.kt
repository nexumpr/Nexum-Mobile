package mx.nexum.app.financial.domain.goals

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContributionProjectionTest {
    @Test fun remainingBeforeAndAfterIntegerContribution() {
        val p = ContributionProjection.of("1000.00", "250.00", "500.00")!!
        assertEquals(BigDecimal("750.00"), p.savedAfter)
        assertEquals(BigDecimal("250.00"), p.remainingAfter)
        assertEquals(25, p.progressBeforePercent); assertEquals(75, p.progressAfterPercent)
        assertFalse(p.completesGoal)
    }

    @Test fun decimalContributionAndExactCompletion() {
        val p = ContributionProjection.of("100.50", "0.00", "100.50")!!
        assertEquals(BigDecimal("0.00"), p.remainingAfter.setScale(2))
        assertTrue(p.completesGoal); assertEquals(100, p.progressAfterPercent)
    }

    @Test fun overContributionNeverGivesNegativeRemaining() {
        val p = ContributionProjection.of("100.00", "90.00", "50.00")!!
        assertEquals(0, p.remainingAfter.signum()); assertEquals(100, p.progressAfterPercent)
    }

    @Test fun invalidAmountsYieldNoProjectionInsteadOfZeros() {
        assertNull(ContributionProjection.of("abc", "0.00", "10.00"))
        assertNull(ContributionProjection.of("100.00", "x", "10.00"))
    }
}
