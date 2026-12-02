package com.kittyai.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class ChatConversation(val id: Long, val title: String, val updatedAt: Long)
data class ChatMessage(val id: Long, val conversationId: Long, val role: String, val content: String, val createdAt: Long)

class ChatStore(context: Context) : SQLiteOpenHelper(context, "kitty_chats.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE conversations(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,updated_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE messages(id INTEGER PRIMARY KEY AUTOINCREMENT,conversation_id INTEGER NOT NULL,role TEXT NOT NULL,content TEXT NOT NULL,created_at INTEGER NOT NULL)")
        db.execSQL("CREATE INDEX idx_messages_chat ON messages(conversation_id,id)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun createConversation(title: String = "محادثة جديدة"): Long {
        val now = System.currentTimeMillis()
        return writableDatabase.insertOrThrow("conversations", null, ContentValues().apply {
            put("title", title.take(80))
            put("updated_at", now)
        })
    }

    fun addMessage(chatId: Long, role: String, content: String): Long {
        require(role in setOf("user", "assistant", "system"))
        require(content.isNotBlank())
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val id = db.insertOrThrow("messages", null, ContentValues().apply {
            put("conversation_id", chatId)
            put("role", role)
            put("content", content)
            put("created_at", now)
        })
        db.update("conversations", ContentValues().apply { put("updated_at", now) }, "id=?", arrayOf(chatId.toString()))
        return id
    }

    fun getConversations(): List<ChatConversation> {
        val result = mutableListOf<ChatConversation>()
        readableDatabase.rawQuery("SELECT id,title,updated_at FROM conversations ORDER BY updated_at DESC", null).use {
            while (it.moveToNext()) result.add(ChatConversation(it.getLong(0), it.getString(1), it.getLong(2)))
        }
        return result
    }

    fun getMessages(chatId: Long): List<ChatMessage> {
        val result = mutableListOf<ChatMessage>()
        readableDatabase.rawQuery(
            "SELECT id,conversation_id,role,content,created_at FROM messages WHERE conversation_id=? ORDER BY id",
            arrayOf(chatId.toString())
        ).use {
            while (it.moveToNext()) result.add(ChatMessage(it.getLong(0), it.getLong(1), it.getString(2), it.getString(3), it.getLong(4)))
        }
        return result
    }

    fun renameConversation(id: Long, title: String) {
        writableDatabase.update("conversations", ContentValues().apply {
            put("title", title.trim().take(80).ifBlank { "محادثة جديدة" })
        }, "id=?", arrayOf(id.toString()))
    }

    fun deleteConversation(id: Long) {
        writableDatabase.delete("messages", "conversation_id=?", arrayOf(id.toString()))
        writableDatabase.delete("conversations", "id=?", arrayOf(id.toString()))
    }

    fun deleteAll() {
        writableDatabase.delete("messages", null, null)
        writableDatabase.delete("conversations", null, null)
    }
}
