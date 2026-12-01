package mx.nexum.app.financial.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.TablerIcons
import compose.icons.tablericons.Settings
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
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.1f
    val shortStatus = if (accountStatus.contains("verificada", ignoreCase = true)) "Verificado" else "Pendiente"
    val demoBadgeText = if (demoActive) "DEMO • ${demoScope.uppercase()}" else "CUENTA ACTIVA"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, ${displayName.ifBlank { "Usuario" }}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Clip
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.padding(end = 56.dp)
                ) {
                    Icon(
                        imageVector = TablerIcons.Settings,
                        contentDescription = "Abrir Ajustes",
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusChip(
                    text = shortStatus,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(
                    text = demoBadgeText,
                    color = if (demoActive) MaterialTheme.neonMagenta else MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (demoActive) {
                SkeuomorphicCard(accentColor = MaterialTheme.neonMagenta) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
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

            DailyStreakPiggyCard(streak = state.streak)

            Spacer(modifier = Modifier.height(16.dp))

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (state.errorMessage != null) {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Text(text = state.errorMessage, color = MaterialTheme.colorScheme.error)
                }
            } else {
                val summary = state.summary ?: FinancialSummaryResponse(0.0, 0.0, 0.0, 0.0, 0.0)

                SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.primary) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "SALDO LÍQUIDO",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$${summary.available}",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 38.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        title = "INGRESOS",
                        amount = summary.income,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "AHORROS",
                        amount = summary.savings,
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
                        title = "GASTOS FIJOS",
                        amount = summary.fixedExpenses,
                        accentColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "GASTOS VARIABLES",
                        amount = summary.variableExpenses,
                        accentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isDark) 24.dp else 20.dp))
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
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    amount: Double,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    SkeuomorphicCard(
        modifier = modifier,
        accentColor = accentColor
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$$amount",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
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
