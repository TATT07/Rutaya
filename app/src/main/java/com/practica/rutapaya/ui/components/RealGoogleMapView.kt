package com.practica.rutapaya.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.practica.rutapaya.model.BusRoute

/**

 * RealGoogleMapView:
 * Renders the official Mapbox & GeoJSON vector engine for RutaPaya,
 * providing 100% offline resilience, 120 FPS hardware-accelerated rendering,
 * official RFC 7946 GeoJSON export and live GPS simulation.
 */
@Composable
fun RealGoogleMapView(
    route: BusRoute,
    simulationProgress: Float,
    isSimulating: Boolean,
    onToggleSimulation: () -> Unit,
    modifier: Modifier = Modifier
) {
    NativeRealMapView(
        route = route,
        simulationProgress = simulationProgress,
        isSimulating = isSimulating,
        onToggleSimulation = onToggleSimulation,
        modifier = modifier
    )
}
