package com.grama.yatri.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grama.yatri.data.PREDEFINED_ROUTES
import com.grama.yatri.data.Route

/**
 * Route Selection Screen - Shows available bus routes
 */
@Composable
fun RouteSelectionScreen(
    onRouteSelected: (Route) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Select Bangalore Bus Route",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Text(
            text = "Choose a Bangalore BMTC bus route to track live ETAs",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Route List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(PREDEFINED_ROUTES) { route ->
                RouteSelectionCard(
                    route = route,
                    onClick = { onRouteSelected(route) }
                )
            }
        }
    }
}

/**
 * Card for each route selection
 */
@Composable
fun RouteSelectionCard(
    route: Route,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bus Icon
            Icon(
                imageVector = Icons.Default.DirectionsBus,
                contentDescription = "Bus",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Route Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = route.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "${route.stops.size} stops • Bangalore BMTC Route",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                // Show first few stops
                val stopsText = route.stops.take(3).joinToString(" → ") { it.name }
                val remainingStops = route.stops.size - 3
                val fullText = if (remainingStops > 0) {
                    "$stopsText (+$remainingStops more)"
                } else {
                    stopsText
                }

                Text(
                    text = fullText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Arrow indicator
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Select",
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}