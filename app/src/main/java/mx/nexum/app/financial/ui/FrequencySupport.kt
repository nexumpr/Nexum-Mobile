package mx.nexum.app.financial.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.nexum.app.financial.data.dto.FrequencyDto
import java.math.BigDecimal
import java.math.RoundingMode

/** Frecuencias canónicas y aritmética decimal de equivalente mensual. */
object FrequencySupport {
    val CANONICAL = listOf("weekly", "fortnightly", "monthly", "bimonthly", "quarterly", "semiannual", "annual")

    /** Solo las frecuencias canónicas devueltas por el catálogo, en orden estable; el id es lo que se envía. */
    fun options(catalog: List<FrequencyDto>): List<FrequencyDto> =
        catalog.filter { it.code in CANONICAL }.sortedBy { CANONICAL.indexOf(it.code) }

    private fun periodsPerYear(frequency: String): BigDecimal? = when (frequency) {
        "weekly" -> BigDecimal(52)
        "fortnightly", "biweekly" -> BigDecimal(26)
        "monthly" -> BigDecimal(12)
        "bimonthly" -> BigDecimal(6)
        "quarterly" -> BigDecimal(4)
        "semiannual" -> BigDecimal(2)
        "annual", "yearly" -> BigDecimal.ONE
        else -> null
    }

    /** Equivalente mensual estimado (importe × periodos/año ÷ 12), con dos decimales; null si falta dato válido. */
    fun monthlyEquivalent(amount: String, frequency: String): BigDecimal? {
        val value = amount.toBigDecimalOrNull() ?: return null
        val periods = periodsPerYear(frequency) ?: return null
        return value.multiply(periods).divide(BigDecimal(12), 2, RoundingMode.HALF_UP)
    }
}

@Composable
fun NexumFrequencyChips(
    catalog: List<FrequencyDto>,
    selected: String,
    onSelect: (String) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val options = FrequencySupport.options(catalog)
    if (options.isEmpty()) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.horizontalScroll(rememberScrollState())
    ) {
        options.forEach { option ->
            FilterChip(
                selected = selected == option.code,
                onClick = { onSelect(option.code) },
                enabled = enabled,
                label = { Text(option.label, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}
