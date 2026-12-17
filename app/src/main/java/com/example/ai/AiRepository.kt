package com.example.ai

import com.example.data.AppDatabase
import com.example.data.model.AiConversation
import com.example.data.model.AiMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AiRepository(private val database: AppDatabase) {
    fun conversations(profileId: String): Flow<List<AiConversation>> =
        database.aiConversationDao().getConversations(profileId)

    fun messages(conversationId: String): Flow<List<AiMessage>> =
        database.aiMessageDao().getMessages(conversationId)

    suspend fun createConversation(profileId: String, id: String, title: String) =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            database.aiConversationDao().insertConversation(
                AiConversation(id = id, profileId = profileId, title = title, createdAt = now, updatedAt = now)
            )
        }

    suspend fun saveMessage(conversationId: String, id: String, role: String, text: String) =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            database.aiMessageDao().insertMessage(
                AiMessage(id = id, conversationId = conversationId, role = role, text = text, createdAt = now)
            )
            if (role == "user") {
                database.aiConversationDao().updateConversation(conversationId, text.take(80), now)
            } else {
                database.aiConversationDao().touchConversation(conversationId, now)
            }
        }

    suspend fun deleteConversation(id: String) = withContext(Dispatchers.IO) {
        database.aiConversationDao().deleteConversation(id)
    }

    suspend fun clearAllAiData() = withContext(Dispatchers.IO) {
        database.aiMessageDao().clearAllMessages()
        database.aiConversationDao().clearAllConversations()
    }

    suspend fun clearAiDataForProfile(profileId: String) = withContext(Dispatchers.IO) {
        database.aiConversationDao().clearConversationsForProfile(profileId)
    }
}
