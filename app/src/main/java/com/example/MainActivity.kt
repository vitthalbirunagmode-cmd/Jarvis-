package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.JarvisViewModel
import com.example.ui.components.JarvisConfirmationDialog
import com.example.ui.components.JarvisHudBackdrop
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreatorStudioScreen
import com.example.ui.screens.DeviceToolsScreen
import com.example.ui.screens.HudCoreScreen
import com.example.ui.screens.SecurityGuideScreen
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDeepNavy
import com.example.ui.theme.JarvisMutedText
import com.example.ui.theme.JarvisSurfaceElevated
import com.example.ui.theme.JarvisTheme

const val ROUTE_HUD = "hud"
const val ROUTE_CHAT = "chat"
const val ROUTE_TOOLS = "tools"
const val ROUTE_CREATOR = "creator"
const val ROUTE_SECURITY = "security"

private data class JarvisNavItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    JarvisNavItem(ROUTE_HUD, R.string.nav_hud, Icons.Filled.Hub, "nav_hud"),
    JarvisNavItem(ROUTE_CHAT, R.string.nav_chat, Icons.Filled.Chat, "nav_chat"),
    JarvisNavItem(ROUTE_TOOLS, R.string.nav_tools, Icons.Filled.Devices, "nav_tools"),
    JarvisNavItem(ROUTE_CREATOR, R.string.nav_creator, Icons.Filled.AutoAwesome, "nav_creator"),
    JarvisNavItem(ROUTE_SECURITY, R.string.nav_security, Icons.Filled.Security, "nav_security")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JarvisTheme {
                JarvisAppRoot()
            }
        }
    }
}

