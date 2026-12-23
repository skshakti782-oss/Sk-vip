package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object Roles {
    const val USER = "USER"
    const val ADMIN = "ADMIN"
}

object AccountStatus {
    const val ACTIVE = "ACTIVE"
    const val DEACTIVATED = "DEACTIVATED"
}

object MembershipStatus {
    const val NONE = "NONE"
    const val PENDING = "PENDING"
    const val ACTIVE = "ACTIVE"
    const val EXPIRED = "EXPIRED"
}

object PaymentStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
}

object GameMode {
    const val WINGO_30S = "30S"
    const val WINGO_1M = "1M"
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val role: String = Roles.USER,
    val accountStatus: String = AccountStatus.ACTIVE,
    val activePlanId: Long? = null,
    val activePlanName: String? = null,
    val membershipStatus: String = MembershipStatus.NONE,
    val membershipExpiryMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "membership_plans")
data class MembershipPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val displayPrice: Double,
    val currencySymbol: String = "₹",
    val durationDays: Int,
    val description: String,
    val featuresCsv: String,
    val tierCode: String = "BASIC", // BASIC, SILVER, GOLD, VIP
    val isPopular: Boolean = false,
    val isActive: Boolean = true
)

@Entity(tableName = "payment_requests")
data class PaymentRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val userEmail: String,
    val planId: Long,
    val planName: String,
    val displayAmount: Double,
    val currencySymbol: String = "₹",
    val durationDays: Int,
    val upiReference: String,
    val upiIdShown: String,
    val status: String = PaymentStatus.PENDING,
    val adminNote: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val processedAtMillis: Long? = null
)

@Entity(
    tableName = "wingo_results",
    indices = [Index(value = ["gameMode", "recordedAtMillis"])]
)
data class WingoResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameMode: String, // 30S or 1M
    val periodNumber: String,
    val number: Int, // 0..9
    val sizeLabel: String, // BIG (5-9) or SMALL (0-4)
    val primaryColor: String, // GREEN (odd) or RED (even)
    val hasViolet: Boolean, // 0 or 5
    val source: String = "PRACTICE", // PRACTICE or ADMIN_ENTRY
    val recordedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_analyses")
data class AiAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameMode: String,
    val periodNumber: String,
    val sampleSize: Int,
    val dominantSize: String,
    val dominantSizePct: Int,
    val dominantColor: String,
    val dominantColorPct: Int,
    val hotNumbersCsv: String,
    val coldNumbersCsv: String,
    val summaryText: String,
    val isPlaceholder: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long? = null, // null = broadcast to all
    val title: String,
    val message: String,
    val category: String = "SYSTEM",
    val isRead: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorEmail: String,
    val actorRole: String,
    val action: String,
    val details: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val panelName: String = "SK VIP AI PANEL",
    val panelTagline: String = "Experimental Statistical Analytics",
    val logoStyle: String = "EMBLEM", // EMBLEM, SHIELD, BOT
    val upiDisplayId: String = "configure-in-admin@upi",
    val upiAccountLabel: String = "SK Educational Access Desk",
    val aiAutoRefreshEnabled: Boolean = true,
    val aiRefreshSeconds: Int = 30,
    val aiBotDefaultOn: Boolean = true,
    val autoRecordPracticeRounds: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "active_session")
data class SessionEntity(
    @PrimaryKey val id: Int = 1,
    val loggedInUserId: Long? = null
)

@Entity(tableName = "apk_releases")
data class ApkReleaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val versionName: String,
    val versionCode: Int,
    val fileSizeLabel: String,
    val minAndroidVersion: String = "Android 7.0+",
    val downloadUrl: String = "",
    val sha256Checksum: String = "",
    val releaseNotes: String = "",
    val isLatest: Boolean = false,
    val isEnabled: Boolean = true,
    val publishedAtMillis: Long = System.currentTimeMillis()
)

fun wingoSizeFor(number: Int): String = if (number >= 5) "BIG" else "SMALL"
fun wingoPrimaryColorFor(number: Int): String = if (number % 2 == 1) "GREEN" else "RED"
fun wingoHasViolet(number: Int): Boolean = number == 0 || number == 5
