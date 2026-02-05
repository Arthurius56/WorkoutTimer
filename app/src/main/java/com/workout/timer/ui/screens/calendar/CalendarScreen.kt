package com.workout.timer.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.workout.timer.data.entities.CompletedWorkout
import com.workout.timer.ui.theme.customColors
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: CalendarViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val customColors = MaterialTheme.customColors
    val selectedDate by viewModel.selectedDate.collectAsState()
    val scrollState = rememberScrollState()

    // Refresh calendar data bei jedem Öffnen des Tabs
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }
    
    LaunchedEffect(selectedDate) {
        if (selectedDate != null && uiState.workoutsOnSelectedDate.isNotEmpty()) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }
    
    Scaffold(
        topBar = {
            Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(customColors.primaryGradient)) {
                Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp), verticalArrangement = Arrangement.Center) {
                    Text("Trainingskalender", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${uiState.completedThisMonth} Trainingseinheiten diesen Monat", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(scrollState).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.previousMonth() }) {
                        Icon(Icons.Default.ChevronLeft, "Vorheriger Monat", tint = customColors.primaryColor)
                    }
                    Text(
                        text = uiState.currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.GERMAN)),
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { viewModel.nextMonth() }) {
                        Icon(Icons.Default.ChevronRight, "N\u00e4chster Monat", tint = customColors.primaryColor)
                    }
                }
            }
            
            Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So").forEach { day ->
                            Text(day, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val daysInMonth = getDaysInMonth(uiState.currentMonth)
                    val firstDayOfWeek = getFirstDayOfWeek(uiState.currentMonth)
                    val totalCells = ((daysInMonth + firstDayOfWeek - 1) / 7 + 1) * 7
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7), modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(totalCells) { index ->
                            val day = index - firstDayOfWeek + 2
                            if (day in 1..daysInMonth) {
                                val date = LocalDate.of(uiState.currentMonth.year, uiState.currentMonth.month, day)
                                val hasWorkout = uiState.completedDates.contains(date)
                                val isToday = date == LocalDate.now()
                                val isSelected = date == selectedDate
                                CalendarDayCell(day, hasWorkout, isToday, isSelected, customColors) { viewModel.selectDate(date) }
                            } else {
                                Box(modifier = Modifier.size(40.dp))
                            }
                        }
                    }
                }
            }
            
            selectedDate?.let { date ->
                val workoutsOnDate = uiState.workoutsOnSelectedDate
                if (workoutsOnDate.isNotEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = date.format(DateTimeFormatter.ofPattern("dd. MMMM yyyy", Locale.GERMAN)),
                                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${workoutsOnDate.size} Training${if (workoutsOnDate.size != 1) "s" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            workoutsOnDate.forEach { workout ->
                                CompletedWorkoutItem(workout, customColors) { viewModel.showDeleteDialog(workout) }
                                if (workout != workoutsOnDate.last()) {
                                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    val workoutToDelete by viewModel.workoutToDelete.collectAsState()
    workoutToDelete?.let { workout ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelDelete() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                    Text("Training l\u00f6schen?")
                }
            },
            text = { Text("M\u00f6chtest du \"${workout.sessionName}\" vom ${formatDate(workout.completedAt)} wirklich l\u00f6schen?") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmDelete() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("L\u00f6schen") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelDelete() }) { Text("Abbrechen") }
            }
        )
    }
}

@Composable
fun CompletedWorkoutItem(workout: CompletedWorkout, customColors: com.workout.timer.ui.theme.CustomColors, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = customColors.accentColor, modifier = Modifier.size(24.dp))
            Column {
                Text(workout.sessionName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(formatTimestamp(workout.completedAt), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, "L\u00f6schen", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun CalendarDayCell(day: Int, hasWorkout: Boolean, isToday: Boolean, isSelected: Boolean, 
                     customColors: com.workout.timer.ui.theme.CustomColors, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(40.dp).clip(CircleShape)
            .background(when {
                isSelected -> customColors.primaryColor
                isToday -> customColors.accentColor.copy(alpha = 0.2f)
                hasWorkout -> customColors.accentColor.copy(alpha = 0.1f)
                else -> Color.Transparent
            })
            .border(if (isToday && !isSelected) 2.dp else 0.dp, customColors.accentColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.toString(), style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (hasWorkout) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    isSelected -> Color.White
                    hasWorkout -> customColors.accentColor
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
            if (hasWorkout && !isSelected) {
                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(customColors.accentColor))
            }
        }
    }
}

fun getDaysInMonth(yearMonth: YearMonth) = yearMonth.lengthOfMonth()
fun getFirstDayOfWeek(yearMonth: YearMonth) = yearMonth.atDay(1).dayOfWeek.value

fun formatTimestamp(timestamp: Long): String {
    val instant = java.time.Instant.ofEpochMilli(timestamp)
    return instant.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
}

fun formatDate(timestamp: Long): String {
    val instant = java.time.Instant.ofEpochMilli(timestamp)
    return instant.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
}
