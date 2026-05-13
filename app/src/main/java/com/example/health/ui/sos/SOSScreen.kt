package com.example.health.ui.sos

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.health.ui.theme.HealthThemeExtras

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SOSScreen(onBack: () -> Unit, onHospitals: () -> Unit, onGuides: () -> Unit, viewModel: SOSViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(1f, 1.12f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "ps")
    val emergencyContacts by viewModel.emergencyContacts.collectAsStateWithLifecycle()
    var showContacts by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { 
            CenterAlignedTopAppBar(
                title = { Text("EMERGENCY HUB", fontWeight = FontWeight.Black, letterSpacing = 2.sp) }, 
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            ) 
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            // Pulse Effect
            Box(contentAlignment = Alignment.Center) {
                // Decorative pulse background
                Box(Modifier.size(240.dp).scale(scale).background(HealthThemeExtras.colors.emergency.copy(0.15f), CircleShape))
                Box(Modifier.size(200.dp).scale(scale * 0.9f).background(HealthThemeExtras.colors.emergency.copy(0.2f), CircleShape))
                
                Surface(
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))) },
                    modifier = Modifier.size(160.dp),
                    shape = CircleShape,
                    color = HealthThemeExtras.colors.emergency,
                    shadowElevation = 12.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.Phone, null, Modifier.size(48.dp), Color.White)
                        Spacer(Modifier.height(8.dp))
                        Text("SOS 108", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(Modifier.height(48.dp))
            Text("AMBULANCE SERVICES", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = HealthThemeExtras.colors.emergency, letterSpacing = 2.sp)
            Text("Tap the button above for immediate assistance", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

            Spacer(Modifier.height(40.dp))

            // Emergency Contacts Section
            Surface(
                onClick = { showContacts = !showContacts },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.4f))
            ) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)), Alignment.Center) {
                        Icon(Icons.Filled.Group, null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(16.dp))
                    Text("Emergency Contacts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Icon(if (showContacts) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                }
            }

            if (showContacts) {
                Spacer(Modifier.height(12.dp))
                if (emergencyContacts.isEmpty()) {
                    Text("No personal emergency contacts found.", Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    emergencyContacts.forEach { contact ->
                        Surface(
                            onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contact"))) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(0.4f)
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.primary, CircleShape), Alignment.Center) {
                                    Icon(Icons.Filled.Person, null, Modifier.size(18.dp), tint = Color.White)
                                }
                                Spacer(Modifier.width(16.dp))
                                Text(contact, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.Call, null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("GLOBAL EMERGENCY", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Box(Modifier.height(1.dp).weight(1f).padding(horizontal = 16.dp).background(MaterialTheme.colorScheme.outlineVariant))
            }
            Spacer(Modifier.height(16.dp))
            
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EmergencySmallCard("112", "Unified", Modifier.weight(1f)) { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))) }
                EmergencySmallCard("100", "Police", Modifier.weight(1f)) { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:100"))) }
                EmergencySmallCard("101", "Fire", Modifier.weight(1f)) { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:101"))) }
            }

            Spacer(Modifier.height(40.dp))
            Text("ESSENTIAL ACTIONS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Spacer(Modifier.height(16.dp))
            
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(Modifier.padding(20.dp)) {
                    listOf("Keep the patient calm and still", "Ensure a clear path for medical help", "Check breathing and clear airways", "Apply direct pressure to bleeding").forEachIndexed { i, step ->
                        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                            Box(Modifier.size(24.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape), Alignment.Center) {
                                Text("${i+1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(16.dp)); Text(step, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onHospitals, Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) { 
                    Icon(Icons.Filled.LocalHospital, null); Spacer(Modifier.width(8.dp)); Text("HOSPITALS") 
                }
                Button(onGuides, Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(16.dp)) { 
                    Icon(Icons.Filled.MenuBook, null); Spacer(Modifier.width(8.dp)); Text("GUIDES") 
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun EmergencySmallCard(num: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.5f))
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(num, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
