package com.example.health.ui.hospital

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.health.R
import com.example.health.data.model.Hospital
import com.example.health.ui.components.ErrorState
import com.example.health.ui.components.ShimmerEffect
import com.example.health.ui.theme.HealthThemeExtras
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HospitalScreen(onBack: () -> Unit, viewModel: HospitalViewModel = hiltViewModel()) {
    val hospitals by viewModel.hospitals.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permissionRequested by remember { mutableStateOf(false) }
    
    var selectedHospital by remember { mutableStateOf<Hospital?>(null) }
    val sheetState = rememberModalBottomSheetState()
    
    var mapReference by remember { mutableStateOf<MapView?>(null) }

    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true || 
                      permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            try {
                val client = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
                client.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener { location ->
                    if (location != null) viewModel.updateLocation(location.latitude, location.longitude)
                    else client.lastLocation.addOnSuccessListener { lastLoc -> viewModel.updateLocation(lastLoc?.latitude, lastLoc?.longitude) }
                }
            } catch (e: SecurityException) { viewModel.updateLocation(null, null) }
        } else { viewModel.updateLocation(null, null) }
    }

    LaunchedEffect(Unit) {
        if (!permissionRequested) {
            permissionRequested = true
            launcher.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.nearby_hospitals), fontWeight = FontWeight.Black) },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Modern Search Bar
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(0.3f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.5f))
            ) {
                TextField(
                    value = searchQuery, onValueChange = { viewModel.search(it) },
                    placeholder = { Text(stringResource(R.string.search_hospitals)) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = { if (searchQuery.isNotEmpty()) IconButton({ viewModel.search("") }) { Icon(Icons.Filled.Clear, null) } },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }
            Spacer(Modifier.height(8.dp))

            when {
                isLoading -> ShimmerEffect()
                error != null -> ErrorState(message = error ?: "Error")
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        item {
                            val userLat by viewModel.userLat.collectAsStateWithLifecycle()
                            val userLng by viewModel.userLng.collectAsStateWithLifecycle()
                            val hasLocation by viewModel.hasLocation.collectAsStateWithLifecycle()
                            
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(24.dp),
                                shadowElevation = 4.dp
                            ) {
                                HospitalOSMView(
                                    hospitals = hospitals,
                                    userLocation = if (hasLocation) GeoPoint(userLat, userLng) else null,
                                    onHospitalClick = { selectedHospital = it },
                                    mapViewInstance = { mapReference = it }
                                )
                            }
                            Spacer(Modifier.height(24.dp))
                            Text(
                                "DISCOVER NEARBY", 
                                style = MaterialTheme.typography.labelLarge, 
                                fontWeight = FontWeight.Black, 
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 24.dp),
                                letterSpacing = 2.sp
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        items(hospitals, key = { it.id }) { hospital ->
                            HospitalCard(
                                hospital = hospital,
                                distance = viewModel.getDistanceText(hospital),
                                onClick = { 
                                    selectedHospital = hospital
                                    mapReference?.controller?.animateTo(GeoPoint(hospital.latitude, hospital.longitude))
                                    mapReference?.controller?.setZoom(16.0)
                                },
                                onCall = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${hospital.phone}"))) },
                                onMap = {
                                    mapReference?.controller?.animateTo(GeoPoint(hospital.latitude, hospital.longitude))
                                    mapReference?.controller?.setZoom(16.0)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedHospital != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedHospital = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            HospitalDetailContent(
                hospital = selectedHospital!!,
                distance = viewModel.getDistanceText(selectedHospital!!),
                onCall = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${selectedHospital!!.phone}"))) },
                onMap = {
                    val uri = Uri.parse("geo:${selectedHospital!!.latitude},${selectedHospital!!.longitude}?q=${Uri.encode(selectedHospital!!.name)}")
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                }
            )
        }
    }
}

@Composable
fun HospitalOSMView(hospitals: List<Hospital>, userLocation: GeoPoint?, onHospitalClick: (Hospital) -> Unit, mapViewInstance: (MapView) -> Unit = {}) {
    val context = LocalContext.current
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
            setOnTouchListener { v, _ -> v.parent.requestDisallowInterceptTouchEvent(true); false }
            mapViewInstance(this)
        }
    }

    LaunchedEffect(hospitals.isNotEmpty()) {
        if (hospitals.isNotEmpty()) {
            val center = if (userLocation != null) userLocation else GeoPoint(hospitals[0].latitude, hospitals[0].longitude)
            mapView.controller.setZoom(14.0)
            mapView.controller.setCenter(center)
        }
    }

    LaunchedEffect(hospitals, userLocation) {
        mapView.overlays.clear()
        userLocation?.let {
            mapView.overlays.add(Marker(mapView).apply { position = it; icon = context.getDrawable(R.drawable.ic_user_location); setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER) })
        }
        hospitals.forEach { hospital ->
            mapView.overlays.add(Marker(mapView).apply {
                position = GeoPoint(hospital.latitude, hospital.longitude)
                title = hospital.name
                icon = context.getDrawable(R.drawable.ic_hospital_marker)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { m, _ -> m.showInfoWindow(); onHospitalClick(hospital); mapView.controller.animateTo(m.position); true }
            })
        }
        mapView.invalidate()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.align(Alignment.BottomEnd) .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FloatingActionButton(onClick = { mapView.controller.zoomIn() }, modifier = Modifier.size(44.dp), containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp)) { Icon(Icons.Filled.Add, null) }
            FloatingActionButton(onClick = { mapView.controller.zoomOut() }, modifier = Modifier.size(44.dp), containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp)) { Icon(Icons.Filled.Remove, null) }
        }
    }
}

