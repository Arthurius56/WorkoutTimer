package com.workout.timer.ui.screens.statistics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.workout.timer.ui.theme.customColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val customColors = MaterialTheme.customColors

    // Refresh bei jedem Öffnen des Tabs
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(customColors.primaryGradient)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Statistiken", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        if (uiState.showWeekView) "Diese Woche" else "Diesen Monat",
                        fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.toggleView() },
                containerColor = customColors.accentColor
            ) {
                Icon(
                    if (uiState.showWeekView) Icons.Default.CalendarMonth else Icons.Default.CalendarViewWeek,
                    if (uiState.showWeekView) "Monat anzeigen" else "Woche anzeigen",
                    tint = Color.White
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ─── Streak-Zeile ───
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = customColors.accentColor.copy(alpha = 0.12f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔥", fontSize = 22.sp)
                        Text(uiState.currentStreak.toString(), fontSize = 36.sp, fontWeight = FontWeight.Bold, color = customColors.accentColor)
                        Text("Aktuell", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = customColors.primaryColor.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🏆", fontSize = 22.sp)
                        Text(uiState.longestStreak.toString(), fontSize = 36.sp, fontWeight = FontWeight.Bold, color = customColors.primaryColor)
                        Text("Rekord", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
            }

            // ─── Übungen + Zeit ───
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = customColors.primaryColor.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            (if (uiState.showWeekView) uiState.weekTotal else uiState.monthTotal).toString(),
                            fontSize = 40.sp, fontWeight = FontWeight.Bold, color = customColors.primaryColor
                        )
                        Text("Übungen", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Divider(modifier = Modifier.fillMaxHeight().width(1.dp).padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${if (uiState.showWeekView) uiState.weekTotalMinutes else uiState.monthTotalMinutes} min",
                            fontSize = 40.sp, fontWeight = FontWeight.Bold, color = customColors.accentColor
                        )
                        Text("Gesamtzeit", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
            }

            // ─── Balkendiagramm ───
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        if (uiState.showWeekView) "Wochenübersicht" else "Monatsübersicht",
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BarChart(
                        data = if (uiState.showWeekView) uiState.weekStats else uiState.monthStats,
                        customColors = customColors
                    )
                }
            }

            // ─── Info ───
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.size(16.dp).background(customColors.accentColor, RoundedCornerShape(4.dp)))
                        Text(
                            "Übungen pro Tag. Zeit geschätzt (3 min/Übung). Streak = aufeinanderfolgende Trainingstage.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

// ─── BarChart: nutzt nur Compose-Text, kein Canvas-drawText ───
@Composable
fun BarChart(
    data: List<DayStats>,
    customColors: com.workout.timer.ui.theme.CustomColors
) {
    val maxValue = data.maxOfOrNull { it.exerciseCount } ?: 1
    val isWeekView = data.size <= 7

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(220.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isWeekView) 6.dp else 3.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEach { day ->
                val animatedHeight by animateFloatAsState(
                    targetValue = if (maxValue > 0) day.exerciseCount.toFloat() / maxValue else 0f,
                    animationSpec = tween(800),
                    label = "bar_${day.label}"
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    // Zahl über dem Balken
                    if (day.exerciseCount > 0) {
                        Text(
                            day.exerciseCount.toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = customColors.accentColor
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))

                    // Balken selbst
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(animatedHeight)
                                .background(customColors.accentColor, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Labels unter den Balken
        Row(
            modifier = Modifier.fillMaxWidth().height(20.dp).padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isWeekView) 6.dp else 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            data.forEachIndexed { index, day ->
                val showLabel = if (isWeekView) true else {
                    val n = day.label.toIntOrNull() ?: 0
                    n == 1 || n % 5 == 0
                }
                Text(
                    text = if (showLabel) day.label else "",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = if (isWeekView) 12.sp else 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    softWrap = false
                )
            }
        }
    }
}
