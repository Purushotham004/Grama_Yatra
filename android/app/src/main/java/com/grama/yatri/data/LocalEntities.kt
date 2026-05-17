package com.grama.yatri.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stops")
data class StopEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sequence: Int,
    val avgTravelToNextMillis: Long,
    val routeId: String
)

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val lastSyncTime: Long = 0L
)

@Entity(tableName = "pings")
data class PingEntity(
    @PrimaryKey val id: String,
    val reporterId: String,
    val reporterName: String,
    val stopId: String,
    val direction: String,
    val reportedType: String,
    val timestamp: Long,
    val synced: Boolean = false,
    val routeId: String
)

@Entity(tableName = "etas")
data class ETAEntity(
    @PrimaryKey val id: String,
    val routeId: String,
    val stopId: String,
    val eta: Long,
    val computedAt: Long,
    val computedBy: String,
    val dataVersion: Int = 1
)

// Composite for Route with Stops
data class RouteWithStops(
    val route: RouteEntity,
    val stops: List<StopEntity>
)
