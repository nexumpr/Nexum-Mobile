package mx.nexum.app.financial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.TablerIcons
import compose.icons.tablericons.ArrowDownRight
import compose.icons.tablericons.Coin
import compose.icons.tablericons.Receipt
import compose.icons.tablericons.Settings
import compose.icons.tablericons.TrendingUp
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumHeroCard
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumPill
import mx.nexum.app.core.ui.NexumSectionTitle
import mx.nexum.app.core.ui.formatMoney
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.ui.theme.NexumTheme
import mx.nexum.app.ui.theme.neonMagenta

@Composable
fun FinancialSummaryScreen(
    state: FinancialSummaryUiState,
    displayName: String = "",
    accountStatus: String = "Verificación pendiente",
    demoActive: Boolean = false,
    demoScope: String = "sandbox",
    guestDemo: Boolean = false,
    streakCelebrationKey: Int = 0,
    onOpenSettings: () -> Unit = {},
    onCreateAccount: () -> Unit = {},
    onExitDemo: () -> Unit = {},
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val shortStatus = if (accountStatus.contains("verificada", ignoreCase = true)) "Verificado" else "Pendiente"
    val demoBadgeText = if (demoActive) "DEMO • ${demoScope.uppercase()}" else "CUENTA ACTIVA"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, ${displayName.ifBlank { "Usuario" }}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Clip
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusChip(
                            text = shortStatus,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        StatusChip(
                            text = demoBadgeText,
                            color = if (demoActive) MaterialTheme.neonMagenta else MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = TablerIcons.Settings,
                        contentDescription = "Abrir Ajustes",
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (demoActive) {
                SkeuomorphicCard(accentColor = MaterialTheme.neonMagenta) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "DATOS DEMOSTRATIVOS",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.neonMagenta
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Explora cifras sintéticas sin mover dinero real.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (guestDemo) {
                                TextButton(onClick = onCreateAccount) {
                                    Text(text = "Crear cuenta", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            TextButton(onClick = onExitDemo) {
                                Text(text = "Salir de Demo", color = MaterialTheme.neonMagenta)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (state.isLoading) {
                NexumLoading(label = "Cargando tu resumen…")
            } else if (state.errorMessage != null) {
                NexumErrorState(message = state.errorMessage, onRetry = onRetry)
            } else {
                val summary = state.summary ?: FinancialSummaryResponse(0.0, 0.0, 0.0, 0.0, 0.0)

                NexumHeroCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "SALDO NETO DEL PERIODO",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatMoney(summary.netAmount),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Ingresos reales menos gastos registrados y ahorro",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                NexumSectionTitle("Resumen del periodo")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        title = "INGRESOS",
                        amount = summary.incomeAmount,
                        icon = TablerIcons.TrendingUp,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "AHORROS",
                        amount = summary.savingsAmount,
                        icon = TablerIcons.Coin,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        title = "GASTOS REGISTRADOS",
                        amount = summary.expensesAmount,
                        icon = TablerIcons.Receipt,
                        accentColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    state.scheduledPaymentsTotal?.toBigDecimalOrNull()?.let { scheduled ->
                        SummaryCard(
                            title = "PROGRAMADO (${state.scheduledPaymentsCount ?: 0})",
                            amount = scheduled,
                            icon = TablerIcons.ArrowDownRight,
                            accentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                state.configuredIncome?.toBigDecimalOrNull()?.let { configured ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ingreso habitual configurado: ${formatMoney(configured)}. Los pagos programados aún no se han pagado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            NexumSectionTitle("Tu mascota y tu racha")
            DailyStreakPiggyCard(streak = state.streak)

            Spacer(modifier = Modifier.height(24.dp))
        }

        PiggyBankCelebration(
            celebrationKey = streakCelebrationKey,
            message = "¡Racha de ${state.streak?.currentStreak ?: 0} días!",
            contentDescription = "Racha actualizada"
        )
    }
}

@Composable
private fun StatusChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    NexumPill(text = text, color = color, modifier = modifier)
}

@Composable
private fun SummaryCard(
    title: String,
    amount: java.math.BigDecimal,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    NexumCard(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            NexumIconBadge(icon = icon, tint = accentColor, size = 34)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatMoney(amount),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FinancialSummaryPreview() {
    NexumTheme {
        FinancialSummaryScreen(
            state = FinancialSummaryUiState(
                summary = FinancialSummaryResponse(
                    income = 20000.0,
                    fixedExpenses = 5000.0,
                    variableExpenses = 3000.0,
                    savings = 4000.0,
                    available = 8000.0
                )
            ),
            displayName = "Usuario Nexum",
            accountStatus = "Cuenta verificada",
            demoActive = false,
            demoScope = "sandbox"
        )
    }
}
