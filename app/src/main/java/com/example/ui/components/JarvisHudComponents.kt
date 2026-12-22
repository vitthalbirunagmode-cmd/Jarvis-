package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.device.BatteryTelemetry
import com.example.ui.PendingConfirmation
import com.example.ui.theme.JarvisAmber
import com.example.ui.theme.JarvisBorderBlue
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDeepNavy
import com.example.ui.theme.JarvisElectricBlue
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisSkyGlow
import com.example.ui.theme.JarvisSurface
import com.example.ui.theme.JarvisVoidBlack
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JarvisHudBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        JarvisVoidBlack,
                        JarvisDeepNavy,
                        JarvisVoidBlack
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle holographic radial top glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        JarvisElectricBlue.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.25f),
                    radius = size.minDimension * 0.7f
                ),
                radius = size.minDimension * 0.7f,
                center = Offset(size.width * 0.5f, size.height * 0.25f)
            )
            // Subtle HUD grid lines
            val step = 48.dp.toPx()
            val gridColor = JarvisBorderBlue.copy(alpha = 0.14f)
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }
        content()
    }
}

@Composable
fun JarvisArcReactorOrb(
    isListening: Boolean,
    isSpeaking: Boolean,
    rmsLevel: Float,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "jarvis_hud_rings")
    val outerAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 6000 else 18000, easing = LinearEasing)
        ),
        label = "outer_angle"
    )
    val midAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening || isSpeaking) 4500 else 12000, easing = LinearEasing)
        ),
        label = "mid_angle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 700 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val activeColor = when {
        isListening -> JarvisCyan
        isSpeaking -> JarvisSkyGlow
        else -> JarvisElectricBlue
    }

    Box(
        modifier = modifier.size(230.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.45f
            val reactiveBoost = if (isListening) rmsLevel * 14.dp.toPx() else 0f

            // Ambient radial reactor aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeColor.copy(alpha = if (isListening) 0.34f else 0.18f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 1.15f + reactiveBoost
                ),
                radius = baseRadius * 1.15f + reactiveBoost,
                center = center
            )

            // Outer rotating segmented ring
            rotate(outerAngle, pivot = center) {
                val r = baseRadius
                val topLeft = Offset(center.x - r, center.y - r)
                val arcSize = Size(r * 2f, r * 2f)
                for (i in 0 until 4) {
                    drawArc(
                        color = activeColor.copy(alpha = 0.75f),
                        startAngle = i * 90f + 10f,
                        sweepAngle = 60f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                // Holographic tick marks
                for (tick in 0 until 24) {
                    val rad = Math.toRadians((tick * 15).toDouble())
                    val inner = r - 8.dp.toPx()
                    val outer = r - 2.dp.toPx()
                    drawLine(
                        color = JarvisSkyGlow.copy(alpha = if (tick % 3 == 0) 0.75f else 0.3f),
                        start = Offset(
                            center.x + (inner * cos(rad)).toFloat(),
                            center.y + (inner * sin(rad)).toFloat()
                        ),
                        end = Offset(
                            center.x + (outer * cos(rad)).toFloat(),
                            center.y + (outer * sin(rad)).toFloat()
                        ),
                        strokeWidth = if (tick % 3 == 0) 2.dp.toPx() else 1.dp.toPx()
                    )
                }
            }

            // Counter-rotating inner ring
            rotate(midAngle, pivot = center) {
                val r = baseRadius * 0.76f * pulse
                val topLeft = Offset(center.x - r, center.y - r)
                val arcSize = Size(r * 2f, r * 2f)
                for (i in 0 until 3) {
                    drawArc(
                        color = JarvisCyan.copy(alpha = 0.85f),
                        startAngle = i * 120f + 15f,
                        sweepAngle = 80f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // Inner glowing core circle
            drawCircle(
                color = activeColor.copy(alpha = 0.35f),
                radius = baseRadius * 0.52f + reactiveBoost * 0.5f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Central Microphone Action Button (>= 48.dp touch target)
        Surface(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .clickable(onClick = onMicClick)
                .testTag("central_mic_button"),
            shape = CircleShape,
            color = if (isListening) JarvisCyan else JarvisSurface,
            border = BorderStroke(2.dp, if (isListening) Color.White else JarvisCyan),
            tonalElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = if (isListening) "Stop listening" else "Activate JARVIS microphone",
                    tint = if (isListening) JarvisVoidBlack else JarvisCyan,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@Composable
fun JarvisGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = JarvisBorderBlue,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = JarvisSurface.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.7f)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun TelemetryHeaderBar(
    clockTime: String,
    clockDate: String,
    battery: BatteryTelemetry,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = JarvisSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, JarvisBorderBlue)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = clockTime,
                    style = MaterialTheme.typography.titleMedium,
                    color = JarvisCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = clockDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isOnline) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                        contentDescription = if (isOnline) "Network online" else "Network offline",
                        tint = if (isOnline) JarvisEmerald else JarvisAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isOnline) "NET" else "OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) JarvisEmerald else JarvisAmber
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (battery.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryStd,
                        contentDescription = "Battery percentage",
                        tint = if (battery.percentage <= 20) JarvisAmber else JarvisCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${battery.percentage}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun FirebasePreviewNoticeBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = JarvisAmber.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, JarvisAmber.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Sample AI notice",
                tint = JarvisAmber,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.firebase_preview_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun JarvisConfirmationDialog(
    pending: PendingConfirmation,
    onDismiss: () -> Unit,
    onConfirm: (phone: String, message: String) -> Unit
) {
    var phoneInput by remember(pending) {
        mutableStateOf(
            when (pending) {
                is PendingConfirmation.Call -> pending.phoneNumber
                is PendingConfirmation.Sms -> pending.phoneNumber
                else -> ""
            }
        )
    }
    var smsInput by remember(pending) {
        mutableStateOf(
            when (pending) {
                is PendingConfirmation.Sms -> pending.message
                else -> ""
            }
        )
    }

    val description = when (pending) {
        is PendingConfirmation.Call -> "JARVIS will open your phone dialer so you can place this call safely."
        is PendingConfirmation.Sms -> "JARVIS will open your SMS app with this message ready to review and send."
        is PendingConfirmation.OpenApp -> "Allow JARVIS to launch ${pending.appName}?"
        is PendingConfirmation.OpenSettings -> "Allow JARVIS to open ${pending.label}?"
        is PendingConfirmation.SetAlarm -> "Allow JARVIS to create an alarm at %02d:%02d (%s)?".format(
            pending.hour, pending.minute, pending.label
        )
        is PendingConfirmation.DeleteReminder -> "Delete reminder \"${pending.title}\"?"
        is PendingConfirmation.ClearChat -> "Clear all saved JARVIS conversation history on this device?"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JarvisDeepNavy,
        titleContentColor = JarvisCyan,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = null,
                tint = JarvisAmber
            )
        },
        title = {
            Text(
                text = stringResource(R.string.confirm_action_title),
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = description, style = MaterialTheme.typography.bodyMedium)
                if (pending is PendingConfirmation.Call || pending is PendingConfirmation.Sms) {
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (pending is PendingConfirmation.Sms) {
                    OutlinedTextField(
                        value = smsInput,
                        onValueChange = { smsInput = it },
                        label = { Text("Message Text") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(phoneInput, smsInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = JarvisCyan,
                    contentColor = JarvisVoidBlack
                ),
                modifier = Modifier.testTag("confirm_action_button")
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = JarvisSkyGlow)
            }
        }
    )
}
