package com.practica.rutapaya.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.practica.rutapaya.model.BusRoute

@Composable
fun InteractiveRouteMap(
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
