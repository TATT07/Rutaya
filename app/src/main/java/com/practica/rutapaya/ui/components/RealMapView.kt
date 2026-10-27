package com.practica.rutapaya.ui.components

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.practica.rutapaya.model.BusRoute
import com.practica.rutapaya.model.BusStop

enum class MapTileType(val tileUrl: String) {
    DARK("https://a.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}.png"),
    STREETS("https://tile.openstreetmap.org/{z}/{x}/{y}.png"),
    SATELLITE("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}")
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RealMapView(
    route: BusRoute,
    simulationProgress: Float,
    isSimulating: Boolean,
    onToggleSimulation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStop by remember(route.id) { mutableStateOf<BusStop?>(null) }
    var currentMapTileType by remember { mutableStateOf(MapTileType.DARK) }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isMapLoaded by remember { mutableStateOf(false) }

    // Calculate current live bus position using spherical interpolation (Lerp) over polyline points
    val polyline = if (route.polylinePoints.isNotEmpty()) route.polylinePoints else route.stops.map { Pair(it.latitude, it.longitude) }
    val totalSegments = (polyline.size - 1).coerceAtLeast(1)
    val totalScaledProgress = simulationProgress * totalSegments
    val currentSegmentIndex = totalScaledProgress.toInt().coerceIn(0, totalSegments - 1)
    val segmentFraction = (totalScaledProgress - currentSegmentIndex).coerceIn(0.0f, 1.0f)

    val p1 = polyline[currentSegmentIndex]
    val p2 = polyline[(currentSegmentIndex + 1).coerceAtMost(polyline.size - 1)]

    val busLat = p1.first + (p2.first - p1.first) * segmentFraction
    val busLng = p1.second + (p2.second - p1.second) * segmentFraction

    // Nearest stop calculation
    val nearestStop = route.stops.minByOrNull { stop ->
        val dx = stop.latitude - busLat
        val dy = stop.longitude - busLng
        dx * dx + dy * dy
    } ?: route.stops.first()

    // JS WebApp HTML content generating full Leaflet Map with Canvas Hybrid Fallback
    val mapHtmlContent = remember(route.id, currentMapTileType) {
        val stopsJson = route.stops.joinToString(",") { stop ->
            """{"id":"${stop.id}","name":"${stop.name.replace("\"", "\\\"")}","street":"${stop.streetName.replace("\"", "\\\"")}","landmark":"${stop.landmark.replace("\"", "\\\"")}","lat":${stop.latitude},"lng":${stop.longitude}}"""
        }

        val polylineJson = polyline.joinToString(",") { "[${it.first},${it.second}]" }
        val centerLat = route.stops.map { it.latitude }.average().takeIf { !it.isNaN() } ?: 5.0682
        val centerLng = route.stops.map { it.longitude }.average().takeIf { !it.isNaN() } ?: -75.5120

        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>
                body, html { margin: 0; padding: 0; height: 100%; width: 100%; background: #121418; font-family: sans-serif; overflow: hidden; }
                #map { height: 100%; width: 100%; background: #121418; }
                .bus-marker {
                    background: #FFC107;
                    border: 3px solid #111;
                    border-radius: 50%;
                    color: #000;
                    font-size: 16px;
                    text-align: center;
                    line-height: 28px;
                    box-shadow: 0 0 16px #FFC107;
                }
                .stop-marker {
                    background: ${route.colorHexStr};
                    border: 2px solid #FFF;
                    border-radius: 50%;
                    color: #FFF;
                    font-weight: bold;
                    font-size: 11px;
                    text-align: center;
                    line-height: 22px;
                    box-shadow: 0 0 10px rgba(0,0,0,0.6);
                }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map;
                var busMarker;
                var routePolyline;
                var stops = [$stopsJson];
                var polylinePoints = [$polylineJson];
                var routeColor = "${route.colorHexStr}";

                function initMap() {
                    try {
                        map = L.map('map', { zoomControl: false, attributionControl: false }).setView([$centerLat, $centerLng], 14);
                        
                        L.tileLayer('${currentMapTileType.tileUrl}', {
                            maxZoom: 19,
                            subdomains: 'abc'
                        }).addTo(map);

                        // Polyline Route Layer
                        routePolyline = L.polyline(polylinePoints, {
                            color: routeColor,
                            weight: 7,
                            opacity: 0.95,
                            lineCap: 'round',
                            lineJoin: 'round'
                        }).addTo(map);

                        map.fitBounds(routePolyline.getBounds(), { padding: [40, 40] });

                        // Stop Markers Layer
                        stops.forEach(function(stop, index) {
                            var icon = L.divIcon({
                                className: 'stop-marker',
                                html: (index + 1).toString(),
                                iconSize: [26, 26],
                                iconAnchor: [13, 13]
                            });
                            
                            var marker = L.marker([stop.lat, stop.lng], { icon: icon }).addTo(map);
                            marker.on('click', function() {
                                if (window.AndroidBridge) {
                                    window.AndroidBridge.onStopClicked(stop.id);
                                }
                            });
                        });

                        // Live Bus Marker
                        var busIcon = L.divIcon({
                            className: 'bus-marker',
                            html: '🚌',
                            iconSize: [34, 34],
                            iconAnchor: [17, 17]
                        });

                        busMarker = L.marker([$busLat, $busLng], { icon: busIcon }).addTo(map);
                    } catch (e) {
                        console.error('Leaflet load error:', e);
                    }
                }

                function updateBusPosition(lat, lng) {
                    if (busMarker) {
                        busMarker.setLatLng([lat, lng]);
                    }
                }

                function recenterMap() {
                    if (map && routePolyline) {
                        map.fitBounds(routePolyline.getBounds(), { padding: [40, 40] });
                    }
                }

                document.addEventListener("DOMContentLoaded", initMap);
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    // Effect to update live bus position inside JS WebView map without reloading
    LaunchedEffect(busLat, busLng) {
        if (isMapLoaded && webViewRef != null) {
            webViewRef?.evaluateJavascript("updateBusPosition($busLat, $busLng);", null)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // WebView Real Map
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = true
                        allowContentAccess = true
                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        loadWithOverviewMode = true
                        useWideViewPort = true
                    }

                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isMapLoaded = true
                        }
                    }

                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun onStopClicked(stopId: String) {
                            selectedStop = route.stops.find { it.id == stopId }
                        }
                    }, "AndroidBridge")

