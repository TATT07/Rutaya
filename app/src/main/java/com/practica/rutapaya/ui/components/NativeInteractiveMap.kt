package com.practica.rutapaya.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.practica.rutapaya.model.BusRoute
import com.practica.rutapaya.model.BusStop
import kotlin.math.pow
import kotlin.math.sqrt

enum class MapThemeMode(val displayName: String, val badge: String) {
    STREET_LIGHT("Mapbox Calles", "🗺️"),
    DARK_NEON("Mapbox Cyber Noche", "🌙"),
    SATELLITE_TACTICAL("Mapbox Satelital", "🛰️")
}

// Data structures for authentic Cúcuta city elements
data class CityAvenue(
    val name: String,
    val points: List<Pair<Double, Double>>,
    val isPrimary: Boolean = true
)

data class CityLandmark(
    val name: String,
    val type: String,
    val icon: String,
    val lat: Double,
    val lng: Double,
    val width: Double = 0.003,
    val height: Double = 0.003
)

@Composable
fun NativeInteractiveMap(
    route: BusRoute,
    simulationProgress: Float,
    isSimulating: Boolean,
    onToggleSimulation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedStop by remember(route.id) { mutableStateOf<BusStop?>(null) }
    var currentThemeMode by remember { mutableStateOf(MapThemeMode.STREET_LIGHT) }
    var showGeoJsonDialog by remember { mutableStateOf(false) }

    val fullGeoJsonString = remember(route.id) {
        route.toGeoJson()
    }

    // Map Pan & Zoom state
    var scale by remember(route.id) { mutableFloatStateOf(1.0f) }
    var offsetX by remember(route.id) { mutableFloatStateOf(0.0f) }
    var offsetY by remember(route.id) { mutableFloatStateOf(0.0f) }

    val routeColor = route.color
    val polyline = if (route.polylinePoints.isNotEmpty()) route.polylinePoints else route.stops.map { Pair(it.latitude, it.longitude) }

    // Bounding Box centered on Greater Cúcuta metropolitan area
    val minLat = 7.8700
    val maxLat = 7.9300
    val minLng = -72.5400
    val maxLng = -72.4700

    val latSpan = maxLat - minLat
    val lngSpan = maxLng - minLng

    // Real Cúcuta Avenues & Road Network
    val cucutaAvenues = remember {
        listOf(
            // 1. Avenida Cero (Principal Eje Norte-Sur)
            CityAvenue(
                name = "Avenida Cero",
                points = listOf(
                    Pair(7.8760, -72.5002),
                    Pair(7.8885, -72.5002),
                    Pair(7.8965, -72.4975),
                    Pair(7.9050, -72.4950),
                    Pair(7.9150, -72.4940)
                ),
                isPrimary = true
            ),
            // 2. Avenida Los Libertadores / El Malecón (Paralela al Río Pamplonita)
            CityAvenue(
                name = "Av. Los Libertadores (Malecón)",
                points = listOf(
                    Pair(7.8740, -72.4840),
                    Pair(7.8850, -72.4860),
                    Pair(7.8930, -72.4880),
                    Pair(7.8990, -72.4890),
                    Pair(7.9120, -72.4910),
                    Pair(7.9220, -72.4925)
                ),
                isPrimary = true
            ),
            // 3. Diagonal Santander
            CityAvenue(
                name = "Diagonal Santander",
                points = listOf(
                    Pair(7.9060, -72.5150),
                    Pair(7.8990, -72.5080),
                    Pair(7.8930, -72.5030),
                    Pair(7.8900, -72.4980),
                    Pair(7.8880, -72.4920)
                ),
                isPrimary = true
            ),
            // 4. Avenida Gran Colombia (Conexión Centro - UFPS - San Luis)
            CityAvenue(
                name = "Av. Gran Colombia",
                points = listOf(
                    Pair(7.8890, -72.5040),
                    Pair(7.8910, -72.4990),
                    Pair(7.8930, -72.4920),
                    Pair(7.8950, -72.4850),
                    Pair(7.8970, -72.4780)
                ),
                isPrimary = true
            ),
            // 5. Avenida Kennedy / Atalaya
            CityAvenue(
                name = "Av. Kennedy (Atalaya)",
                points = listOf(
                    Pair(7.9150, -72.5380),
                    Pair(7.9100, -72.5280),
                    Pair(7.9040, -72.5180),
                    Pair(7.8990, -72.5090)
                ),
                isPrimary = true
            ),
            // 6. Avenida Sevilla / Salida al Aeropuerto
            CityAvenue(
                name = "Av. Sevilla / Aeropuerto",
                points = listOf(
                    Pair(7.8980, -72.5080),
                    Pair(7.9080, -72.5090),
                    Pair(7.9180, -72.5100),
                    Pair(7.9260, -72.5105)
                ),
                isPrimary = true
            ),
            // 7. Calle 10 (Eje Comercial Central)
            CityAvenue(
                name = "Calle 10",
                points = listOf(
                    Pair(7.8885, -72.5120),
                    Pair(7.8885, -72.5040),
                    Pair(7.8885, -72.4980),
                    Pair(7.8885, -72.4900)
                ),
                isPrimary = false
            ),
            // 8. Calle 11 (Eje Comercial Ventura)
            CityAvenue(
                name = "Calle 11",
                points = listOf(
                    Pair(7.8920, -72.5120),
                    Pair(7.8920, -72.5040),
                    Pair(7.8920, -72.4960),
                    Pair(7.8920, -72.4880)
                ),
                isPrimary = false
            ),
            // 9. Avenida 1
            CityAvenue(
                name = "Avenida 1",
                points = listOf(
                    Pair(7.8800, -72.4960),
                    Pair(7.8900, -72.4960),
                    Pair(7.9000, -72.4950),
                    Pair(7.9100, -72.4940)
                ),
                isPrimary = false
            ),
            // 10. Autopista Internacional (Hacia San Antonio / Frontera)
            CityAvenue(
                name = "Autopista Internacional",
                points = listOf(
                    Pair(7.8850, -72.4860),
                    Pair(7.8800, -72.4780),
                    Pair(7.8740, -72.4720)
                ),
                isPrimary = true
            )
        )
    }

    // Río Pamplonita (Water body course through East Cúcuta)
    val pamplonitaRiver = remember {
        listOf(
            Pair(7.8700, -72.4800),
            Pair(7.8770, -72.4820),
            Pair(7.8840, -72.4840),
            Pair(7.8910, -72.4860),
            Pair(7.8970, -72.4870),
            Pair(7.9040, -72.4880),
            Pair(7.9120, -72.4890),
            Pair(7.9220, -72.4910),
            Pair(7.9300, -72.4920)
        )
    }

    // Real Cúcuta POIs & Landmarks
    val cucutaLandmarks = remember {
        listOf(
            CityLandmark("Parque Santander", "PARK", "🏛️", 7.8885, -72.5025, 0.0035, 0.0035),
            CityLandmark("CC Ventura Plaza", "MALL", "🏬", 7.8920, -72.4985, 0.0040, 0.0030),
            CityLandmark("Campus UFPS", "UNIVERSITY", "🎓", 7.8985, -72.4920, 0.0060, 0.0050),
            CityLandmark("El Malecón / Unicentro", "MALL", "🛍️", 7.8990, -72.4890, 0.0050, 0.0040),
            CityLandmark("Terminal de Cúcuta", "TERMINAL", "🚌", 7.8980, -72.5080, 0.0045, 0.0035),
            CityLandmark("Parque Colón", "PARK", "🌳", 7.8965, -72.4970, 0.0030, 0.0030),
            CityLandmark("Aeropuerto Camilo Daza", "AIRPORT", "✈️", 7.9250, -72.5100, 0.0080, 0.0060)
        )
    }

    // Live bus position interpolation
    val totalSegments = (polyline.size - 1).coerceAtLeast(1)
    val totalScaledProgress = simulationProgress * totalSegments
    val currentSegmentIndex = totalScaledProgress.toInt().coerceIn(0, totalSegments - 1)
    val segmentFraction = (totalScaledProgress - currentSegmentIndex).coerceIn(0.0f, 1.0f)

    val p1 = polyline[currentSegmentIndex]
    val p2 = polyline[(currentSegmentIndex + 1).coerceAtMost(polyline.size - 1)]

    val busLat = p1.first + (p2.first - p1.first) * segmentFraction
    val busLng = p1.second + (p2.second - p1.second) * segmentFraction

    val nearestStop = route.stops.minByOrNull { stop ->
        val dx = stop.latitude - busLat
        val dy = stop.longitude - busLng
        dx * dx + dy * dy
    } ?: route.stops.first()

    // Palette per mode
    val (mapBgColor, streetColor, streetCasing, riverColor, parkColor, blockColor, textPaintColor) = when (currentThemeMode) {
        MapThemeMode.STREET_LIGHT -> Tuple7(
            Color(0xFFF3EFE7), // Google Maps soft warm ground
            Color(0xFFFFFFFF), // White asphalt
            Color(0xFFDED8CE), // Subtle road casing
            Color(0xFF81D4FA), // Rio Pamplonita light blue
            Color(0xFFC8E6C9), // Green parks
            Color(0xFFE9E4DC), // City blocks
            android.graphics.Color.parseColor("#4A453E")
        )
        MapThemeMode.DARK_NEON -> Tuple7(
            Color(0xFF141721), // Deep navy carbon
            Color(0xFF222838), // Dark asphalt
            Color(0xFF2E364A), // Subtle neon casing
            Color(0xFF0091EA), // Vibrant blue river
            Color(0xFF1B382B), // Dark emerald park
            Color(0xFF1B1E2B), // Block shadows
            android.graphics.Color.parseColor("#90CAF9")
        )
        MapThemeMode.SATELLITE_TACTICAL -> Tuple7(
            Color(0xFF0C121C), // Deep space
            Color(0xFF1A273C), // Blue dark roads
            Color(0xFF00E5FF).copy(alpha = 0.3f), // Cyan glow casing
            Color(0xFF0277BD), // Deep water
            Color(0xFF102A1E), // Satellite terrain
            Color(0xFF131D2D), // Blocks
            android.graphics.Color.parseColor("#00E5FF")
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(mapBgColor)
    ) {
        // High-Performance Native Vector Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(route.id) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.6f, 5.0f)
                        offsetX += pan.x
                        offsetY += pan.y
                    }
                }
                .pointerInput(route.id, scale, offsetX, offsetY) {
                    detectTapGestures { tapOffset ->
                        val canvasW = size.width
                        val canvasH = size.height

                        var clickedStop: BusStop? = null
                        var minDistance = Float.MAX_VALUE

                        route.stops.forEach { stop ->
                            val normLng = ((stop.longitude - minLng) / lngSpan).toFloat()
                            val normLat = (1.0f - ((stop.latitude - minLat) / latSpan)).toFloat()

                            val padding = 80f
                            val mapW = canvasW - padding * 2
                            val mapH = canvasH - padding * 2

                            val rawX = padding + normLng * mapW
                            val rawY = padding + normLat * mapH

                            val screenX = (rawX - canvasW / 2) * scale + canvasW / 2 + offsetX
                            val screenY = (rawY - canvasH / 2) * scale + canvasH / 2 + offsetY

                            val dist = sqrt((tapOffset.x - screenX).pow(2) + (tapOffset.y - screenY).pow(2))
                            if (dist < 60f * scale.coerceAtLeast(1f) && dist < minDistance) {
                                minDistance = dist
                                clickedStop = stop
                            }
                        }
                        selectedStop = clickedStop
                    }
                }
        ) {
            val canvasW = size.width
            val canvasH = size.height

            val padding = 80f
            val mapW = canvasW - padding * 2
            val mapH = canvasH - padding * 2

            fun project(lat: Double, lng: Double): Offset {
                val normLng = ((lng - minLng) / lngSpan).toFloat()
                val normLat = (1.0f - ((lat - minLat) / latSpan)).toFloat()

                val rawX = padding + normLng * mapW
                val rawY = padding + normLat * mapH

                val screenX = (rawX - canvasW / 2) * scale + canvasW / 2 + offsetX
                val screenY = (rawY - canvasH / 2) * scale + canvasH / 2 + offsetY

                return Offset(screenX, screenY)
            }

            // 1. Draw Urban City Blocks (Manzanas de la ciudad)
            val blockStepLat = 0.0055
            val blockStepLng = 0.0065
            var bLat = minLat + 0.004
            while (bLat < maxLat - 0.004) {
                var bLng = minLng + 0.004
                while (bLng < maxLng - 0.004) {
                    val pTopLeft = project(bLat + blockStepLat * 0.8, bLng)
                    val pBottomRight = project(bLat, bLng + blockStepLng * 0.8)

                    val rectW = (pBottomRight.x - pTopLeft.x).coerceAtLeast(4f)
                    val rectH = (pBottomRight.y - pTopLeft.y).coerceAtLeast(4f)

                    drawRoundRect(
                        color = blockColor,
                        topLeft = pTopLeft,
                        size = Size(rectW, rectH),
                        cornerRadius = CornerRadius(8f * scale, 8f * scale)
                    )
                    bLng += blockStepLng
                }
                bLat += blockStepLat
            }

            // 2. Draw Green Parks & Special Zones (Parque Santander, Campus UFPS, etc.)
            cucutaLandmarks.forEach { poi ->
                val pTopLeft = project(poi.lat + poi.height / 2, poi.lng - poi.width / 2)
                val pBottomRight = project(poi.lat - poi.height / 2, poi.lng + poi.width / 2)
                val rectW = (pBottomRight.x - pTopLeft.x).coerceAtLeast(10f)
                val rectH = (pBottomRight.y - pTopLeft.y).coerceAtLeast(10f)

                val zoneColor = when (poi.type) {
                    "PARK" -> parkColor
                    "UNIVERSITY" -> parkColor.copy(alpha = 0.85f)
                    "AIRPORT" -> Color(0xFFCFD8DC)
                    else -> blockColor.copy(alpha = 0.9f)
                }

                drawRoundRect(
                    color = zoneColor,
                    topLeft = pTopLeft,
                    size = Size(rectW, rectH),
                    cornerRadius = CornerRadius(12f * scale, 12f * scale)
                )

                // Landmark Label on Map
                if (scale >= 0.85f) {
                    val centerPt = project(poi.lat, poi.lng)
                    drawContext.canvas.nativeCanvas.drawText(
                        "${poi.icon} ${poi.name}",
                        centerPt.x,
                        centerPt.y,
                        android.graphics.Paint().apply {
                            color = textPaintColor
                            textSize = 20f * scale.coerceIn(0.8f, 1.8f)
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                        }
                    )
                }
            }

            // 3. Draw Río Pamplonita (Water River Body)
            if (pamplonitaRiver.isNotEmpty()) {
                val riverPath = Path()
                pamplonitaRiver.forEachIndexed { i, pt ->
                    val screenPt = project(pt.first, pt.second)
                    if (i == 0) riverPath.moveTo(screenPt.x, screenPt.y)
                    else riverPath.lineTo(screenPt.x, screenPt.y)
                }

                // River Body
                drawPath(
                    path = riverPath,
                    color = riverColor,
                    style = Stroke(width = 38f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // River Label
                val riverMid = project(7.8950, -72.4870)
                drawContext.canvas.nativeCanvas.drawText(
                    "🌊 Río Pamplonita",
                    riverMid.x + 20f,
                    riverMid.y,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.parseColor("#0288D1")
                        textSize = 22f * scale.coerceIn(0.8f, 1.6f)
                        isFakeBoldText = true
                    }
                )
            }

            // 4. Draw Cúcuta Avenues Network (Secondary then Primary)
            cucutaAvenues.forEach { ave ->
                if (ave.points.size >= 2) {
                    val avePath = Path()
                    ave.points.forEachIndexed { idx, pt ->
                        val p = project(pt.first, pt.second)
                        if (idx == 0) avePath.moveTo(p.x, p.y) else avePath.lineTo(p.x, p.y)
                    }

                    val casingW = if (ave.isPrimary) 22f * scale else 14f * scale
                    val roadW = if (ave.isPrimary) 16f * scale else 10f * scale

                    // Road Casing
                    drawPath(
                        path = avePath,
                        color = streetCasing,
                        style = Stroke(width = casingW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Road Core (Asphalt / White)
                    drawPath(
                        path = avePath,
                        color = streetColor,
                        style = Stroke(width = roadW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Avenue Name Label along road
                    if (scale >= 0.9f && ave.points.size >= 2) {
                        val midPt = project(ave.points[ave.points.size / 2].first, ave.points[ave.points.size / 2].second)
                        drawContext.canvas.nativeCanvas.drawText(
                            ave.name,
                            midPt.x,
                            midPt.y - 12f * scale,
                            android.graphics.Paint().apply {
                                color = textPaintColor
                                textSize = 18f * scale.coerceIn(0.7f, 1.4f)
                                textAlign = android.graphics.Paint.Align.CENTER
                                isFakeBoldText = true
                            }
                        )
                    }
                }
            }

            // 5. Draw Active Bus Route Polyline (Glowing colored path)
            if (polyline.isNotEmpty()) {
                val routePath = Path()
                polyline.forEachIndexed { index, point ->
                    val screenPt = project(point.first, point.second)
                    if (index == 0) routePath.moveTo(screenPt.x, screenPt.y)
                    else routePath.lineTo(screenPt.x, screenPt.y)
                }

                // Outer route shadow / halo
                drawPath(
                    path = routePath,
                    color = routeColor.copy(alpha = 0.35f),
                    style = Stroke(width = 30f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // White Road Border
                drawPath(
                    path = routePath,
                    color = Color.White,
                    style = Stroke(width = 20f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Vibrant Route Color Strip
                drawPath(
                    path = routePath,
                    color = routeColor,
                    style = Stroke(width = 13f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Dashed Directional Line
                drawPath(
                    path = routePath,
                    color = Color.White.copy(alpha = 0.9f),
                    style = Stroke(
                        width = 4f * scale,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f * scale, 14f * scale), 0f)
                    )
                )
            }

            // 6. Draw Interactive Bus Stops (Numbered badges)
            route.stops.forEachIndexed { index, stop ->
                val stopPt = project(stop.latitude, stop.longitude)
                val isSelected = (selectedStop?.id == stop.id)

                if (isSelected) {
                    drawCircle(
                        color = routeColor.copy(alpha = 0.35f),
                        radius = 42f * scale,
                        center = stopPt
                    )
                }

                // White Ring
                drawCircle(
                    color = Color.White,
                    radius = 22f * scale,
                    center = stopPt
                )

                // Stop Color Circle
                drawCircle(
                    color = if (index == 0) Color(0xFF2E7D32) else if (index == route.stops.lastIndex) Color(0xFFC62828) else routeColor,
                    radius = 16f * scale,
                    center = stopPt
                )

                // Stop Number
                drawContext.canvas.nativeCanvas.drawText(
                    "${index + 1}",
                    stopPt.x,
                    stopPt.y + (5f * scale),
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 20f * scale
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                )
            }

            // 7. Draw Live Bus GPS Vehicle Marker (🚌)
            val busPt = project(busLat, busLng)

            // Pulsing Gold Radar Halo
            drawCircle(
                color = Color(0xFFFFD600).copy(alpha = 0.4f),
                radius = 48f * scale,
                center = busPt
            )

            // Bus Black Outer Ring
            drawCircle(
                color = Color(0xFF111111),
                radius = 28f * scale,
                center = busPt
            )
            // Golden Inner Core
            drawCircle(
                color = Color(0xFFFFD600),
                radius = 22f * scale,
                center = busPt
            )

            // Bus Emoji / Icon
            drawContext.canvas.nativeCanvas.drawText(
                "🚌",
                busPt.x,
                busPt.y + (8f * scale),
                android.graphics.Paint().apply {
                    textSize = 28f * scale
                    textAlign = android.graphics.Paint.Align.CENTER
                }
            )
        }

        // Floating Controls Column on Right (Layers, Zoom, Recenter, API Info)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Theme Mode Toggle (Google Urbano / Dark Neon / Satelital)
            ClayIconButton(
                onClick = {
                    currentThemeMode = when (currentThemeMode) {
                        MapThemeMode.STREET_LIGHT -> MapThemeMode.DARK_NEON
                        MapThemeMode.DARK_NEON -> MapThemeMode.SATELLITE_TACTICAL
                        MapThemeMode.SATELLITE_TACTICAL -> MapThemeMode.STREET_LIGHT
                    }
                }
            ) {
                Text(
                    text = currentThemeMode.badge,
                    fontSize = 18.sp
                )
            }

            // GPS Simulation Toggle
            ClayIconButton(
                onClick = onToggleSimulation,
                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = if (isSimulating) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Simulación GPS",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }

            // GeoJSON Inspector Button
            ClayIconButton(
                onClick = { showGeoJsonDialog = true }
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = "Ver GeoJSON",
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(22.dp)
                )
            }

            // Zoom In (+)
            ClayIconButton(
                onClick = { scale = (scale * 1.25f).coerceAtMost(5.0f) }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Acercar",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Zoom Out (-)
            ClayIconButton(
                onClick = { scale = (scale / 1.25f).coerceAtLeast(0.6f) }
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Alejar",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Recenter Map
            ClayIconButton(
                onClick = {
                    scale = 1.0f
                    offsetX = 0.0f
                    offsetY = 0.0f
                }
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Centrar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Active Style Badge at Bottom-Left (Stacked above actions)
        GlassCard(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 80.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currentThemeMode.badge} Cúcuta: ${currentThemeMode.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Selected Stop Detail Bottom Card
        AnimatedVisibility(
            visible = selectedStop != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 86.dp)
        ) {
            selectedStop?.let { stop ->
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    accentTint = route.color
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = route.color,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stop.name,
                                        fontWeight = FontWeight.Black,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Vía: ${stop.streetName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            IconButton(onClick = { selectedStop = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = "📍 Referencia: ${stop.landmark}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // GeoJSON Data Inspector Dialog
    if (showGeoJsonDialog) {
        AlertDialog(
            onDismissRequest = { showGeoJsonDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GeoJSON Oficial - Ruta ${route.number}",
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Estructura RFC 7946 GeoJSON conectada al trazado:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0F172A),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        LazyColumn(modifier = Modifier.padding(12.dp)) {
                            item {
                                Text(
                                    text = fullGeoJsonString,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFF38BDF8),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("RutaPaya_GeoJSON", fullGeoJsonString)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "GeoJSON copiado al portapapeles", Toast.LENGTH_SHORT).show()
                        showGeoJsonDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copiar GeoJSON")
                }
            },
            dismissButton = {
                Button(
                    onClick = { showGeoJsonDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text("Cerrar", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }
}

// Utility class for color palette tuple
data class Tuple7<A, B, C, D, E, F, G>(
    val a: A, val b: B, val c: C, val d: D, val e: E, val f: F, val g: G
)
