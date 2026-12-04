package com.practica.rutapaya.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practica.rutapaya.data.SampleData
import com.practica.rutapaya.model.BusRoute
import com.practica.rutapaya.model.RouteCategory
import com.practica.rutapaya.ui.accessibility.ColorAccessibilityMode
import com.practica.rutapaya.ui.accessibility.FontScaleMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RutaPayaViewModel : ViewModel() {

    private val _allRoutes = MutableStateFlow(SampleData.routes)
    val allRoutes: StateFlow<List<BusRoute>> = _allRoutes.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(RouteCategory.TODAS)
    val selectedCategory: StateFlow<RouteCategory> = _selectedCategory.asStateFlow()

    private val _selectedRoute = MutableStateFlow<BusRoute?>(SampleData.routes.firstOrNull())
    val selectedRoute: StateFlow<BusRoute?> = _selectedRoute.asStateFlow()

    private val _favoriteRouteIds = MutableStateFlow(setOf("R101", "R200U"))
    val favoriteRouteIds: StateFlow<Set<String>> = _favoriteRouteIds.asStateFlow()

    private val _streetOrigin = MutableStateFlow("")
    val streetOrigin: StateFlow<String> = _streetOrigin.asStateFlow()

    private val _streetDestination = MutableStateFlow("")
    val streetDestination: StateFlow<String> = _streetDestination.asStateFlow()

    private val _activeTab = MutableStateFlow(0)
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    private val _isBusSimulationActive = MutableStateFlow(true)
    val isBusSimulationActive: StateFlow<Boolean> = _isBusSimulationActive.asStateFlow()

    private val _busSimulationProgress = MutableStateFlow(0.0f)
    val busSimulationProgress: StateFlow<Float> = _busSimulationProgress.asStateFlow()

    private val _accessibilityColorMode = MutableStateFlow(ColorAccessibilityMode.STANDARD)
    val accessibilityColorMode: StateFlow<ColorAccessibilityMode> = _accessibilityColorMode.asStateFlow()

    private val _isVoiceAssistantActive = MutableStateFlow(false)
    val isVoiceAssistantActive: StateFlow<Boolean> = _isVoiceAssistantActive.asStateFlow()

    private val _fontScaleMode = MutableStateFlow(FontScaleMode.NORMAL)
    val fontScaleMode: StateFlow<FontScaleMode> = _fontScaleMode.asStateFlow()

    private val _reduceMotion = MutableStateFlow(false)
    val reduceMotion: StateFlow<Boolean> = _reduceMotion.asStateFlow()

    private val _communityReports = MutableStateFlow(SampleData.initialCommunityReports)
    val communityReports: StateFlow<List<com.practica.rutapaya.model.TransitReport>> = _communityReports.asStateFlow()

    private val _activeStopAlarm = MutableStateFlow<com.practica.rutapaya.model.StopAlarm?>(null)
    val activeStopAlarm: StateFlow<com.practica.rutapaya.model.StopAlarm?> = _activeStopAlarm.asStateFlow()

    private val _alarmTriggered = kotlinx.coroutines.flow.MutableSharedFlow<com.practica.rutapaya.model.StopAlarm>(extraBufferCapacity = 1)
    val alarmTriggered: kotlinx.coroutines.flow.SharedFlow<com.practica.rutapaya.model.StopAlarm> = _alarmTriggered

    private var hasAlarmFiredForCurrentCycle = false

    init {
        startBusSimulationLoop()
    }

    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onCategorySelected(category: RouteCategory) {
        _selectedCategory.value = category
    }

    fun selectRoute(route: BusRoute) {
        _selectedRoute.value = route
        _busSimulationProgress.value = 0.0f
        hasAlarmFiredForCurrentCycle = false
    }

    fun setStopAlarm(alarm: com.practica.rutapaya.model.StopAlarm?) {
        _activeStopAlarm.value = alarm
        hasAlarmFiredForCurrentCycle = false
    }

    fun clearStopAlarm() {
        _activeStopAlarm.value = null
        hasAlarmFiredForCurrentCycle = false
    }

    fun addCommunityReport(routeNumber: String, type: com.practica.rutapaya.model.ReportType, location: String, description: String) {
        val newReport = com.practica.rutapaya.model.TransitReport(
            id = "REP_${System.currentTimeMillis()}",
            routeNumber = routeNumber,
            type = type,
            location = location,
            description = description,
            timeAgo = "Ahora",
            votes = 1
        )
        _communityReports.value = listOf(newReport) + _communityReports.value
    }

    fun upvoteReport(reportId: String) {
        _communityReports.value = _communityReports.value.map {
            if (it.id == reportId) it.copy(votes = it.votes + 1) else it
        }
    }

    fun toggleFavorite(routeId: String) {
        val current = _favoriteRouteIds.value.toMutableSet()
        if (current.contains(routeId)) {
            current.remove(routeId)
        } else {
            current.add(routeId)
        }
        _favoriteRouteIds.value = current
    }

    fun setStreetOrigin(origin: String) {
        _streetOrigin.value = origin
    }

    fun setStreetDestination(dest: String) {
        _streetDestination.value = dest
    }

    fun setActiveTab(index: Int) {
        _activeTab.value = index
    }

    fun toggleBusSimulation() {
        _isBusSimulationActive.value = !_isBusSimulationActive.value
    }

    fun setAccessibilityColorMode(mode: ColorAccessibilityMode) {
        _accessibilityColorMode.value = mode
    }

    fun toggleVoiceAssistant() {
        _isVoiceAssistantActive.value = !_isVoiceAssistantActive.value
    }

    fun setFontScaleMode(mode: FontScaleMode) {
        _fontScaleMode.value = mode
    }

    fun toggleReduceMotion() {
        _reduceMotion.value = !_reduceMotion.value
    }

    private fun startBusSimulationLoop() {
        viewModelScope.launch {
            while (true) {
                if (_isBusSimulationActive.value) {
                    val nextProgress = _busSimulationProgress.value + 0.012f
                    val reset = nextProgress > 1.0f
                    _busSimulationProgress.value = if (reset) 0.0f else nextProgress
                    if (reset) {
                        hasAlarmFiredForCurrentCycle = false
                    }

                    // Check stop alarm trigger when approaching stop (approx progress ~ 0.55 - 0.7)
                    val alarm = _activeStopAlarm.value
                    if (alarm != null && !hasAlarmFiredForCurrentCycle && _busSimulationProgress.value in 0.50f..0.75f) {
                        hasAlarmFiredForCurrentCycle = true
                        _alarmTriggered.tryEmit(alarm)
                    }
                }
                delay(120)
            }
        }
    }

    fun getFilteredRoutes(): List<BusRoute> {
        val query = _searchQuery.value.trim().lowercase()
        val category = _selectedCategory.value

        return _allRoutes.value.filter { route ->
            val matchesCategory = (category == RouteCategory.TODAS || route.category == category)
            val matchesQuery = query.isEmpty() ||
                    route.number.lowercase().contains(query) ||
                    route.name.lowercase().contains(query) ||
                    route.streetsUsed.any { it.lowercase().contains(query) } ||
                    route.stops.any { it.name.lowercase().contains(query) || it.streetName.lowercase().contains(query) } ||
                    route.keyLandmarks.any { it.lowercase().contains(query) }

            matchesCategory && matchesQuery
        }
    }

    fun getStreetFinderMatches(): List<BusRoute> {
        val o = _streetOrigin.value.trim().lowercase()
        val d = _streetDestination.value.trim().lowercase()

        if (o.isEmpty() && d.isEmpty()) return emptyList()

        return _allRoutes.value.filter { route ->
            val matchesOrigin = o.isEmpty() || route.streetsUsed.any { it.lowercase().contains(o) } ||
                    route.stops.any { it.streetName.lowercase().contains(o) || it.name.lowercase().contains(o) }
            val matchesDest = d.isEmpty() || route.streetsUsed.any { it.lowercase().contains(d) } ||
                    route.stops.any { it.streetName.lowercase().contains(d) || it.name.lowercase().contains(d) }

            matchesOrigin && matchesDest
        }
    }
}
