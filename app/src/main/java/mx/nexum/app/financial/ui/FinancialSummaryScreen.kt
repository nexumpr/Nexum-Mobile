package mx.nexum.app.financial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import compose.icons.tablericons.Bulb
import compose.icons.tablericons.Microphone
import compose.icons.tablericons.Plus
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumHeroCard
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumPill
import mx.nexum.app.core.ui.NexumProgressBar
import mx.nexum.app.core.ui.formatMoney
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.ui.theme.NexumAmber
import mx.nexum.app.ui.theme.NexumCoral
import mx.nexum.app.ui.theme.NexumTheme
import mx.nexum.app.ui.theme.neonMagenta
import java.math.BigDecimal

/**
 * Inicio (composición V6): tarjeta principal, racha con mascota, acciones rápidas, pagos programados,
 * distribución del gasto, movimientos recientes y consejo real. Solo muestra datos devueltos por el servidor.
 */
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
    onOpenVoice: () -> Unit = {},
    onAddExpense: () -> Unit = {},
    onOpenRecurring: () -> Unit = {},
    onOpenAnalytics: () -> Unit = {},
    onOpenMovements: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            if (demoActive) {
                DemoBanner(demoScope, guestDemo, onCreateAccount, onExitDemo)
                Spacer(Modifier.height(14.dp))
            }

            when {
                state.isLoading && state.summary == null -> NexumLoading(label = "Cargando tu resumen…")
                state.errorMessage != null && state.summary == null -> NexumErrorState(message = state.errorMessage, onRetry = onRetry)
                state.summary == null -> NexumErrorState(message = "Aún no hay un resumen disponible.", onRetry = onRetry)
                else -> BalanceCard(state)
            }

            Spacer(Modifier.height(14.dp))
            DailyStreakPiggyCard(streak = state.streak)

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickCard("Registrar por voz", "Dicta y confirma", TablerIcons.Microphone, primary = true, onClick = onOpenVoice, modifier = Modifier.weight(1f))
                QuickCard("Agregar gasto", "Registro manual", TablerIcons.Plus, primary = false, onClick = onAddExpense, modifier = Modifier.weight(1f))
            }

            SectionHeader("Compromisos", "Pagos programados", "Administrar", onOpenRecurring)
            if (state.scheduledPreview.isEmpty()) {
                Text(
                    text = if (state.scheduledPaymentsCount == null) "No se pudieron consultar tus pagos programados." else "No tienes pagos programados.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                state.scheduledPreview.forEach { p ->
                    PlainRow(
                        title = p.name,
                        subtitle = "Vence ${p.nextDueDate}",
                        trailing = p.amount.toBigDecimalOrNull()?.let(::formatMoney) ?: "—",
                        accent = NexumAmber,
                        onClick = onOpenRecurring
                    )
                }
                Text(
                    text = "Son compromisos futuros: no se cuentan como gasto hasta registrar el pago.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            SectionHeader("Este periodo", "¿En qué se fue tu dinero?", "Ver análisis", onOpenAnalytics)
            val shares = state.categoryShares
            when {
                shares == null -> Text("La distribución no está disponible por ahora.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                shares.isEmpty() -> Text("Aún no hay gastos suficientes para mostrar la distribución.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> NexumCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        shares.forEach { c ->
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(CategoryLabelFormatter.format(c.categoryId), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text("${c.percentage}% · " + (c.amount.toBigDecimalOrNull()?.let(::formatMoney) ?: "—"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(4.dp))
                                NexumProgressBar(progress = c.percentage / 100f, color = MaterialTheme.colorScheme.primary, height = 8)
                            }
                        }
                    }
                }
            }

            if (state.recentMovements.isNotEmpty()) {
                SectionHeader("Actividad", "Movimientos recientes", "Ver todos", onOpenMovements)
                state.recentMovements.take(5).forEach { m -> MovementPreviewRow(m, onOpenMovements) }
            }

            state.tip?.let { tip ->
                Spacer(Modifier.height(16.dp))
                TipCard(tip.title, tip.reason, tip.disclaimer, onOpenAnalytics)
            }
            Spacer(Modifier.height(24.dp))
        }

        PiggyBankCelebration(
            celebrationKey = streakCelebrationKey,
            message = "¡Racha de ${state.streak?.currentStreak ?: 0} días!",
            contentDescription = "Racha actualizada"
        )
    }
}

