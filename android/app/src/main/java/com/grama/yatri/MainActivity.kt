package com.grama.yatri   // ✅ Make sure this matches your folder structure

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import androidx.lifecycle.viewmodel.compose.viewModel

// 👉 ADD THESE (your project classes)
import com.grama.yatri.data.GramaYatriDatabase
import com.grama.yatri.data.Stop
import com.grama.yatri.data.Route
import com.grama.yatri.network.FirebaseRepository
import com.grama.yatri.domain.GramaYatriRepository
import com.grama.yatri.ui.RouteViewModel
import com.grama.yatri.ui.RouteViewModelFactory
import com.grama.yatri.ui.RouteView
import com.grama.yatri.ui.RouteSelectionScreen
import com.grama.yatri.ui.PingDialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GramaYatriApp()
        }
    }
}

@Composable
fun GramaYatriApp() {

    val context = androidx.compose.ui.platform.LocalContext.current

    val database = GramaYatriDatabase.getInstance(context)
    val firebaseRepository = FirebaseRepository()
    val repository = GramaYatriRepository(firebaseRepository, database)

    val viewModel: RouteViewModel = viewModel(
        factory = RouteViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsState()
    val submitLoading by viewModel.submitPingLoading.collectAsState()
    val submitError by viewModel.submitPingError.collectAsState()
    val optimisticETAs by viewModel.optimisticETAs.collectAsState()

    var selectedStop by remember { mutableStateOf<Stop?>(null) }
    var showPingDialog by remember { mutableStateOf(false) }
    var selectedRoute by remember { mutableStateOf<Route?>(null) }

    // Show route selection if no route is selected
    if (selectedRoute == null) {
        RouteSelectionScreen(
            onRouteSelected = { route ->
                selectedRoute = route
                viewModel.loadRoute(route.id)
            }
        )
        return
    }

    if (showPingDialog && selectedStop != null) {
        PingDialog(
            stop = selectedStop!!,
            isLoading = submitLoading,
            onConfirm = { reporterName, reportedType ->
                viewModel.submitBusPing(
                    reporterId = "user-" + System.currentTimeMillis(),
                    reporterName = reporterName,
                    stopId = selectedStop!!.id,
                    direction = "up",
                    reportedType = reportedType
                )
            },
            onDismiss = { showPingDialog = false }
        )
        
        // Auto-dismiss on success
        LaunchedEffect(submitError) {
            if (submitError?.contains("Ping submitted") == true) {
                kotlinx.coroutines.delay(2000)
                showPingDialog = false
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        RouteView(
            uiState = uiState,
            optimisticETAs = optimisticETAs,
            onPingClick = { stop ->
                selectedStop = stop
                showPingDialog = true
            },
            onBackClick = {
                selectedRoute = null
                viewModel.loadRoute("") // Clear current route
            }
        )

        // ✅ Error / Success message
        submitError?.let { message ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                shape = RoundedCornerShape(8.dp),
                color = if (message.contains("Error"))
                    Color(0xFFE74C3C) else Color(0xFF4CAF50),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(12.dp),
                    color = Color.White
                )
            }
        }

        // ✅ Loading indicator
        if (submitLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
            )
        }
    }
}