package com.grama.yatri.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.grama.yatri.domain.GramaYatriRepository
import com.grama.yatri.data.*

/**
 * ViewModel for Route View
 * Manages UI state and user interactions
 */
class RouteViewModel(private val repository: GramaYatriRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow<RouteUIState>(RouteUIState())
    val uiState: StateFlow<RouteUIState> = _uiState.asStateFlow()
    
    // Track optimistic ETAs separately so they don't get overwritten by repository
    private val _optimisticETAs = MutableStateFlow<Map<String, Long>>(emptyMap())
    val optimisticETAs: StateFlow<Map<String, Long>> = _optimisticETAs.asStateFlow()
    
    private val _submitPingLoading = MutableStateFlow(false)
    val submitPingLoading: StateFlow<Boolean> = _submitPingLoading.asStateFlow()
    
    private val _submitPingError = MutableStateFlow<String?>(null)
    val submitPingError: StateFlow<String?> = _submitPingError.asStateFlow()
    
    private var currentRouteId: String = ""
    
    /**
     * Load route with real-time updates
     */
    fun loadRoute(routeId: String) {
        currentRouteId = routeId
        
        // Check if this is a predefined route
        val predefinedRoute = PREDEFINED_ROUTES.find { it.id == routeId }
        if (predefinedRoute != null) {
            // For predefined routes, set the route directly in UI state
            _uiState.value = RouteUIState(
                route = predefinedRoute,
                etaState = null,
                lastPing = null,
                isLoading = false,
                lastSyncTime = System.currentTimeMillis()
            )
            return
        }
        
        // For non-predefined routes, use repository as before
        viewModelScope.launch {
            repository.getRouteWithETAs(routeId).collect { state ->
                _uiState.value = state
            }
        }
    }
    
    /**
     * Submit bus ping + OPTIMISTIC UI UPDATE
     * 1. Save ping locally (fast)
     * 2. Immediately update UI with estimated ETA (optimistic)
     * 3. Show success message
     */
    fun submitBusPing(
        reporterId: String,
        reporterName: String,
        stopId: String,
        direction: String,
        reportedType: String
    ) {
        viewModelScope.launch {
            _submitPingLoading.value = true
            _submitPingError.value = null
            
            try {
                // Submit ping (saves to local DB)
                repository.submitPing(
                    routeId = currentRouteId,
                    reporterId = reporterId,
                    reporterName = reporterName,
                    stopId = stopId,
                    direction = direction,
                    reportedType = reportedType
                ).onSuccess {
                    // OPTIMISTIC UPDATE: Immediately update UI with new ETA
                    updateStopETAOptimistic(reporterId, reporterName, stopId)
                    
                    _submitPingError.value = "Ping submitted! ✓"
                    // Clear message after 3 seconds
                    kotlinx.coroutines.delay(3000)
                    _submitPingError.value = null
                }.onFailure {
                    _submitPingError.value = "Ping saved locally, will sync soon"
                }
            } catch (e: Exception) {
                _submitPingError.value = "Error: ${e.message}"
            } finally {
                _submitPingLoading.value = false
            }
        }
    }
    
    /**
     * Optimistic ETA update: 
     * Store in separate map so repository Flow doesn't overwrite it
     */
    private fun updateStopETAOptimistic(
        reporterId: String,
        reporterName: String,
        stopId: String
    ) {
        val currentState = _uiState.value
        val route = currentState.route ?: getDemoRoute()
        val stop = route.stops.find { it.id == stopId } ?: return
        
        // Calculate estimated ETA: now + stop's average travel time
        val estimatedETA = System.currentTimeMillis() + stop.avgTravelToNextMillis
        
        // Store in optimistic map (separate from repository state)
        val updatedOptimistic = _optimisticETAs.value.toMutableMap()
        updatedOptimistic[stopId] = estimatedETA
        _optimisticETAs.value = updatedOptimistic
        
        // Also update lastPing so header shows who reported
        _uiState.value = currentState.copy(
            lastPing = Ping(
                id = "ping-${System.currentTimeMillis()}",
                reporterId = reporterId,
                reporterName = reporterName,
                stopId = stopId,
                direction = "up",
                reportedType = "reported",
                timestamp = System.currentTimeMillis()
            )
        )
    }
    
    /**
     * Demo route fallback (same as in RouteScreen)
     */
    private fun getDemoRoute(): Route {
        return PREDEFINED_ROUTES.first()
    }
    
    /**
     * Sync pending pings when connectivity is restored
     */
    fun syncPendingData() {
        viewModelScope.launch {
            repository.syncPendingPings(currentRouteId).onSuccess { count ->
                if (count > 0) {
                    _submitPingError.value = "Synced $count pending pings ✓"
                }
            }
        }
    }
}

/**
 * Factory for RouteViewModel
 */
class RouteViewModelFactory(private val repository: GramaYatriRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RouteViewModel(repository) as T
    }
}
