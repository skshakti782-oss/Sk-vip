package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Database(
    entities = [
        UserEntity::class,
        MembershipPlanEntity::class,
        PaymentRequestEntity::class,
        WingoResultEntity::class,
        AiAnalysisEntity::class,
        AnnouncementEntity::class,
        NotificationEntity::class,
        ActivityLogEntity::class,
        AppSettingsEntity::class,
        SessionEntity::class,
        ApkReleaseEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `apk_releases` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `versionName` TEXT NOT NULL,
                        `versionCode` INTEGER NOT NULL,
                        `fileSizeLabel` TEXT NOT NULL,
                        `minAndroidVersion` TEXT NOT NULL,
                        `downloadUrl` TEXT NOT NULL,
                        `sha256Checksum` TEXT NOT NULL,
                        `releaseNotes` TEXT NOT NULL,
                        `isLatest` INTEGER NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `publishedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sk_vip_ai_panel.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build().also { INSTANCE = it }
            }
        }
    }
}

object SeedDataHelper {
    suspend fun seedIfEmpty(dao: AppDao) {
        if (dao.getSettings() == null) {
            dao.saveSettings(AppSettingsEntity())
        }
        if (dao.getSession() == null) {
            dao.saveSession(SessionEntity(id = 1, loggedInUserId = null))
        }
        if (dao.getPlanCount() == 0) {
            dao.insertPlans(
                listOf(
                    MembershipPlanEntity(
                        name = "Basic Membership",
                        displayPrice = 199.0,
                        currencySymbol = "₹",
                        durationDays = 7,
                        description = "Essential educational access to Wingo 30s & 1m historical boards.",
                        featuresCsv = "Wingo 30s & 1m History|Basic Number Frequency|Daily Period Summary|Standard Notifications",
                        tierCode = "BASIC",
                        isPopular = false
                    ),
                    MembershipPlanEntity(
                        name = "Silver Membership",
                        displayPrice = 499.0,
                        currencySymbol = "₹",
                        durationDays = 30,
                        description = "Extended statistical analytics with automated trend refresh.",
                        featuresCsv = "Everything in Basic|Auto-Refresh AI Bot|Big/Small Ratio Charts|30-Day Analysis Archive",
                        tierCode = "SILVER",
                        isPopular = false
                    ),
                    MembershipPlanEntity(
                        name = "Gold Membership",
                        displayPrice = 999.0,
                        currencySymbol = "₹",
                        durationDays = 90,
                        description = "Advanced frequency heatmaps, color skew metrics & priority logs.",
                        featuresCsv = "Everything in Silver|Color Frequency Matrix|Hot & Cold Digit Alerts|Extended Export Views",
                        tierCode = "GOLD",
                        isPopular = true
                    ),
                    MembershipPlanEntity(
                        name = "VIP Membership",
                        displayPrice = 1999.0,
                        currencySymbol = "₹",
                        durationDays = 180,
                        description = "Full SK VIP AI PANEL educational suite with priority desk support.",
                        featuresCsv = "Everything in Gold|Full Experimental Reports|Priority Verification Desk|VIP Announcement Feed",
                        tierCode = "VIP",
                        isPopular = false
                    )
                )
            )
        }
        if (dao.getAnnouncementCount() == 0) {
            dao.insertAnnouncement(
                AnnouncementEntity(
                    title = "Welcome to SK VIP AI Panel",
                    message = "All Wingo 30s & 1m entries and AI Bot summaries are provided strictly for experimental statistical study — never confirmed future results.",
                    isActive = true
                )
            )
        }
        if (dao.getResultCount() == 0) {
            val now = System.currentTimeMillis()
            val datePrefix = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(now))
            val seedNumbers30 = listOf(
                3, 7, 2, 5, 8, 1, 9, 0, 4, 6,
                2, 8, 5, 3, 7, 1, 4, 9, 6, 0,
                8, 3, 2, 7, 4, 5, 9, 1, 6, 3,
                7, 0, 4, 8, 2, 6, 5, 1, 9, 4
            )
            val seedNumbers1m = listOf(
                6, 1, 8, 4, 9, 2, 5, 7, 0, 3,
                4, 8, 1, 6, 3, 9, 2, 7, 5, 0,
                3, 6, 9, 1, 4, 8, 2, 5, 7, 6,
                0, 4, 7, 2, 9, 3, 8, 1, 5, 2
            )
            val results = mutableListOf<WingoResultEntity>()
            seedNumbers30.forEachIndexed { idx, num ->
                val seq = 1040 - idx
                results.add(
                    WingoResultEntity(
                        gameMode = GameMode.WINGO_30S,
                        periodNumber = "${datePrefix}30${seq.toString().padStart(4, '0')}",
                        number = num,
                        sizeLabel = wingoSizeFor(num),
                        primaryColor = wingoPrimaryColorFor(num),
                        hasViolet = wingoHasViolet(num),
                        source = "PRACTICE",
                        recordedAtMillis = now - (idx * 30_000L) - 15_000L
                    )
                )
            }
            seedNumbers1m.forEachIndexed { idx, num ->
                val seq = 520 - idx
                results.add(
                    WingoResultEntity(
                        gameMode = GameMode.WINGO_1M,
                        periodNumber = "${datePrefix}60${seq.toString().padStart(4, '0')}",
                        number = num,
                        sizeLabel = wingoSizeFor(num),
                        primaryColor = wingoPrimaryColorFor(num),
                        hasViolet = wingoHasViolet(num),
                        source = "PRACTICE",
                        recordedAtMillis = now - (idx * 60_000L) - 25_000L
                    )
                )
            }
            dao.insertResults(results)
            dao.insertActivityLog(
                ActivityLogEntity(
                    actorEmail = "system@local",
                    actorRole = "SYSTEM",
                    action = "INITIAL_DATASET_SEEDED",
                    details = "Loaded 80 local practice historical records (40 Wingo 30s, 40 Wingo 1m) and 4 membership plans."
                )
            )
        }
        if (dao.getApkReleaseCount() == 0) {
            dao.insertApkRelease(
                ApkReleaseEntity(
                    versionName = "1.0",
                    versionCode = 1,
                    fileSizeLabel = "21 MB",
                    minAndroidVersion = "Android 7.0+",
                    downloadUrl = "",
                    sha256Checksum = "",
                    releaseNotes = "Initial SK VIP AI Panel release with Wingo 30s/1m dashboard, AI Bot statistics, results history, membership verification, and admin control panel.",
                    isLatest = true,
                    isEnabled = true
                )
            )
        }
        // Compute a deterministic-safe helper guard
        abs(0)
    }
}
