package com.example.health.ui.home

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.health.R
import com.example.health.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCategoryClick: (String) -> Unit,
    onSOSClick: () -> Unit,
    onAssistantClick: () -> Unit,
    onHospitalsClick: () -> Unit,
    onViewAllCategories: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    if (uiState.isLoading) { ShimmerEffect(); return }
    if (uiState.error != null) { ErrorState(message = uiState.error ?: "Unknown error"); return }

    val primaryColor = MaterialTheme.colorScheme.primary
    val gradient = Brush.verticalGradient(
        listOf(primaryColor, primaryColor.copy(alpha = 0.8f), MaterialTheme.colorScheme.background)
    )

    Box(Modifier.fillMaxSize()) {
        // Decorative background gradient at top
        Box(Modifier.fillMaxWidth().height(260.dp).background(gradient))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Modern Header
            item {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 32.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.app_name).uppercase(), 
                                style = MaterialTheme.typography.labelMedium, 
                                color = Color.White.copy(0.8f),
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Stay Safe Today.", 
                                style = MaterialTheme.typography.displaySmall, 
                                fontWeight = FontWeight.Black, 
                                color = Color.White
                            )
                        }
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(0.2f),
                            onClick = onAssistantClick
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = Color.White)
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    
                    // Modern Search Bar
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { viewModel.search(it) },
                            placeholder = { Text(stringResource(R.string.search_placeholder), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                            leadingIcon = { Icon(Icons.Filled.Search, null, tint = primaryColor) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) IconButton({ viewModel.search("") }) { Icon(Icons.Filled.Clear, null) }
                            },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            )
                        )
                    }
                }
            }

            // Quick Actions in a modern Row
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp), 
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(Icons.Filled.Phone, "Call 108", onSOSClick, Modifier.weight(1f), containerColor = MaterialTheme.colorScheme.errorContainer.copy(0.5f), iconTint = MaterialTheme.colorScheme.error)
                    QuickActionCard(Icons.Filled.SmartToy, "AI Assist", onAssistantClick, Modifier.weight(1f))
                    QuickActionCard(Icons.Filled.LocalHospital, "Hospitals", onHospitalsClick, Modifier.weight(1f))
                }
                Spacer(Modifier.height(24.dp))
            }

            // Emergency Banner
            item {
                EmergencyBanner(onClick = onSOSClick, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(16.dp))
            }

            // Search results or normal content
            if (searchQuery.isNotEmpty()) {
                val filtered = viewModel.getFilteredCategories()
                item { SectionHeader(title = "Results (${filtered.size})") }
                items(filtered, key = { it.id }) { cat ->
                    EmergencyCard(
                        category = cat,
                        isBookmarked = uiState.bookmarkedIds.contains(cat.id),
                        onClick = { onCategoryClick(cat.id) },
                        onBookmark = { viewModel.toggleBookmark(cat.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).animateContentSize()
                    )
                }
            } else {
                // Recent
                if (uiState.recentCategories.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Recently Viewed")
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(uiState.recentCategories, key = { "recent_${it.id}" }) { cat ->
                                Surface(
                                    onClick = { onCategoryClick(cat.id) },
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 2.dp,
                                    modifier = Modifier.width(140.dp)
                                ) {
                                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(Modifier.size(48.dp).background(MaterialTheme.colorScheme.primaryContainer.copy(0.3f), RoundedCornerShape(12.dp)), Alignment.Center) {
                                            Text(cat.icon, fontSize = 24.sp)
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Text(cat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                // Top / All Categories
                item { 
                    SectionHeader(
                        title = "Emergency Guides", 
                        action = "View All", 
                        onAction = onViewAllCategories 
                    ) 
                }
                items(uiState.categories, key = { it.id }) { cat ->
                    EmergencyCard(
                        category = cat,
                        isBookmarked = uiState.bookmarkedIds.contains(cat.id),
                        onClick = { onCategoryClick(cat.id) },
                        onBookmark = { viewModel.toggleBookmark(cat.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).animateContentSize()
                    )
                }
            }
        }
    }
}
