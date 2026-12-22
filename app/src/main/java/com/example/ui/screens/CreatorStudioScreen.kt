package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.unit.dp
import com.example.data.ai.FacebookCreatorPackage
import com.example.data.ai.YoutubeCreatorPackage
import com.example.data.local.CreatorDraftEntity
import com.example.data.local.JarvisLanguage
import com.example.ui.components.FirebasePreviewNoticeBanner
import com.example.ui.components.JarvisGlassCard
import com.example.ui.theme.JarvisAmber
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisElectricBlue
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisSkyGlow
import com.example.ui.theme.JarvisSurface
import com.example.ui.theme.JarvisVoidBlack

@Composable
fun CreatorStudioScreen(
    selectedLanguage: JarvisLanguage,
    youtubePackage: YoutubeCreatorPackage?,
    isGeneratingYoutube: Boolean,
    youtubeAuthorized: Boolean,
    youtubeAnalyticsSummary: String?,
    facebookPackage: FacebookCreatorPackage?,
    isGeneratingFacebook: Boolean,
    savedDrafts: List<CreatorDraftEntity>,
    isLiveGeminiEnabled: Boolean,
    onLanguageSelected: (JarvisLanguage) -> Unit,
    onGenerateYoutube: (String) -> Unit,
    onSaveYoutubeDraft: (String, YoutubeCreatorPackage) -> Unit,
    onAuthorizeYoutubeAnalytics: (String, String, String) -> Unit,
    onGenerateFacebook: (String, String) -> Unit,
    onSaveFacebookDraft: (String, FacebookCreatorPackage) -> Unit,
    onDeleteDraft: (Long) -> Unit,
    onShareText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var ytTopic by remember { mutableStateOf("") }
    var ytViews by remember { mutableStateOf("12500") }
    var ytWatchHours by remember { mutableStateOf("640") }
    var ytSubs by remember { mutableStateOf("320") }
    var fbTopic by remember { mutableStateOf("") }
    var fbTone by remember { mutableStateOf("Inspiring") }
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
                text = "CREATOR STUDIO",
                style = MaterialTheme.typography.headlineSmall,
                color = JarvisCyan
            )

            if (!isLiveGeminiEnabled) {
                FirebasePreviewNoticeBanner()
            }

            // Language selector
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JarvisLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = selectedLanguage == lang,
                        onClick = { onLanguageSelected(lang) },
                        label = { Text("${lang.displayName} (${lang.nativeLabel})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = JarvisCyan,
                            selectedLabelColor = JarvisVoidBlack,
                            containerColor = JarvisSurface
                        )
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = JarvisSurface,
                contentColor = JarvisCyan
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("YouTube Manager") },
                    icon = { Icon(Icons.Filled.PlayCircle, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Facebook Manager") },
                    icon = { Icon(Icons.Filled.ThumbUp, contentDescription = null) }
                )
            }

            if (selectedTab == 0) {
                // YOUTUBE MANAGER
                JarvisGlassCard {
                    Text("YOUTUBE CONTENT GENERATOR", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ytTopic,
                        onValueChange = { ytTopic = it },
                        label = { Text("Video topic or channel niche") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("youtube_topic_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onGenerateYoutube(ytTopic) },
                        enabled = !isGeneratingYoutube,
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisVoidBlack),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isGeneratingYoutube) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = JarvisVoidBlack)
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Ideas, Titles & Hashtags")
                        }
                    }
                }

                if (youtubePackage != null) {
                    JarvisGlassCard {
                        Text("VIDEO IDEAS", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                        Spacer(Modifier.height(6.dp))
                        youtubePackage.videoIdeas.forEach { idea ->
                            Text("• $idea", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("TITLE OPTIONS", style = MaterialTheme.typography.titleSmall, color = JarvisSkyGlow)
                        youtubePackage.titles.forEach { t ->
                            Text("• $t", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("DESCRIPTION", style = MaterialTheme.typography.titleSmall, color = JarvisSkyGlow)
                        Text(youtubePackage.description, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = youtubePackage.hashtags.joinToString(" "),
                            style = MaterialTheme.typography.labelMedium,
                            color = JarvisCyan
                        )
                        Spacer(Modifier.height(10.dp))
                        val combined = buildString {
                            append(youtubePackage.titles.firstOrNull().orEmpty()).append("\n\n")
                            append(youtubePackage.description).append("\n\n")
                            append(youtubePackage.hashtags.joinToString(" "))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSaveYoutubeDraft(ytTopic.ifBlank { "YouTube Video" }, youtubePackage) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Save")
                            }
                            OutlinedButton(
                                onClick = { clipboard.setText(AnnotatedString(combined)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = { onShareText("YouTube Content", combined) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share")
                            }
                        }
                    }
                }

                // Channel Performance Analyzer (explicit authorization)
                JarvisGlassCard {
                    Text("CHANNEL PERFORMANCE ANALYZER", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Live YouTube Studio OAuth requires connecting your Google YouTube Data API project. You can authorize a local channel snapshot below to analyze metrics safely.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ytViews,
                            onValueChange = { ytViews = it },
                            label = { Text("30d Views") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = ytWatchHours,
                            onValueChange = { ytWatchHours = it },
                            label = { Text("Watch Hrs") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = ytSubs,
                            onValueChange = { ytSubs = it },
                            label = { Text("+Subs") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onAuthorizeYoutubeAnalytics(ytViews, ytWatchHours, ytSubs) },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisElectricBlue, contentColor = JarvisVoidBlack)
                    ) {
                        Icon(Icons.Filled.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (youtubeAuthorized) "Re-Analyze Authorized Metrics" else "Authorize & Analyze Channel Metrics")
                    }
                    if (youtubeAnalyticsSummary != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = youtubeAnalyticsSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = JarvisEmerald
                        )
                    }
                }
            } else {
                // FACEBOOK MANAGER
                JarvisGlassCard {
                    Text("FACEBOOK POST & PAGE ASSISTANT", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fbTopic,
                        onValueChange = { fbTopic = it },
                        label = { Text("Page topic, product, or announcement") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("facebook_topic_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Inspiring", "Educational", "Promotional", "Friendly").forEach { tone ->
                            FilterChip(
                                selected = fbTone == tone,
                                onClick = { fbTone = tone },
                                label = { Text(tone) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onGenerateFacebook(fbTopic, fbTone) },
                        enabled = !isGeneratingFacebook,
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisVoidBlack),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isGeneratingFacebook) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = JarvisVoidBlack)
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Post, Caption & Hashtags")
                        }
                    }
                }

                if (facebookPackage != null) {
                    JarvisGlassCard {
                        Text("GENERATED FACEBOOK POST", style = MaterialTheme.typography.titleSmall, color = JarvisCyan)
                        Spacer(Modifier.height(6.dp))
                        Text(facebookPackage.postText, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("SHORT CAPTION", style = MaterialTheme.typography.titleSmall, color = JarvisSkyGlow)
                        Text(facebookPackage.caption, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = facebookPackage.hashtags.joinToString(" "),
                            style = MaterialTheme.typography.labelMedium,
                            color = JarvisCyan
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Page Tip: ${facebookPackage.pageTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = JarvisAmber
                        )
                        Spacer(Modifier.height(10.dp))
                        val combinedFb = "${facebookPackage.postText}\n\n${facebookPackage.hashtags.joinToString(" ")}"
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSaveFacebookDraft(fbTopic.ifBlank { "Facebook Post" }, facebookPackage) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save Draft")
                            }
                            OutlinedButton(
                                onClick = { clipboard.setText(AnnotatedString(combinedFb)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = { onShareText("Facebook Post", combinedFb) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Share")
                            }
                        }
                    }
                }
            }

            // Saved Local Drafts
            if (savedDrafts.isNotEmpty()) {
                Text("SAVED CREATOR DRAFTS", style = MaterialTheme.typography.titleSmall, color = JarvisSkyGlow)
                savedDrafts.forEach { draft ->
                    JarvisGlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${draft.platform.uppercase()} • ${draft.title.ifBlank { draft.topic }}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = JarvisCyan
                                )
                                Text(
                                    text = draft.content.take(120),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteDraft(draft.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete draft",
                                    tint = JarvisCrimson
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
