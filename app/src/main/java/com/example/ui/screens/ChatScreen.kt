package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.ai.AssistantMode
import com.example.data.local.ChatMessageEntity
import com.example.data.local.JarvisLanguage
import com.example.device.DocumentReadResult
import com.example.ui.components.FirebasePreviewNoticeBanner
import com.example.ui.theme.JarvisAmber
import com.example.ui.theme.JarvisBorderBlue
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisElectricBlue
import com.example.ui.theme.JarvisSkyGlow
import com.example.ui.theme.JarvisSurface
import com.example.ui.theme.JarvisSurfaceElevated
import com.example.ui.theme.JarvisVoidBlack

@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    selectedLanguage: JarvisLanguage,
    assistantMode: AssistantMode,
    attachedDoc: DocumentReadResult?,
    isGenerating: Boolean,
    isListening: Boolean,
    isLiveGeminiEnabled: Boolean,
    onLanguageSelected: (JarvisLanguage) -> Unit,
    onModeSelected: (AssistantMode) -> Unit,
    onSendMessage: (String) -> Unit,
    onMicClick: () -> Unit,
    onAttachDocument: () -> Unit,
    onClearDocument: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "JARVIS AI CHAT",
                        style = MaterialTheme.typography.headlineSmall,
                        color = JarvisCyan
                    )
                    Text(
                        text = "Context-aware • Marathi • Hindi • English",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = "Clear conversation history",
                        tint = JarvisSkyGlow
                    )
                }
            }

            if (!isLiveGeminiEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                FirebasePreviewNoticeBanner()
            }

            // Language + Mode Selector Chips
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JarvisLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = selectedLanguage == lang,
                        onClick = { onLanguageSelected(lang) },
                        label = { Text(lang.nativeLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = JarvisCyan,
                            selectedLabelColor = JarvisVoidBlack,
                            containerColor = JarvisSurface
                        )
                    )
                }
                AssistantMode.entries.forEach { mode ->
                    FilterChip(
                        selected = assistantMode == mode,
                        onClick = { onModeSelected(mode) },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = JarvisElectricBlue,
                            selectedLabelColor = JarvisVoidBlack,
                            containerColor = JarvisSurface
                        )
                    )
                }
            }

            // Quick Beginner Prompts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickPrompts = listOf(
                    "Explain photosynthesis step by step",
                    "पायथागोरस प्रमेय मराठीत समजावून सांगा",
                    "न्यूटन का गति का नियम हिंदी में समझाएं",
                    "Write a Kotlin function to reverse a string"
                )
                quickPrompts.forEach { sample ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = JarvisSurfaceElevated,
                        border = BorderStroke(1.dp, JarvisBorderBlue),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSendMessage(sample) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sample,
                                style = MaterialTheme.typography.bodySmall,
                                color = JarvisSkyGlow
                            )
                        }
                    }
                }
            }

            // Attached Document Pill
            if (attachedDoc != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = JarvisSurfaceElevated,
                    border = BorderStroke(1.dp, JarvisCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Attached: ${attachedDoc.fileName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = JarvisCyan,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onClearDocument) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Remove attached document",
                                tint = JarvisSkyGlow
                            )
                        }
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 520.dp),
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isUser) 18.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 18.dp
                            ),
                            color = if (isUser) JarvisElectricBlue.copy(alpha = 0.25f) else JarvisSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isUser) JarvisCyan else JarvisBorderBlue
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isUser) "YOU" else "JARVIS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isUser) JarvisSkyGlow else JarvisCyan
                                    )
                                    if (!isUser && msg.isSampleAi) {
                                        Text(
                                            text = "SAMPLE AI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = JarvisAmber
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!isUser) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = { onSpeakMessage(msg.content) }) {
                                            Icon(
                                                imageVector = Icons.Filled.VolumeUp,
                                                contentDescription = "Speak reply",
                                                tint = JarvisSkyGlow,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(msg.content))
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "Copy reply",
                                                tint = JarvisSkyGlow,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (isGenerating) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = JarvisCyan,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "JARVIS is thinking...",
                                style = MaterialTheme.typography.bodySmall,
                                color = JarvisCyan
                            )
                        }
                    }
                }
            }

            // Bottom Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onAttachDocument,
                    modifier = Modifier.testTag("attach_document_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = "Attach document",
                        tint = JarvisSkyGlow
                    )
                }
                IconButton(
                    onClick = onMicClick,
                    modifier = Modifier.testTag("chat_mic_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Voice input",
                        tint = if (isListening) JarvisAmber else JarvisCyan
                    )
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask JARVIS in EN / हिंदी / मराठी...") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisCyan,
                        unfocusedBorderColor = JarvisBorderBlue,
                        focusedContainerColor = JarvisSurface,
                        unfocusedContainerColor = JarvisSurface
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JarvisCyan,
                    modifier = Modifier
                        .size(52.dp)
                        .clickable {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        }
                        .testTag("send_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = JarvisVoidBlack,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
