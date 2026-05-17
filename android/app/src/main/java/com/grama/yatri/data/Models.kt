package com.grama.yatri.data

// Data model for minimal payload (optimized for low data usage)
data class Stop(
    val id: String = "",
    val name: String = "",
    val sequence: Int = 0,
    val avgTravelToNextMillis: Long = 0L
)

data class Route(
    val id: String = "",
    val name: String = "",
    val stops: List<Stop> = emptyList()
)

// Minimal Ping payload - only essentials
data class Ping(
    val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val stopId: String = "",
    val direction: String = "up", // "up" or "down"
    val reportedType: String = "passed", // "on_board" or "passed"
    val timestamp: Long = 0L,
    val synced: Boolean = false // Local flag for offline sync
)

// ETA State - minimal data for efficient transmission
data class ETAState(
    val routeId: String = "",
    val byStop: Map<String, Long> = emptyMap(), // stopId -> eta ms
    val computedAt: Long = 0L,
    val computedBy: String = "", // Reporter ID for transparency
    val dataVersion: Int = 1 // For delta updates
)

// UI State for display
data class RouteUIState(
    val route: Route? = null,
    val etaState: ETAState? = null,
    val lastPing: Ping? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastSyncTime: Long = 0L
)

// Predefined bus routes
val PREDEFINED_ROUTES = listOf(
    Route(
        id = "route-101",
        name = "Bus Route 101",
        stops = listOf(
            Stop(id = "stop-101-1", name = "Majestic Bus Stand", sequence = 0, avgTravelToNextMillis = 300000),
            Stop(id = "stop-101-2", name = "Shivajinagar", sequence = 1, avgTravelToNextMillis = 420000),
            Stop(id = "stop-101-3", name = "Cunningham Road", sequence = 2, avgTravelToNextMillis = 360000),
            Stop(id = "stop-101-4", name = "MG Road", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-102",
        name = "Bus Route 102",
        stops = listOf(
            Stop(id = "stop-102-1", name = "Shivajinagar Bus Stand", sequence = 0, avgTravelToNextMillis = 250000),
            Stop(id = "stop-102-2", name = "Vidhana Soudha", sequence = 1, avgTravelToNextMillis = 380000),
            Stop(id = "stop-102-3", name = "Cubbon Park", sequence = 2, avgTravelToNextMillis = 320000),
            Stop(id = "stop-102-4", name = "Kempegowda International Airport", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-103",
        name = "Bus Route 103",
        stops = listOf(
            Stop(id = "stop-103-1", name = "KR Market", sequence = 0, avgTravelToNextMillis = 400000),
            Stop(id = "stop-103-2", name = "Chickpet", sequence = 1, avgTravelToNextMillis = 350000),
            Stop(id = "stop-103-3", name = "Rajajinagar", sequence = 2, avgTravelToNextMillis = 280000),
            Stop(id = "stop-103-4", name = "Peenya Industrial Area", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-104",
        name = "Bus Route 104",
        stops = listOf(
            Stop(id = "stop-104-1", name = "Jayanagar 4th Block", sequence = 0, avgTravelToNextMillis = 350000),
            Stop(id = "stop-104-2", name = "Lalbagh Botanical Garden", sequence = 1, avgTravelToNextMillis = 450000),
            Stop(id = "stop-104-3", name = "Central College", sequence = 2, avgTravelToNextMillis = 300000),
            Stop(id = "stop-104-4", name = "Indian Institute of Science", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-105",
        name = "Bus Route 105",
        stops = listOf(
            Stop(id = "stop-105-1", name = "Koramangala 1st Block", sequence = 0, avgTravelToNextMillis = 320000),
            Stop(id = "stop-105-2", name = "Forum Mall", sequence = 1, avgTravelToNextMillis = 400000),
            Stop(id = "stop-105-3", name = "M Chinnaswamy Stadium", sequence = 2, avgTravelToNextMillis = 370000),
            Stop(id = "stop-105-4", name = "Kanteerava Stadium", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-106",
        name = "Bus Route 106",
        stops = listOf(
            Stop(id = "stop-106-1", name = "Rajajinagar 6th Block", sequence = 0, avgTravelToNextMillis = 280000),
            Stop(id = "stop-106-2", name = "Mahalakshmi Layout", sequence = 1, avgTravelToNextMillis = 420000),
            Stop(id = "stop-106-3", name = "Yeswanthpur", sequence = 2, avgTravelToNextMillis = 340000),
            Stop(id = "stop-106-4", name = "Hebbal Lake", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-107",
        name = "Bus Route 107",
        stops = listOf(
            Stop(id = "stop-107-1", name = "Whitefield", sequence = 0, avgTravelToNextMillis = 360000),
            Stop(id = "stop-107-2", name = "ITPL", sequence = 1, avgTravelToNextMillis = 390000),
            Stop(id = "stop-107-3", name = "Electronic City Phase 1", sequence = 2, avgTravelToNextMillis = 310000),
            Stop(id = "stop-107-4", name = "Infosys Campus", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-108",
        name = "Bus Route 108",
        stops = listOf(
            Stop(id = "stop-108-1", name = "Cantonment Railway Station", sequence = 0, avgTravelToNextMillis = 330000),
            Stop(id = "stop-108-2", name = "Richmond Town", sequence = 1, avgTravelToNextMillis = 410000),
            Stop(id = "stop-108-3", name = "St. Patrick's Cathedral", sequence = 2, avgTravelToNextMillis = 290000),
            Stop(id = "stop-108-4", name = "Bangalore Fort", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-109",
        name = "Bus Route 109",
        stops = listOf(
            Stop(id = "stop-109-1", name = "Malleswaram Bus Stand", sequence = 0, avgTravelToNextMillis = 370000),
            Stop(id = "stop-109-2", name = "Palace Grounds", sequence = 1, avgTravelToNextMillis = 430000),
            Stop(id = "stop-109-3", name = "Vidhana Soudha", sequence = 2, avgTravelToNextMillis = 330000),
            Stop(id = "stop-109-4", name = "High Court", sequence = 3, avgTravelToNextMillis = 0)
        )
    ),
    Route(
        id = "route-110",
        name = "Bus Route 110",
        stops = listOf(
            Stop(id = "stop-110-1", name = "Sarjapur Road", sequence = 0, avgTravelToNextMillis = 340000),
            Stop(id = "stop-110-2", name = "Marathahalli Bridge", sequence = 1, avgTravelToNextMillis = 380000),
            Stop(id = "stop-110-3", name = "Bellandur", sequence = 2, avgTravelToNextMillis = 350000),
            Stop(id = "stop-110-4", name = "Outer Ring Road Junction", sequence = 3, avgTravelToNextMillis = 0)
        )
    )
)

// Delta Update - only changed stops (bandwidth optimization)
data class DeltaETAUpdate(
    val routeId: String = "",
    val changedStops: Map<String, Long> = emptyMap(), // Only changed ETAs
    val computedAt: Long = 0L,
    val dataVersion: Int = 1
)
