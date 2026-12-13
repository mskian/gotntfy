package com.santhoshveer.gotntfy.data

import android.content.ContentValues
import android.content.Context
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.santhoshveer.gotntfy.model.HistoryPage
import com.santhoshveer.gotntfy.model.NotificationRecord
import com.santhoshveer.gotntfy.security.Sanitizer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONObject

class NotificationStore private constructor(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DB_NAME,
    null,
    DB_VERSION
) {
    private val appContext = context.applicationContext
    private val aad = (appContext.packageName + ":gotntfy-log:v1").toByteArray(Charsets.UTF_8)
    private val lock = Any()

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
        db.setForeignKeyConstraintsEnabled(true)
        runCatching { db.rawQuery("PRAGMA synchronous = NORMAL", null).use { } }
        runCatching { db.rawQuery("PRAGMA temp_store = MEMORY", null).use { } }
        runCatching { db.rawQuery("PRAGMA secure_delete = ON", null).use { } }
        runCatching { db.rawQuery("PRAGMA busy_timeout = 3000", null).use { } }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "remote_hash TEXT NOT NULL UNIQUE," +
                "received_at INTEGER NOT NULL," +
                "payload BLOB NOT NULL" +
                ")"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS idx_logs_received_at ON logs (received_at DESC, id DESC)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS logs")
        onCreate(db)
    }

    private fun logKey(create: Boolean): SecretKey = synchronized(NotificationStore::class.java) {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        (ks.getKey(KEY_ALIAS, null) as? SecretKey) ?: run {
            check(create)
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER).apply {
                init(
                    KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                    )
                        .setKeySize(256)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setRandomizedEncryptionRequired(true)
                        .setUserAuthenticationRequired(false)
                        .build()
                )
            }.generateKey()
        }
    }

    private fun encryptPayload(provider: String, title: String, message: String): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.ENCRYPT_MODE, logKey(true))
            updateAAD(aad)
        }
        val plain = JSONObject()
            .put("p", provider)
            .put("t", title)
            .put("m", message)
            .toString()
            .toByteArray(Charsets.UTF_8)
        return try {
            val iv = cipher.iv
            check(iv.size == GCM_IV_LENGTH)
            iv + cipher.doFinal(plain)
        } finally {
            plain.fill(0)
        }
    }

    private fun decryptPayload(blob: ByteArray): Triple<String, String, String>? {
        if (blob.size < MIN_BLOB_LEN || blob.size > MAX_BLOB_LEN) return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION).apply {
                init(
                    Cipher.DECRYPT_MODE,
                    logKey(false),
                    GCMParameterSpec(GCM_TAG_BITS, blob.copyOfRange(0, GCM_IV_LENGTH))
                )
                updateAAD(aad)
            }
            val plain = cipher.doFinal(blob.copyOfRange(GCM_IV_LENGTH, blob.size))
            try {
                val j = JSONObject(String(plain, Charsets.UTF_8))
                val provider = when (j.optString("p", "ntfy")) {
                    "gotify" -> "gotify"
                    else -> "ntfy"
                }
                val title = Sanitizer.cleanTitle(j.optString("t", ""), "GotNtfy")
                val message = Sanitizer.cleanMessage(j.optString("m", ""))
                if (message.isBlank()) null else Triple(provider, title, message)
            } finally {
                plain.fill(0)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun enforceRetentionLimit(db: SQLiteDatabase): Int {
        val current = DatabaseUtils.queryNumEntries(db, "logs").toInt()
        if (current > MAX_LOGS) {
            db.delete(
                "logs",
                "id NOT IN (SELECT id FROM logs ORDER BY received_at DESC, id DESC LIMIT ?)",
                arrayOf(MAX_LOGS.toString())
            )
            return DatabaseUtils.queryNumEntries(db, "logs").toInt()
        }
        return current
    }

    fun insert(
        remoteHash: String,
        provider: String,
        title: String,
        message: String,
        receivedAt: Long
    ): Long = synchronized(lock) {
        val cleanHash = remoteHash.trim()
        if (cleanHash.isEmpty() || cleanHash.length > 128 || receivedAt <= 0L) {
            return@synchronized -1L
        }
        val cleanProvider = if (provider == "gotify") "gotify" else "ntfy"
        val cleanTitle = Sanitizer.cleanTitle(title, "GotNtfy")
        val cleanMessage = Sanitizer.cleanMessage(message)
        if (cleanMessage.isBlank()) return@synchronized -1L
        val encrypted = encryptPayload(cleanProvider, cleanTitle, cleanMessage)
        val db = writableDatabase
        var insertedId = -1L
        var total = 0
        db.beginTransactionNonExclusive()
        try {
            val values = ContentValues(3).apply {
                put("remote_hash", cleanHash)
                put("received_at", receivedAt)
                put("payload", encrypted)
            }
            insertedId = db.insertWithOnConflict("logs", null, values, SQLiteDatabase.CONFLICT_IGNORE)
            total = enforceRetentionLimit(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        storedCount.value = total
        if (insertedId != -1L) {
            updates.value = updates.value + 1L
        }
        insertedId
    }

    fun deleteById(id: Long): Boolean = synchronized(lock) {
        if (id <= 0L) return@synchronized false
        val db = writableDatabase
        var deleted = 0
        var total = 0
        db.beginTransactionNonExclusive()
        try {
            deleted = db.delete("logs", "id = ?", arrayOf(id.toString()))
            total = DatabaseUtils.queryNumEntries(db, "logs").toInt()
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        storedCount.value = total
        if (deleted > 0) {
            updates.value = updates.value + 1L
            true
        } else {
            false
        }
    }

    fun getPage(page: Int, pageSize: Int = PAGE_SIZE): HistoryPage = synchronized(lock) {
        val safePageSize = pageSize.coerceIn(1, MAX_LOGS)
        val writeDb = writableDatabase
        var total = DatabaseUtils.queryNumEntries(writeDb, "logs").toInt()
        if (total > MAX_LOGS) {
            writeDb.beginTransactionNonExclusive()
            try {
                total = enforceRetentionLimit(writeDb)
                writeDb.setTransactionSuccessful()
            } finally {
                writeDb.endTransaction()
            }
        }
        val totalPages = maxOf(1, (total + safePageSize - 1) / safePageSize)
        val safePage = page.coerceIn(1, totalPages)
        val offset = (safePage - 1) * safePageSize
        val items = ArrayList<NotificationRecord>(safePageSize)
        val invalidIds = ArrayList<Long>()
        writeDb.rawQuery(
            "SELECT id, received_at, payload FROM logs ORDER BY received_at DESC, id DESC LIMIT ? OFFSET ?",
            arrayOf(safePageSize.toString(), offset.toString())
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val timeIdx = cursor.getColumnIndexOrThrow("received_at")
            val payloadIdx = cursor.getColumnIndexOrThrow("payload")
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIdx)
                val receivedAt = cursor.getLong(timeIdx)
                val blob = cursor.getBlob(payloadIdx)
                val decoded = decryptPayload(blob)
                if (decoded == null) {
                    invalidIds.add(id)
                } else {
                    items.add(
                        NotificationRecord(
                            id = id,
                            provider = decoded.first,
                            title = decoded.second,
                            message = decoded.third,
                            receivedAt = receivedAt
                        )
                    )
                }
            }
        }
        if (invalidIds.isNotEmpty()) {
            writeDb.beginTransactionNonExclusive()
            try {
                for (badId in invalidIds) {
                    writeDb.delete("logs", "id = ?", arrayOf(badId.toString()))
                }
                total = DatabaseUtils.queryNumEntries(writeDb, "logs").toInt()
                writeDb.setTransactionSuccessful()
            } finally {
                writeDb.endTransaction()
            }
        }
        val adjustedPages = maxOf(1, (total + safePageSize - 1) / safePageSize)
        val adjustedPage = safePage.coerceIn(1, adjustedPages)
        storedCount.value = total
        HistoryPage(
            items = items,
            totalCount = total,
            page = adjustedPage,
            totalPages = adjustedPages
        )
    }

    fun count(): Int = synchronized(lock) {
        val db = writableDatabase
        var total = DatabaseUtils.queryNumEntries(db, "logs").toInt()
        if (total > MAX_LOGS) {
            db.beginTransactionNonExclusive()
            try {
                total = enforceRetentionLimit(db)
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
        storedCount.value = total
        total
    }

    fun clearLogs() = synchronized(lock) {
        val db = writableDatabase
        db.beginTransactionNonExclusive()
        try {
            db.delete("logs", null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        runCatching { db.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { } }
        runCatching { db.execSQL("VACUUM") }
        storedCount.value = 0
        updates.value = updates.value + 1L
    }

    fun wipeAll() = synchronized(lock) {
        runCatching { clearLogs() }
        runCatching { close() }
        runCatching { appContext.deleteDatabase(DB_NAME) }
        runCatching {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (ks.containsAlias(KEY_ALIAS)) {
                ks.deleteEntry(KEY_ALIAS)
            }
        }
        synchronized(NotificationStore::class.java) {
            instance = null
        }
        storedCount.value = 0
        updates.value = updates.value + 1L
    }

    companion object {
        const val MAX_LOGS = 100
        const val PAGE_SIZE = 10
        private const val DB_NAME = "gotntfy_logs.db"
        private const val DB_VERSION = 1
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "gotntfy.logs.v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_BITS = 128
        private const val MIN_BLOB_LEN = 29
        private const val MAX_BLOB_LEN = 16384

        val updates = MutableStateFlow(0L)
        val storedCount = MutableStateFlow(0)

        @Volatile
        private var instance: NotificationStore? = null

        fun get(context: Context): NotificationStore {
            return instance ?: synchronized(NotificationStore::class.java) {
                instance ?: NotificationStore(context.applicationContext).also { instance = it }
            }
        }
    }
}
