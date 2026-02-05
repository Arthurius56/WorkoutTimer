package com.workout.timer.ui.screens.settings

import android.media.ToneGenerator
import android.media.AudioManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.getSystemService
import androidx.navigation.NavController
import com.workout.timer.data.preferences.UserPreferences
import com.workout.timer.ui.navigation.Screen
import com.workout.timer.ui.theme.ThemeColors
import com.workout.timer.ui.theme.customColors
import kotlinx.coroutines.launch

data class ColorOption(
    val name: String,
    val primaryColor: Color,
    val accentColor: Color
)

data class SoundOption(
    val id: Int,
    val name: String,
    val description: String
)

val colorOptions = listOf(
    ColorOption("Blau & Orange", ThemeColors.BluePrimary, ThemeColors.BlueAccent),
    ColorOption("Lila & Pink", ThemeColors.PurplePrimary, ThemeColors.PurpleAccent),
    ColorOption("Gr\u00fcn & Gelb", ThemeColors.GreenPrimary, ThemeColors.GreenAccent),
    ColorOption("Rot & T\u00fcrkis", ThemeColors.RedPrimary, ThemeColors.RedAccent)
)

val soundOptions = listOf(
    SoundOption(0, "Klassik-Beep", "Der Standard-Timer-Sound"),
    SoundOption(1, "Deep-Beep", "Tiefe, unaufdringliche Frequenz"),
    SoundOption(2, "Zen-Gong", "Angenehmer, ausklingender Ton"),
    SoundOption(3, "Synth-Beep", "Moderner, technischer Sound"),
    SoundOption(4, "Lautlos", "Nur visuelle Anzeige")
)

val colorPalette = listOf(
    Color(0xFF1976D2), Color(0xFF7E57C2), Color(0xFF43A047), Color(0xFFE53935),
    Color(0xFFFF6F00), Color(0xFFFFB300), Color(0xFF00ACC1), Color(0xFFFF4081),
    Color(0xFF5E35B1), Color(0xFF00897B), Color(0xFFD32F2F), Color(0xFFFFA726)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()
    val customColors = MaterialTheme.customColors
    
    val currentPrimaryColorValue by userPreferences.primaryColor.collectAsState(initial = null)
    val currentAccentColorValue by userPreferences.accentColor.collectAsState(initial = null)
    val currentSoundType by userPreferences.soundType.collectAsState(initial = 0)
    val vibrateEnabled by userPreferences.vibrateEnabled.collectAsState(initial = false)
    val darkModeEnabled by userPreferences.darkModeEnabled.collectAsState(initial = false)
    
    val currentPrimaryColor = currentPrimaryColorValue?.let { Color(it.toULong()) } ?: ThemeColors.BluePrimary
    val currentAccentColor = currentAccentColorValue?.let { Color(it.toULong()) } ?: ThemeColors.BlueAccent
    
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_ALARM, 100) }
    val vibrator = remember { context.getSystemService<Vibrator>() }
    var showCustomColorPicker by remember { mutableStateOf(false) }
    
    DisposableEffect(Unit) {
        onDispose { toneGenerator.release() }
    }
    
    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(customColors.primaryGradient)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Zur\u00fcck", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Einstellungen", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text("Farbschema", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            
            items(colorOptions) { option ->
                ColorThemeCard(
                    option = option,
                    isSelected = option.primaryColor == currentPrimaryColor && option.accentColor == currentAccentColor,
                    onClick = {
                        scope.launch {
                            userPreferences.savePrimaryColor(option.primaryColor.value.toLong())
                            userPreferences.saveAccentColor(option.accentColor.value.toLong())
                        }
                    }
                )
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { showCustomColorPicker = !showCustomColorPicker },
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(Icons.Default.Palette, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Farbauswahl", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Individuelle Farbauswahl", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                    
                    if (showCustomColorPicker) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Prim\u00e4rfarbe", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(colorPalette) { color ->
                                    Box(
                                        modifier = Modifier.size(50.dp).clip(CircleShape).background(color)
                                            .border(if (color == currentPrimaryColor) 4.dp else 0.dp, Color.White, CircleShape)
                                            .clickable {
                                                scope.launch { userPreferences.savePrimaryColor(color.value.toLong()) }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (color == currentPrimaryColor) {
                                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                }
                            }
                            
                            Divider()
                            
                            Text("Akzentfarbe", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(colorPalette) { color ->
                                    Box(
                                        modifier = Modifier.size(50.dp).clip(CircleShape).background(color)
                                            .border(if (color == currentAccentColor) 4.dp else 0.dp, Color.White, CircleShape)
                                            .clickable {
                                                scope.launch { userPreferences.saveAccentColor(color.value.toLong()) }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (color == currentAccentColor) {
                                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Warnsignal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            
            items(soundOptions) { option ->
                SoundOptionCard(
                    option = option,
                    isSelected = currentSoundType == option.id,
                    onClick = {
                        scope.launch { userPreferences.saveSoundType(option.id) }
                        playSound(option.id, toneGenerator)
                    }
                )
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Vibrieren", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Zus\u00e4tzlich zum Sound vibrieren", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        
                        Switch(
                            checked = vibrateEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch { userPreferences.saveVibrateEnabled(enabled) }
                                if (enabled) {
                                    vibrator?.let {
                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                            it.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
                                        } else {
                                            @Suppress("DEPRECATION")
                                            it.vibrate(200)
                                        }
                                    }
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = customColors.accentColor,
                                checkedTrackColor = customColors.accentColor.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
            
            // Dark Mode Toggle
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dunkler Modus", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Dunkles Design aktivieren", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        
                        Switch(
                            checked = darkModeEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch { userPreferences.saveDarkMode(enabled) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = customColors.accentColor,
                                checkedTrackColor = customColors.accentColor.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
            
            // Erinnerungen Button
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Weitere Einstellungen", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { navController.navigate(Screen.Reminders.route) },
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(Icons.Default.Notifications, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Erinnerungen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Trainings-Benachrichtigungen einrichten", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                }
            }
            
            item {
                Text("Hinweis", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Farb\u00e4nderungen werden beim n\u00e4chsten App-Start vollst\u00e4ndig sichtbar. Sound-Einstellungen werden sofort angewendet.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

fun playSound(soundType: Int, toneGenerator: ToneGenerator) {
    try {
        when (soundType) {
            0 -> toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
            1 -> toneGenerator.startTone(ToneGenerator.TONE_DTMF_0, 400)
            2 -> toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 500)
            3 -> toneGenerator.startTone(ToneGenerator.TONE_DTMF_S, 200)
            4 -> { }
        }
    } catch (e: Exception) { }
}

@Composable
fun ColorThemeCard(option: ColorOption, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(option.primaryColor).border(2.dp, Color.White, CircleShape))
                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(option.accentColor).border(2.dp, Color.White, CircleShape))
                }
                Column {
                    Text(option.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Prim\u00e4r & Akzent", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
            if (isSelected) {
                Icon(Icons.Default.Check, "Ausgew\u00e4hlt", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun SoundOptionCard(option: SoundOption, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(option.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(option.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            if (isSelected) {
                Icon(Icons.Default.Check, "Ausgew\u00e4hlt", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
        }
    }
}