@Composable
private fun DemoBanner(scope: String, guest: Boolean, onCreate: () -> Unit, onExit: () -> Unit) {
    NexumCard {
        Column(Modifier.fillMaxWidth()) {
            Text("DATOS DEMOSTRATIVOS · ${scope.uppercase()}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.neonMagenta)
            Text("Explora cifras sintéticas sin mover dinero real.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (guest) TextButton(onClick = onCreate) { Text(text = "Crear cuenta") }
                TextButton(onClick = onExit) { Text(text = "Salir de Demo", color = MaterialTheme.neonMagenta) }
            }
        }
    }
}

@Composable
private fun BalanceCard(state: FinancialSummaryUiState) {
    val s = state.summary ?: return
    val forecast = state.forecast
    var showNet by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    fun money(v: BigDecimal?) = v?.let(::formatMoney) ?: "—"
    val monthLabel = (forecast?.period ?: state.period?.let { runCatching { java.time.YearMonth.parse(it) }.getOrNull() })
        ?.let { ym ->
            val month = ym.month.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale("es", "MX"))
            "${month.replaceFirstChar { it.uppercase() }} de ${ym.year}"
        }
    NexumHeroCard {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text("Disponible estimado", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                    monthLabel?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.7f)) }
                    Spacer(Modifier.height(6.dp))
                    Text(money(forecast?.estimatedAvailable), style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                NexumPill(text = s.currency ?: "MXN", color = NexumAmber)
            }
            Spacer(Modifier.height(16.dp))
            if (forecast == null) {
                Text(
                    "Aún no podemos calcular tu disponible. Revisa tu ingreso habitual y tu conexión.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            } else {
                val income = forecast.habitualIncome?.plus(forecast.extraIncome)
                val obligatory = forecast.pendingFixed?.plus(forecast.paidFixed)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    BalanceCell("Ingreso mensual", money(income), Modifier.weight(1f))
                    BalanceCell("Obligatorios", money(obligatory), Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    BalanceCell("Otros gastos", money(forecast.otherExpenses), Modifier.weight(1f))
                    BalanceCell("Reservado para metas", money(forecast.savings), Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { showNet = !showNet }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                Text(if (showNet) "Ocultar saldo neto real" else "Ver saldo neto real", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
            }
            if (showNet) {
                Text("Saldo neto real · ${state.period ?: ""}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                Text(s.netAmount?.let(::formatMoney) ?: "—", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    BalanceCell("Ingresos reales", s.incomeAmount?.let(::formatMoney) ?: "—", Modifier.weight(1f))
                    BalanceCell("Gastos registrados", s.expensesAmount?.let(::formatMoney) ?: "—", Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    BalanceCell("Ahorro", s.savingsAmount?.let(::formatMoney) ?: "—", Modifier.weight(1f))
                    BalanceCell("Pagos programados", state.scheduledPaymentsTotal?.toBigDecimalOrNull()?.let(::formatMoney) ?: "—", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BalanceCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun QuickCard(title: String, subtitle: String, icon: ImageVector, primary: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val bg = if (primary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (primary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        androidx.compose.material3.Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = fg, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = fg.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SectionHeader(kicker: String, title: String, action: String, onAction: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(kicker.uppercase(), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.onBackground)
        }
        mx.nexum.app.core.ui.NexumTertiaryCompactButton(text = action, onClick = onAction)
    }
}

@Composable
private fun PlainRow(title: String, subtitle: String, trailing: String, accent: Color, onClick: () -> Unit) {
    NexumCard(modifier = Modifier.padding(bottom = 8.dp).clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(accent))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(trailing, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold), maxLines = 1)
        }
    }
}

@Composable
private fun MovementPreviewRow(m: MovementOleada2Dto, onOpen: () -> Unit) {
    val income = m.type.equals("income", ignoreCase = true)
    val saving = m.type.contains("sav", ignoreCase = true)
    val amount = m.amount.toBigDecimalOrNull()
    PlainRow(
        title = m.description.ifBlank { CategoryLabelFormatter.format(m.categoryId) },
        subtitle = CategoryLabelFormatter.format(m.categoryId) + " · " + mx.nexum.app.core.ui.DateFormats.formatInstantDate(m.occurredAt),
        trailing = amount?.let { (if (income) "+" else if (saving) "" else "−") + formatMoney(it.abs()) } ?: "—",
        accent = when {
            saving -> MaterialTheme.colorScheme.tertiary
            income -> MaterialTheme.colorScheme.primary
            else -> NexumCoral
        },
        onClick = onOpen
    )
}

@Composable
private fun TipCard(title: String, reason: String, disclaimer: String, onMore: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NexumAmber.copy(alpha = 0.16f))
            .padding(15.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NexumIconBadge(icon = TablerIcons.Bulb, tint = NexumAmber, size = 38)
        Column(Modifier.weight(1f)) {
            Text("SUGERENCIA", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(disclaimer, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            mx.nexum.app.core.ui.NexumTertiaryCompactButton(text = "Ver análisis", onClick = onMore)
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
                    currency = "MXN", period = "2026-12",
                    incomeExact = "20000.00", expensesExact = "8000.00", savingsExact = "4000.00", netExact = "8000.00"
                )
            )
        )
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FinancialSummaryDarkPreview() {
    NexumTheme(darkTheme = true) {
        FinancialSummaryScreen(
            state = FinancialSummaryUiState(
                summary = FinancialSummaryResponse(
                    currency = "MXN", period = "2026-12",
                    incomeExact = "0.00", expensesExact = "1200.00", savingsExact = "0.00", netExact = "-1200.00"
                )
            )
        )
    }
}
