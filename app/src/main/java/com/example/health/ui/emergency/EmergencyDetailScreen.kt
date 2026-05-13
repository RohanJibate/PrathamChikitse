package com.example.health.ui.emergency

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.health.R
import com.example.health.ui.components.SeverityChip
import com.example.health.ui.theme.HealthThemeExtras

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyDetailScreen(
    categoryId: String,
    onBack: () -> Unit,
    onSOS: () -> Unit,
    viewModel: EmergencyViewModel = hiltViewModel()
) {
    LaunchedEffect(categoryId) { viewModel.selectCategory(categoryId) }
    val category by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val cat = category ?: return

    val severityColor = when (cat.severity) {
        "critical" -> HealthThemeExtras.colors.severityCritical
        "high" -> HealthThemeExtras.colors.severityHigh
        else -> HealthThemeExtras.colors.severityMedium
    }
    val isBookmarked = bookmarks.contains(cat.id)

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { Text(cat.name, fontWeight = FontWeight.Black) },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    val tint by animateColorAsState(if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    IconButton({ viewModel.toggleBookmark(cat.id) }) {
                        Icon(if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, null, tint = tint)
                    }
                    IconButton({ viewModel.speakSteps(cat.immediateSteps) }) {
                        Icon(Icons.Filled.VolumeUp, null)
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onSOS,
                containerColor = HealthThemeExtras.colors.emergency,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
            ) {
                Icon(Icons.Filled.Phone, null); Spacer(Modifier.width(12.dp)); Text("EMERGENCY SOS", fontWeight = FontWeight.Black)
            }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 120.dp)) {
            item {
                Column(Modifier.padding(horizontal = 24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(64.dp), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(0.3f)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(cat.icon, fontSize = 36.sp)
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        SeverityChip(cat.severityLevel, severityColor)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(cat.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 24.sp)
                    Spacer(Modifier.height(24.dp))

                    // Disclaimer mini
                    Surface(shape = RoundedCornerShape(12.dp), color = HealthThemeExtras.colors.warningContainer.copy(0.4f), border = androidx.compose.foundation.BorderStroke(1.dp, HealthThemeExtras.colors.warning.copy(0.2f))) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, null, tint = HealthThemeExtras.colors.warning, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("This guide is for educational purposes. Always call emergency services first.", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                    Spacer(Modifier.height(16.dp))

                    if (cat.whenToCallEmergency.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(16.dp), color = HealthThemeExtras.colors.emergencyContainer.copy(0.5f)) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.Error, null, tint = HealthThemeExtras.colors.emergency)
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(stringResource(R.string.when_to_call).uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black, color = HealthThemeExtras.colors.emergency, letterSpacing = 1.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(cat.whenToCallEmergency, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                    }

                    Text(stringResource(R.string.immediate_steps).uppercase(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, letterSpacing = 2.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(16.dp))
                }
            }

            itemsIndexed(cat.immediateSteps) { index, step ->
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp), 
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.3f))
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(32.dp).background(MaterialTheme.colorScheme.primary, CircleShape), Alignment.Center) {
                            Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(step, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    }
                }
            }

            // Do's & Don'ts
            item {
                Column(Modifier.padding(24.dp)) {
                    if (cat.doList.isNotEmpty()) {
                        Text("DOS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = HealthThemeExtras.colors.safe, letterSpacing = 2.sp)
                        Spacer(Modifier.height(12.dp))
                        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = HealthThemeExtras.colors.safeContainer.copy(0.3f)) {
                            Column(Modifier.padding(16.dp)) {
                                cat.doList.forEach { item ->
                                    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Filled.CheckCircle, null, Modifier.size(20.dp), tint = HealthThemeExtras.colors.safe)
                                        Spacer(Modifier.width(12.dp))
                                        Text(item, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }

                    if (cat.dontList.isNotEmpty()) {
                        Text("DON'TS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = HealthThemeExtras.colors.emergency, letterSpacing = 2.sp)
                        Spacer(Modifier.height(12.dp))
                        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = HealthThemeExtras.colors.emergencyContainer.copy(0.3f)) {
                            Column(Modifier.padding(16.dp)) {
                                cat.dontList.forEach { item ->
                                    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Filled.Cancel, null, Modifier.size(20.dp), tint = HealthThemeExtras.colors.emergency)
                                        Spacer(Modifier.width(12.dp))
                                        Text(item, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