@Composable
fun JarvisAppRoot(
    viewModel: JarvisViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HUD
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.securitySettings.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val drafts by viewModel.drafts.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val battery by viewModel.battery.collectAsStateWithLifecycle()
    val isOnline by viewModel.networkOnline.collectAsStateWithLifecycle()
    val clockTime by viewModel.clockTime.collectAsStateWithLifecycle()
    val clockDate by viewModel.clockDate.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val assistantMode by viewModel.assistantMode.collectAsStateWithLifecycle()
    val isGeneratingChat by viewModel.isGeneratingChat.collectAsStateWithLifecycle()
    val attachedDoc by viewModel.attachedDoc.collectAsStateWithLifecycle()
    val lastHudResponse by viewModel.lastHudResponse.collectAsStateWithLifecycle()
    val hudToast by viewModel.hudToast.collectAsStateWithLifecycle()
    val pendingConfirmation by viewModel.pendingConfirmation.collectAsStateWithLifecycle()
    val youtubePackage by viewModel.youtubePackage.collectAsStateWithLifecycle()
    val isGeneratingYoutube by viewModel.isGeneratingYoutube.collectAsStateWithLifecycle()
    val youtubeAuthorized by viewModel.youtubeAuthorized.collectAsStateWithLifecycle()
    val youtubeAnalytics by viewModel.youtubeAnalyticsSummary.collectAsStateWithLifecycle()
    val facebookPackage by viewModel.facebookPackage.collectAsStateWithLifecycle()
    val isGeneratingFacebook by viewModel.isGeneratingFacebook.collectAsStateWithLifecycle()
    val codingReply by viewModel.codingReply.collectAsStateWithLifecycle()
    val isGeneratingCode by viewModel.isGeneratingCode.collectAsStateWithLifecycle()
    val imagePreview by viewModel.imagePreview.collectAsStateWithLifecycle()
    val isGeneratingImage by viewModel.isGeneratingImage.collectAsStateWithLifecycle()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            viewModel.startVoiceListening()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
        if (granted) {
            viewModel.refreshWeatherUsingDeviceLocation()
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.attachDocument(it) }
    }

    val triggerMic = {
        if (voiceState.isListening) {
            viewModel.stopVoiceListening()
        } else if (hasMicPermission) {
            viewModel.startVoiceListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(hudToast) {
        val msg = hudToast
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    pendingConfirmation?.let { pending ->
        JarvisConfirmationDialog(
            pending = pending,
            onDismiss = { viewModel.dismissConfirmation() },
            onConfirm = { phone, msg -> viewModel.confirmPendingAction(phone, msg) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        JarvisHudBackdrop {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = JarvisDeepNavy.copy(alpha = 0.96f),
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(item.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = JarvisCyan,
                                        selectedTextColor = JarvisCyan,
                                        indicatorColor = JarvisSurfaceElevated,
                                        unselectedIconColor = JarvisMutedText,
                                        unselectedTextColor = JarvisMutedText
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = JarvisDeepNavy.copy(alpha = 0.92f),
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = JarvisCyan,
                                        selectedTextColor = JarvisCyan,
                                        indicatorColor = JarvisSurfaceElevated,
                                        unselectedIconColor = JarvisMutedText,
                                        unselectedTextColor = JarvisMutedText
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HUD,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(ROUTE_HUD) {
                            HudCoreScreen(
                                clockTime = clockTime,
                                clockDate = clockDate,
                                battery = battery,
                                isOnline = isOnline,
                                settings = settings,
                                voiceState = voiceState,
                                lastResponse = lastHudResponse,
                                weatherState = weatherState,
                                isLiveGeminiEnabled = viewModel.isLiveGeminiEnabled,
                                onMicActivate = triggerMic,
                                onLanguageSelected = viewModel::setLanguage,
                                onToggleVoiceReplies = viewModel::toggleVoiceReplies,
                                onSpeakReply = viewModel::speakText,
                                onStopSpeaking = viewModel::stopSpeaking,
                                onQuickCommand = { viewModel.handleUserInput(it) },
                                onOpenApp = viewModel::requestOpenApp,
                                onRequestCall = { viewModel.requestCall("") },
                                onRequestSms = { viewModel.requestSms("", "") },
                                onRequestAlarm = { viewModel.requestSetAlarm(7, 30, "JARVIS Alarm") },
                                onOpenChatTab = { navigateTo(ROUTE_CHAT) }
                            )
                        }
                        composable(ROUTE_CHAT) {
                            ChatScreen(
                                messages = messages,
                                selectedLanguage = settings.selectedLanguage,
                                assistantMode = assistantMode,
                                attachedDoc = attachedDoc,
                                isGenerating = isGeneratingChat,
                                isListening = voiceState.isListening,
                                isLiveGeminiEnabled = viewModel.isLiveGeminiEnabled,
                                onLanguageSelected = viewModel::setLanguage,
                                onModeSelected = viewModel::setAssistantMode,
                                onSendMessage = { viewModel.handleUserInput(it) },
                                onMicClick = triggerMic,
                                onAttachDocument = { documentPickerLauncher.launch(arrayOf("*/*")) },
                                onClearDocument = viewModel::clearAttachedDocument,
                                onSpeakMessage = viewModel::speakText,
                                onClearChat = viewModel::requestClearChat
                            )
                        }
                        composable(ROUTE_TOOLS) {
                            DeviceToolsScreen(
                                weatherState = weatherState,
                                selectedCity = selectedCity,
                                reminders = reminders,
                                attachedDoc = attachedDoc,
                                codingReply = codingReply,
                                isGeneratingCode = isGeneratingCode,
                                imagePreview = imagePreview,
                                isGeneratingImage = isGeneratingImage,
                                isLiveGeminiEnabled = viewModel.isLiveGeminiEnabled,
                                onOpenApp = viewModel::requestOpenApp,
                                onOpenSettings = viewModel::requestOpenSettings,
                                onRequestCall = viewModel::requestCall,
                                onRequestSms = viewModel::requestSms,
                                onSetAlarm = viewModel::requestSetAlarm,
                                onAddReminder = viewModel::addReminder,
                                onToggleReminder = viewModel::toggleReminder,
                                onDeleteReminder = viewModel::requestDeleteReminder,
                                onSelectCity = viewModel::refreshWeatherForCity,
                                onUseDeviceLocationWeather = {
                                    if (hasLocationPermission) {
                                        viewModel.refreshWeatherUsingDeviceLocation()
                                    } else {
                                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                },
                                onWebSearch = viewModel::runWebSearch,
                                onPickDocument = { documentPickerLauncher.launch(arrayOf("*/*")) },
                                onAnalyzeDocument = { q ->
                                    viewModel.analyzeAttachedDocument(q)
                                    navigateTo(ROUTE_CHAT)
                                },
                                onRunCodingAssistant = viewModel::runCodingAssistant,
                                onPreviewImageGen = viewModel::previewImageGeneration
                            )
                        }
                        composable(ROUTE_CREATOR) {
                            CreatorStudioScreen(
                                selectedLanguage = settings.selectedLanguage,
                                youtubePackage = youtubePackage,
                                isGeneratingYoutube = isGeneratingYoutube,
                                youtubeAuthorized = youtubeAuthorized,
                                youtubeAnalyticsSummary = youtubeAnalytics,
                                facebookPackage = facebookPackage,
                                isGeneratingFacebook = isGeneratingFacebook,
                                savedDrafts = drafts,
                                isLiveGeminiEnabled = viewModel.isLiveGeminiEnabled,
                                onLanguageSelected = viewModel::setLanguage,
                                onGenerateYoutube = viewModel::generateYoutubeContent,
                                onSaveYoutubeDraft = viewModel::saveYoutubeDraft,
                                onAuthorizeYoutubeAnalytics = viewModel::authorizeYoutubeMetrics,
                                onGenerateFacebook = viewModel::generateFacebookContent,
                                onSaveFacebookDraft = viewModel::saveFacebookDraft,
                                onDeleteDraft = viewModel::deleteDraft,
                                onShareText = viewModel::shareCreatorText
                            )
                        }
                        composable(ROUTE_SECURITY) {
                            SecurityGuideScreen(
                                settings = settings,
                                hasMicPermission = hasMicPermission,
                                hasLocationPermission = hasLocationPermission,
                                isLiveGeminiEnabled = viewModel.isLiveGeminiEnabled,
                                onToggleConfirmCall = { viewModel.updateSecurityFlag(confirmCall = it) },
                                onToggleConfirmSms = { viewModel.updateSecurityFlag(confirmSms = it) },
                                onToggleConfirmOpenApp = { viewModel.updateSecurityFlag(confirmOpenApp = it) },
                                onToggleConfirmDelete = { viewModel.updateSecurityFlag(confirmDelete = it) },
                                onRequestMicPermission = {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                onRequestLocationPermission = {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                },
                                onOpenSystemAppSettings = viewModel::openAppPermissionsSettings
                            )
                        }
                    }
                }
            }
        }
    }
}
