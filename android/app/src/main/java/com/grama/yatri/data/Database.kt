package com.grama.yatri.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RouteEntity::class,
        StopEntity::class,
        PingEntity::class,
        ETAEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GramaYatriDatabase : RoomDatabase() {
    abstract fun routeDao(): RouteDao
    abstract fun stopDao(): StopDao
    abstract fun pingDao(): PingDao
    abstract fun etaDao(): ETADao
    
    companion object {
        @Volatile
        private var instance: GramaYatriDatabase? = null
        
        fun getInstance(context: Context): GramaYatriDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        
        private fun buildDatabase(context: Context): GramaYatriDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                GramaYatriDatabase::class.java,
                "grama_yatri.db"
            )
            .fallbackToDestructiveMigration()
            .build()
    }
}
