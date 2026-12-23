package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.Locale

class SkVipRepository(private val dao: AppDao) {

    val sessionFlow: Flow<SessionEntity?> = dao.observeSession()
    val allUsersFlow: Flow<List<UserEntity>> = dao.observeAllUsers()
    val adminCountFlow: Flow<Int> = dao.observeAdminCount()
    val allPlansFlow: Flow<List<MembershipPlanEntity>> = dao.observeAllPlans()
    val allPaymentRequestsFlow: Flow<List<PaymentRequestEntity>> = dao.observeAllPaymentRequests()
    val allResultsFlow: Flow<List<WingoResultEntity>> = dao.observeAllResults()
    val allAnalysesFlow: Flow<List<AiAnalysisEntity>> = dao.observeAllAnalyses()
    val allAnnouncementsFlow: Flow<List<AnnouncementEntity>> = dao.observeAllAnnouncements()
    val allActivityLogsFlow: Flow<List<ActivityLogEntity>> = dao.observeAllActivityLogs()
    val settingsFlow: Flow<AppSettingsEntity?> = dao.observeSettings()
    val allApkReleasesFlow: Flow<List<ApkReleaseEntity>> = dao.observeAllApkReleases()

    fun observeUser(id: Long): Flow<UserEntity?> = dao.observeUserById(id)
    fun observePaymentRequestsForUser(userId: Long): Flow<List<PaymentRequestEntity>> =
        dao.observePaymentRequestsForUser(userId)
    fun observeNotificationsForUser(userId: Long): Flow<List<NotificationEntity>> =
        dao.observeNotificationsForUser(userId)
    fun observeBroadcastNotifications(): Flow<List<NotificationEntity>> =
        dao.observeBroadcastNotifications()

    suspend fun initializeSeedData() {
        SeedDataHelper.seedIfEmpty(dao)
        evaluateMembershipExpiries()
    }

    suspend fun getRecentResults(mode: String): List<WingoResultEntity> =
        dao.getRecentResultsByMode(mode)

    suspend fun saveAnalysis(analysis: AiAnalysisEntity) {
        dao.insertAnalysis(analysis)
    }

    // ---------- Authentication & First-Run Admin Setup ----------

