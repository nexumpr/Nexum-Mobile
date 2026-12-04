package mx.nexum.app.financial.domain.goals

import java.math.BigDecimal
import java.math.RoundingMode

/** Proyección de una aportación sobre una meta, calculada con BigDecimal (sin Double). */
data class ContributionProjection(
    val target: BigDecimal,
    val saved: BigDecimal,
    val contribution: BigDecimal,
    val savedAfter: BigDecimal,
    /** max(0, objetivo − ahorrado − aportación). */
    val remainingAfter: BigDecimal,
    val progressBeforePercent: Int,
    val progressAfterPercent: Int
) {
    val completesGoal: Boolean get() = remainingAfter.signum() == 0

    companion object {
        /** Devuelve null si algún importe no es un decimal válido (nunca se inventan ceros). */
        fun of(targetAmount: String, savedAmount: String, contributionAmount: String): ContributionProjection? {
            val target = targetAmount.toBigDecimalOrNull() ?: return null
            val saved = savedAmount.toBigDecimalOrNull() ?: return null
            val contribution = contributionAmount.toBigDecimalOrNull() ?: return null
            val after = saved + contribution
            return ContributionProjection(
                target = target,
                saved = saved,
                contribution = contribution,
                savedAfter = after,
                remainingAfter = (target - after).max(BigDecimal.ZERO),
                progressBeforePercent = percent(saved, target),
                progressAfterPercent = percent(after, target)
            )
        }

        private fun percent(value: BigDecimal, target: BigDecimal): Int =
            if (target.signum() <= 0) 0
            else value.multiply(BigDecimal(100)).divide(target, 0, RoundingMode.DOWN).toInt().coerceIn(0, 100)
    }
}
