package com.practica.rutapaya.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.practica.rutapaya.ui.accessibility.RutaPayaVoiceAssistant
import kotlinx.coroutines.delay

private data class AudioGuideSegment(
    val title: String,
    val subtitle: String,
    val durationMs: Long
)

private val guideSegments = listOf(
    AudioGuideSegment(
        title = "1. Explorar rutas en Cúcuta",
        subtitle = "En la pestaña Explorar puedes buscar tu ruta por número, barrio o avenida, o usar el micrófono para búsqueda por voz.",
        durationMs = 7000L
    ),
    AudioGuideSegment(
        title = "2. Mapa y seguimiento en vivo",
        subtitle = "En Mapa visualizas el recorrido de la buseta en tiempo real y puedes activar el despertador de parada para recibir aviso por voz.",
        durationMs = 7500L
    ),
    AudioGuideSegment(
        title = "3. Adaptación visual y reportes",
        subtitle = "Desde el botón Accesibilidad activas Alto Contraste, modo Daltonismo, texto grande y el narrador automático de voz.",
        durationMs = 7000L
    )
)

@Composable
fun AccessibilityGuideScreen(
    voiceAssistant: RutaPayaVoiceAssistant,
    onOpenAccessibilitySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentSegmentIndex by remember { mutableIntStateOf(0) }
    var showTranscript by remember { mutableStateOf(false) }

    val currentSegment = guideSegments[currentSegmentIndex]
    val progress = (currentSegmentIndex + 1f) / guideSegments.size.toFloat()

    // Reproducción controlada por el usuario (nunca automática) con subtítulos sincronizados
    LaunchedEffect(isPlaying, currentSegmentIndex) {
        if (isPlaying) {
            voiceAssistant.speak(guideSegments[currentSegmentIndex].subtitle)
            delay(guideSegments[currentSegmentIndex].durationMs)
            if (currentSegmentIndex < guideSegments.lastIndex) {
                currentSegmentIndex += 1
            } else {
                isPlaying = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado principal
        Text(
            text = "Guía Accesible y Declaración",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            modifier = Modifier.semantics { heading() }
        )

        // ==========================================================
        // SECCIÓN 1: RECURSO MULTIMEDIA ACCESIBLE (B6 + Imagen B5)
        // ==========================================================
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ClosedCaption,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Guía Multimedia con Subtítulos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() }
                    )
                }

                // Ilustración informativa vectorial con texto alternativo pertinente (B5)
                val primaryColor = MaterialTheme.colorScheme.primary
                val secondaryColor = MaterialTheme.colorScheme.secondary
                val tertiaryColor = MaterialTheme.colorScheme.tertiary
                val onSurfaceColor = MaterialTheme.colorScheme.onSurface

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .semantics {
                            contentDescription = "Diagrama ilustrativo de recorrido de buseta en Cúcuta con tres paradas conectadas: Origen Terminal, Parada intermedia Avenida Cero y Destino Campus UFPS."
                        }
                        .padding(16.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val yCenter = size.height * 0.45f
                        val startX = size.width * 0.12f
                        val midX = size.width * 0.50f
                        val endX = size.width * 0.88f

                        drawLine(
                            color = primaryColor,
                            start = Offset(startX, yCenter),
                            end = Offset(endX, yCenter),
                            strokeWidth = 8f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                        )
                        drawCircle(color = tertiaryColor, radius = 16f, center = Offset(startX, yCenter))
                        drawCircle(color = secondaryColor, radius = 18f, center = Offset(midX, yCenter))
                        drawCircle(color = primaryColor, radius = 16f, center = Offset(endX, yCenter))
                        drawCircle(color = onSurfaceColor, radius = 6f, center = Offset(midX, yCenter))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Terminal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Av. Cero (Parada)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("UFPS Destino", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Título del segmento actual y barra de progreso
                Text(
                    text = currentSegment.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .semantics {
                            contentDescription = "Progreso de audio guía: paso ${currentSegmentIndex + 1} de ${guideSegments.size}"
                        }
                )

                // Subtítulos en vivo (siempre visibles y con LiveRegion)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "SUBTÍTULOS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentSegment.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Controles accesibles de audio (sin reproducción automática)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isPlaying) {
                                isPlaying = false
                                voiceAssistant.stop()
                            } else {
                                isPlaying = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPlaying) "Detener" else "Reproducir")
                    }

                    OutlinedButton(
                        onClick = {
                            isPlaying = false
                            voiceAssistant.stop()
                            currentSegmentIndex = (currentSegmentIndex + 1) % guideSegments.size
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Siguiente segmento")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Siguiente")
                    }

                    OutlinedButton(
                        onClick = {
                            isPlaying = false
                            voiceAssistant.stop()
                            currentSegmentIndex = 0
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Reiniciar guía")
                    }
                }

                // Transcripción completa desplegable
                OutlinedButton(
                    onClick = { showTranscript = !showTranscript },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = if (showTranscript) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showTranscript) "Ocultar transcripción completa" else "Ver transcripción completa")
                }

                if (showTranscript) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            guideSegments.forEach { seg ->
                                Text(
                                    text = seg.title,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = seg.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==========================================================
        // SECCIÓN 2: DECLARACIÓN DE ACCESIBILIDAD (E5 / A5)
        // ==========================================================
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Declaración de Accesibilidad (E5)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Última revisión: 03 de diciembre de 2026",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider()

                DeclarationItem(
                    title = "1. Compromiso y Nivel de Conformidad",
                    body = "RUTAPAYA se compromete a garantizar la accesibilidad móvil para todas las personas pasajeras en Cúcuta. Esta aplicación declara conformidad parcial-alta con las pautas WCAG 2.1 Nivel AA (alcanzando Nivel AAA en contraste dentro del modo Alto Contraste)."
                )

                DeclarationItem(
                    title = "2. Marco Normativo Aplicable",
                    body = "• Pautas de Accesibilidad para el Contenido Web (WCAG) 2.1 del W3C.\n• Norma Técnica Colombiana NTC 5854 (accesibilidad a contenidos digitales).\n• Lineamientos de Accesibilidad del MinTIC de Colombia (Resolución 1519 de 2020)."
                )

                DeclarationItem(
                    title = "3. Medidas de Accesibilidad Implementadas",
                    body = "• Modos visuales: Estándar, Alto Contraste (negro/amarillo) y Daltonismo (azul/ámbar).\n• Escalado tipográfico interno (100%, 125% y 150%) y reducción de animaciones.\n• Narrador de voz integrado (TTS en español) para rutas, búsqueda y alarma de parada.\n• Etiquetas semánticas compatibles con TalkBack, validación explícita de errores y guía multimedia con subtítulos."
                )

                DeclarationItem(
                    title = "4. Limitaciones Conocidas",
                    body = "La vista de mapa cartográfico depende de renderizado gráfico de terceros (OSMDroid/Google Maps) cuya exploración espacial requiere apoyarse en el listado textual de paradas y vías incluido en el detalle de cada ruta."
                )

                DeclarationItem(
                    title = "5. Retroalimentación y Contacto",
                    body = "Si encuentras una barrera de accesibilidad o necesitas información en formato alternativo, puedes reportarla desde la sección de Alertas en Vivo o al correo institucional del equipo desarrollador: accesibilidad@rutapaya.co."
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onOpenAccessibilitySettings,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.AccessibilityNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir Centro de Accesibilidad", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DeclarationItem(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
