package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "jarvis"
    val content: String,
    val languageCode: String, // "en", "hi", "mr"
    val mode: String, // "general", "tutor", "coding"
    val isSampleAi: Boolean = true,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val timeLabel: String,
    val category: String,
    val isCompleted: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_drafts")
data class CreatorDraftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platform: String, // "youtube" or "facebook"
    val topic: String,
    val title: String,
    val content: String,
    val hashtags: String,
    val languageCode: String,
    val createdAtMs: Long = System.currentTimeMillis()
)
