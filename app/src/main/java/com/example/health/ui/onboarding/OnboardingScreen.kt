package com.example.health.ui.onboarding

import androidx.compose.animation.core.*
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.health.ui.theme.HealthThemeExtras
import com.example.health.ui.theme.PrimaryBlue
import com.example.health.ui.theme.PrimaryBlueLight
import com.example.health.ui.theme.CardShape
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (visible) 1f else 0.8f, spring(Spring.DampingRatioMediumBouncy), label = "s")
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(1000), label = "a")
    LaunchedEffect(Unit) { visible = true; delay(2500); onFinished() }
    
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF3730A3)))), 
        Alignment.Center
    ) {
        Column(Modifier.scale(scale).alpha(alpha), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(120.dp),
                shape = RoundedCornerShape(32.dp),
                color = Color.White.copy(0.15f),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White.copy(0.3f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.HealthAndSafety, null, Modifier.size(64.dp), Color.White)
                }
            }
            Spacer(Modifier.height(32.dp))
            Text("PRATHAM", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
            Text("CHIKITSE", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.Light, letterSpacing = 4.sp)
            Spacer(Modifier.height(16.dp))
            Box(Modifier.width(40.dp).height(4.dp).background(Color.White, CircleShape))
        }
        
        Text(
            "Emergency Care Companion", 
            Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
            style = MaterialTheme.typography.labelLarge, 
            color = Color.White.copy(0.7f),
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun WelcomeScreen(onNext: () -> Unit) {
    var v by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { v = true }
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp), 
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(0.5f))
        AnimatedVisibility(v, enter = fadeIn(tween(800)) + scaleIn(initialScale = 0.9f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(100.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(28.dp)), Alignment.Center) {
                    Icon(Icons.Filled.MedicalInformation, null, Modifier.size(56.dp), MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(32.dp))
                Text(
                    "Your Safety,\nOur Priority", 
                    style = MaterialTheme.typography.displayMedium, 
                    fontWeight = FontWeight.Black, 
                    textAlign = TextAlign.Center, 
                    lineHeight = 38.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(16.dp))
                Text("Empowering you with the right knowledge and tools to handle medical emergencies effectively.", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f))
            }
        }
        Spacer(Modifier.weight(0.5f))
        
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            WelcomeFeatureRow("Real-time First Aid Guides", Icons.Filled.ListAlt)
            WelcomeFeatureRow("Nearby Hospital Locator", Icons.Filled.Map)
            WelcomeFeatureRow("Instant SOS Triggers", Icons.Filled.NotificationsActive)
        }
        
        Spacer(Modifier.weight(1f))
        
        Button(
            onClick = onNext, 
            Modifier.fillMaxWidth().height(64.dp), 
            shape = RoundedCornerShape(20.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 2.dp)
        ) {
            Text("GET STARTED", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(12.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WelcomeFeatureRow(text: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
        Icon(icon, null, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun LanguageScreen(selected: String, onSelect: (String) -> Unit, onNext: () -> Unit, onSkip: () -> Unit) {
    val langs = listOf(
        "en" to "English",
        "kn" to "ಕನ್ನಡ",
        "hi" to "हिन्दी",
        "te" to "తెలుగు",
        "gu" to "ગુજરાતી",
        "mr" to "मराठी",
        "ta" to "தமிழ்"
    )
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)) {
        Spacer(Modifier.height(32.dp))
        Text(
            "Preferred Language", 
            style = MaterialTheme.typography.displaySmall, 
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Select how you want to interact with the app", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f))
        Spacer(Modifier.height(32.dp))
        
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            langs.forEach { (code, name) ->
                val isSel = selected == code
                Surface(
                    onClick = { onSelect(code) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(0.3f),
                    border = if (isSel) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            name, 
                            style = MaterialTheme.typography.titleMedium, 
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, 
                            modifier = Modifier.weight(1f),
                            color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        RadioButton(selected = isSel, onClick = null)
                    }
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        Button(onNext, Modifier.fillMaxWidth().height(64.dp), shape = RoundedCornerShape(20.dp)) { Text("CONTINUE", fontWeight = FontWeight.Bold) }
        TextButton(onSkip, Modifier.fillMaxWidth()) { Text("Skip for now", color = MaterialTheme.colorScheme.primary) }
    }
}

@Composable
fun PermissionsScreen(onNext: () -> Unit, onSkip: () -> Unit, viewModel: OnboardingViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true || 
                             permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationGranted) {
            try {
                val client = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
                client.lastLocation.addOnSuccessListener { location ->
                    if (location != null) viewModel.saveLocation(location.latitude, location.longitude)
                    onNext()
                }.addOnFailureListener { onNext() }
            } catch (e: SecurityException) { onNext() }
        } else { onNext() }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)) {
        Spacer(Modifier.height(32.dp))
        Text(
            "Smart Access", 
            style = MaterialTheme.typography.displaySmall, 
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Enable these features to unlock the full potential of Pratham Chikitse", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f))
        Spacer(Modifier.height(40.dp))
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PermCard(Icons.Filled.LocationOn, "Location Services", "Finds the nearest hospitals and clinics instantly based on your position.")
            PermCard(Icons.Filled.Phone, "Direct Emergency Calls", "Allows you to call 108 or emergency contacts with a single tap.")
            PermCard(Icons.Filled.Contacts, "Emergency Contacts", "Integrates your trusted contacts for faster SOS alerts.")
        }
        
        Spacer(Modifier.weight(1f))
        Button({ 
            launcher.launch(arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                android.Manifest.permission.CALL_PHONE,
                android.Manifest.permission.READ_CONTACTS
            ))
        }, Modifier.fillMaxWidth().height(64.dp), shape = RoundedCornerShape(20.dp)) { Text("GRANT PERMISSIONS", fontWeight = FontWeight.Bold) }
        TextButton(onSkip, Modifier.fillMaxWidth()) { Text("I'll do this later", color = MaterialTheme.colorScheme.primary) }
    }
}

@Composable
private fun PermCard(icon: ImageVector, title: String, desc: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(0.2f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)), Alignment.Center) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(20.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title, 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f), lineHeight = 18.sp)
            }
        }
    }
}

