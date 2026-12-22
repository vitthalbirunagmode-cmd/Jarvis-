package com.example.device

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.core.content.ContextCompat
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BatteryTelemetry(
    val percentage: Int,
    val isCharging: Boolean,
    val statusLabel: String
)

data class DocumentReadResult(
    val fileName: String,
    val sizeBytes: Long,
    val mimeType: String,
    val previewText: String
)

object DeviceAssistantHelper {

    fun getBatteryTelemetry(context: Context): BatteryTelemetry {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val statusLabel = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Charged"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            else -> "Online"
        }
        return BatteryTelemetry(percentage = pct, isCharging = isCharging, statusLabel = statusLabel)
    }

    fun isNetworkOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun getFormattedDateTime(): Pair<String, String> {
        val now = Date()
        val timeStr = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(now)
        val dateStr = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(now)
        return timeStr to dateStr
    }

    fun getCoarseLocationOrNull(context: Context): Pair<Double, Double>? {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        return try {
            val netLoc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            netLoc?.let { it.latitude to it.longitude }
        } catch (_: SecurityException) {
            null
        }
    }

    fun openYouTube(context: Context): String {
        val launchIntent = context.packageManager.getLaunchIntentForPackage("com.google.android.youtube")
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            "Launching YouTube app."
        } else {
            openWebUrl(context, "https://www.youtube.com")
            "YouTube app not installed; opened YouTube in browser."
        }
    }

    fun openChrome(context: Context): String {
        val launchIntent = context.packageManager.getLaunchIntentForPackage("com.android.chrome")
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            "Launching Google Chrome."
        } else {
            openWebUrl(context, "https://www.google.com")
            "Chrome not found; opened default web browser."
        }
    }

    fun openCamera(context: Context): String {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runSafeActivity(context, intent, "Camera launched.", "No camera application available on this device.")
    }

    fun openDeviceSettings(context: Context, action: String = Settings.ACTION_SETTINGS): String {
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runSafeActivity(context, intent, "Opened system settings.", "Unable to open requested settings screen.")
    }

    fun openAppDetailsSettings(context: Context): String {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runSafeActivity(context, intent, "Opened JARVIS app permission settings.", "Unable to open app settings.")
    }

    fun launchDialer(context: Context, phoneNumber: String): String {
        val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }
        if (sanitized.isBlank()) return "Please enter a valid phone number."
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$sanitized")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runSafeActivity(context, intent, "Opened dialer for $sanitized.", "No phone dialer app available.")
    }

    fun launchSmsComposer(context: Context, phoneNumber: String, message: String): String {
        val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${Uri.encode(sanitized)}")
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runSafeActivity(context, intent, "Opened SMS app with your message ready.", "No SMS messaging app available.")
    }

    fun setNativeAlarm(context: Context, hour: Int, minute: Int, label: String): String {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour.coerceIn(0, 23))
            putExtra(AlarmClock.EXTRA_MINUTES, minute.coerceIn(0, 59))
            putExtra(AlarmClock.EXTRA_MESSAGE, label.ifBlank { "JARVIS Alarm" })
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runSafeActivity(
            context,
            intent,
            "Alarm prepared for %02d:%02d.".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59)),
            "No Clock/Alarm app found on this device."
        )
    }

    fun launchWebSearch(context: Context, query: String): String {
        val clean = query.trim()
        if (clean.isBlank()) return "Please enter a search query."
        val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra("query", clean)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (searchIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(searchIntent)
            return "Searching web for \"$clean\"."
        }
        openWebUrl(context, "https://www.google.com/search?q=${Uri.encode(clean)}")
        return "Opened browser search for \"$clean\"."
    }

    fun shareText(context: Context, title: String, content: String): String {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runSafeActivity(context, chooser, "Opened Android share sheet.", "No share target available.")
    }

    fun readDocumentPreview(context: Context, uri: Uri): DocumentReadResult {
        var name = "selected_document"
        var size = 0L
        val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"

        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
            }
        }

        val preview = try {
            val isTextLike = mime.startsWith("text/") ||
                mime.contains("json") ||
                mime.contains("xml") ||
                mime.contains("csv") ||
                name.endsWith(".txt", true) ||
                name.endsWith(".md", true) ||
                name.endsWith(".kt", true) ||
                name.endsWith(".py", true) ||
                name.endsWith(".csv", true) ||
                name.endsWith(".json", true)

            if (isTextLike) {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream)).use { reader ->
                        val sb = StringBuilder()
                        var line: String?
                        while (reader.readLine().also { line = it } != null && sb.length < 3000) {
                            sb.append(line).append('\n')
                        }
                        sb.toString().ifBlank { "(Empty text file)" }
                    }
                } ?: "(Unable to open file stream)"
            } else {
                "Binary or formatted document ($mime, $size bytes). Filename and metadata extracted securely via Android SAF."
            }
        } catch (e: Exception) {
            "File metadata loaded (${e.localizedMessage ?: "preview unavailable"})."
        }

        return DocumentReadResult(
            fileName = name,
            sizeBytes = size,
            mimeType = mime,
            previewText = preview
        )
    }

    private fun openWebUrl(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runSafeActivity(context, intent, "", "")
    }

    private fun runSafeActivity(
        context: Context,
        intent: Intent,
        successMessage: String,
        fallbackMessage: String
    ): String {
        return try {
            context.startActivity(intent)
            successMessage
        } catch (_: Exception) {
            fallbackMessage
        }
    }
}