@Composable
fun HospitalCard(hospital: Hospital, distance: String, onClick: () -> Unit, onCall: () -> Unit, onMap: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.4f))
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(hospital.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(hospital.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (distance.isNotBlank()) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(0.5f), shape = RoundedCornerShape(12.dp)) {
                        Text(distance, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (hospital.emergencyAvailable) {
                    Box(Modifier.background(HealthThemeExtras.colors.emergency.copy(0.1f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text("EMERGENCY", style = MaterialTheme.typography.labelSmall, color = HealthThemeExtras.colors.emergency, fontWeight = FontWeight.Black)
                    }
                }
                Text(hospital.type, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onCall, modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape)) {
                    Icon(Icons.Filled.Phone, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onMap, modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)) {
                    Icon(Icons.Filled.Directions, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
fun HospitalDetailContent(hospital: Hospital, distance: String, onCall: () -> Unit, onMap: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(24.dp).verticalScroll(rememberScrollState())) {
        Box(Modifier.size(48.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)), Alignment.Center) {
            Icon(Icons.Filled.LocalHospital, null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(16.dp))
        Text(hospital.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        if (distance.isNotBlank()) Text("$distance from your location", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        
        DetailItem(Icons.Filled.LocationOn, hospital.address)
        DetailItem(Icons.Filled.Phone, hospital.phone)
        DetailItem(Icons.Filled.Schedule, if (hospital.open24x7) "Open 24/7" else "Standard Hours")
        
        HorizontalDivider(Modifier.padding(vertical = 24.dp))
        
        Text("Specialties", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            hospital.specialties.forEach { spec ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                    Text(spec, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        
        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onCall, Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Filled.Phone, null); Spacer(Modifier.width(8.dp)); Text("CALL NOW", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onMap, Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Filled.Directions, null); Spacer(Modifier.width(8.dp)); Text("DIRECTIONS", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun DetailItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
        Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape), Alignment.Center) {
            Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(modifier: Modifier = Modifier, horizontalArrangement: Arrangement.Horizontal = Arrangement.Start, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.FlowRow(modifier = modifier, horizontalArrangement = horizontalArrangement, content = { content() })
}