@Composable
fun DisclaimerScreen(body: String, onAccept: () -> Unit) {
    var checked by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)) {
        Spacer(Modifier.height(32.dp))
        Box(Modifier.fillMaxWidth()) {
            Surface(Modifier.size(56.dp), shape = RoundedCornerShape(16.dp), color = HealthThemeExtras.colors.emergency.copy(0.1f)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Gavel, null, tint = HealthThemeExtras.colors.emergency)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Legal Disclaimer", 
            style = MaterialTheme.typography.displaySmall, 
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))
        
        Surface(
            Modifier.weight(1f).fillMaxWidth(), 
            shape = RoundedCornerShape(24.dp), 
            color = MaterialTheme.colorScheme.surfaceVariant.copy(0.2f),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.5f))
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
                Text(body, style = MaterialTheme.typography.bodyMedium, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { checked = !checked }.padding(8.dp)) {
            Checkbox(checked, { checked = it })
            Spacer(Modifier.width(12.dp))
            Text(
                "I accept the terms and conditions", 
                style = MaterialTheme.typography.bodyLarge, 
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(16.dp))
        Button(onAccept, Modifier.fillMaxWidth().height(64.dp), enabled = checked, shape = RoundedCornerShape(20.dp)) { Text("ACCEPT & PROCEED", fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun EmergencyContactsSetupScreen(onSave: (String) -> Unit, onSkip: () -> Unit) {
    val contacts = remember { mutableStateListOf<String>() }
    var input by remember { mutableStateOf("") }
    val fm = LocalFocusManager.current
    val context = androidx.compose.ui.platform.LocalContext.current

    val contactPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickContact()
    ) { uri ->
        uri?.let {
            val cursor = context.contentResolver.query(it, null, null, null, null)
            cursor?.use { c ->
                if (c.moveToFirst()) {
                    val id = c.getString(c.getColumnIndexOrThrow(android.provider.ContactsContract.Contacts._ID))
                    val hasPhone = c.getInt(c.getColumnIndexOrThrow(android.provider.ContactsContract.Contacts.HAS_PHONE_NUMBER))
                    if (hasPhone > 0) {
                        val pCursor = context.contentResolver.query(
                            android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                            android.provider.ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?", arrayOf(id), null
                        )
                        pCursor?.use { pc ->
                            if (pc.moveToFirst()) {
                                val phone = pc.getString(pc.getColumnIndexOrThrow(android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER))
                                if (!contacts.contains(phone)) contacts.add(phone)
                            }
                        }
                    }
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)) {
        Spacer(Modifier.height(32.dp))
        Text(
            "Emergency Contacts", 
            style = MaterialTheme.typography.displaySmall, 
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Add people who should be notified in case of an emergency.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f))
        Spacer(Modifier.height(32.dp))
        
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input, onValueChange = { input = it }, 
                modifier = Modifier.weight(1f), 
                placeholder = { Text("Enter phone number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (input.length >= 10) { contacts.add(input); input = ""; fm.clearFocus() } }),
                singleLine = true, 
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.width(12.dp))
            Surface(onClick = { contactPickerLauncher.launch(null) }, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Box(Modifier.size(56.dp), Alignment.Center) {
                    Icon(Icons.Filled.PersonAdd, "Add contact")
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            contacts.forEachIndexed { i, c ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(0.3f)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Phone, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(16.dp))
                        Text(
                            c, 
                            style = MaterialTheme.typography.bodyLarge, 
                            fontWeight = FontWeight.SemiBold, 
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton({ contacts.removeAt(i) }) { Icon(Icons.Filled.Close, "Remove") }
                    }
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        Button({ onSave(contacts.joinToString(",")) }, Modifier.fillMaxWidth().height(64.dp), enabled = contacts.isNotEmpty(), shape = RoundedCornerShape(20.dp)) { 
            Text("FINISH SETUP", fontWeight = FontWeight.Bold) 
        }
        TextButton(onSkip, Modifier.fillMaxWidth()) { Text("I'll add contacts later", color = MaterialTheme.colorScheme.primary) }
    }
}
