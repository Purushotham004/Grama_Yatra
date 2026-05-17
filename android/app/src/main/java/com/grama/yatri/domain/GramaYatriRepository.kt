package com.grama.yatri.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*
import com.grama.yatri.data.*
import com.grama.yatri.network.FirebaseRepository

/**
 * Repository pattern - bridges Firebase and local database
 * Implements offline-first, sync-when-possible strategy
 */
class GramaYatriRepository(
    private val firebaseRepository: FirebaseRepository,
    private val database: GramaYatriDatabase
) {
    private val routeDao = database.routeDao()
    private val stopDao = database.stopDao()
    private val pingDao = database.pingDao()
    private val etaDao = database.etaDao()
    
    /**
     * Get complete route view with local + remote data
     * Strategy: Use local cache first, sync in background
     */
    fun getRouteWithETAs(routeId: String): Flow<RouteUIState> {
        val local = combine(
            routeDao.getRoute(routeId),
            stopDao.getStopsForRoute(routeId),
            etaDao.getETAsForRoute(routeId)
        ) { localRoute, localStops, localEtas ->
            Triple(localRoute, localStops, localEtas)
        }
        
        val remote = combine(
            firebaseRepository.streamRoute(routeId),
            firebaseRepository.streamETAUpdates(routeId),
            firebaseRepository.streamLatestPings(routeId)
        ) { remoteRoute, remoteETAs, pings ->
            Triple(remoteRoute, remoteETAs, pings)
        }
        
        return combine(local, remote) { localData, remoteData ->
            val (localRoute, localStops, localEtas) = localData
            val (remoteRoute, remoteETAs, pings) = remoteData
            
            RouteUIState(
                route = remoteRoute ?: localRoute?.let { buildRoute(it, localStops) },
                etaState = remoteETAs ?: buildETAState(localEtas),
                lastPing = pings.firstOrNull(),
                isLoading = remoteRoute == null,
                lastSyncTime = localRoute?.lastSyncTime ?: 0L
            )
        }
    }
    
    /**
     * Submit ping (FAST - saves locally only)
     * Returns immediately after local save (~1ms)
     * Firebase sync happens async via background job or periodic sync
     */
    suspend fun submitPing(
        routeId: String,
        reporterId: String,
        reporterName: String,
        stopId: String,
        direction: String,
        reportedType: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // Save locally ONLY - super fast return
            pingDao.insertPing(
                PingEntity(
                    id = UUID.randomUUID().toString(),
                    reporterId = reporterId,
                    reporterName = reporterName,
                    stopId = stopId,
                    direction = direction,
                    reportedType = reportedType,
                    timestamp = System.currentTimeMillis(),
                    synced = false,
                    routeId = routeId
                )
            )
            // Return success immediately - Firebase will sync in background
        }
    }
    
    /**
     * Sync unsynced pings to Firebase
     * Call periodically or when connectivity is detected
     */
    suspend fun syncPendingPings(routeId: String): Result<Int> = runCatching {
        val unsyncedPings = pingDao.getUnsyncedPings(routeId)
        var syncedCount = 0
        
        for (ping in unsyncedPings) {
            try {
                firebaseRepository.submitPing(
                    routeId,
                    ping.reporterId,
                    ping.reporterName,
                    ping.stopId,
                    ping.direction,
                    ping.reportedType
                ).onSuccess {
                    pingDao.markPingSynced(ping.id)
                    syncedCount++
                }
            } catch (e: Exception) {
                // Continue with next ping
            }
        }
        
        syncedCount
    }
    
    /**
     * Cleanup old data (keep only last 7 days)
     */
    suspend fun cleanupOldData(routeId: String): Result<Unit> = runCatching {
        val sevenDaysMs = 7 * 24 * 60 * 60 * 1000L
        
        // Cleanup local
        pingDao.deleteOldPings(System.currentTimeMillis() - sevenDaysMs)
        
        // Cleanup remote
        firebaseRepository.cleanupOldPings(routeId, sevenDaysMs)
    }
    
    // ============ Helper Functions ============
    
    private suspend fun syncRouteData(route: Route, routeId: String) {
        // Update local route
        routeDao.updateRoute(
            RouteEntity(
                id = routeId,
                name = route.name,
                lastSyncTime = System.currentTimeMillis()
            )
        )
        
        // Update stops
        stopDao.deleteStopsForRoute(routeId)
        stopDao.insertStops(
            route.stops.map {
                StopEntity(
                    id = it.id,
                    name = it.name,
                    sequence = it.sequence,
                    avgTravelToNextMillis = it.avgTravelToNextMillis,
                    routeId = routeId
                )
            }
        )
    }
    
    private fun buildRoute(routeEntity: RouteEntity, stops: List<StopEntity>): Route {
        return Route(
            id = routeEntity.id,
            name = routeEntity.name,
            stops = stops.map {
                Stop(
                    id = it.id,
                    name = it.name,
                    sequence = it.sequence,
                    avgTravelToNextMillis = it.avgTravelToNextMillis
                )
            }
        )
    }
    
    private fun buildETAState(etas: List<ETAEntity>): ETAState {
        return ETAState(
            routeId = etas.firstOrNull()?.routeId ?: "",
            byStop = etas.associate { it.stopId to it.eta },
            computedAt = etas.maxOfOrNull { it.computedAt } ?: 0L,
            computedBy = etas.firstOrNull()?.computedBy ?: "",
            dataVersion = etas.maxOfOrNull { it.dataVersion } ?: 1
        )
    }
}