    suspend fun registerUser(name: String, email: String, password: String): Result<UserEntity> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Enter a valid name (at least 2 characters)."))
        if (!isValidEmail(cleanEmail)) return Result.failure(IllegalArgumentException("Enter a valid email address."))
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }
        val hashed = PasswordHasher.hashPassword(password)
        val user = UserEntity(
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            role = Roles.USER,
            accountStatus = AccountStatus.ACTIVE
        )
        val newId = dao.insertUser(user)
        val saved = user.copy(id = newId)
        dao.saveSession(SessionEntity(id = 1, loggedInUserId = newId))
        dao.insertNotification(
            NotificationEntity(
                userId = newId,
                title = "Account Ready",
                message = "Welcome, $cleanName! Explore Wingo statistical charts and experimental AI summaries.",
                category = "SYSTEM"
            )
        )
        logActivity(cleanEmail, Roles.USER, "USER_REGISTERED", "Created standard educational account.")
        return Result.success(saved)
    }

    suspend fun claimFirstAdmin(name: String, email: String, password: String): Result<UserEntity> {
        if (dao.getAdminCount() > 0) {
            return Result.failure(IllegalStateException("Admin account has already been claimed. Please sign in."))
        }
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Enter a valid admin name."))
        if (!isValidEmail(cleanEmail)) return Result.failure(IllegalArgumentException("Enter a valid email address."))
        if (password.length < 8) return Result.failure(IllegalArgumentException("Admin password must be at least 8 characters."))
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }
        val hashed = PasswordHasher.hashPassword(password)
        val admin = UserEntity(
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            role = Roles.ADMIN,
            accountStatus = AccountStatus.ACTIVE,
            activePlanName = "Admin Access",
            membershipStatus = MembershipStatus.ACTIVE
        )
        val newId = dao.insertUser(admin)
        val saved = admin.copy(id = newId)
        dao.saveSession(SessionEntity(id = 1, loggedInUserId = newId))
        dao.insertNotification(
            NotificationEntity(
                userId = newId,
                title = "Admin Setup Complete",
                message = "First-run admin account is now locked and active. You have full panel management access.",
                category = "ADMIN"
            )
        )
        logActivity(cleanEmail, Roles.ADMIN, "ADMIN_CLAIMED", "First-run admin account initialized and bootstrap locked.")
        return Result.success(saved)
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (!isValidEmail(cleanEmail) || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter both email and password."))
        }
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Invalid email or password."))
        val valid = PasswordHasher.verifyPassword(password, user.passwordHash, user.passwordSalt)
        if (!valid) {
            return Result.failure(IllegalArgumentException("Invalid email or password."))
        }
        if (user.accountStatus != AccountStatus.ACTIVE) {
            return Result.failure(IllegalStateException("This account has been deactivated by an administrator."))
        }
        dao.saveSession(SessionEntity(id = 1, loggedInUserId = user.id))
        logActivity(user.email, user.role, "LOGIN", "User signed into the panel.")
        evaluateExpiryForUser(user)
        return Result.success(dao.getUserById(user.id) ?: user)
    }

    suspend fun logout() {
        val current = getCurrentUser()
        dao.saveSession(SessionEntity(id = 1, loggedInUserId = null))
        if (current != null) {
            logActivity(current.email, current.role, "LOGOUT", "User signed out.")
        }
    }

    suspend fun updateProfileName(newName: String): Result<Unit> {
        val user = getCurrentUser() ?: return Result.failure(IllegalStateException("Not signed in."))
        val clean = newName.trim()
        if (clean.length < 2) return Result.failure(IllegalArgumentException("Name must be at least 2 characters."))
        dao.updateUser(user.copy(name = clean))
        logActivity(user.email, user.role, "PROFILE_UPDATED", "Display name updated to $clean.")
        return Result.success(Unit)
    }

    suspend fun markNotificationRead(id: Long) = dao.markNotificationRead(id)

    suspend fun markAllNotificationsRead(userId: Long) = dao.markAllNotificationsRead(userId)

    // ---------- Membership Verification Request Workflow ----------

    suspend fun submitAccessVerificationRequest(
        planId: Long,
        upiReference: String
    ): Result<Unit> {
        val user = getCurrentUser() ?: return Result.failure(IllegalStateException("Please sign in first."))
        if (user.accountStatus != AccountStatus.ACTIVE) {
            return Result.failure(IllegalStateException("Account is deactivated."))
        }
        val cleanRef = upiReference.trim()
        if (cleanRef.length < 6) {
            return Result.failure(IllegalArgumentException("Enter a valid reference/UTR ID (min 6 characters)."))
        }
        val plan = dao.getPlanById(planId) ?: return Result.failure(IllegalArgumentException("Plan not found."))
        val settings = dao.getSettings() ?: AppSettingsEntity()
        val request = PaymentRequestEntity(
            userId = user.id,
            userName = user.name,
            userEmail = user.email,
            planId = plan.id,
            planName = plan.name,
            displayAmount = plan.displayPrice,
            currencySymbol = plan.currencySymbol,
            durationDays = plan.durationDays,
            upiReference = cleanRef,
            upiIdShown = settings.upiDisplayId,
            status = PaymentStatus.PENDING
        )
        dao.insertPaymentRequest(request)
        if (user.membershipStatus != MembershipStatus.ACTIVE) {
            dao.updateUser(user.copy(membershipStatus = MembershipStatus.PENDING))
        }
        dao.insertNotification(
            NotificationEntity(
                userId = user.id,
                title = "Verification Submitted",
                message = "Your ${plan.name} access request (Ref: $cleanRef) is awaiting admin verification.",
                category = "MEMBERSHIP"
            )
        )
        logActivity(
            user.email,
            user.role,
            "VERIFICATION_SUBMITTED",
            "Submitted manual UPI verification ref $cleanRef for ${plan.name} (${plan.currencySymbol}${plan.displayPrice.toInt()})."
        )
        return Result.success(Unit)
    }

    // ---------- Automatic Expiry Engine ----------

    suspend fun evaluateMembershipExpiries() {
        val session = dao.getSession() ?: return
        val uid = session.loggedInUserId ?: return
        val user = dao.getUserById(uid) ?: return
        evaluateExpiryForUser(user)
    }

    private suspend fun evaluateExpiryForUser(user: UserEntity) {
        if (user.role == Roles.ADMIN) return
        val expiry = user.membershipExpiryMillis ?: return
        val now = System.currentTimeMillis()
        if (user.membershipStatus == MembershipStatus.ACTIVE && expiry <= now) {
            dao.updateUser(user.copy(membershipStatus = MembershipStatus.EXPIRED))
            dao.insertNotification(
                NotificationEntity(
                    userId = user.id,
                    title = "Membership Expired",
                    message = "Your ${user.activePlanName ?: "membership"} expired. Request renewal in Plans to continue educational tier access.",
                    category = "EXPIRY"
                )
            )
        }
    }

    // ---------- Practice Round Recording ----------

    suspend fun recordPracticeRound(mode: String, periodNumber: String, number: Int) {
        val safeNum = number.coerceIn(0, 9)
        dao.insertResult(
            WingoResultEntity(
                gameMode = mode,
                periodNumber = periodNumber,
                number = safeNum,
                sizeLabel = wingoSizeFor(safeNum),
                primaryColor = wingoPrimaryColorFor(safeNum),
                hasViolet = wingoHasViolet(safeNum),
                source = "PRACTICE",
                recordedAtMillis = System.currentTimeMillis()
            )
        )
    }

    // ---------- Admin-Only Controls (strict RBAC check on every mutation) ----------

    private suspend fun requireAdmin(): Result<UserEntity> {
        val user = getCurrentUser() ?: return Result.failure(SecurityException("Sign in as Admin required."))
        if (user.role != Roles.ADMIN || user.accountStatus != AccountStatus.ACTIVE) {
            return Result.failure(SecurityException("Admin privileges required for this action."))
        }
        return Result.success(user)
    }

    suspend fun adminSavePlan(plan: MembershipPlanEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        if (plan.name.isBlank()) return Result.failure(IllegalArgumentException("Plan name is required."))
        if (plan.displayPrice < 0) return Result.failure(IllegalArgumentException("Price cannot be negative."))
        if (plan.durationDays < 1) return Result.failure(IllegalArgumentException("Duration must be at least 1 day."))
        if (plan.id == 0L) {
            dao.insertPlan(plan)
            logActivity(admin.email, admin.role, "PLAN_CREATED", "Created plan '${plan.name}' (${plan.currencySymbol}${plan.displayPrice.toInt()} / ${plan.durationDays}d).")
        } else {
            dao.updatePlan(plan)
            logActivity(admin.email, admin.role, "PLAN_UPDATED", "Updated plan '${plan.name}' (${plan.currencySymbol}${plan.displayPrice.toInt()} / ${plan.durationDays}d).")
        }
        return Result.success(Unit)
    }

    suspend fun adminDeletePlan(plan: MembershipPlanEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        dao.deletePlan(plan)
        logActivity(admin.email, admin.role, "PLAN_DELETED", "Deleted plan '${plan.name}'.")
        return Result.success(Unit)
    }

    suspend fun adminToggleUserStatus(targetUserId: Long): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        val target = dao.getUserById(targetUserId) ?: return Result.failure(IllegalArgumentException("User not found."))
        if (target.id == admin.id) {
            return Result.failure(IllegalArgumentException("You cannot deactivate your own admin account."))
        }
        val newStatus = if (target.accountStatus == AccountStatus.ACTIVE) AccountStatus.DEACTIVATED else AccountStatus.ACTIVE
        dao.updateUser(target.copy(accountStatus = newStatus))
        dao.insertNotification(
            NotificationEntity(
                userId = target.id,
                title = "Account $newStatus",
                message = "Your account status was updated to $newStatus by an administrator.",
                category = "SYSTEM"
            )
        )
        logActivity(admin.email, admin.role, "USER_STATUS_CHANGED", "Set ${target.email} to $newStatus.")
        return Result.success(Unit)
    }

    suspend fun adminAssignMembership(targetUserId: Long, plan: MembershipPlanEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        val target = dao.getUserById(targetUserId) ?: return Result.failure(IllegalArgumentException("User not found."))
        val expiryMillis = System.currentTimeMillis() + (plan.durationDays * 86_400_000L)
        dao.updateUser(
            target.copy(
                activePlanId = plan.id,
                activePlanName = plan.name,
                membershipStatus = MembershipStatus.ACTIVE,
                membershipExpiryMillis = expiryMillis
            )
        )
        dao.insertNotification(
            NotificationEntity(
                userId = target.id,
                title = "Membership Activated",
                message = "${plan.name} is now active for ${plan.durationDays} days for authorized educational features.",
                category = "MEMBERSHIP"
            )
        )
        logActivity(admin.email, admin.role, "MEMBERSHIP_ASSIGNED", "Activated ${plan.name} (${plan.durationDays}d) for ${target.email}.")
        return Result.success(Unit)
    }

    suspend fun adminRevokeMembership(targetUserId: Long): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        val target = dao.getUserById(targetUserId) ?: return Result.failure(IllegalArgumentException("User not found."))
        dao.updateUser(
            target.copy(
                activePlanId = null,
                activePlanName = null,
                membershipStatus = MembershipStatus.EXPIRED,
                membershipExpiryMillis = null
            )
        )
        dao.insertNotification(
            NotificationEntity(
                userId = target.id,
                title = "Membership Updated",
                message = "Your active membership was revoked by an administrator.",
                category = "MEMBERSHIP"
            )
        )
        logActivity(admin.email, admin.role, "MEMBERSHIP_REVOKED", "Revoked membership for ${target.email}.")
        return Result.success(Unit)
    }

    suspend fun adminProcessPaymentRequest(
        requestId: Long,
        approve: Boolean,
        note: String
    ): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        val request = dao.getPaymentRequestById(requestId)
            ?: return Result.failure(IllegalArgumentException("Request not found."))
        if (request.status != PaymentStatus.PENDING) {
            return Result.failure(IllegalStateException("This request has already been processed."))
        }
        val newStatus = if (approve) PaymentStatus.APPROVED else PaymentStatus.REJECTED
        dao.updatePaymentRequest(
            request.copy(
                status = newStatus,
                adminNote = note.trim(),
                processedAtMillis = System.currentTimeMillis()
            )
        )
        val user = dao.getUserById(request.userId)
        if (user != null) {
            if (approve) {
                val baseTime = maxOf(System.currentTimeMillis(), user.membershipExpiryMillis ?: 0L)
                val expiryMillis = baseTime + (request.durationDays * 86_400_000L)
                dao.updateUser(
                    user.copy(
                        activePlanId = request.planId,
                        activePlanName = request.planName,
                        membershipStatus = MembershipStatus.ACTIVE,
                        membershipExpiryMillis = expiryMillis
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        userId = user.id,
                        title = "Access Verified & Activated",
                        message = "Your ${request.planName} request (Ref: ${request.upiReference}) was approved for ${request.durationDays} days.",
                        category = "MEMBERSHIP"
                    )
                )
            } else {
                dao.updateUser(
                    user.copy(
                        membershipStatus = if (user.activePlanId != null && (user.membershipExpiryMillis ?: 0L) > System.currentTimeMillis()) {
                            MembershipStatus.ACTIVE
                        } else {
                            MembershipStatus.NONE
                        }
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        userId = user.id,
                        title = "Verification Not Approved",
                        message = "Request Ref: ${request.upiReference} was rejected. ${note.ifBlank { "Please verify your reference ID." }}",
                        category = "MEMBERSHIP"
                    )
                )
            }
        }
        logActivity(
            admin.email,
            admin.role,
            if (approve) "PAYMENT_VERIFIED" else "PAYMENT_REJECTED",
            "Ref ${request.upiReference} for ${request.userEmail} (${request.planName}) marked $newStatus."
        )
        return Result.success(Unit)
    }

    suspend fun adminAddResult(mode: String, periodNumber: String, number: Int): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        val cleanPeriod = periodNumber.trim()
        if (cleanPeriod.length < 4) return Result.failure(IllegalArgumentException("Enter a valid period number."))
        if (number !in 0..9) return Result.failure(IllegalArgumentException("Result number must be between 0 and 9."))
        dao.insertResult(
            WingoResultEntity(
                gameMode = mode,
                periodNumber = cleanPeriod,
                number = number,
                sizeLabel = wingoSizeFor(number),
                primaryColor = wingoPrimaryColorFor(number),
                hasViolet = wingoHasViolet(number),
                source = "ADMIN_ENTRY",
                recordedAtMillis = System.currentTimeMillis()
            )
        )
        logActivity(admin.email, admin.role, "RESULT_ADDED", "Added $mode period $cleanPeriod -> $number (${wingoSizeFor(number)} / ${wingoPrimaryColorFor(number)}).")
        return Result.success(Unit)
    }

    suspend fun adminUpdateResult(result: WingoResultEntity, newPeriod: String, newNumber: Int): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        if (newNumber !in 0..9) return Result.failure(IllegalArgumentException("Number must be 0..9."))
        if (newPeriod.trim().length < 4) return Result.failure(IllegalArgumentException("Enter a valid period number."))
        dao.updateResult(
            result.copy(
                periodNumber = newPeriod.trim(),
                number = newNumber,
                sizeLabel = wingoSizeFor(newNumber),
                primaryColor = wingoPrimaryColorFor(newNumber),
                hasViolet = wingoHasViolet(newNumber),
                source = "ADMIN_ENTRY"
            )
        )
        logActivity(admin.email, admin.role, "RESULT_UPDATED", "Updated period ${newPeriod.trim()} -> $newNumber.")
        return Result.success(Unit)
    }

    suspend fun adminDeleteResult(result: WingoResultEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        dao.deleteResult(result)
        logActivity(admin.email, admin.role, "RESULT_DELETED", "Deleted ${result.gameMode} period ${result.periodNumber}.")
        return Result.success(Unit)
    }

    suspend fun adminUpdateSettings(settings: AppSettingsEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        if (settings.panelName.isBlank()) return Result.failure(IllegalArgumentException("Panel name cannot be empty."))
        val safeRefresh = settings.aiRefreshSeconds.coerceIn(10, 120)
        dao.saveSettings(settings.copy(id = 1, aiRefreshSeconds = safeRefresh, updatedAtMillis = System.currentTimeMillis()))
        logActivity(admin.email, admin.role, "SETTINGS_UPDATED", "Updated brand '${settings.panelName}', refresh ${safeRefresh}s, UPI display config.")
        return Result.success(Unit)
    }

    suspend fun adminSaveAnnouncement(title: String, message: String, isActive: Boolean): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        if (title.isBlank() || message.isBlank()) return Result.failure(IllegalArgumentException("Title and message are required."))
        dao.insertAnnouncement(AnnouncementEntity(title = title.trim(), message = message.trim(), isActive = isActive))
        if (isActive) {
            dao.insertNotification(
                NotificationEntity(
                    userId = null,
                    title = title.trim(),
                    message = message.trim(),
                    category = "ADMIN"
                )
            )
        }
        logActivity(admin.email, admin.role, "ANNOUNCEMENT_POSTED", "Posted announcement '${title.trim()}'.")
        return Result.success(Unit)
    }

    suspend fun adminToggleAnnouncement(item: AnnouncementEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        dao.updateAnnouncement(item.copy(isActive = !item.isActive))
        logActivity(admin.email, admin.role, "ANNOUNCEMENT_TOGGLED", "Toggled '${item.title}' active=${!item.isActive}.")
        return Result.success(Unit)
    }

    suspend fun adminDeleteAnnouncement(item: AnnouncementEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        dao.deleteAnnouncement(item)
        logActivity(admin.email, admin.role, "ANNOUNCEMENT_DELETED", "Deleted announcement '${item.title}'.")
        return Result.success(Unit)
    }

    suspend fun adminSaveApkRelease(release: ApkReleaseEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        val cleanVersion = release.versionName.trim()
        if (cleanVersion.isEmpty()) {
            return Result.failure(IllegalArgumentException("Version name is required (e.g., 1.0)."))
        }
        if (release.versionCode < 1) {
            return Result.failure(IllegalArgumentException("Version code must be 1 or higher."))
        }
        val cleanUrl = release.downloadUrl.trim()
        if (cleanUrl.isNotEmpty() && !isValidHttpsUrl(cleanUrl)) {
            return Result.failure(IllegalArgumentException("Download URL must start with https:// and include a valid host."))
        }
        val cleanRelease = release.copy(
            versionName = cleanVersion,
            fileSizeLabel = release.fileSizeLabel.trim().ifBlank { "21 MB" },
            minAndroidVersion = release.minAndroidVersion.trim().ifBlank { "Android 7.0+" },
            downloadUrl = cleanUrl,
            sha256Checksum = release.sha256Checksum.trim(),
            releaseNotes = release.releaseNotes.trim(),
            publishedAtMillis = if (release.id == 0L) System.currentTimeMillis() else release.publishedAtMillis
        )
        if (cleanRelease.isLatest) {
            dao.clearLatestApkFlag()
        }
        if (cleanRelease.id == 0L) {
            dao.insertApkRelease(cleanRelease)
            logActivity(admin.email, admin.role, "APK_RELEASE_ADDED", "Published APK v${cleanRelease.versionName} (Build ${cleanRelease.versionCode}).")
        } else {
            dao.updateApkRelease(cleanRelease)
            logActivity(admin.email, admin.role, "APK_RELEASE_UPDATED", "Updated APK v${cleanRelease.versionName} (Build ${cleanRelease.versionCode}).")
        }
        return Result.success(Unit)
    }

    suspend fun adminDeleteApkRelease(release: ApkReleaseEntity): Result<Unit> {
        val admin = requireAdmin().getOrElse { return Result.failure(it) }
        dao.deleteApkRelease(release)
        logActivity(admin.email, admin.role, "APK_RELEASE_DELETED", "Deleted APK release v${release.versionName}.")
        return Result.success(Unit)
    }

    // ---------- Helpers ----------

    private suspend fun getCurrentUser(): UserEntity? {
        val uid = dao.getSession()?.loggedInUserId ?: return null
        return dao.getUserById(uid)
    }

    private suspend fun logActivity(email: String, role: String, action: String, details: String) {
        dao.insertActivityLog(
            ActivityLogEntity(
                actorEmail = email,
                actorRole = role,
                action = action,
                details = details
            )
        )
    }

    private fun isValidEmail(email: String): Boolean {
        return email.length in 5..120 &&
            email.contains("@") &&
            email.substringAfter("@").contains(".") &&
            !email.contains(" ")
    }

    private fun isValidHttpsUrl(raw: String): Boolean {
        if (!raw.startsWith("https://", ignoreCase = true)) return false
        val withoutScheme = raw.substring(8)
        val host = withoutScheme.substringBefore("/").substringBefore("?").substringBefore("#")
        return host.contains(".") && !host.contains(" ") && host.length >= 4
    }
}
