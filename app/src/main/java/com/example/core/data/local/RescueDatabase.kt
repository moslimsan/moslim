package com.example.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SubjectEntity::class,
        SubjectItemEntity::class,
        MistakeEntity::class,
        StudyBlockEntity::class,
        TaskEntity::class,
        FocusSessionEntity::class,
        TimerStateEntity::class,
        JournalEntryEntity::class,
        AppSettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RescueDatabase : RoomDatabase() {
    abstract fun rescueDao(): RescueDao

    companion object {
        @Volatile
        private var INSTANCE: RescueDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `subject_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER NOT NULL,
                        `category` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `isDone` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_subject_items_subjectId` ON `subject_items` (`subjectId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_subject_items_category` ON `subject_items` (`category`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mistakes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER,
                        `question` TEXT NOT NULL,
                        `wrongAnswer` TEXT NOT NULL,
                        `correction` TEXT NOT NULL,
                        `isReviewed` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mistakes_subjectId` ON `mistakes` (`subjectId`)")

                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `themeMode` TEXT NOT NULL DEFAULT 'BLACK'")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `notifyStudySessions` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `studyReminderHour` INTEGER NOT NULL DEFAULT 9")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `studyReminderMinute` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `notifyUnfinishedTasks` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `tasksReminderHour` INTEGER NOT NULL DEFAULT 18")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `tasksReminderMinute` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `notifyBedtime` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `bedtimeHour` INTEGER NOT NULL DEFAULT 22")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `bedtimeMinute` INTEGER NOT NULL DEFAULT 30")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `defaultPomodoroMinutes` INTEGER NOT NULL DEFAULT 25")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `defaultDeepMinutes` INTEGER NOT NULL DEFAULT 50")
                db.execSQL("UPDATE `subjects` SET `colorHex` = CASE WHEN `coefficient` >= 3 THEN 4288538122 ELSE 4292138196 END")
            }
        }

        fun getInstance(context: Context): RescueDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RescueDatabase::class.java,
                    "rescue_12_days.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
