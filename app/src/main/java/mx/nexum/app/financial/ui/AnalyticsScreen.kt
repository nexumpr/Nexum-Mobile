package mx.nexum.app.financial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.nexum.app.financial.data.dto.CategoryAnalyticDto
import mx.nexum.app.financial.data.dto.RecommendationDto
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun AnalyticsScreen(
    state: AnalyticsUiState,
    onIntent: (AnalyticsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    var isChartExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ANALÍTICA E IA FINANCIERA",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Analítica",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recentPeriods(state.period).forEach { period ->
                    val selected = period == state.period
                    OutlinedButton(
                        onClick = { onIntent(AnalyticsIntent.PeriodChanged(period)) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                            contentColor = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    ) {
                        Text(
                            text = period,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (state.isLoading) {
                NexumLoading(label = "Cargando analítica…")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { SavingsStreakBlock(state) }
                    item { InsightsBlock(state) }
                    if (state.categories.isNotEmpty()) {
                        item {
                            CategoryBarChartCard(
                                categories = state.categories,
                                onExpand = { isChartExpanded = true }
                            )
                        }
                    }

                    // Category Analytics Breakdown
                    item {
                        Text(
                            text = "Distribución de Gastos por Categoría",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (state.categoriesError != null) {
                        item { BlockError("No se pudo cargar la distribución de gastos.", state.categoriesError) { onIntent(AnalyticsIntent.LoadAnalytics) } }
                    } else if (state.categories.isEmpty()) {
                        item {
                            Text(
                                text = "Sin egresos registrados en este periodo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.categories) { cat ->
                            CategoryAnalyticCard(category = cat)
                        }
                    }

                    item { PatternsBlock(state) { onIntent(AnalyticsIntent.LoadAnalytics) } }

                    // Recomendaciones del servidor (no se generan en el dispositivo)
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Recomendaciones financieras",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (state.recommendationsError != null) {
                        item { BlockError("No se pudieron cargar las recomendaciones.", state.recommendationsError) { onIntent(AnalyticsIntent.LoadAnalytics) } }
                    } else if (state.recommendations.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = if (state.hasEnoughData) "No hay recomendaciones disponibles para este periodo." else "Aún no hay suficiente historial para generar recomendaciones personalizadas.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(state.recommendations) { rec ->
                            RecommendationCard(recommendation = rec)
                        }
                    }
                }
            }
        }

        // Fullscreen Expanded Chart Dialog
        if (isChartExpanded && state.categories.isNotEmpty()) {
            ExpandedBarChartDialog(
                categories = state.categories,
                period = state.period,
                onDismiss = { isChartExpanded = false }
            )
        }
    }
}

@Composable
private fun CategoryBarChartCard(
    categories: List<CategoryAnalyticDto>,
    onExpand: () -> Unit = {}
) {
    val maxAmount = categories.maxOfOrNull { it.amount.toDoubleOrNull() ?: 1.0 }?.coerceAtLeast(1.0) ?: 1.0

    SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.secondary) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gráfica de Barras Comparativa",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary
                )
                TextButton(onClick = onExpand) {
                    Text(text = "Ampliar", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clickable { onExpand() },
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                categories.take(6).forEach { cat ->
                    val amt = cat.amount.toDoubleOrNull() ?: 0.0
                    val heightRatio = (amt / maxAmount).toFloat().coerceIn(0.12f, 1.0f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        // Concept Name & Amount on Top
                        Text(
                            text = CategoryLabelFormatter.format(cat.categoryId).take(6),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$${cat.amount}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.65f)
                                .weight(1f, fill = true),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(heightRatio)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                if (heightRatio >= 0.35f) {
                                    Text(
                                        text = "${cat.percentage}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(top = 4.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        if (heightRatio < 0.35f) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${cat.percentage}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedBarChartDialog(
    categories: List<CategoryAnalyticDto>,
    period: String,
    onDismiss: () -> Unit
) {
    val maxAmount = categories.maxOfOrNull { it.amount.toDoubleOrNull() ?: 1.0 }?.coerceAtLeast(1.0) ?: 1.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Gráfica de Gastos Ampliada ($period)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Comparativa detallada de todas tus categorías:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    categories.forEach { cat ->
                        val amt = cat.amount.toDoubleOrNull() ?: 0.0
                        val heightRatio = (amt / maxAmount).toFloat().coerceIn(0.12f, 1.0f)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .width(68.dp)
                                .fillMaxHeight()
                        ) {
                            Text(
                                text = CategoryLabelFormatter.format(cat.categoryId),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$${cat.amount}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .weight(1f, fill = true),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(heightRatio)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.secondary
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    if (heightRatio >= 0.25f) {
                                        Text(
                                            text = "${cat.percentage}%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(top = 4.dp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            if (heightRatio < 0.25f) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "${cat.percentage}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun CategoryAnalyticCard(category: CategoryAnalyticDto) {
    val progress = (category.percentage / 100f).coerceIn(0f, 1f)
    SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.primary) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CategoryLabelFormatter.format(category.categoryId),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${category.percentage}% ($${category.amount})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
private fun RecommendationCard(recommendation: RecommendationDto) {
    SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.secondary) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${recommendation.title}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recommendation.reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Estrategia Financiera Viable:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = getViableAdvice(recommendation.title, recommendation.reason),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${recommendation.disclaimer}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun getViableAdvice(title: String, reason: String): String {
    val combined = "$title $reason".lowercase()
    return when {
        combined.contains("gasto") || combined.contains("comida") || combined.contains("redu") || combined.contains("gastar") ->
            "Intenta aplicar la regla 50/30/20: destina 50% a necesidades básicas, 30% a deseos y 20% a ahorro intencional. Reduce un 10% en gastos hormiga semanales."
        combined.contains("ahorro") || combined.contains("meta") ->
            "Automatiza una transferencia fija a tus metas de ahorro cada vez que recibas un ingreso; esto acelera tu progreso sin depender de la fuerza de voluntad."
        combined.contains("presupuesto") || combined.contains("limite") ->
            "Establece topes semanales en lugar de mensuales para tus categorías principales; así detectas desviaciones a tiempo antes de superar el límite."
        else ->
            "Revisa tus movimientos recientes en busca de suscripciones o gastos recurrentes que no utilices activamente y redirige ese dinero a tu fondo de emergencia."
    }
}

private fun recentPeriods(current: String): List<String> {
    val parts = current.split("-")
    val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
    val month = parts.getOrNull(1)?.toIntOrNull() ?: 11
    return (2 downTo 0).map { offset ->
        val absolute = year * 12 + (month - 1) - offset
        val periodYear = absolute / 12
        val periodMonth = (absolute % 12) + 1
        "$periodYear-${periodMonth.toString().padStart(2, '0')}"
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsPreview() {
    NexumTheme {
        AnalyticsScreen(state = AnalyticsUiState(), onIntent = {})
    }
}

@Composable
private fun BlockError(title: String, detail: String?, onRetry: () -> Unit) {
    NexumErrorState(message = if (detail.isNullOrBlank()) title else "$title $detail", onRetry = onRetry)
}

@Composable
private fun SavingsStreakBlock(state: AnalyticsUiState) {
    SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.tertiary) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Racha de ahorro", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            val streak = state.savingsStreak
            when {
                state.streakError != null -> Text("No se pudo consultar tu racha: ${state.streakError}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                streak == null -> Text("Sin información de racha.", style = MaterialTheme.typography.bodySmall)
                else -> Text(
                    "${streak.days} días consecutivos · al ${streak.asOfDate} (${streak.timezone})",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun InsightsBlock(state: AnalyticsUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Hallazgos del periodo", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
        when {
            state.insightsError != null -> Text("No se pudieron cargar los hallazgos: ${state.insightsError}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            !state.insightsEnoughData -> Text("Aún no hay suficiente historial para generar hallazgos.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.insights.isEmpty() -> Text("No hay hallazgos para este periodo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> state.insights.forEach { insight ->
                SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.primary) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(insight.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(insight.explanation, style = MaterialTheme.typography.bodySmall)
                        Text("Basado en ${insight.evidenceCount} registros · modelo ${insight.modelVersion}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternsBlock(state: AnalyticsUiState, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Patrones de gasto", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.secondary)
        when {
            state.patternsError != null -> BlockError("No se pudieron cargar los patrones.", state.patternsError, onRetry)
            state.patterns.isEmpty() -> Text("No hay patrones detectados con los datos actuales.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> state.patterns.forEach { p ->
                SkeuomorphicCard(accentColor = MaterialTheme.colorScheme.secondary) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(CategoryLabelFormatter.format(p.categoryId), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(p.description, style = MaterialTheme.typography.bodySmall)
                        Text("Muestra: ${p.sampleSize} movimientos · ${p.period}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
