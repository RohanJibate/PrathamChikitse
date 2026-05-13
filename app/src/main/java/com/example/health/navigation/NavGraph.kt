package com.example.health.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.health.ui.assistant.AssistantScreen
import com.example.health.ui.emergency.EmergencyDetailScreen
import com.example.health.ui.emergency.EmergencyListScreen
import com.example.health.ui.home.HomeScreen
import com.example.health.ui.hospital.HospitalScreen
import com.example.health.ui.learning.LearningDetailScreen
import com.example.health.ui.learning.LearningScreen
import com.example.health.ui.onboarding.*
import com.example.health.ui.settings.SettingsScreen
import com.example.health.ui.sos.SOSScreen
import com.example.health.ui.theme.HealthThemeExtras

private data class BottomNavItem(val route: String, val icon: ImageVector, val label: String)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home.route, Icons.Filled.Home, "Home"),
    BottomNavItem(Screen.EmergencyList.route, Icons.Filled.AutoStories, "Emergency"),
    BottomNavItem("sos_placeholder", Icons.Filled.Phone, "SOS"),
    BottomNavItem(Screen.Hospitals.route, Icons.Filled.LocalHospital, "Hospitals"),
    BottomNavItem(Screen.Settings.route, Icons.Filled.Settings, "Settings")
)

private val topLevelRoutes = setOf(Screen.Home.route, Screen.EmergencyList.route, Screen.Hospitals.route, Screen.Settings.route, Screen.Learning.route)

@Composable
fun AppNavGraph(
    onboardingDone: Boolean,
    disclaimerDone: Boolean
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in topLevelRoutes

    val startDest = when {
        !onboardingDone -> Screen.Splash.route
        !disclaimerDone -> Screen.Disclaimer.route
        else -> Screen.Home.route
    }

    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDest,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(tween(250)) + slideInHorizontally(tween(300)) { it / 8 } },
            exitTransition = { fadeOut(tween(250)) },
            popEnterTransition = { fadeIn(tween(250)) + slideInHorizontally(tween(300)) { -it / 8 } },
            popExitTransition = { fadeOut(tween(250)) }
        ) {
            // Onboarding
            composable(Screen.Splash.route) {
                SplashScreen { navController.navigate(Screen.LanguageSelect.route) { popUpTo(Screen.Splash.route) { inclusive = true } } }
            }
            composable(Screen.LanguageSelect.route) {
                val vm: OnboardingViewModel = hiltViewModel()
                val lang by vm.selectedLanguage.collectAsStateWithLifecycle()
                LanguageScreen(lang, vm::setLanguage, { navController.navigate(Screen.Welcome.route) }, { navController.navigate(Screen.Welcome.route) })
            }
            composable(Screen.Welcome.route) {
                WelcomeScreen { navController.navigate(Screen.Permissions.route) }
            }
            composable(Screen.Permissions.route) {
                PermissionsScreen({ navController.navigate(Screen.Disclaimer.route) }, { navController.navigate(Screen.Disclaimer.route) })
            }
            composable(Screen.Disclaimer.route) {
                val vm: OnboardingViewModel = hiltViewModel()
                val disc by vm.disclaimer.collectAsStateWithLifecycle()
                DisclaimerScreen(
                    body = disc?.body ?: "Loading disclaimer...",
                    onAccept = {
                        vm.acceptDisclaimer()
                        navController.navigate(Screen.EmergencyContactsSetup.route)
                    }
                )
            }
            composable(Screen.EmergencyContactsSetup.route) {
                val vm: OnboardingViewModel = hiltViewModel()
                EmergencyContactsSetupScreen(
                    onSave = { contacts ->
                        vm.saveEmergencyContacts(contacts)
                        vm.completeOnboarding()
                        navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } }
                    },
                    onSkip = {
                        vm.completeOnboarding()
                        navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } }
                    }
                )
            }

            // Main
            composable(Screen.Home.route) {
                HomeScreen(
                    onCategoryClick = { navController.navigate(Screen.EmergencyDetail.createRoute(it)) },
                    onSOSClick = { navController.navigate(Screen.SOS.route) },
                    onAssistantClick = { navController.navigate(Screen.Assistant.route) },
                    onHospitalsClick = { navController.navigate(Screen.Hospitals.route) },
                    onViewAllCategories = { navController.navigate(Screen.EmergencyList.route) }
                )
            }
            composable(Screen.EmergencyList.route) {
                EmergencyListScreen(
                    onCategoryClick = { navController.navigate(Screen.EmergencyDetail.createRoute(it)) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.EmergencyDetail.route) { entry ->
                val catId = entry.arguments?.getString("categoryId") ?: return@composable
                EmergencyDetailScreen(catId, onBack = { navController.popBackStack() }, onSOS = { navController.navigate(Screen.SOS.route) })
            }
            composable(Screen.Hospitals.route) {
                HospitalScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Learning.route) {
                LearningScreen(
                    onModuleClick = { navController.navigate(Screen.LearningDetail.createRoute(it)) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.LearningDetail.route) { entry ->
                val modId = entry.arguments?.getString("moduleId") ?: return@composable
                LearningDetailScreen(modId, onBack = { navController.popBackStack() })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.SOS.route) {
                SOSScreen(
                    onBack = { navController.popBackStack() },
                    onHospitals = { navController.navigate(Screen.Hospitals.route) },
                    onGuides = { navController.navigate(Screen.EmergencyList.route) }
                )
            }
            composable(Screen.Assistant.route) {
                AssistantScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToCategory = { navController.navigate(Screen.EmergencyDetail.createRoute(it)) },
                    onNavigateToHospitals = { navController.navigate(Screen.Hospitals.route) }
                )
            }
        }

        if (showBottomBar) {
            Box(Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 20.dp)) {
                BottomNavBar(navController, currentRoute)
            }
        }
    }
}

@Composable
private fun BottomNavBar(navController: NavHostController, currentRoute: String?) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 16.dp,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth().height(84.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            bottomNavItems.forEach { item ->
                if (item.route == "sos_placeholder") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Surface(
                            onClick = { navController.navigate(Screen.SOS.route) },
                            shape = CircleShape,
                            color = HealthThemeExtras.colors.emergency,
                            modifier = Modifier.size(52.dp),
                            shadowElevation = 4.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Phone, null, tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                        }
                        Text(
                            text = "SOS", 
                            style = MaterialTheme.typography.labelSmall, 
                            fontWeight = FontWeight.Black, 
                            color = HealthThemeExtras.colors.emergency,
                            fontSize = 10.sp
                        )
                    }
                } else {
                    val selected = currentRoute == item.route
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                item.icon, 
                                null, 
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.7f),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.7f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
