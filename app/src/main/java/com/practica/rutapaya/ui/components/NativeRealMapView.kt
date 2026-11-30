package com.practica.rutapaya.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.practica.rutapaya.model.BusRoute
import com.practica.rutapaya.model.BusStop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.tan

enum class RealTileStyle(val displayName: String, val urlTemplate: String) {
    OPEN_STREET_MAP("OpenStreetMap", "https://tile.openstreetmap.org/{z}/{x}/{y}.png"),
    ESRI_STREETS("Callejero Cúcuta", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}"),
    ESRI_SATELLITE("Satelital Híbrido", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}")
}

// Cache LRU de alto rendimiento en memoria para teselas (hasta 160 teselas ~ 10 MB)
private val tileBitmapCache = LruCache<String, Bitmap>(160)

@Composable
fun NativeRealMapView(
    route: BusRoute,
    simulationProgress: Float = 0f,
    simulationProgressFlow: StateFlow<Float>? = null,
    isSimulating: Boolean = true,
    onToggleSimulation: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Recolectar la simulación de forma aislada si se provee StateFlow, o usar el Float directo
    val progressFromFlow = simulationProgressFlow?.collectAsState()?.value
    val currentProgress = progressFromFlow ?: simulationProgress

    var selectedStop by remember(route.id) { mutableStateOf<BusStop?>(null) }
    var currentStyle by remember { mutableStateOf(RealTileStyle.OPEN_STREET_MAP) }

    // Centro del mapa por defecto en las coordenadas de la ruta en Cúcuta
    val defaultLat = remember(route.id) {
        route.stops.map { it.latitude }.average().takeIf { !it.isNaN() } ?: 7.8939
    }
    val defaultLng = remember(route.id) {
        route.stops.map { it.longitude }.average().takeIf { !it.isNaN() } ?: -72.5078
    }

    var centerLat by remember(route.id) { mutableStateOf(defaultLat) }
    var centerLng by remember(route.id) { mutableStateOf(defaultLng) }
    var zoomLevel by remember(route.id) { mutableIntStateOf(15) }

    // Mapa de teselas cargadas en memoria activa
    val loadedTiles = remember { mutableStateMapOf<String, Bitmap>() }

    LaunchedEffect(currentStyle) {
        loadedTiles.clear()
    }

    // Posición interpolada del bus en tiempo real
    val polyline = remember(route.id, route.polylinePoints) {
        if (route.polylinePoints.isNotEmpty()) route.polylinePoints else route.stops.map { Pair(it.latitude, it.longitude) }
    }
    val totalSegments = remember(polyline) { (polyline.size - 1).coerceAtLeast(1) }
    val totalScaledProgress = currentProgress * totalSegments
    val currentSegmentIndex = totalScaledProgress.toInt().coerceIn(0, totalSegments - 1)
    val segmentFraction = (totalScaledProgress - currentSegmentIndex).coerceIn(0.0f, 1.0f)

    val p1 = polyline[currentSegmentIndex]
    val p2 = polyline[(currentSegmentIndex + 1).coerceAtMost(polyline.size - 1)]

    val busLat = p1.first + (p2.first - p1.first) * segmentFraction
    val busLng = p1.second + (p2.second - p1.second) * segmentFraction

    val tileSize = 256.0

    fun lngToTileX(lng: Double, z: Int): Double {
        return (lng + 180.0) / 360.0 * (1 shl z)
    }

    fun latToTileY(lat: Double, z: Int): Double {
        val latRad = Math.toRadians(lat)
        return (1.0 - asinh(tan(latRad)) / PI) / 2.0 * (1 shl z)
    }

    val centerTileX = lngToTileX(centerLng, zoomLevel)
    val centerTileY = latToTileY(centerLat, zoomLevel)

    val baseTileX = centerTileX.toInt()
    val baseTileY = centerTileY.toInt()

    // Descarga concurrente y en paralelo de teselas en background
    LaunchedEffect(zoomLevel, baseTileX, baseTileY, currentStyle) {
        coroutineScope {
            for (dx in -2..2) {
                for (dy in -2..2) {
                    val tx = baseTileX + dx
                    val ty = baseTileY + dy
                    val tileKey = "${currentStyle.name}_${zoomLevel}_${tx}_${ty}"

                    if (!loadedTiles.containsKey(tileKey)) {
                        val cached = tileBitmapCache.get(tileKey)
                        if (cached != null) {
                            loadedTiles[tileKey] = cached
                        } else {
                            launch(Dispatchers.IO) {
                                try {
                                    val tileUrlStr = currentStyle.urlTemplate
                                        .replace("{z}", zoomLevel.toString())
                                        .replace("{x}", tx.toString())
                                        .replace("{y}", ty.toString())

                                    val url = URL(tileUrlStr)
                                    val connection = (url.openConnection() as HttpURLConnection).apply {
                                        connectTimeout = 4000
                                        readTimeout = 4000
                                        requestMethod = "GET"
                                        instanceFollowRedirects = true
                                        setRequestProperty("User-Agent", "RutaPayaApp/1.0 (Android; contacto@rutapaya.co)")
                                        setRequestProperty("Accept", "image/png,image/webp,image/*;q=0.8")
                                    }

                                    if (connection.responseCode == 200) {
                                        val bitmap = BitmapFactory.decodeStream(connection.inputStream)
                                        if (bitmap != null) {
                                            tileBitmapCache.put(tileKey, bitmap)
                                            withContext(Dispatchers.Main) {
                                                loadedTiles[tileKey] = bitmap
                                            }
                                        }
                                    }
                                } catch (_: Exception) {
                                    // Fallback garantizado a la cartografía vectorial de Cúcuta
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Objetos gráficos preasignados (Cero asignaciones en bucle de renderizado)
    val reusableRoutePath = remember { Path() }
    val reusableFallbackPath = remember { Path() }
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) }

    val stopNumberPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 15f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
    }

    val busEmojiPaint = remember {
        android.graphics.Paint().apply {
            textSize = 24f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
    }

    val vectorLabelPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#455A64")
            textSize = 20f
            isAntiAlias = true
            isFakeBoldText = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F3ED))
    ) {
        // Lienzo del mapa con aceleración por hardware
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(route.id) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val tilesInSpan = (1 shl zoomLevel).toDouble()
                        val degPerPixelX = 360.0 / (tilesInSpan * tileSize)
                        centerLng -= (pan.x * degPerPixelX)

                        val latRad = Math.toRadians(centerLat)
                        val degPerPixelY = (360.0 / (tilesInSpan * tileSize)) * Math.cos(latRad)
                        centerLat += (pan.y * degPerPixelY)

                        if (zoom > 1.25f && zoomLevel < 18) {
                            zoomLevel += 1
                        } else if (zoom < 0.75f && zoomLevel > 12) {
                            zoomLevel -= 1
                        }
                    }
                }
                .pointerInput(route.id, zoomLevel, centerLat, centerLng) {
                    detectTapGestures { tapOffset ->
                        val screenW = size.width.toFloat()
                        val screenH = size.height.toFloat()

                        fun toScreen(lat: Double, lng: Double): Offset {
                            val tx = lngToTileX(lng, zoomLevel)
                            val ty = latToTileY(lat, zoomLevel)
                            val px = (tx - centerTileX) * tileSize + screenW / 2
                            val py = (ty - centerTileY) * tileSize + screenH / 2
                            return Offset(px.toFloat(), py.toFloat())
                        }

                        var clickedStop: BusStop? = null
                        var minDistance = Float.MAX_VALUE

                        route.stops.forEach { stop ->
                            val pt = toScreen(stop.latitude, stop.longitude)
                            val dist = sqrt((tapOffset.x - pt.x).pow(2) + (tapOffset.y - pt.y).pow(2))
                            if (dist < 60f && dist < minDistance) {
                                minDistance = dist
                                clickedStop = stop
                            }
                        }
                        selectedStop = clickedStop
                    }
                }
        ) {
            val screenW = size.width
            val screenH = size.height

            fun geoToScreen(lat: Double, lng: Double): Offset {
                val tx = lngToTileX(lng, zoomLevel)
                val ty = latToTileY(lat, zoomLevel)
                val pixelX = (tx - centerTileX) * tileSize + screenW / 2
                val pixelY = (ty - centerTileY) * tileSize + screenH / 2
                return Offset(pixelX.toFloat(), pixelY.toFloat())
            }

            // Fondo base suave
            drawRect(color = Color(0xFFF0F3EC))

            val hasTilesLoaded = loadedTiles.isNotEmpty()

            // ----------------------------------------------------
            // 1. CARTOGRAFÍA BASE VECTORIAL (Solo si aún no hay teselas cargadas)
            // ----------------------------------------------------
            if (!hasTilesLoaded) {
                // Eje Río Pamplonita
                reusableFallbackPath.reset()
                val riverCoords = listOf(
                    Pair(7.8650, -72.4820),
                    Pair(7.8850, -72.4870),
                    Pair(7.8920, -72.4885),
                    Pair(7.8990, -72.4890),
                    Pair(7.9150, -72.4840)
                )
                riverCoords.forEachIndexed { i, c ->
                    val p = geoToScreen(c.first, c.second)
                    if (i == 0) reusableFallbackPath.moveTo(p.x, p.y) else reusableFallbackPath.lineTo(p.x, p.y)
                }
                drawPath(path = reusableFallbackPath, color = Color(0xFFBBDEFB), style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                // Diagonal Santander
                reusableFallbackPath.reset()
                val diagCoords = listOf(
                    Pair(7.8850, -72.5120),
                    Pair(7.8890, -72.5060),
                    Pair(7.8895, -72.4960),
                    Pair(7.8910, -72.4880)
                )
                diagCoords.forEachIndexed { i, c ->
                    val p = geoToScreen(c.first, c.second)
                    if (i == 0) reusableFallbackPath.moveTo(p.x, p.y) else reusableFallbackPath.lineTo(p.x, p.y)
                }
                drawPath(path = reusableFallbackPath, color = Color.White, style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(path = reusableFallbackPath, color = Color(0xFFFFD54F), style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                // Avenida Cero
                reusableFallbackPath.reset()
                val avCeroCoords = listOf(
                    Pair(7.8760, -72.4983),
                    Pair(7.8866, -72.4983),
                    Pair(7.8890, -72.4983),
                    Pair(7.9050, -72.4983)
                )
                avCeroCoords.forEachIndexed { i, c ->
                    val p = geoToScreen(c.first, c.second)
                    if (i == 0) reusableFallbackPath.moveTo(p.x, p.y) else reusableFallbackPath.lineTo(p.x, p.y)
                }
                drawPath(path = reusableFallbackPath, color = Color.White, style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(path = reusableFallbackPath, color = Color(0xFFFFCA28), style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                // Calle 10
                reusableFallbackPath.reset()
                val calle10Coords = listOf(
                    Pair(7.8863, -72.5043),
                    Pair(7.8864, -72.5010),
                    Pair(7.8866, -72.4983)
                )
                calle10Coords.forEachIndexed { i, c ->
                    val p = geoToScreen(c.first, c.second)
                    if (i == 0) reusableFallbackPath.moveTo(p.x, p.y) else reusableFallbackPath.lineTo(p.x, p.y)
                }
                drawPath(path = reusableFallbackPath, color = Color.White, style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(path = reusableFallbackPath, color = Color(0xFFFFE082), style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                // Etiquetas de referencia rápida
                drawContext.canvas.nativeCanvas.drawText("Av. Cero", geoToScreen(7.8920, -72.4983).x + 10f, geoToScreen(7.8920, -72.4983).y, vectorLabelPaint)
                drawContext.canvas.nativeCanvas.drawText("Diag. Santander", geoToScreen(7.8895, -72.4960).x, geoToScreen(7.8895, -72.4960).y - 12f, vectorLabelPaint)
                drawContext.canvas.nativeCanvas.drawText("Calle 10", geoToScreen(7.8864, -72.5010).x, geoToScreen(7.8864, -72.5010).y - 10f, vectorLabelPaint)
            }

            // ----------------------------------------------------
            // 2. TESELAS ONLINE (OpenStreetMap / Satélite / Esri)
            // ----------------------------------------------------
            for (dx in -2..2) {
                for (dy in -2..2) {
                    val tx = baseTileX + dx
                    val ty = baseTileY + dy
                    val tileKey = "${currentStyle.name}_${zoomLevel}_${tx}_${ty}"

                    val tileScreenX = ((tx - centerTileX) * tileSize + screenW / 2).toFloat()
                    val tileScreenY = ((ty - centerTileY) * tileSize + screenH / 2).toFloat()

                    val bitmap = loadedTiles[tileKey]
                    if (bitmap != null && !bitmap.isRecycled) {
                        drawImage(
                            image = bitmap.asImageBitmap(),
                            topLeft = Offset(tileScreenX, tileScreenY)
                        )
                    }
                }
            }

            // ----------------------------------------------------
            // 3. TRAZADO DE LA RUTA DEL BUS (Diseño Vial Moderno de Tránsito)
            // ----------------------------------------------------
            if (polyline.isNotEmpty()) {
                reusableRoutePath.reset()
                polyline.forEachIndexed { index, pt ->
                    val screenPt = geoToScreen(pt.first, pt.second)
                    if (index == 0) {
                        reusableRoutePath.moveTo(screenPt.x, screenPt.y)
                    } else {
                        reusableRoutePath.lineTo(screenPt.x, screenPt.y)
                    }
                }

                // Halo exterior suave (Glow de tránsito)
                drawPath(
                    path = reusableRoutePath,
                    color = route.color.copy(alpha = 0.22f),
                    style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Casing blanco de calzada (resalta el contorno sobre la calle)
                drawPath(
                    path = reusableRoutePath,
                    color = Color.White.copy(alpha = 0.95f),
                    style = Stroke(width = 9.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Núcleo vibrante con el color de la ruta
                drawPath(
                    path = reusableRoutePath,
                    color = route.color,
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Línea interior discontinua fina (indicador de dirección de tráfico)
                drawPath(
                    path = reusableRoutePath,
                    color = Color.White.copy(alpha = 0.90f),
                    style = Stroke(
                        width = 1.8f,
                        cap = StrokeCap.Round,
                        pathEffect = dashEffect
                    )
                )
            }

            // ----------------------------------------------------
            // 4. PARADAS OFICIALES NUMERADAS
            // ----------------------------------------------------
            route.stops.forEachIndexed { index, stop ->
                val stopPt = geoToScreen(stop.latitude, stop.longitude)
                val isSelected = (selectedStop?.id == stop.id)

                if (isSelected) {
                    drawCircle(
                        color = route.color.copy(alpha = 0.35f),
                        radius = 28f,
                        center = stopPt
                    )
                }

                // Sombra sutil de la parada
                drawCircle(
                    color = Color.Black.copy(alpha = 0.22f),
                    radius = 16f,
                    center = stopPt.copy(y = stopPt.y + 2f)
                )

                // Aro blanco exterior
                drawCircle(
                    color = Color.White,
                    radius = 14f,
                    center = stopPt
                )

                // Núcleo de parada (Verde origen, Rojo destino, Color de ruta intermedias)
                val stopColor = if (index == 0) Color(0xFF4CAF50) else if (index == route.stops.lastIndex) Color(0xFFE53935) else route.color
                drawCircle(
                    color = stopColor,
                    radius = 10.5f,
                    center = stopPt
                )

                drawContext.canvas.nativeCanvas.drawText(
                    "${index + 1}",
                    stopPt.x,
                    stopPt.y + 4.5f,
                    stopNumberPaint
                )
            }

            // ----------------------------------------------------
            // 5. BUS EN VIVO (GPS Simulado con Radar Pulsante)
            // ----------------------------------------------------
            val busPt = geoToScreen(busLat, busLng)

            drawCircle(
                color = Color(0xFFFFC107).copy(alpha = 0.35f),
                radius = 42f,
                center = busPt
            )

            drawCircle(
                color = Color(0xFF1E2124),
                radius = 26f,
                center = busPt
            )

            drawCircle(
                color = Color(0xFFFFC107),
                radius = 20f,
                center = busPt
            )

            drawContext.canvas.nativeCanvas.drawText(
                "🚌",
                busPt.x,
                busPt.y + 7f,
                busEmojiPaint
            )
        }

        // Columna flotante con controles del mapa
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Selector de estilo de mapa (OpenStreetMap / Esri Callejero / Satelital)
            GlassCard(
                shape = CircleShape,
                onClick = {
                    currentStyle = when (currentStyle) {
                        RealTileStyle.OPEN_STREET_MAP -> RealTileStyle.ESRI_STREETS
                        RealTileStyle.ESRI_STREETS -> RealTileStyle.ESRI_SATELLITE
                        RealTileStyle.ESRI_SATELLITE -> RealTileStyle.OPEN_STREET_MAP
                    }
                }
            ) {
                Box(
                    modifier = Modifier.padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = "Estilo Mapa: ${currentStyle.displayName}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Zoom In (+)
            GlassCard(
                shape = CircleShape,
                onClick = {
                    if (zoomLevel < 18) zoomLevel += 1
                }
            ) {
                Box(
                    modifier = Modifier.padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Acercar Zoom",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Zoom Out (-)
            GlassCard(
                shape = CircleShape,
                onClick = {
                    if (zoomLevel > 12) zoomLevel -= 1
                }
            ) {
                Box(
                    modifier = Modifier.padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Alejar Zoom",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Recentrar Mapa
            GlassCard(
                shape = CircleShape,
                onClick = {
                    centerLat = defaultLat
                    centerLng = defaultLng
                    zoomLevel = 15
                }
            ) {
                Box(
                    modifier = Modifier.padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Centrar en Cúcuta",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Ficha flotante al tocar una parada
        AnimatedVisibility(
            visible = selectedStop != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            selectedStop?.let { stop ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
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
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Vía: ${stop.streetName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = "Cerrar",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clickable { selectedStop = null }
                                    .padding(8.dp)
                            )
                        }

                        if (stop.landmark.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = route.color.copy(alpha = 0.15f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = route.color,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Punto referencia: ${stop.landmark}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
