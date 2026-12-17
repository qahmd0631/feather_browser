package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.*
import com.example.data.model.*

@Database(
    entities = [
        BrowserProfile::class,
        BrowserTab::class,
        Bookmark::class,
        HistoryItem::class,
        DownloadItem::class,
        SiteException::class,
        CustomShortcut::class,
        DismissedShortcut::class,
        AiConversation::class,
        AiMessage::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun tabDao(): TabDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun historyDao(): HistoryDao
    abstract fun shortcutDao(): ShortcutDao
    abstract fun dismissedShortcutDao(): DismissedShortcutDao
    abstract fun downloadDao(): DownloadDao
    abstract fun privacyDao(): PrivacyDao
    abstract fun aiConversationDao(): AiConversationDao
    abstract fun aiMessageDao(): AiMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        internal val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE browser_profiles ADD COLUMN adBlockEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE browser_profiles ADD COLUMN blockThirdPartyCookies INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE browser_profiles ADD COLUMN backgroundPlayEnabled INTEGER NOT NULL DEFAULT 1")
            }
        }

        internal val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE browser_profiles ADD COLUMN fingerprintSeed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE browser_profiles ADD COLUMN webRtcProtectionEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE browser_profiles ADD COLUMN proxyUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE browser_profiles ADD COLUMN requireDeviceAuth INTEGER NOT NULL DEFAULT 0")
            }

            internal val MIGRATION_6_7 = object : Migration(6, 7) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS ai_conversations (" +
                            "id TEXT NOT NULL PRIMARY KEY, profileId TEXT NOT NULL, title TEXT NOT NULL, " +
                            "createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_conversations_profileId ON ai_conversations(profileId)")
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS ai_messages (" +
                            "id TEXT NOT NULL PRIMARY KEY, conversationId TEXT NOT NULL, role TEXT NOT NULL, " +
                            "text TEXT NOT NULL, createdAt INTEGER NOT NULL, " +
                            "FOREIGN KEY(conversationId) REFERENCES ai_conversations(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_messages_conversationId ON ai_messages(conversationId)")
                }
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lightweight_browser.db"
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
