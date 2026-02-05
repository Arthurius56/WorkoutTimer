package com.workout.timer.ui.screens.sessionlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.workout.timer.data.entities.WorkoutSession
import com.workout.timer.ui.navigation.Screen
import com.workout.timer.ui.screens.sessionlist.SortOrder
import com.workout.timer.ui.theme.customColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionListScreen(navController: NavController, viewModel: SessionListViewModel = viewModel()) {
    val sessions by viewModel.sessions.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val customColors = MaterialTheme.customColors
    
    var showSortMenu by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(customColors.primaryGradient)) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Trainingseinheiten", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            when (sortOrder) {
                                SortOrder.RECENT -> "Zuletzt erstellt"
                                SortOrder.ALPHABETICAL -> "Alphabetisch"
                                SortOrder.FAVORITES -> "Favoriten zuerst"
                            },
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.Default.Sort, "Anordnung", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Zuletzt erstellt") },
                                    onClick = {
                                        viewModel.setSortOrder(SortOrder.RECENT)
                                        showSortMenu = false
                                    },
                                    leadingIcon = { 
                                        Icon(Icons.Default.AccessTime, null) 
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Alphabetisch") },
                                    onClick = {
                                        viewModel.setSortOrder(SortOrder.ALPHABETICAL)
                                        showSortMenu = false
                                    },
                                    leadingIcon = { 
                                        Icon(Icons.Default.SortByAlpha, null) 
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Favoriten zuerst") },
                                    onClick = {
                                        viewModel.setSortOrder(SortOrder.FAVORITES)
                                        showSortMenu = false
                                    },
                                    leadingIcon = { 
                                        Icon(Icons.Default.Star, null) 
                                    }
                                )
                            }
                        }
                        IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                            Icon(Icons.Default.Settings, "Einstellungen", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.SessionEditor.createRoute(0)) },
                containerColor = customColors.accentColor,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(Icons.Default.Add, "Neue Trainingseinheit", tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }
    ) { padding ->
        if (sessions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(Icons.Default.FitnessCenter, null, modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    Text("Noch keine Trainingseinheiten erstellt", style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text("Tippen Sie auf + um eine neue Trainingseinheit zu erstellen", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sessions) { session ->
                    SessionCard(
                        session = session,
                        customColors = customColors,
                        onStart = { navController.navigate(Screen.Player.createRoute(session.id)) },
                        onEdit = { navController.navigate(Screen.SessionEditor.createRoute(session.id)) },
                        onDelete = { viewModel.showDeleteDialog(session) },
                        onToggleFavorite = { viewModel.toggleFavorite(session) },
                        onDuplicate = { viewModel.duplicateSession(session) }
                    )
                }
            }
        }
    }
    
    val sessionToDelete by viewModel.sessionToDelete.collectAsState()
    sessionToDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelDelete() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                    Text("Trainingseinheit löschen?")
                }
            },
            text = { Text("Möchten Sie \"${session.name}\" wirklich löschen? Diese Aktion kann nicht rückgängig gemacht werden.") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmDelete() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Löschen") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelDelete() }) { Text("Abbrechen") }
            }
        )
    }
}

@Composable
fun SessionCard(
    session: WorkoutSession,
    customColors: com.workout.timer.ui.theme.CustomColors,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDuplicate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.width(8.dp).fillMaxHeight().background(customColors.accentColor))
            Column(modifier = Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Header mit Name + Favoriten-Stern
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        session.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (session.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            "Favorit",
                            tint = if (session.isFavorite) customColors.accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                
                // Notiz-Vorschau wenn vorhanden
                if (session.notes.isNotBlank()) {
                    Text(
                        session.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 2
                    )
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoChip(icon = Icons.Default.Timer, text = "${session.transitionDuration}s Pause", customColors)
                    InfoChip(icon = Icons.Default.Warning, text = "${session.warningBeforeEnd}s Warnung", customColors)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onStart,
                        colors = ButtonDefaults.buttonColors(containerColor = customColors.primaryColor),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Start", fontSize = 14.sp)
                    }
                    OutlinedButton(
                        onClick = onEdit,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDuplicate, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.ContentCopy, "Kopieren", tint = customColors.primaryColor, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.Delete, "Löschen", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun InfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, 
             customColors: com.workout.timer.ui.theme.CustomColors) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = customColors.accentColor.copy(alpha = 0.1f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, modifier = Modifier.size(16.dp), tint = customColors.accentColor)
            Text(text, style = MaterialTheme.typography.bodySmall, color = customColors.accentColor, fontWeight = FontWeight.Medium)
        }
    }
}
