package com.example.ui.screens

import android.provider.Settings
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiReplyResult
import com.example.data.ai.ImageLabPreviewResult
import com.example.data.local.ReminderEntity
import com.example.data.weather.CityCoordinate
import com.example.data.weather.WeatherRepository
import com.example.device.DocumentReadResult
import com.example.ui.WeatherUiState
import com.example.ui.components.FirebasePreviewNoticeBanner
import com.example.ui.components.JarvisGlassCard
import com.example.ui.theme.JarvisAmber
import com.example.ui.theme.JarvisBorderBlue
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisElectricBlue
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisSkyGlow
import com.example.ui.theme.JarvisSurface
import com.example.ui.theme.JarvisSurfaceElevated
import com.example.ui.theme.JarvisVoidBlack

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceToolsScreen(
    weatherState: WeatherUiState,
    selectedCity: CityCoordinate,
    reminders: List<ReminderEntity>,
    attachedDoc: DocumentReadResult?,
    codingReply: AiReplyResult?,
    isGeneratingCode: Boolean,
    imagePreview: ImageLabPreviewResult?,
    isGeneratingImage: Boolean,
    isLiveGeminiEnabled: Boolean,
    onOpenApp: (String, String) -> Unit,
    onOpenSettings: (String, String) -> Unit,
    onRequestCall: (String) -> Unit,
    onRequestSms: (String, String) -> Unit,
    onSetAlarm: (Int, Int, String) -> Unit,
    onAddReminder: (String, String) -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onSelectCity: (CityCoordinate) -> Unit,
    onUseDeviceLocationWeather: () -> Unit,
    onWebSearch: (String) -> Unit,
    onPickDocument: () -> Unit,
    onAnalyzeDocument: (String) -> Unit,
    onRunCodingAssistant: (String, String) -> Unit,
    onPreviewImageGen: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var phoneInput by remember { mutableStateOf("") }
    var smsTextInput by remember { mutableStateOf("") }
    var alarmHour by remember { mutableIntStateOf(7) }
    var alarmMin by remember { mutableIntStateOf(30) }
    var alarmLabel by remember { mutableStateOf("JARVIS Wake-up") }
    var reminderTitle by remember { mutableStateOf("") }
    var reminderTime by remember { mutableStateOf("Today") }
    var webQuery by remember { mutableStateOf("") }
    var docQuestion by remember { mutableStateOf("Summarize key points") }
    var codeLang by remember { mutableStateOf("Kotlin") }
    var codePrompt by remember { mutableStateOf("") }
    var imagePrompt by remember { mutableStateOf("") }
    var imageStyle by remember { mutableStateOf("Holographic Sci-Fi") }

    val clipboard = LocalClipboardManager.current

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
            Text(
                text = "MOBILE ASSISTANT & SMART TOOLS",
                style = MaterialTheme.typography.headlineSmall,
                color = JarvisCyan
            )

            // 1. Native App Launchers & Phone Settings
            JarvisGlassCard {
                Text("APP & SETTINGS LAUNCHER", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = { onOpenApp("YouTube", "youtube") }) {
                        Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("YouTube")
                    }
                    OutlinedButton(onClick = { onOpenApp("Google Chrome", "chrome") }) {
                        Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Chrome")
                    }
                    OutlinedButton(onClick = { onOpenApp("Camera", "camera") }) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera")
                    }
                    OutlinedButton(onClick = { onOpenSettings("Device Settings", Settings.ACTION_SETTINGS) }) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Settings")
                    }
                    OutlinedButton(onClick = { onOpenSettings("Wi-Fi Settings", Settings.ACTION_WIFI_SETTINGS) }) {
                        Icon(Icons.Filled.Wifi, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Wi-Fi")
                    }
                    OutlinedButton(onClick = { onOpenSettings("Bluetooth Settings", Settings.ACTION_BLUETOOTH_SETTINGS) }) {
                        Icon(Icons.Filled.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bluetooth")
                    }
                }
            }

            // 2. Confirmed Call & SMS
            JarvisGlassCard {
                Text("SAFE CALL & SMS (ALWAYS CONFIRMS)", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = smsTextInput,
                    onValueChange = { smsTextInput = it },
                    label = { Text("SMS Message (optional for Call)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onRequestCall(phoneInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisVoidBlack),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Dial Call")
                    }
                    OutlinedButton(
                        onClick = { onRequestSms(phoneInput, smsTextInput) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Draft SMS")
                    }
                }
            }

            // 3. Native Alarm & Personal Productivity Reminders
            JarvisGlassCard {
                Text("ALARMS & PRODUCTIVITY REMINDERS", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { alarmHour = (alarmHour + 1) % 24 }) {
                        Text("Hr: %02d".format(alarmHour))
                    }
                    OutlinedButton(onClick = { alarmMin = (alarmMin + 15) % 60 }) {
                        Text("Min: %02d".format(alarmMin))
                    }
                    Button(
                        onClick = { onSetAlarm(alarmHour, alarmMin, alarmLabel) },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisElectricBlue, contentColor = JarvisVoidBlack),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Set Alarm")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = reminderTitle,
                        onValueChange = { reminderTitle = it },
                        label = { Text("New task or reminder") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (reminderTitle.isNotBlank()) {
                                onAddReminder(reminderTitle, reminderTime)
                                reminderTitle = ""
                            }
                        },
                        modifier = Modifier.testTag("add_reminder_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add reminder", tint = JarvisCyan)
                    }
                }
                if (reminders.isEmpty()) {
                    Text(
                        text = "No reminders saved yet. Add a task above or say \"Remind me to...\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    reminders.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onToggleReminder(item) }) {
                                Icon(
                                    imageVector = if (item.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                    contentDescription = "Toggle reminder",
                                    tint = if (item.isCompleted) JarvisEmerald else JarvisSkyGlow
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = "${item.category} • ${item.timeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteReminder(item) }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete reminder",
                                    tint = JarvisCrimson
                                )
                            }
                        }
                    }
                }
            }

            // 4. Live Weather (Open-Meteo Real REST API)
            JarvisGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("LIVE WEATHER TELEMETRY", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                    OutlinedButton(onClick = onUseDeviceLocationWeather) {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Use GPS")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeatherRepository.presetCities.forEach { city ->
                        FilterChip(
                            selected = selectedCity.name == city.name,
                            onClick = { onSelectCity(city) },
                            label = { Text(city.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = JarvisCyan,
                                selectedLabelColor = JarvisVoidBlack,
                                containerColor = JarvisSurfaceElevated
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                when (weatherState) {
                    is WeatherUiState.Loading -> CircularProgressIndicator(color = JarvisCyan, modifier = Modifier.size(24.dp))
                    is WeatherUiState.Error -> Text(weatherState.message, color = JarvisAmber, style = MaterialTheme.typography.bodySmall)
                    is WeatherUiState.Success -> {
                        val s = weatherState.snapshot
                        Text(
                            text = "${s.locationLabel}: ${s.temperatureC}°C (Feels like ${s.feelsLikeC}°C) • ${s.conditionText}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Humidity: ${s.humidityPercent}%  |  Wind: ${s.windKmh} km/h",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 5. Web Search & Document Assistant
            JarvisGlassCard {
                Text("WEB SEARCH & DOCUMENT ASSISTANT", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = webQuery,
                        onValueChange = { webQuery = it },
                        label = { Text("Search the web") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onWebSearch(webQuery) },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisVoidBlack)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = "Search web")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = onPickDocument, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (attachedDoc == null) "Pick Document (SAF — No Broad Storage Permission)" else "Selected: ${attachedDoc.fileName}")
                }
                if (attachedDoc != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = attachedDoc.previewText.take(240),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = docQuestion,
                            onValueChange = { docQuestion = it },
                            label = { Text("Ask about this file") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = { onAnalyzeDocument(docQuestion) }) {
                            Text("Analyze")
                        }
                    }
                }
            }

            // 6. AI Coding Assistant & AI Image Lab
            JarvisGlassCard {
                Text("AI CODING ASSISTANT", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                if (!isLiveGeminiEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FirebasePreviewNoticeBanner()
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Kotlin", "Python", "JavaScript", "C++", "SQL").forEach { lang ->
                        FilterChip(
                            selected = codeLang == lang,
                            onClick = { codeLang = lang },
                            label = { Text(lang) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = codePrompt,
                    onValueChange = { codePrompt = it },
                    label = { Text("Describe the code or bug fix you need") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onRunCodingAssistant(codeLang, codePrompt) },
                    enabled = !isGeneratingCode && codePrompt.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisVoidBlack)
                ) {
                    Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isGeneratingCode) "Generating..." else "Generate Code Preview")
                }
                if (codingReply != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = JarvisVoidBlack,
                        border = BorderStroke(1.dp, JarvisBorderBlue)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = codingReply.text,
                                style = MaterialTheme.typography.labelMedium,
                                color = JarvisSkyGlow
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(codingReply.text)) }) {
                                Text("Copy Code")
                            }
                        }
                    }
                }
            }

            JarvisGlassCard {
                Text("AI IMAGE STUDIO", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                Spacer(modifier = Modifier.height(6.dp))
                if (!isLiveGeminiEnabled) {
                    FirebasePreviewNoticeBanner()
                    Spacer(modifier = Modifier.height(8.dp))
                }
                OutlinedTextField(
                    value = imagePrompt,
                    onValueChange = { imagePrompt = it },
                    label = { Text("Describe image to generate") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Holographic Sci-Fi", "Photorealistic", "3D Render", "Anime Tech").forEach { style ->
                        FilterChip(
                            selected = imageStyle == style,
                            onClick = { imageStyle = style },
                            label = { Text(style) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onPreviewImageGen(imagePrompt, imageStyle) },
                    enabled = !isGeneratingImage,
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisElectricBlue, contentColor = JarvisVoidBlack)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Prepare AI Image Prompt")
                }
                if (imagePreview != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = imagePreview.enhancedPrompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisCyan
                    )
                    Text(
                        text = imagePreview.requiresFirebaseMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisAmber,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