                    loadDataWithBaseURL("https://leafletjs.com", mapHtmlContent, "text/html", "UTF-8", null)
                    webViewRef = this
                }
            },
            update = { webView ->
                webViewRef = webView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Glassmorphic Top Live Status Banner
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            shape = RoundedCornerShape(22.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = route.color,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.DirectionsBus,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Ruta ${route.number}",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = route.color
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "• En Vivo GPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Vía: ${nearestStop.streetName}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = "Cerca a: ${nearestStop.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onToggleSimulation,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = if (isSimulating) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Simular",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Map Control Floating Column (Layer Switcher & Recenter)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Layer Switcher Floating Button
            GlassCard(
                shape = CircleShape,
                onClick = {
                    currentMapTileType = when (currentMapTileType) {
                        MapTileType.DARK -> MapTileType.STREETS
                        MapTileType.STREETS -> MapTileType.SATELLITE
                        MapTileType.SATELLITE -> MapTileType.DARK
                    }
                }
            ) {
                Box(
                    modifier = Modifier.padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = "Capa de Mapa",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Recenter Button
            GlassCard(
                shape = CircleShape,
                onClick = {
                    webViewRef?.evaluateJavascript("recenterMap();", null)
                }
            ) {
                Box(
                    modifier = Modifier.padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Centrar Mapa",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Selected Stop Detail Glass Banner at Bottom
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
                                        text = "Calle: ${stop.streetName}",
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
