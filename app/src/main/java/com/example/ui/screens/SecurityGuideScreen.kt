package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.SecuritySettings
import com.example.ui.components.JarvisGlassCard
import com.example.ui.theme.JarvisAmber
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisSkyGlow
import com.example.ui.theme.JarvisVoidBlack

@Composable
fun SecurityGuideScreen(
    settings: SecuritySettings,
    hasMicPermission: Boolean,
    hasLocationPermission: Boolean,
    isLiveGeminiEnabled: Boolean,
    onToggleConfirmCall: (Boolean) -> Unit,
    onToggleConfirmSms: (Boolean) -> Unit,
    onToggleConfirmOpenApp: (Boolean) -> Unit,
    onToggleConfirmDelete: (Boolean) -> Unit,
    onRequestMicPermission: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenSystemAppSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                text = "SECURITY & ANDROID GUIDE",
                style = MaterialTheme.typography.headlineSmall,
                color = JarvisCyan
            )

            // 1. Beginner Voice Quick-Start
            JarvisGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = JarvisCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("BEGINNER QUICK-START", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "1. Tap the glowing center microphone on the Core screen.\n" +
                        "2. Say \"Hey Jarvis\" followed by any command:\n" +
                        "   • \"Hey Jarvis, open YouTube\" / \"open Camera\" / \"open Settings\"\n" +
                        "   • \"Hey Jarvis, set alarm for 7:30 AM\"\n" +
                        "   • \"Hey Jarvis, check battery\" / \"what is the weather\"\n" +
                        "   • \"Hey Jarvis, remind me to study math at 6 PM\"\n" +
                        "3. Switch between English, हिंदी, and मराठी anytime at the top.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // 2. Security & Confirmation Controls
            JarvisGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = JarvisCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("ACTION CONFIRMATION GUARDRAILS", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                }
                Spacer(Modifier.height(8.dp))
                SecurityToggleRow(
                    title = "Confirm before Phone Calls",
                    subtitle = "Always show dialer confirmation dialog first",
                    checked = settings.confirmBeforeCall,
                    onCheckedChange = onToggleConfirmCall,
                    testTag = "toggle_confirm_call"
                )
                SecurityToggleRow(
                    title = "Confirm before SMS",
                    subtitle = "Review recipient and text before launching SMS app",
                    checked = settings.confirmBeforeSms,
                    onCheckedChange = onToggleConfirmSms,
                    testTag = "toggle_confirm_sms"
                )
                SecurityToggleRow(
                    title = "Confirm before Opening Apps",
                    subtitle = "Ask permission before launching external apps/settings",
                    checked = settings.confirmBeforeOpenApp,
                    onCheckedChange = onToggleConfirmOpenApp,
                    testTag = "toggle_confirm_open_app"
                )
                SecurityToggleRow(
                    title = "Confirm before Deleting Data",
                    subtitle = "Require confirmation to clear chats or delete reminders",
                    checked = settings.confirmBeforeDelete,
                    onCheckedChange = onToggleConfirmDelete,
                    testTag = "toggle_confirm_delete"
                )
            }

            // 3. Runtime Android Permissions
            JarvisGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = JarvisCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("ANDROID PERMISSIONS", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                }
                Spacer(Modifier.height(8.dp))
                PermissionStatusRow(
                    label = "Microphone (Speech Recognition)",
                    granted = hasMicPermission,
                    onRequest = onRequestMicPermission
                )
                Spacer(Modifier.height(8.dp))
                PermissionStatusRow(
                    label = "Approximate Location (Local Weather)",
                    granted = hasLocationPermission,
                    onRequest = onRequestLocationPermission
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenSystemAppSettings,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Manage Permissions in Android Settings")
                }
            }

            // 4. API Key & Privacy Architecture
            JarvisGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = JarvisCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("API KEY & PRIVACY ARCHITECTURE", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isLiveGeminiEnabled) {
                        "Live Gemini AI is secured via Firebase AI Logic and Firebase App Check. Zero hardcoded API keys exist in this APK."
                    } else {
                        "No API keys are hardcoded or stored in this APK. AI responses currently run in Sample AI Preview mode because Firebase setup was declined; enabling Firebase AI Logic connects live Gemini securely through App Check."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // 5. Explicit Explanation of Android Native Services Required
            JarvisGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Android, contentDescription = null, tint = JarvisCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("WHICH FEATURES REQUIRE AN ANDROID NATIVE SERVICE?", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Working Natively In-App Now:\n" +
                        "• Voice Input & Replies: Android SpeechRecognizer & TextToSpeech (requires Microphone permission).\n" +
                        "• Device Info: BatteryManager (battery %), system clock, ConnectivityManager.\n" +
                        "• App & System Intents: Launches YouTube, Chrome, Camera, Alarm Clock, Dialer (confirmation), SMS Composer (confirmation), Settings, and Web Search.\n" +
                        "• Document Picker: Android Storage Access Framework (zero broad storage permission).\n\n" +
                        "Requires Dedicated Android Background / System Services:\n" +
                        "• Always-On \"Hey Jarvis\" Wake Word (when screen is off): Requires a dedicated Android Foreground Service + hotword DSP / VoiceInteractionService.\n" +
                        "• Hands-Free Screen Reading or Auto-Tapping inside Other Apps: Requires an Android AccessibilityService explicitly enabled by the user in System Settings.\n" +
                        "• Silent Call / Direct Background SMS without opening Dialer/Messages: Restricted by Android & Google Play policy unless the app is set as the device's default Phone/SMS handler.\n" +
                        "• Live YouTube/Facebook Account Analytics & Auto-Posting: Requires user-authorized OAuth 2.0 tokens via YouTube Data API / Meta Graph API.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SecurityToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun PermissionStatusRow(
    label: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (granted) JarvisEmerald else JarvisAmber,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = if (granted) "Granted" else "Not granted yet",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) JarvisEmerald else JarvisAmber
                )
            }
        }
        if (!granted) {
            Button(
                onClick = onRequest,
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisVoidBlack)
            ) {
                Text("Grant")
            }
        } else {
            Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = JarvisSkyGlow)
        }
    }
}
