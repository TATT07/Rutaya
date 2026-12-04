package com.practica.rutapaya.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.practica.rutapaya.model.BusRoute
import com.practica.rutapaya.ui.accessibility.AccessibilityBottomSheet
import com.practica.rutapaya.ui.accessibility.ColorAccessibilityMode
import com.practica.rutapaya.ui.accessibility.RutaPayaVoiceAssistant
import com.practica.rutapaya.ui.components.ClayIconButton
import com.practica.rutapaya.ui.components.GlassCard
import com.practica.rutapaya.ui.components.LiveStatusPulse
import com.practica.rutapaya.ui.components.NeonRouteBadge
import com.practica.rutapaya.ui.components.RealGoogleMapView
import com.practica.rutapaya.ui.theme.RutaPayaTheme
import com.practica.rutapaya.ui.viewmodel.RutaPayaViewModel

import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import com.practica.rutapaya.model.StopAlarm
import com.practica.rutapaya.ui.components.CommunityReportsSheet
import com.practica.rutapaya.ui.components.VoiceSearchDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: RutaPayaViewModel = viewModel()
) {
    val context = LocalContext.current
    val voiceAssistant = remember { RutaPayaVoiceAssistant(context) }
    DisposableEffect(Unit) {
        onDispose {
            voiceAssistant.shutdown()
        }
    }

    var showAccessibilitySheet by remember { mutableStateOf(false) }
    val accessibilitySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isVoiceAssistantActive by viewModel.isVoiceAssistantActive.collectAsState()
    val accessibilityColorMode by viewModel.accessibilityColorMode.collectAsState()
    val fontScaleMode by viewModel.fontScaleMode.collectAsState()
    val reduceMotion by viewModel.reduceMotion.collectAsState()

    var showVoiceSearchDialog by remember { mutableStateOf(false) }
    var showCommunityReportsSheet by remember { mutableStateOf(false) }
    val communityReportsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val communityReports by viewModel.communityReports.collectAsState()
    val activeStopAlarm by viewModel.activeStopAlarm.collectAsState()
    var triggeredAlarmToShow by remember { mutableStateOf<StopAlarm?>(null) }

    LaunchedEffect(Unit) {
        viewModel.alarmTriggered.collect { alarm ->
            triggeredAlarmToShow = alarm
            voiceAssistant.speakStopAlarm(alarm.stopName)
        }
    }

    val allRoutes by viewModel.allRoutes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedRoute by viewModel.selectedRoute.collectAsState()
    val favoriteRouteIds by viewModel.favoriteRouteIds.collectAsState()
    val streetOrigin by viewModel.streetOrigin.collectAsState()
    val streetDestination by viewModel.streetDestination.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val isSimulating by viewModel.isBusSimulationActive.collectAsState()

    val filteredRoutes = remember(searchQuery, selectedCategory, allRoutes) { viewModel.getFilteredRoutes() }
    val matchingFinderRoutes = remember(streetOrigin, streetDestination, allRoutes) { viewModel.getStreetFinderMatches() }
    val favoriteRoutes = remember(allRoutes, favoriteRouteIds) { allRoutes.filter { favoriteRouteIds.contains(it.id) } }

    var routeDetailToShow by remember { mutableStateOf<BusRoute?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Ensure first route is selected when opening Map tab
    LaunchedEffect(allRoutes, selectedRoute) {
        if (selectedRoute == null && allRoutes.isNotEmpty()) {
            viewModel.selectRoute(allRoutes.first())
        }
    }

    RutaPayaTheme(
        accessibilityMode = accessibilityColorMode,
        fontScaleMultiplier = fontScaleMode.scale
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    // Modern Frosted Glass Top Header
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(22.dp),
                    elevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Modern App Icon
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 3.dp,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsBus,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "RUTAPAYA",
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleMedium,
                                letterSpacing = 1.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Transporte Urbano • Cúcuta",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Live GPS Indicator (Verde esmeralda moderno)
                    LiveStatusPulse(
                        text = "EN VIVO",
                        color = Color(0xFF10B981)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Botón de Alertas en Vivo (Cúcuta)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
                        modifier = Modifier.clickable { showCommunityReportsSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Alertas viales de la comunidad",
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${communityReports.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD97706)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Botón de Accesibilidad (Voz y Modos Visuales)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isVoiceAssistantActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, if (isVoiceAssistantActive) MaterialTheme.colorScheme.primary else Color.Transparent),
                        modifier = Modifier.clickable { showAccessibilitySheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessibilityNew,
                                contentDescription = "Opciones de Accesibilidad y Dictado por Voz",
                                tint = if (isVoiceAssistantActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            if (isVoiceAssistantActive) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "VOZ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Banner Flotante de Despertador de Parada Activa
            if (activeStopAlarm != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.18f),
                    border = BorderStroke(1.2.dp, Color(0xFF10B981)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = Color(0xFF059669),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Despertador de Parada Activo",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF059669)
                                )
                                Text(
                                    text = "Te avisará al llegar a: ${activeStopAlarm?.stopName}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                viewModel.clearStopAlarm()
                                voiceAssistant.speak("Alarma de parada cancelada.")
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cancelar Alarma", tint = Color(0xFF059669))
                        }
                    }
                }
            }
        }
    },
        bottomBar = {
            // Modern Floating Dock Navigation Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    elevation = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ModernFloatingNavItem(
                            icon = Icons.Default.Explore,
                            label = "Explorar",
                            isSelected = activeTab == 0,
                            onClick = { viewModel.setActiveTab(0) }
                        )

                        ModernFloatingNavItem(
                            icon = Icons.Default.Map,
                            label = "Mapa",
                            isSelected = activeTab == 1,
                            onClick = { viewModel.setActiveTab(1) }
                        )

                        ModernFloatingNavItem(
                            icon = Icons.Default.Route,
                            label = "¿Qué bus?",
                            isSelected = activeTab == 2,
                            onClick = { viewModel.setActiveTab(2) }
                        )

                        ModernFloatingNavItem(
                            icon = Icons.Default.Bookmark,
                            label = "Favoritos",
                            isSelected = activeTab == 3,
                            onClick = { viewModel.setActiveTab(3) }
                        )

                        ModernFloatingNavItem(
                            icon = Icons.Default.AccessibilityNew,
                            label = "Guía",
                            isSelected = activeTab == 4,
                            onClick = { viewModel.setActiveTab(4) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> ExploreRoutesScreen(
                    routes = filteredRoutes,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    favoriteRouteIds = favoriteRouteIds,
                    onSearchQueryChange = viewModel::onSearchQueryChanged,
                    onCategorySelect = viewModel::onCategorySelected,
                    onRouteSelect = { route ->
                        routeDetailToShow = route
                        if (isVoiceAssistantActive) {
                            voiceAssistant.speakRouteDetails(route)
                        }
                    },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onViewInMap = { route ->
                        viewModel.selectRoute(route)
                        viewModel.setActiveTab(1)
                        if (isVoiceAssistantActive) {
                            voiceAssistant.speak("Mostrando mapa para la ruta ${route.number}")
                        }
                    },
                    onSpeakRoute = { route ->
                        voiceAssistant.speakRouteDetails(route)
                    },
                    onOpenVoiceSearch = { showVoiceSearchDialog = true }
                )

                1 -> Box(modifier = Modifier.fillMaxSize()) {
                    // Real Map in background (Motor Vectorial Mapbox & GeoJSON)
                    val currentMapRoute = selectedRoute ?: allRoutes.firstOrNull()
                    currentMapRoute?.let { route ->
                        RealGoogleMapView(
                            route = route,
                            simulationProgressFlow = viewModel.busSimulationProgress,
                            isSimulating = isSimulating,
                            onToggleSimulation = viewModel::toggleBusSimulation
                        )
                    }

                    // Floating Coordinated Top Controls (Carousel + Active Route Pill)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, start = 14.dp, end = 14.dp)
                            .align(Alignment.TopCenter),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 1. Horizontal Route Selector Carousel
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            elevation = 8.dp
                        ) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                items(allRoutes, key = { it.id }) { route ->
                                    val isSelected = (selectedRoute?.id == route.id)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSelected) route.color else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = BorderStroke(
                                            width = 1.4.dp,
                                            color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color.Transparent
                                        ),
                                        shadowElevation = if (isSelected) 6.dp else 0.dp,
                                        modifier = Modifier.clickable { viewModel.selectRoute(route) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color.White else route.color)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Ruta ${route.number}",
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Active Route Status Capsule
                        selectedRoute?.let { currentRoute ->
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                elevation = 6.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NeonRouteBadge(
                                        number = currentRoute.number,
                                        routeColor = currentRoute.color
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = currentRoute.name,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            LiveStatusPulse(
                                                text = if (isSimulating) "GPS En Vivo" else "Pausado",
                                                color = if (isSimulating) Color(0xFF10B981) else Color(0xFFF59E0B)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            val nextStopName = currentRoute.stops.getOrNull(1)?.name ?: currentRoute.stops.first().name
                                            Text(
                                                text = "Próxima: $nextStopName",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    ClayIconButton(
                                        onClick = viewModel::toggleBusSimulation,
                                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                        accentColor = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSimulating) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Simular",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> RouteFinderScreen(
                    streetOrigin = streetOrigin,
                    streetDestination = streetDestination,
                    matchingRoutes = matchingFinderRoutes,
                    favoriteRouteIds = favoriteRouteIds,
                    onOriginChange = viewModel::setStreetOrigin,
                    onDestinationChange = viewModel::setStreetDestination,
                    onSwap = {
                        val temp = streetOrigin
                        viewModel.setStreetOrigin(streetDestination)
                        viewModel.setStreetDestination(temp)
                    },
                    onRouteSelect = { route -> routeDetailToShow = route },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onViewInMap = { route ->
                        viewModel.selectRoute(route)
                        viewModel.setActiveTab(1)
                    }
                )

                3 -> FavoritesScreen(
                    favoriteRoutes = favoriteRoutes,
                    favoriteRouteIds = favoriteRouteIds,
                    onRouteSelect = { route -> routeDetailToShow = route },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onViewInMap = { route ->
                        viewModel.selectRoute(route)
                        viewModel.setActiveTab(1)
                    },
                    onExploreClick = {
                        viewModel.setActiveTab(0)
                    }
                )

                4 -> AccessibilityGuideScreen(
                    voiceAssistant = voiceAssistant,
                    onOpenAccessibilitySettings = { showAccessibilitySheet = true }
                )
            }
        }
    }

    // Route Detail Bottom Sheet
    routeDetailToShow?.let { route ->
        RouteDetailBottomSheet(
            route = route,
            isFavorite = favoriteRouteIds.contains(route.id),
            sheetState = sheetState,
            activeAlarmStopId = activeStopAlarm?.stopId,
            onSetAlarm = { stop ->
                val newAlarm = StopAlarm(
                    routeId = route.id,
                    routeNumber = route.number,
                    stopId = stop.id,
                    stopName = stop.name,
                    targetLatitude = stop.latitude,
                    targetLongitude = stop.longitude
                )
                viewModel.setStopAlarm(newAlarm)
                voiceAssistant.speak("Alarma de bajada activada para la parada ${stop.name}. Te avisaré antes de llegar.")
            },
            onDismiss = { routeDetailToShow = null },
            onToggleFavorite = viewModel::toggleFavorite,
            onOpenInMap = { routeToMap ->
                viewModel.selectRoute(routeToMap)
                viewModel.setActiveTab(1)
                routeDetailToShow = null
            }
        )
    }

    // Modal de Opciones de Accesibilidad y Voz
    if (showAccessibilitySheet) {
        AccessibilityBottomSheet(
            sheetState = accessibilitySheetState,
            isVoiceAssistantActive = isVoiceAssistantActive,
            currentColorMode = accessibilityColorMode,
            currentFontScale = fontScaleMode,
            reduceMotion = reduceMotion,
            onToggleVoiceAssistant = {
                viewModel.toggleVoiceAssistant()
                if (!isVoiceAssistantActive) {
                    voiceAssistant.speak("Asistente de voz activado. A partir de ahora leeré las rutas y paradas por ti.")
                } else {
                    voiceAssistant.speak("Asistente de voz desactivado.")
                }
            },
            onSelectColorMode = { mode ->
                viewModel.setAccessibilityColorMode(mode)
                voiceAssistant.speak("Modo de visualización cambiado a: ${mode.displayName}")
            },
            onSelectFontScale = { scaleMode ->
                viewModel.setFontScaleMode(scaleMode)
                voiceAssistant.speak("Tamaño de texto cambiado a: ${scaleMode.displayName}")
            },
            onToggleReduceMotion = {
                viewModel.toggleReduceMotion()
                if (!reduceMotion && isSimulating) {
                    viewModel.toggleBusSimulation()
                }
            },
            onTestVoice = {
                voiceAssistant.speak("Hola. Soy el asistente accesible de RutaPaya. Te ayudaré a saber qué ruta tomar, por qué calles vas, tus próximas paradas y cuánto tiempo falta para llegar a tu destino.")
            },
            onDismiss = { showAccessibilitySheet = false }
        )
    }

    // Modal de Búsqueda por Voz Inteligente
    if (showVoiceSearchDialog) {
        VoiceSearchDialog(
            onDismiss = { showVoiceSearchDialog = false },
            onSearchSelected = { selectedTerm ->
                viewModel.onSearchQueryChanged(selectedTerm)
                val matches = viewModel.getFilteredRoutes()
                val names = matches.take(3).joinToString(", ") { it.number }
                voiceAssistant.speakVoiceSearch(selectedTerm, matches.size, names)
            }
        )
    }

    // Modal de Alertas y Reportes en Vivo de la Comunidad (Cúcuta)
    if (showCommunityReportsSheet) {
        CommunityReportsSheet(
            sheetState = communityReportsSheetState,
            reports = communityReports,
            onAddReport = { rNum, type, loc, desc ->
                viewModel.addCommunityReport(rNum, type, loc, desc)
                voiceAssistant.speak("Reporte vial en $loc publicado para los pasajeros de Cúcuta.")
            },
            onUpvote = { reportId ->
                viewModel.upvoteReport(reportId)
            },
            onDismiss = { showCommunityReportsSheet = false }
        )
    }

    // Dialog Emergente de Alarma de Llegada a la Parada
    triggeredAlarmToShow?.let { alarm ->
        AlertDialog(
            onDismissRequest = { triggeredAlarmToShow = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(38.dp)
                )
            },
            title = {
                Text(
                    text = "¡Llegando a tu Parada!",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Atención: La buseta se aproxima a la parada: ${alarm.stopName}. Timbra con tiempo para descender.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        triggeredAlarmToShow = null
                        viewModel.clearStopAlarm()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Entendido, voy a bajar", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
    }
}

@Composable
fun ModernFloatingNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1.0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "nav_scale"
    )

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "nav_container"
    )

    val isHighContrast = (MaterialTheme.colorScheme.surface == Color(0xFF000000))

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = if (isHighContrast && isSelected) BorderStroke(1.5.dp, Color(0xFFFFEA00)) else null,
        modifier = Modifier
            .scale(scale)
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            if (isSelected) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
