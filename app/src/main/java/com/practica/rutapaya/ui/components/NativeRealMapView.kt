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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    ESRI_STREETS("Callejero Cúcuta", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}"),
    ESRI_SATELLITE("Satelital Híbrido", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"),
    OPEN_STREET_MAP("OpenStreetMap", "https://tile.openstreetmap.org/{z}/{x}/{y}.png")
}

// Cache LRU en memoria para teselas
private val tileBitmapCache = LruCache<String, Bitmap>(96)

@Composable
fun NativeRealMapView(
    route: BusRoute,
    simulationProgress: Float,
    isSimulating: Boolean,
    onToggleSimulation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStop by remember(route.id) { mutableStateOf<BusStop?>(null) }
    var currentStyle by remember { mutableStateOf(RealTileStyle.ESRI_STREETS) }

    // Centro del mapa por defecto en las coordenadas de la ruta en Cúcuta
    val defaultLat = route.stops.map { it.latitude }.average().takeIf { !it.isNaN() } ?: 7.8939
    val defaultLng = route.stops.map { it.longitude }.average().takeIf { !it.isNaN() } ?: -72.5078

    var centerLat by remember(route.id) { mutableStateOf(defaultLat) }
    var centerLng by remember(route.id) { mutableStateOf(defaultLng) }
    var zoomLevel by remember(route.id) { mutableIntStateOf(15) }

    // Mapa de teselas cargadas
    val loadedTiles = remember { mutableStateMapOf<String, Bitmap>() }

    LaunchedEffect(currentStyle) {
        loadedTiles.clear()
    }

    // Posición interpolada del bus en tiempo real
    val polyline = if (route.polylinePoints.isNotEmpty()) route.polylinePoints else route.stops.map { Pair(it.latitude, it.longitude) }
    val totalSegments = (polyline.size - 1).coerceAtLeast(1)
    val totalScaledProgress = simulationProgress * totalSegments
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
                                        connectTimeout = 3000
                                        readTimeout = 3000
                                        requestMethod = "GET"
                                        instanceFollowRedirects = true
                                        setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; RutaPaya) AppleWebKit/537.36")
                                        setRequestProperty("Accept", "image/webp,image/png,image/*;q=0.8")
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F3ED))
    ) {
        // Lienzo del mapa con renderizado vectorial nativo + capas de teselas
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

                        if (zoom > 1.22f && zoomLevel < 18) {
                            zoomLevel += 1
                        } else if (zoom < 0.78f && zoomLevel > 12) {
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

            // ----------------------------------------------------
            // 1. CARTOGRAFÍA BASE VECTORIAL DE CÚCUTA (Resiliencia 100% Offline)
            // ----------------------------------------------------
            drawRect(color = Color(0xFFF0F3EC))

            // Cuadrícula urbana / Manzanas residenciales y comerciales
            val gridSpacingDeg = 0.0032
            val minLatGrid = centerLat - 0.06
            val maxLatGrid = centerLat + 0.06
            val minLngGrid = centerLng - 0.06
            val maxLngGrid = centerLng + 0.06

            var currLng = minLngGrid
            while (currLng <= maxLngGrid) {
                val topP = geoToScreen(maxLatGrid, currLng)
                val botP = geoToScreen(minLatGrid, currLng)
                drawLine(
                    color = Color(0xFFE2E6DE),
                    start = topP,
                    end = botP,
                    strokeWidth = 2.2f
                )
                currLng += gridSpacingDeg
            }

            var currLat = minLatGrid
            while (currLat <= maxLatGrid) {
                val leftP = geoToScreen(currLat, minLngGrid)
                val rightP = geoToScreen(currLat, maxLngGrid)
                drawLine(
                    color = Color(0xFFE2E6DE),
                    start = leftP,
                    end = rightP,
                    strokeWidth = 2.2f
                )
                currLat += gridSpacingDeg
            }

            // Parques y Zonas Verdes Emblemáticas de Cúcuta
            // Parque Santander (Centro)
            val pSantander = geoToScreen(7.8885, -72.5025)
            drawCircle(color = Color(0xFFC8E6C9), radius = 35f, center = pSantander)

            // Parque Colón / La Victoria
            val pColon = geoToScreen(7.8965, -72.4970)
            drawCircle(color = Color(0xFFC8E6C9), radius = 32f, center = pColon)

            // Parque Simón Bolívar / Colsag
            val pBolivar = geoToScreen(7.8930, -72.4900)
            drawCircle(color = Color(0xFFC8E6C9), radius = 30f, center = pBolivar)

            // Río Pamplonita (recorre Cúcuta bordeando El Malecón)
            val riverPath = Path()
            val riverCoords = listOf(
                Pair(7.8650, -72.4820),
                Pair(7.8750, -72.4850),
                Pair(7.8850, -72.4870),
                Pair(7.8920, -72.4885),
                Pair(7.8990, -72.4890),
                Pair(7.9050, -72.4880),
                Pair(7.9150, -72.4840),
                Pair(7.9250, -72.4810)
            )
            riverCoords.forEachIndexed { i, c ->
                val p = geoToScreen(c.first, c.second)
                if (i == 0) riverPath.moveTo(p.x, p.y) else riverPath.lineTo(p.x, p.y)
            }
            // Ribera exterior
            drawPath(
                path = riverPath,
                color = Color(0xFF90CAF9).copy(alpha = 0.55f),
                style = Stroke(width = 38f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Cauce del río
            drawPath(
                path = riverPath,
                color = Color(0xFFBBDEFB),
                style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Avenidas Principales de Cúcuta
            // 1. Diagonal Santander
            val diagSantanderPath = Path()
            val diagCoords = listOf(
                Pair(7.8850, -72.5120),
                Pair(7.8890, -72.5060),
                Pair(7.8920, -72.5000),
                Pair(7.8950, -72.4920),
                Pair(7.8990, -72.4890)
            )
            diagCoords.forEachIndexed { i, c ->
                val p = geoToScreen(c.first, c.second)
                if (i == 0) diagSantanderPath.moveTo(p.x, p.y) else diagSantanderPath.lineTo(p.x, p.y)
            }
            drawPath(path = diagSantanderPath, color = Color.White, style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path = diagSantanderPath, color = Color(0xFFFFD54F), style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 2. Avenida Cero (Av. 0)
            val avCeroPath = Path()
            val avCeroCoords = listOf(
                Pair(7.8760, -72.4985),
                Pair(7.8850, -72.4985),
                Pair(7.8886, -72.4985),
                Pair(7.8920, -72.4985),
                Pair(7.8965, -72.4985),
                Pair(7.9050, -72.4985),
                Pair(7.9150, -72.4985)
            )
            avCeroCoords.forEachIndexed { i, c ->
                val p = geoToScreen(c.first, c.second)
                if (i == 0) avCeroPath.moveTo(p.x, p.y) else avCeroPath.lineTo(p.x, p.y)
            }
            drawPath(path = avCeroPath, color = Color.White, style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path = avCeroPath, color = Color(0xFFFFCA28), style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 3. Calle 10 (Eje Centro Parque Santander a Av. 0)
            val calle10Path = Path()
            val calle10Coords = listOf(
                Pair(7.8885, -72.5050),
                Pair(7.8885, -72.5025), // Parque Santander
                Pair(7.8885, -72.5002),
                Pair(7.8886, -72.4985)  // Av. Cero
            )
            calle10Coords.forEachIndexed { i, c ->
                val p = geoToScreen(c.first, c.second)
                if (i == 0) calle10Path.moveTo(p.x, p.y) else calle10Path.lineTo(p.x, p.y)
            }
            drawPath(path = calle10Path, color = Color.White, style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path = calle10Path, color = Color(0xFFFFE082), style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 4. Avenida Los Libertadores (El Malecón)
            val maleconPath = Path()
            val maleconCoords = listOf(
                Pair(7.8750, -72.4870),
                Pair(7.8850, -72.4890),
                Pair(7.8920, -72.4905),
                Pair(7.8990, -72.4890),
                Pair(7.9020, -72.4865),
                Pair(7.9050, -72.4810),
                Pair(7.9080, -72.4780)
            )
            maleconCoords.forEachIndexed { i, c ->
                val p = geoToScreen(c.first, c.second)
                if (i == 0) maleconPath.moveTo(p.x, p.y) else maleconPath.lineTo(p.x, p.y)
            }
            drawPath(path = maleconPath, color = Color.White, style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path = maleconPath, color = Color(0xFFFFE082), style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 5. Autopista Atalaya / Avenida Kennedy
            val atalayaPath = Path()
            val atalayaCoords = listOf(
                Pair(7.9120, -72.5350),
                Pair(7.9080, -72.5260),
                Pair(7.9050, -72.5220), // Redoma Claret
                Pair(7.9015, -72.5140),
                Pair(7.8980, -72.5080)  // Terminal
            )
            atalayaCoords.forEachIndexed { i, c ->
                val p = geoToScreen(c.first, c.second)
                if (i == 0) atalayaPath.moveTo(p.x, p.y) else atalayaPath.lineTo(p.x, p.y)
            }
            drawPath(path = atalayaPath, color = Color.White, style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path = atalayaPath, color = Color(0xFFFFD54F), style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 6. Avenida Gran Colombia (Campus UFPS a Diagonal Santander)
            val granColombiaPath = Path()
            val granColCoords = listOf(
                Pair(7.8950, -72.4840),
                Pair(7.8950, -72.4880), // UFPS
                Pair(7.8955, -72.4925),
                Pair(7.8930, -72.4990)  // Ventura Plaza
            )
            granColCoords.forEachIndexed { i, c ->
                val p = geoToScreen(c.first, c.second)
                if (i == 0) granColombiaPath.moveTo(p.x, p.y) else granColombiaPath.lineTo(p.x, p.y)
            }
            drawPath(path = granColombiaPath, color = Color.White, style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path = granColombiaPath, color = Color(0xFFFFE082), style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 7. Avenida Demetrio Mendoza (Prados del Este a San Mateo)
            val demetrioPath = Path()
            val demetrioCoords = listOf(
                Pair(7.8800, -72.4750), // Prados del Este
                Pair(7.8860, -72.4800),
                Pair(7.8900, -72.4820), // San Mateo
                Pair(7.8865, -72.4890),
                Pair(7.8850, -72.4920)
            )
            demetrioCoords.forEachIndexed { i, c ->
                val p = geoToScreen(c.first, c.second)
                if (i == 0) demetrioPath.moveTo(p.x, p.y) else demetrioPath.lineTo(p.x, p.y)
            }
            drawPath(path = demetrioPath, color = Color.White, style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path = demetrioPath, color = Color(0xFFFFD54F), style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Rotulación de Calles y Referencias de Cúcuta
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor("#546E7A")
                textSize = 21f
                isAntiAlias = true
                isFakeBoldText = true
            }

            drawContext.canvas.nativeCanvas.drawText("Río Pamplonita", geoToScreen(7.8990, -72.4872).x, geoToScreen(7.8990, -72.4872).y, textPaint.apply { color = android.graphics.Color.parseColor("#1E88E5") })
            drawContext.canvas.nativeCanvas.drawText("Av. Cero", geoToScreen(7.8940, -72.4990).x, geoToScreen(7.8940, -72.4990).y, textPaint.apply { color = android.graphics.Color.parseColor("#455A64") })
            drawContext.canvas.nativeCanvas.drawText("Diag. Santander", geoToScreen(7.8915, -72.5030).x, geoToScreen(7.8915, -72.5030).y, textPaint)
            drawContext.canvas.nativeCanvas.drawText("Calle 10", geoToScreen(7.8885, -72.5010).x, geoToScreen(7.8885, -72.5010).y - 8f, textPaint.apply { textSize = 17f })
            drawContext.canvas.nativeCanvas.drawText("El Malecón", geoToScreen(7.8985, -72.4910).x, geoToScreen(7.8985, -72.4910).y, textPaint)
            drawContext.canvas.nativeCanvas.drawText("Parque Santander (Centro)", pSantander.x - 40f, pSantander.y - 38f, textPaint.apply { color = android.graphics.Color.parseColor("#2E7D32") })
            drawContext.canvas.nativeCanvas.drawText("CC Ventura Plaza", geoToScreen(7.8920, -72.4985).x + 22f, geoToScreen(7.8920, -72.4985).y, textPaint.apply { color = android.graphics.Color.parseColor("#C2185B") })
            drawContext.canvas.nativeCanvas.drawText("Redoma de San Mateo", geoToScreen(7.9050, -72.4810).x, geoToScreen(7.9050, -72.4810).y - 25f, textPaint.apply { color = android.graphics.Color.parseColor("#E65100") })

            // ----------------------------------------------------
            // 2. TESELAS ONLINE (Si están disponibles y descargadas)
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
                val routePath = Path()
                polyline.forEachIndexed { index, pt ->
                    val screenPt = geoToScreen(pt.first, pt.second)
                    if (index == 0) {
                        routePath.moveTo(screenPt.x, screenPt.y)
                    } else {
                        routePath.lineTo(screenPt.x, screenPt.y)
                    }
                }

                // Halo exterior suave (Glow de tránsito)
                drawPath(
                    path = routePath,
                    color = route.color.copy(alpha = 0.22f),
                    style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Casing blanco de calzada (resalta el contorno sobre la calle)
                drawPath(
                    path = routePath,
                    color = Color.White.copy(alpha = 0.95f),
                    style = Stroke(width = 9.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Núcleo vibrante con el color de la ruta
                drawPath(
                    path = routePath,
                    color = route.color,
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Línea interior discontinua fina (indicador de dirección de tráfico)
                drawPath(
                    path = routePath,
                    color = Color.White.copy(alpha = 0.90f),
                    style = Stroke(
                        width = 1.8f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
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
                drawCircle(
                    color = if (index == 0) Color(0xFF4CAF50) else if (index == route.stops.lastIndex) Color(0xFFE53935) else route.color,
                    radius = 10.5f,
                    center = stopPt
                )

                drawContext.canvas.nativeCanvas.drawText(
                    "${index + 1}",
                    stopPt.x,
                    stopPt.y + 4.5f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 15f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                    }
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
                android.graphics.Paint().apply {
                    textSize = 24f
                    textAlign = android.graphics.Paint.Align.CENTER
                }
            )
        }

        // Columna flotante con controles del mapa
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Selector de estilo de mapa (Carto / Satelital / OSM)
            GlassCard(
                shape = CircleShape,
                onClick = {
                    currentStyle = when (currentStyle) {
                        RealTileStyle.ESRI_STREETS -> RealTileStyle.ESRI_SATELLITE
                        RealTileStyle.ESRI_SATELLITE -> RealTileStyle.OPEN_STREET_MAP
                        RealTileStyle.OPEN_STREET_MAP -> RealTileStyle.ESRI_STREETS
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
