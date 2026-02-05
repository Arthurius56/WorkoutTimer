package com.workout.timer.ui.screens.player

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.workout.timer.ui.theme.customColors
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    sessionId: Long,
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: PlayerViewModel = viewModel(
        factory = PlayerViewModelFactory(
            sessionId = sessionId,
            application = context.applicationContext as android.app.Application
        )
    )
    
    val uiState by viewModel.uiState.collectAsState()
    val customColors = MaterialTheme.customColors
    
    val pulseAnimation = rememberInfiniteTransition(label = "pulse")
    val scale by pulseAnimation.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (uiState.isTransition) customColors.accentGradient else customColors.primaryGradient
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.Default.Close, "Schlie\u00dfen", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Text(
                    text = uiState.sessionName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Box(modifier = Modifier.size(48.dp))
            }
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Box(
                    modifier = Modifier.size(280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 12.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        
                        drawCircle(
                            color = Color.White.copy(alpha = 0.2f),
                            radius = diameter / 2,
                            style = Stroke(width = strokeWidth)
                        )
                        
                        val progress = if (uiState.totalSeconds > 0) {
                            uiState.remainingSeconds.toFloat() / uiState.totalSeconds.toFloat()
                        } else 0f
                        
                        val sweepAngle = 360f * (1f - progress)
                        
                        drawArc(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White, Color.White.copy(alpha = 0.8f))
                            ),
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formatTime(uiState.remainingSeconds),
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (uiState.isTransition) "PAUSE" else "AKTIV",
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (uiState.isTransition) "N\u00c4CHSTE \u00dcBUNG" else "AKTUELLE \u00dcBUNG",
                            style = MaterialTheme.typography.labelMedium,
                            color = customColors.primaryColor.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.currentExerciseName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        if (uiState.nextExerciseName != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = customColors.accentColor.copy(alpha = 0.6f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Danach",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = uiState.nextExerciseName ?: "",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
                
                ProgressBar(
                    current = uiState.currentExerciseIndex + 1,
                    total = uiState.totalExercises,
                    customColors = customColors
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(
                    onClick = { viewModel.skipExercise() },
                    containerColor = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(Icons.Default.SkipNext, "\u00dcberspringen", tint = customColors.primaryColor, modifier = Modifier.size(32.dp))
                }
                
                FloatingActionButton(
                    onClick = { viewModel.togglePause() },
                    containerColor = Color.White,
                    modifier = Modifier.size(80.dp)
                ) {
                    Icon(
                        if (uiState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        if (uiState.isPaused) "Fortsetzen" else "Pause",
                        tint = customColors.primaryColor,
                        modifier = Modifier.size(40.dp)
                    )
                }
                
                FloatingActionButton(
                    onClick = {
                        viewModel.stopWorkout()
                        navController.navigateUp()
                    },
                    containerColor = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(Icons.Default.Stop, "Stoppen", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(32.dp))
                }
            }
        }
    }
    
    if (uiState.isCompleted) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.CheckCircle, null, tint = customColors.accentColor)
                    Text("Trainingseinheit abgeschlossen!")
                }
            },
            text = { Text("Gro\u00dfartig! Du hast dein Training erfolgreich beendet.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.finishWorkout()
                        navController.navigateUp()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = customColors.primaryColor)
                ) {
                    Text("Abschließen")
                }
            }
        )
    }
}

@Composable
fun ProgressBar(current: Int, total: Int, customColors: com.workout.timer.ui.theme.CustomColors) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "\u00dcbung $current von $total",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.9f),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = if (total > 0) current.toFloat() / total.toFloat() else 0f,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.3f)
        )
    }
}

fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%d:%02d", mins, secs)
}
