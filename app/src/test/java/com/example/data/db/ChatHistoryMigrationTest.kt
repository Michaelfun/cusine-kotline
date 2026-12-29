package com.example.data.db

import android.database.Cursor
import androidx.sqlite.db.SupportSQLiteDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class ChatHistoryMigrationTest {

    @Test
    fun migration5To6_withExistingMessages_createsEarlierChatSessionAndAddsSessionIdColumn() {
        assertEquals(5, CuisineDatabase.MIGRATION_5_6.startVersion)
        assertEquals(6, CuisineDatabase.MIGRATION_5_6.endVersion)

        val execLog = mutableListOf<Pair<String, Array<Any?>?>>()
        val fakeDb = createFakeDb(
            messageCount = 3,
            minTimestamp = 1_700_000_000_000L,
            maxTimestamp = 1_700_000_120_000L,
            execLog = execLog
        )

        CuisineDatabase.MIGRATION_5_6.migrate(fakeDb)

        val normalizedSqls = execLog.map { (sql, _) ->
            sql.replace(Regex("\\s+"), " ").trim()
        }

        assertTrue(
            "Expected chat_sessions table creation",
            normalizedSqls.any {
                it.startsWith("CREATE TABLE IF NOT EXISTS chat_sessions", ignoreCase = true) &&
                    it.contains("id TEXT NOT NULL PRIMARY KEY") &&
                    it.contains("title TEXT NOT NULL") &&
                    it.contains("createdAtMillis INTEGER NOT NULL") &&
                    it.contains("updatedAtMillis INTEGER NOT NULL")
            }
        )

        assertTrue(
            "Expected sessionId column added with default '$LEGACY_CHAT_SESSION_ID'",
            normalizedSqls.any {
                it.equals(
                    "ALTER TABLE chat_messages ADD COLUMN sessionId TEXT NOT NULL DEFAULT '$LEGACY_CHAT_SESSION_ID'",
                    ignoreCase = true
                )
            }
        )

        val insertSessionEntry = execLog.firstOrNull { (sql, _) ->
            sql.replace(Regex("\\s+"), " ").trim().startsWith("INSERT OR IGNORE INTO chat_sessions", ignoreCase = true)
        }
        assertTrue("Expected INSERT OR IGNORE INTO chat_sessions for existing messages", insertSessionEntry != null)
        val args = requireNotNull(insertSessionEntry?.second)
        assertEquals(LEGACY_CHAT_SESSION_ID, args[0])
        assertEquals("Earlier chat", args[1])
        assertEquals(1_700_000_000_000L, args[2])
        assertEquals(1_700_000_120_000L, args[3])

        // Must never delete, drop, or modify recipes/pantry/cooked_history.
        normalizedSqls.forEach { sql ->
            val upper = sql.uppercase()
            assertFalse("Unexpected DELETE: $sql", upper.contains("DELETE"))
            assertFalse("Unexpected DROP: $sql", upper.contains("DROP"))
            assertFalse("Unexpected recipes mutation: $sql", upper.contains("RECIPES"))
            assertFalse("Unexpected pantry mutation: $sql", upper.contains("PANTRY"))
            assertFalse("Unexpected cooked_history mutation: $sql", upper.contains("COOKED_HISTORY"))
        }
    }

    @Test
    fun migration5To6_withNoExistingMessages_doesNotCreateEmptyEarlierChatSession() {
        val execLog = mutableListOf<Pair<String, Array<Any?>?>>()
        val fakeDb = createFakeDb(
            messageCount = 0,
            minTimestamp = null,
            maxTimestamp = null,
            execLog = execLog
        )

        CuisineDatabase.MIGRATION_5_6.migrate(fakeDb)

        val normalizedSqls = execLog.map { (sql, _) ->
            sql.replace(Regex("\\s+"), " ").trim().uppercase()
        }
        assertTrue(normalizedSqls.any { it.startsWith("CREATE TABLE IF NOT EXISTS CHAT_SESSIONS") })
        assertTrue(normalizedSqls.any { it.startsWith("ALTER TABLE CHAT_MESSAGES ADD COLUMN SESSIONID") })
        assertFalse(
            "Must not insert empty Earlier chat session when chat_messages is empty",
            normalizedSqls.any { it.startsWith("INSERT") }
        )
    }

    private fun createFakeDb(
        messageCount: Int,
        minTimestamp: Long?,
        maxTimestamp: Long?,
        execLog: MutableList<Pair<String, Array<Any?>?>>
    ): SupportSQLiteDatabase {
        val fakeCursor = Proxy.newProxyInstance(
            Cursor::class.java.classLoader,
            arrayOf(Cursor::class.java)
        ) { _, method, args ->
            when (method.name) {
                "moveToFirst" -> true
                "getInt" -> if ((args?.get(0) as? Int) == 0) messageCount else 0
                "isNull" -> when (args?.get(0) as? Int) {
                    1 -> minTimestamp == null
                    2 -> maxTimestamp == null
                    else -> true
                }
                "getLong" -> when (args?.get(0) as? Int) {
                    1 -> minTimestamp ?: 0L
                    2 -> maxTimestamp ?: 0L
                    else -> 0L
                }
                "close" -> Unit
                else -> defaultValue(method.returnType)
            }
        } as Cursor

        return Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            when (method.name) {
                "execSQL" -> {
                    val sql = args?.get(0) as String
                    @Suppress("UNCHECKED_CAST")
                    val bindArgs = if (args.size >= 2) args[1] as? Array<Any?> else null
                    execLog.add(sql to bindArgs)
                    null
                }
                "query" -> fakeCursor
                else -> defaultValue(method.returnType)
            }
        } as SupportSQLiteDatabase
    }

    private fun defaultValue(type: Class<*>): Any? = when (type) {
        Boolean::class.javaPrimitiveType -> false
        Int::class.javaPrimitiveType -> 0
        Long::class.javaPrimitiveType -> 0L
        Double::class.javaPrimitiveType -> 0.0
        Float::class.javaPrimitiveType -> 0f
        else -> null
    }
}
