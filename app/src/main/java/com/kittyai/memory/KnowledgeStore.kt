package com.kittyai.memory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

enum class KnowledgeType {
    MEMORY, SKILL
}

data class KnowledgeItem(
    val id: Long,
    val userId: String,
    val type: KnowledgeType,
    val title: String,
    val content: String,
    val source: String?,
    val approved: Boolean,
    val createdAt: Long
)

class KnowledgeStore(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "kitty_knowledge.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE knowledge (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id TEXT NOT NULL,
                type TEXT NOT NULL,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                source TEXT,
                approved INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE INDEX knowledge_user_type ON knowledge(user_id, type, approved)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Add explicit migrations here when the schema changes.
    }

    /**
     * Saves a memory or skill as pending review.
     * Nothing becomes an approved skill automatically.
     */
    fun savePending(
        userId: String,
        type: KnowledgeType,
        title: String,
        content: String,
        source: String? = null
    ): Long {
        require(userId.isNotBlank()) { "userId is required" }
        require(title.isNotBlank()) { "title is required" }
        require(content.isNotBlank()) { "content is required" }

        val values = ContentValues().apply {
            put("user_id", userId)
            put("type", type.name)
            put("title", title.trim())
            put("content", content.trim())
            put("source", source)
            put("approved", 0)
            put("created_at", System.currentTimeMillis())
        }

        return writableDatabase.insertOrThrow("knowledge", null, values)
    }

    fun approve(userId: String, itemId: Long): Boolean {
        val values = ContentValues().apply { put("approved", 1) }
        return writableDatabase.update(
            "knowledge",
            values,
            "id = ? AND user_id = ?",
            arrayOf(itemId.toString(), userId)
        ) == 1
    }

    fun delete(userId: String, itemId: Long): Boolean {
        return writableDatabase.delete(
            "knowledge",
            "id = ? AND user_id = ?",
            arrayOf(itemId.toString(), userId)
        ) == 1
    }

    fun getApprovedSkills(userId: String, limit: Int = 30): List<KnowledgeItem> {
        return queryItems(
            userId = userId,
            type = KnowledgeType.SKILL,
            approvedOnly = true,
            limit = limit.coerceIn(1, 100)
        )
    }

    fun getApprovedMemories(userId: String, limit: Int = 100): List<KnowledgeItem> {
        return queryItems(
            userId = userId,
            type = KnowledgeType.MEMORY,
            approvedOnly = true,
            limit = limit.coerceIn(1, 200)
        )
    }

    fun getPending(userId: String, limit: Int = 100): List<KnowledgeItem> {
        return queryItems(
            userId = userId,
            type = null,
            approvedOnly = false,
            limit = limit.coerceIn(1, 200)
        )
    }

    fun searchApproved(
        userId: String,
        query: String,
        limit: Int = 10
    ): List<KnowledgeItem> {
        if (query.isBlank()) return emptyList()

        val safeLimit = limit.coerceIn(1, 50)
        val pattern = "%" + query.trim().replace("%", "\\%").replace("_", "\\_") + "%"

        val cursor = readableDatabase.query(
            "knowledge",
            null,
            "user_id = ? AND approved = 1 AND (title LIKE ? ESCAPE '\\' OR content LIKE ? ESCAPE '\\')",
            arrayOf(userId, pattern, pattern),
            null,
            null,
            "created_at DESC",
            safeLimit.toString()
        )

        return cursor.use { readItems(it) }
    }

    private fun queryItems(
        userId: String,
        type: KnowledgeType?,
        approvedOnly: Boolean,
        limit: Int
    ): List<KnowledgeItem> {
        val clauses = mutableListOf("user_id = ?")
        val args = mutableListOf(userId)

        if (type != null) {
            clauses += "type = ?"
            args += type.name
        }
        clauses += if (approvedOnly) "approved = 1" else "approved = 0"

        val cursor = readableDatabase.query(
            "knowledge",
            null,
            clauses.joinToString(" AND "),
            args.toTypedArray(),
            null,
            null,
            "created_at DESC",
            limit.toString()
        )

        return cursor.use { readItems(it) }
    }

    private fun readItems(cursor: android.database.Cursor): List<KnowledgeItem> {
        val items = mutableListOf<KnowledgeItem>()
        while (cursor.moveToNext()) {
            items += KnowledgeItem(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                userId = cursor.getString(cursor.getColumnIndexOrThrow("user_id")),
                type = KnowledgeType.valueOf(
                    cursor.getString(cursor.getColumnIndexOrThrow("type"))
                ),
                title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                content = cursor.getString(cursor.getColumnIndexOrThrow("content")),
                source = cursor.getString(cursor.getColumnIndexOrThrow("source")),
                approved = cursor.getInt(cursor.getColumnIndexOrThrow("approved")) == 1,
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
            )
        }
        return items
    }
}
