package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.JarvisLanguage
import com.example.data.local.SecuritySettings
import com.example.device.BatteryTelemetry
import com.example.device.VoiceUiState
import com.example.ui.WeatherUiState
import com.example.ui.components.FirebasePreviewNoticeBanner
import com.example.ui.components.JarvisArcReactorOrb
import com.example.ui.components.JarvisGlassCard
import com.example.ui.components.TelemetryHeaderBar
import com.example.ui.theme.JarvisBorderBlue
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisElectricBlue
import com.example.ui.theme.JarvisSkyGlow
import com.example.ui.theme.JarvisSurface
import com.example.ui.theme.JarvisSurfaceElevated
import com.example.ui.theme.JarvisVoidBlack

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HudCoreScreen(
    clockTime: String,
    clockDate: String,
    battery: BatteryTelemetry,
    isOnline: Boolean,
    settings: SecuritySettings,
    voiceState: VoiceUiState,
    lastResponse: String,
    weatherState: WeatherUiState,
    isLiveGeminiEnabled: Boolean,
    onMicActivate: () -> Unit,
    onLanguageSelected: (JarvisLanguage) -> Unit,
    onToggleVoiceReplies: (Boolean) -> Unit,
    onSpeakReply: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onQuickCommand: (String) -> Unit,
    onOpenApp: (String, String) -> Unit,
    onRequestCall: () -> Unit,
    onRequestSms: () -> Unit,
    onRequestAlarm: () -> Unit,
    onOpenChatTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    var commandText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Futuristic Identity & Voice Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "J.A.R.V.I.S.",
                        style = MaterialTheme.typography.headlineMedium,
                        color = JarvisCyan
                    )
                    Text(
                        text = "JUST A RATHER VERY INTELLIGENT SYSTEM",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onToggleVoiceReplies(!settings.voiceRepliesEnabled) },
                    modifier = Modifier.testTag("toggle_voice_replies_btn")
                ) {
                    Icon(
                        imageVector = if (settings.voiceRepliesEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        contentDescription = if (settings.voiceRepliesEnabled) "Voice replies on" else "Voice replies muted",
                        tint = if (settings.voiceRepliesEnabled) JarvisCyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TelemetryHeaderBar(
                clockTime = clockTime,
                clockDate = clockDate,
                battery = battery,
                isOnline = isOnline
            )

            if (!isLiveGeminiEnabled) {
                FirebasePreviewNoticeBanner()
            }

            // Multilingual Quick Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = "Language selector",
                    tint = JarvisSkyGlow,
                    modifier = Modifier.size(18.dp)
                )
                JarvisLanguage.entries.forEach { lang ->
                    val selected = settings.selectedLanguage == lang
                    FilterChip(
                        selected = selected,
                        onClick = { onLanguageSelected(lang) },
                        label = {
                            Text(
                                text = "${lang.displayName} • ${lang.nativeLabel}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = JarvisCyan,
                            selectedLabelColor = JarvisVoidBlack,
                            containerColor = JarvisSurface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.testTag("lang_chip_${lang.code}")
                    )
                }
            }

            // Central Holographic JARVIS Orb + Mic
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                JarvisArcReactorOrb(
                    isListening = voiceState.isListening,
                    isSpeaking = voiceState.isSpeaking,
                    rmsLevel = voiceState.rmsLevel,
                    onMicClick = onMicActivate
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (voiceState.partialText.isNotBlank()) {
                        "\"${voiceState.partialText}\""
                    } else {
                        voiceState.statusNote
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (voiceState.isListening) JarvisCyan else JarvisSkyGlow,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Try saying: \"Hey Jarvis, open YouTube\" or ask anything in English / हिंदी / मराठी",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Quick Command Input Bar right on the HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commandText,
                    onValueChange = { commandText = it },
                    placeholder = { Text("Command JARVIS (e.g. Hey Jarvis, check battery)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisCyan,
                        unfocusedBorderColor = JarvisBorderBlue,
                        focusedContainerColor = JarvisSurface,
                        unfocusedContainerColor = JarvisSurface
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hud_command_input")
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JarvisCyan,
                    modifier = Modifier
                        .size(52.dp)
                        .clickable {
                            if (commandText.isNotBlank()) {
                                onQuickCommand(commandText)
                                commandText = ""
                            }
                        }
                        .testTag("hud_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send command",
                        tint = JarvisVoidBlack,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Latest JARVIS Output Card
            JarvisGlassCard(borderColor = JarvisElectricBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "JARVIS RESPONSE",
                        style = MaterialTheme.typography.titleSmall,
                        color = JarvisCyan
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (voiceState.isSpeaking) onStopSpeaking() else onSpeakReply(lastResponse)
                            }
                        ) {
                            Icon(
                                imageVector = if (voiceState.isSpeaking) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                contentDescription = if (voiceState.isSpeaking) "Stop speech" else "Read reply aloud",
                                tint = JarvisSkyGlow
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = JarvisSurfaceElevated,
                            modifier = Modifier
                                .height(48.dp)
                                .clickable(onClick = onOpenChatTab)
                        ) {
                            Text(
                                text = "Full Chat",
                                style = MaterialTheme.typography.labelLarge,
                                color = JarvisCyan,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = lastResponse,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Live Weather Summary Pill
            if (weatherState is WeatherUiState.Success) {
                JarvisGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.WbSunny,
                                contentDescription = "Weather",
                                tint = JarvisCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${weatherState.snapshot.locationLabel} • ${weatherState.snapshot.conditionText}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Humidity ${weatherState.snapshot.humidityPercent}% • Wind ${weatherState.snapshot.windKmh} km/h",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "${weatherState.snapshot.temperatureC}°C",
                            style = MaterialTheme.typography.headlineSmall,
                            color = JarvisCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Beginner-Friendly One-Tap Quick Controls
            Text(
                text = "QUICK MOBILE ACTIONS",
                style = MaterialTheme.typography.titleSmall,
                color = JarvisSkyGlow
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 3
            ) {
                HudActionTile(
                    icon = Icons.Filled.PlayCircle,
                    label = "YouTube",
                    onClick = { onOpenApp("YouTube", "youtube") },
                    modifier = Modifier.weight(1f)
                )
                HudActionTile(
                    icon = Icons.Filled.CameraAlt,
                    label = "Camera",
                    onClick = { onOpenApp("Camera", "camera") },
                    modifier = Modifier.weight(1f)
                )
                HudActionTile(
                    icon = Icons.Filled.Settings,
                    label = "Settings",
                    onClick = { onOpenApp("Settings", "settings") },
                    modifier = Modifier.weight(1f)
                )
                HudActionTile(
                    icon = Icons.Filled.Call,
                    label = "Call",
                    onClick = onRequestCall,
                    modifier = Modifier.weight(1f)
                )
                HudActionTile(
                    icon = Icons.Filled.Sms,
                    label = "Send SMS",
                    onClick = onRequestSms,
                    modifier = Modifier.weight(1f)
                )
                HudActionTile(
                    icon = Icons.Filled.Alarm,
                    label = "Set Alarm",
                    onClick = onRequestAlarm,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HudActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(68.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = JarvisSurface,
        border = BorderStroke(1.dp, JarvisBorderBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = JarvisCyan,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
