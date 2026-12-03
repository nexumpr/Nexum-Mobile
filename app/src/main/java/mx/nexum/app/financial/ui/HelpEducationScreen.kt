package mx.nexum.app.financial.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import compose.icons.TablerIcons
import compose.icons.tablericons.Mail
import compose.icons.tablericons.School
import mx.nexum.app.core.ui.NexumCard
import mx.nexum.app.core.ui.NexumErrorState
import mx.nexum.app.core.ui.NexumIconBadge
import mx.nexum.app.core.ui.NexumLoading
import mx.nexum.app.core.ui.NexumSectionTitle
import mx.nexum.app.ui.theme.NexumTheme

@Composable
fun HelpEducationScreen(
    state: HelpEducationUiState,
    onIntent: (HelpEducationIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "AYUDA Y EDUCACIÓN",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Centro de ayuda",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (state.isLoading) {
                NexumLoading(label = "Cargando ayuda…")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        NexumCard(
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:privacidadNexum@gmail.com")
                                    putExtra(Intent.EXTRA_SUBJECT, "Queja / Sugerencia - Nexum Mobile")
                                }
                                try {
                                    context.startActivity(Intent.createChooser(intent, "Enviar correo a Nexum"))
                                } catch (_: Exception) {}
                            }
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                                NexumIconBadge(icon = TablerIcons.Mail, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Quejas, Sugerencias y Atención a Privacidad",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Si tienes alguna duda, queja o sugerencia sobre el servicio o la privacidad de tus datos, contáctanos directamente en:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "privacidadNexum@gmail.com",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = TextDecoration.Underline
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    state.errorMessage?.let { message ->
                        item {
                            NexumErrorState(
                                message = message,
                                onRetry = { onIntent(HelpEducationIntent.RetryHelpData) }
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        NexumSectionTitle("Preguntas Frecuentes (FAQ)")
                    }
                    if (state.hasLoaded && state.faqs.isEmpty()) {
                        item {
                            Text(
                                text = "No hay preguntas frecuentes disponibles.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(state.faqs) { faq ->
                        NexumCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(text = faq.question, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = faq.answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        NexumSectionTitle("Consejos Financieros")
                    }
                    if (state.hasLoaded && state.tips.isEmpty()) {
                        item {
                            Text(
                                text = "No hay consejos educativos disponibles.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(state.tips) { tip ->
                        NexumCard {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                                NexumIconBadge(icon = TablerIcons.School, tint = MaterialTheme.colorScheme.tertiary, size = 36)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = tip.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = tip.content.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HelpPreview() {
    NexumTheme {
        HelpEducationScreen(state = HelpEducationUiState(), onIntent = {})
    }
}
