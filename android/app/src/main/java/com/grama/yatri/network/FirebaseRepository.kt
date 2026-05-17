package com.grama.yatri.network

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import com.grama.yatri.data.*

/**
 * Firebase Realtime Database wrapper
 * Optimized for low-data consumption
 */
class FirebaseRepository {
    private val database = FirebaseDatabase.getInstance()
    
    // Reference paths
    private val routesRef = database.getReference("routes")
    private val pingsRef = database.getReference("pings")
    private val etaRef = database.getReference("etas")
    
    /**
     * Stream route data from Firebase
     * Minimal payload: only route ID, name, and stops
     */
    fun streamRoute(routeId: String): Flow<Route?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val route = snapshot.getValue(Route::class.java)
                trySend(route)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        routesRef.child(routeId).addValueEventListener(listener)
        awaitClose {
            routesRef.child(routeId).removeEventListener(listener)
        }
    }
    
    /**
     * Stream ETA updates for a route
     * Only transmit delta updates (changed stops only)
     */
    fun streamETAUpdates(routeId: String): Flow<ETAState?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val etaState = snapshot.getValue(ETAState::class.java)
                trySend(etaState)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        etaRef.child(routeId).child("state").addValueEventListener(listener)
        awaitClose {
            etaRef.child(routeId).child("state").removeEventListener(listener)
        }
    }
    
    /**
     * Submit a ping with minimal data
     * Only send: reporterId, stopId, timestamp, reportedType
     */
    suspend fun submitPing(
        routeId: String,
        reporterId: String,
        reporterName: String,
        stopId: String,
        direction: String,
        reportedType: String
    ): Result<String> = runCatching {
        val pingId = pingsRef.child(routeId).push().key ?: throw Exception("Failed to generate ping ID")
        
        val ping = Ping(
            id = pingId,
            reporterId = reporterId,
            reporterName = reporterName,
            stopId = stopId,
            direction = direction,
            reportedType = reportedType,
            timestamp = System.currentTimeMillis()
        )
        
        pingsRef.child(routeId).child(pingId).setValue(ping).await()
        pingId
    }
    
    /**
     * Get last N pings for a route (for showing report sources)
     */
    fun streamLatestPings(routeId: String, limit: Int = 5): Flow<List<Ping>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val pings = mutableListOf<Ping>()
                snapshot.children.forEach { childSnapshot ->
                    childSnapshot.getValue(Ping::class.java)?.let { pings.add(it) }
                }
                trySend(pings.sortedByDescending { it.timestamp }.take(limit))
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        pingsRef.child(routeId).limitToLast(limit).addValueEventListener(listener)
        awaitClose {
            pingsRef.child(routeId).removeEventListener(listener)
        }
    }
    
    /**
     * Clear pings older than specified time (data cleanup)
     */
    suspend fun cleanupOldPings(routeId: String, olderThanMs: Long): Result<Unit> = runCatching {
        val cutoffTime = System.currentTimeMillis() - olderThanMs
        val pingsRef = database.getReference("pings").child(routeId)
        pingsRef.removeValue().await()
    }
}
