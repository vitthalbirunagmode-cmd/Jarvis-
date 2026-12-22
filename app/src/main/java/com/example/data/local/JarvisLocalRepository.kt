package com.example.data.local

import kotlinx.coroutines.flow.Flow

class JarvisLocalRepository(private val dao: JarvisDao) {
    val messages: Flow<List<ChatMessageEntity>> = dao.observeMessages()
    val reminders: Flow<List<ReminderEntity>> = dao.observeReminders()
    val drafts: Flow<List<CreatorDraftEntity>> = dao.observeDrafts()

    suspend fun saveMessage(message: ChatMessageEntity) = dao.insertMessage(message)

    suspend fun clearConversation() = dao.clearMessages()

    suspend fun addReminder(title: String, timeLabel: String, category: String) {
        dao.insertReminder(
            ReminderEntity(
                title = title.trim(),
                timeLabel = timeLabel.trim(),
                category = category
            )
        )
    }

    suspend fun toggleReminder(id: Long, completed: Boolean) = dao.updateReminderStatus(id, completed)

    suspend fun deleteReminder(id: Long) = dao.deleteReminderById(id)

    suspend fun saveDraft(draft: CreatorDraftEntity) = dao.insertDraft(draft)

    suspend fun deleteDraft(id: Long) = dao.deleteDraftById(id)
}
