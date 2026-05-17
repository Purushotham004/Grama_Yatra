package com.grama.yatri.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grama.yatri.data.*

/**
 * Route View - Main UI showing stops and ETAs
 * Optimized for low-data: shows only essential info
 */
@Composable
fun RouteView(
    uiState: RouteUIState,
    onPingClick: (Stop) -> Unit,
    optimisticETAs: Map<String, Long> = emptyMap(),
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading && uiState.route == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
                Text(
                    text = "Loading route...",
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
        return
    }
    
    // Fallback to demo data if no route available
    val route = uiState.route ?: Route(
        id = "demo-route",
        name = "Bus Route 101 (Demo)",
        stops = listOf(
            Stop(id = "stop-1", name = "Main Station", sequence = 0, avgTravelToNextMillis = 300000),
            Stop(id = "stop-2", name = "City Center", sequence = 1, avgTravelToNextMillis = 420000),
            Stop(id = "stop-3", name = "Market Square", sequence = 2, avgTravelToNextMillis = 360000),
            Stop(id = "stop-4", name = "Hospital", sequence = 3, avgTravelToNextMillis = 0)
        )
    )
    val etaState = uiState.etaState
    val lastPing = uiState.lastPing
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
        RouteHeader(route.name, lastPing, onBackClick)
        
        // Live ETA Timeline
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(route.stops) { stop ->
                // Check optimistic ETAs first, then fall back to repository ETAs
                val eta = optimisticETAs[stop.id] ?: etaState?.byStop?.get(stop.id)
                val reportedBy = if (eta != null) etaState?.computedBy else null
                
                StopCard(
                    stop = stop,
                    eta = eta,
                    reportedBy = reportedBy,
                    isLast = stop == route.stops.lastOrNull(),
                    onPingClick = { onPingClick(stop) }
                )
            }
        }
    }
}

/**
 * Header showing route info and last ping source
 */
@Composable
fun RouteHeader(routeName: String, lastPing: Ping?, onBackClick: (() -> Unit)? = null) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF2196F3),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button if provided
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back to route selection",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Icon(
                    Icons.Default.DirectionsBus,
                    contentDescription = "Bus",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routeName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    if (lastPing != null) {
                        Text(
                            text = "Last ping: ${lastPing.reporterName}",
                            fontSize = 12.sp,
                            color = Color(0xFFE3F2FD)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Stop card showing ETA and ping button
 * Low-data: only shows stopName and ETA in minutes
 */
@Composable
fun StopCard(
    stop: Stop,
    eta: Long?,
    reportedBy: String?,
    isLast: Boolean,
    onPingClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(
                width = 1.dp,
                color = if (eta != null) Color(0xFF4CAF50) else Color(0xFFE0E0E0),
                shape = RoundedCornerShape(8.dp)
            ),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFFAFAFA)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Stop info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stop.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                
                // Show ETA time
                if (eta != null) {
                    val minutesUntil = ((eta - System.currentTimeMillis()) / 60000).toInt()
                    val displayText = when {
                        minutesUntil <= 0 -> "Bus is here!"
                        minutesUntil == 1 -> "1 min"
                        else -> "$minutesUntil mins"
                    }
                    
                    Text(
                        text = displayText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                } else {
                    Text(
                        text = "Waiting for update...",
                        fontSize = 12.sp,
                        color = Color(0xFF999999)
                    )
                }
            }
            
            // Ping button
            Button(
                onClick = onPingClick,
                modifier = Modifier.size(48.dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                )
            ) {
                Text("📍", fontSize = 20.sp)
            }
        }
    }
    
    // Divider line (timeline effect)
    if (!isLast) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .padding(start = 24.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Divider(
                modifier = Modifier
                    .width(2.dp)
                    .height(12.dp),
                color = Color(0xFFE0E0E0)
            )
        }
    }
}

/**
 * Ping dialog
 */
@Composable
fun PingDialog(
    stop: Stop,
    onConfirm: (reporterName: String, reportedType: String) -> Unit,
    onDismiss: () -> Unit,
    isLoading: Boolean = false
) {
    var reporterName by remember { mutableStateOf("") }
    var reportedType by remember { mutableStateOf("passed") }
    
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("Report Bus at ${stop.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(40.dp))
                            Text("Submitting ping...", modifier = Modifier.padding(top = 12.dp))
                        }
                    }
                } else {
                    TextField(
                        value = reporterName,
                        onValueChange = { reporterName = it },
                        label = { Text("Your name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Text("What did you see?", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(
                            selected = reportedType == "on_board",
                            onClick = { reportedType = "on_board" }
                        )
                        Text("I'm on the bus")
                        
                        RadioButton(
                            selected = reportedType == "passed",
                            onClick = { reportedType = "passed" }
                        )
                        Text("Bus passed me")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reporterName, reportedType) },
                enabled = reporterName.isNotEmpty() && !isLoading
            ) {
                Text(if (isLoading) "Submitting..." else "Submit")
            }
        },
        dismissButton = {
            if (!isLoading) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
