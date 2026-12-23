package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Session
    @Query("SELECT * FROM active_session WHERE id = 1")
    fun observeSession(): Flow<SessionEntity?>

    @Query("SELECT * FROM active_session WHERE id = 1")
    suspend fun getSession(): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: SessionEntity)

    // Users
    @Query("SELECT * FROM users ORDER BY createdAtMillis DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id")
    fun observeUserById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    suspend fun getAdminCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // Plans
    @Query("SELECT * FROM membership_plans ORDER BY displayPrice ASC, id ASC")
    fun observeAllPlans(): Flow<List<MembershipPlanEntity>>

    @Query("SELECT * FROM membership_plans WHERE id = :id")
    suspend fun getPlanById(id: Long): MembershipPlanEntity?

    @Query("SELECT COUNT(*) FROM membership_plans")
    suspend fun getPlanCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: MembershipPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<MembershipPlanEntity>)

    @Update
    suspend fun updatePlan(plan: MembershipPlanEntity)

    @Delete
    suspend fun deletePlan(plan: MembershipPlanEntity)

    // Payment / Verification requests
    @Query("SELECT * FROM payment_requests ORDER BY createdAtMillis DESC")
    fun observeAllPaymentRequests(): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observePaymentRequestsForUser(userId: Long): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests WHERE id = :id")
    suspend fun getPaymentRequestById(id: Long): PaymentRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentRequest(request: PaymentRequestEntity): Long

    @Update
    suspend fun updatePaymentRequest(request: PaymentRequestEntity)

    // Wingo Results
    @Query("SELECT * FROM wingo_results ORDER BY recordedAtMillis DESC, id DESC LIMIT 300")
    fun observeAllResults(): Flow<List<WingoResultEntity>>

    @Query("SELECT * FROM wingo_results WHERE gameMode = :mode ORDER BY recordedAtMillis DESC, id DESC LIMIT 150")
    fun observeResultsByMode(mode: String): Flow<List<WingoResultEntity>>

    @Query("SELECT * FROM wingo_results WHERE gameMode = :mode ORDER BY recordedAtMillis DESC, id DESC LIMIT 100")
    suspend fun getRecentResultsByMode(mode: String): List<WingoResultEntity>

    @Query("SELECT COUNT(*) FROM wingo_results")
    suspend fun getResultCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: WingoResultEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResults(results: List<WingoResultEntity>)

    @Update
    suspend fun updateResult(result: WingoResultEntity)

    @Delete
    suspend fun deleteResult(result: WingoResultEntity)

    // AI Analyses
    @Query("SELECT * FROM ai_analyses ORDER BY createdAtMillis DESC, id DESC LIMIT 100")
    fun observeAllAnalyses(): Flow<List<AiAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalysis(analysis: AiAnalysisEntity): Long

    // Announcements
    @Query("SELECT * FROM announcements ORDER BY createdAtMillis DESC")
    fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT COUNT(*) FROM announcements")
    suspend fun getAnnouncementCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long

    @Update
    suspend fun updateAnnouncement(announcement: AnnouncementEntity)

    @Delete
    suspend fun deleteAnnouncement(announcement: AnnouncementEntity)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId IS NULL OR userId = :userId ORDER BY createdAtMillis DESC LIMIT 60")
    fun observeNotificationsForUser(userId: Long): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE userId IS NULL ORDER BY createdAtMillis DESC LIMIT 20")
    fun observeBroadcastNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId IS NULL OR userId = :userId")
    suspend fun markAllNotificationsRead(userId: Long)

    // Activity Logs
    @Query("SELECT * FROM activity_logs ORDER BY createdAtMillis DESC LIMIT 150")
    fun observeAllActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity)

    // App Settings
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)

    // APK Releases
    @Query("SELECT * FROM apk_releases ORDER BY isLatest DESC, versionCode DESC, publishedAtMillis DESC")
    fun observeAllApkReleases(): Flow<List<ApkReleaseEntity>>

    @Query("SELECT COUNT(*) FROM apk_releases")
    suspend fun getApkReleaseCount(): Int

    @Query("UPDATE apk_releases SET isLatest = 0")
    suspend fun clearLatestApkFlag()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApkRelease(release: ApkReleaseEntity): Long

    @Update
    suspend fun updateApkRelease(release: ApkReleaseEntity)

    @Delete
    suspend fun deleteApkRelease(release: ApkReleaseEntity)
}
