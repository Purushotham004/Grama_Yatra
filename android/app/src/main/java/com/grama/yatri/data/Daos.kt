package com.grama.yatri.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface StopDao {
    @Insert
    suspend fun insertStops(stops: List<StopEntity>)
    
    @Query("SELECT * FROM stops WHERE routeId = :routeId ORDER BY sequence")
    fun getStopsForRoute(routeId: String): Flow<List<StopEntity>>
    
    @Query("DELETE FROM stops WHERE routeId = :routeId")
    suspend fun deleteStopsForRoute(routeId: String)
}

@Dao
interface RouteDao {
    @Insert
    suspend fun insertRoute(route: RouteEntity)
    
    @Query("SELECT * FROM routes WHERE id = :routeId")
    fun getRoute(routeId: String): Flow<RouteEntity?>
    
    @Query("SELECT * FROM routes")
    fun getAllRoutes(): Flow<List<RouteEntity>>
    
    @Update
    suspend fun updateRoute(route: RouteEntity)
}

@Dao
interface PingDao {
    @Insert
    suspend fun insertPing(ping: PingEntity)
    
    @Query("SELECT * FROM pings WHERE routeId = :routeId AND synced = 0")
    suspend fun getUnsyncedPings(routeId: String): List<PingEntity>
    
    @Query("UPDATE pings SET synced = 1 WHERE id = :pingId")
    suspend fun markPingSynced(pingId: String)
    
    @Query("DELETE FROM pings WHERE timestamp < :cutoffTime")
    suspend fun deleteOldPings(cutoffTime: Long)
}

@Dao
interface ETADao {
    @Insert
    suspend fun insertETAs(etas: List<ETAEntity>)
    
    @Query("DELETE FROM etas WHERE routeId = :routeId")
    suspend fun deleteETAsForRoute(routeId: String)
    
    @Query("SELECT * FROM etas WHERE routeId = :routeId ORDER BY id")
    fun getETAsForRoute(routeId: String): Flow<List<ETAEntity>>
    
    @Update
    suspend fun updateETA(eta: ETAEntity)
}
