package mx.nexum.app.financial.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import mx.nexum.app.core.ui.NexumAuthLayout
import mx.nexum.app.core.ui.NexumNotice
import mx.nexum.app.core.ui.NexumPrimaryButton
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun IncomeScreen(
    state: IncomeUiState,
    onIntent: (IncomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    NexumAuthLayout(
        title = "Gestión de Ingreso Mensual",
        subtitle = "Tu ingreso base ayuda a calcular tu saldo y tus presupuestos.",
        showBrand = false,
        modifier = modifier
    ) {
        OutlinedTextField(
            value = state.amount,
            onValueChange = { onIntent(IncomeIntent.AmountChanged(it)) },
            label = { Text("Monto de ingreso") },
            prefix = { Text("$") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            enabled = !state.isLoading,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        NexumFrequencyChips(
            catalog = state.frequencies,
            selected = state.frequency,
            onSelect = { onIntent(IncomeIntent.FrequencyChanged(it)) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        )
        FrequencySupport.monthlyEquivalent(state.amount, state.frequency)?.let { eq ->
            androidx.compose.material3.Text(
                text = "Equivalente mensual estimado: ${mx.nexum.app.core.ui.formatMoney(eq)} (monto ${state.amount} · ${state.frequency})",
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        state.errorMessage?.let { error ->
            NexumNotice(text = error, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
        }
        state.successMessage?.let { success ->
            NexumNotice(text = success, color = androidx.compose.material3.MaterialTheme.colorScheme.tertiary)
        }
        NexumPrimaryButton(
            text = "Actualizar Ingreso",
            onClick = { onIntent(IncomeIntent.SubmitUpdate) },
            loading = state.isLoading
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IncomeScreenPreview() {
    NexumTheme {
        IncomeScreen(state = IncomeUiState(amount = "15000.00"), onIntent = {})
    }
}
