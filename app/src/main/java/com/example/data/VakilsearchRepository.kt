package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.random.Random

class VakilsearchRepository(
    private val dao: VakilsearchDao,
    private val cloudSync: FirestoreCloudSync? = null
) {
    fun observeCloudSyncStatus(): Flow<CloudSyncStatus> =
        cloudSync?.status ?: kotlinx.coroutines.flow.flowOf(CloudSyncStatus())

    fun startCloudSync() {
        cloudSync?.start()
    }

    fun stopCloudSync() {
        cloudSync?.stop()
    }

    suspend fun refreshCloudSync() {
        cloudSync?.attachPublicCatalogListeners(forceRestart = true)
        cloudSync?.attachListenersForCurrentUser(forceRestart = true)
    }

    suspend fun pushAllLocalAdminCatalogToCloud(): Result<Int> {
        val sync = cloudSync ?: return Result.failure(IllegalStateException("Cloud sync not initialized."))
        return sync.pushAllLocalAdminCatalogToCloud()
    }

    fun isCloudConnected(): Boolean = cloudSync?.isCloudWriteReady() == true
    suspend fun ensureSeeded() {
        if (dao.getPricingConfig() == null) {
            dao.upsertPricingConfig(
                AppPricingConfig(
                    id = 1,
                    audioCallFeeInr = 99L,
                    videoCallFeeInr = 499L,
                    rentAgreementApiBaseUrl = ""
                )
            )
        }
        if (dao.getContentConfig() == null) {
            dao.upsertContentConfig(AppContentConfig())
        }
        if (dao.getManagedServicesCount() == 0) {
            dao.insertManagedServicesIgnore(VakilsearchCatalog.defaultManagedServiceEntities())
        } else {
            // Migrate legacy seeded defaults (Court Marriage 7999 -> 101, Rent Agreement & Challan updates)
            val existingCm = dao.getManagedServiceById("court_marriage")
            if (existingCm != null && existingCm.startingPriceInr == 7999L) {
                val defaults = VakilsearchCatalog.defaultManagedServiceEntities().associateBy { it.id }
                listOf("court_marriage", "rent_agreement", "vehicle_challan").forEach { id ->
                    defaults[id]?.let { dao.upsertManagedService(it) }
                }
            }
        }
        if (dao.getProfessionalsCount() == 0) {
            dao.insertProfessionalsIgnore(VakilsearchCatalog.defaultProfessionals())
        }
        if (dao.getReviewsCount() == 0) {
            dao.insertReviewsIgnore(VakilsearchCatalog.defaultReviews())
        }
        if (dao.getApplicationsCount() == 0) {
            dao.insertApplicationsIgnore(VakilsearchCatalog.defaultSampleLeads())
        } else {
            dao.migrateSampleLead(
                id = "lead_1042",
                planName = "Arya Samaj - Court Marriage",
                amount = 101L,
                notes = "City: Ghaziabad • Sub-Registrar registration & witness check",
                oldAmount = 7999L
            )
            dao.migrateSampleLead(
                id = "lead_1043",
                planName = "Digital Rent Draft",
                amount = 499L,
                notes = "City: Indirapuram • 11 Months • ₹15,000/mo • Stamp Duty Actuals",
                oldAmount = 599L
            )
            dao.migrateSampleLead(
                id = "lead_1044",
                planName = "Court / Lok Adalat Settlement",
                amount = 299L,
                notes = "E-Court / Lok Adalat traffic challan disposal",
                oldAmount = 799L
            )
        }
        if (dao.getTrackedCasesCount() == 0) {
            val now = System.currentTimeMillis()
            dao.insertTrackedCasesIgnore(
                listOf(
                    TrackedCaseEntity(
                        id = "case_seed_1",
                        caseNumber = "DLCT01-003914-2026",
                        caseTitle = "R. Kumar vs. Apex Infra Developers",
                        courtName = "Tis Hazari District Court, Delhi",
                        caseType = "Consumer / Property",
                        currentStatus = "Arguments Scheduled",
                        nextHearingDate = "24 Dec 2026 • 10:30 AM",
                        latestUpdate = "Respondent filed reply affidavit; matter listed for final oral arguments before Court No. 14.",
                        historyLog = "12 Dec 2026 — Reply affidavit taken on record\n28 Nov 2026 — Notice served & appearance recorded\n10 Nov 2026 — Petition filed via VakeelDesk Advocate",
                        alertsEnabled = true,
                        createdAtMillis = now - 86_400_000L * 4,
                        updatedAtMillis = now - 3_600_000L
                    ),
                    TrackedCaseEntity(
                        id = "case_seed_2",
                        caseNumber = "UPGB04-001822-2026",
                        caseTitle = "State / Traffic Challan Lok Adalat",
                        courtName = "Virtual Traffic Court, Noida (UP)",
                        caseType = "Motor Vehicles / Challan",
                        currentStatus = "Filed / Notice Issued",
                        nextHearingDate = "30 Dec 2026 • Lok Adalat Bench",
                        latestUpdate = "Token allotted for National Lok Adalat settlement; expected fine rebate up to 50%.",
                        historyLog = "14 Dec 2026 — Lok Adalat settlement token generated\n09 Dec 2026 — Challan contesting application filed",
                        alertsEnabled = true,
                        createdAtMillis = now - 86_400_000L * 2,
                        updatedAtMillis = now - 7_200_000L
                    )
                )
            )
        }
    }

    // --- OBSERVERS ---
    fun observeActiveSession(): Flow<ActiveSession?> = dao.observeActiveSession()

    fun observeGoogleAccounts(): Flow<List<UserAccount>> = dao.observeGoogleAccounts()

    fun observeHasAdminAccount(): Flow<Boolean> =
        dao.observeAdminAccountCount().map { it > 0 }

    fun observeAdminAccounts(): Flow<List<UserAccount>> = dao.observeAdminAccounts()

    fun observePricingConfig(): Flow<AppPricingConfig> =
        dao.observePricingConfig().map { it ?: AppPricingConfig() }

    fun observeContentConfig(): Flow<AppContentConfig> =
        dao.observeContentConfig().map { it ?: AppContentConfig() }

    fun observeDynamicResources(): Flow<List<DynamicResourceEntity>> =
        dao.observeDynamicResources()

    fun observeBroadcastNotifications(): Flow<List<BroadcastNotificationEntity>> =
        dao.observeBroadcastNotifications()

    fun observeVisitingCards(): Flow<List<VisitingCardEntity>> =
        dao.observeVisitingCards()

    fun observeAllManagedServiceEntities(): Flow<List<ManagedServiceEntity>> =
        dao.observeManagedServices()

    fun observeActiveServices(): Flow<List<LegalServiceItem>> =
        dao.observeManagedServices().map { entities ->
            entities.filter { it.isActive }.map { VakilsearchCatalog.mergeManagedEntity(it) }
        }

    fun observeAllProfessionals(): Flow<List<ProfessionalProfileEntity>> =
        dao.observeAllProfessionals()

    fun observeApprovedExperts(): Flow<List<ExpertSpecialist>> =
        combine(
            dao.observeApprovedProfessionals(),
            observePricingConfig()
        ) { pros, config ->
            pros.map { p ->
                ExpertSpecialist(
                    id = p.id,
                    name = p.name,
                    role = ExpertRole.fromKey(p.role),
                    credentials = p.credentials,
                    licenseNumber = p.licenseNumber,
                    experienceYears = p.experienceYears,
                    practiceArea = p.practiceArea,
                    languages = p.languagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        .ifEmpty { listOf("English", "Hindi") },
                    rating = p.rating,
                    consultationsDone = p.consultationsDone,
                    audioFeeInr = config.audioCallFeeInr,
                    videoFeeInr = config.videoCallFeeInr,
                    nextAvailable = p.nextAvailable,
                    city = p.city,
                    verificationStatus = VerificationStatus.fromKey(p.verificationStatus),
                    isRecommended = p.isRecommended,
                    chargesLabel = p.chargesLabel,
                    photoPath = p.photoPath
                )
            }
        }

    fun observeProfessionalForAccount(accountId: String): Flow<ProfessionalProfileEntity?> =
        dao.observeProfessionalByAccountId(accountId)

    fun observeUserProfile(): Flow<UserProfile?> = dao.observeUserProfile()

    fun observeApplications(): Flow<List<ServiceApplication>> = dao.observeApplications()

    fun observeReviews(): Flow<List<ClientReview>> = dao.observeReviews()

    fun observeConsultations(): Flow<List<ExpertConsultation>> = dao.observeConsultations()

    fun observeCompliances(): Flow<List<ComplianceTask>> = dao.observeCompliances()

    fun observeTrackedCases(): Flow<List<TrackedCaseEntity>> = dao.observeTrackedCases()

    // --- AUTHENTICATION & REGISTRATION ---
    suspend fun registerClient(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<ActiveSession> = try {
        val cleanName = fullName.trim().take(100)
        val cleanEmail = email.trim().lowercase().take(150)
        val cleanPhone = phone.trim().take(20)
        require(cleanName.isNotEmpty()) { "Full name is required." }
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "Enter a valid email address." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }
        require(password.length >= 6) { "Password must be at least 6 characters." }
        require(!AdminPolicy.isMainAdminEmail(cleanEmail)) {
            "This email is reserved for a Main Admin. Please use the Admin Portal."
        }
        require(dao.getAccountByEmail(cleanEmail) == null) { "An account with this email already exists." }

        val salt = AuthSecurity.generateSalt()
        val hash = AuthSecurity.hashPassword(password, salt)
        val account = UserAccount(
            id = UUID.randomUUID().toString(),
            fullName = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            role = AccountRole.CLIENT.key,
            passwordSalt = salt,
            passwordHash = hash
        )
        dao.insertAccount(account)

        val session = ActiveSession(
            id = 1,
            accountId = account.id,
            role = AccountRole.CLIENT.key,
            displayName = cleanName,
            email = cleanEmail,
            phone = cleanPhone
        )
        dao.upsertActiveSession(session)
        dao.upsertUserProfile(
            UserProfile(
                id = 1,
                fullName = cleanName,
                email = cleanEmail,
                phone = cleanPhone
            )
        )
        Result.success(session)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun registerProfessional(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        expertRole: ExpertRole,
        licenseNumber: String,
        credentials: String,
        experienceYears: Int,
        practiceArea: String,
        city: String,
        languages: String
    ): Result<ActiveSession> = try {
        val cleanName = fullName.trim().take(100)
        val cleanEmail = email.trim().lowercase().take(150)
        val cleanPhone = phone.trim().take(20)
        val cleanLicense = licenseNumber.trim().uppercase().take(40)
        val cleanCred = credentials.trim().take(100)
        val cleanPractice = practiceArea.trim().take(120)
        val cleanCity = city.trim().take(60)
        require(cleanName.isNotEmpty()) { "Full name is required." }
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "Enter a valid email address." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }
        require(password.length >= 6) { "Password must be at least 6 characters." }
        require(cleanLicense.length >= 4) { "Enter your Bar Council / ICAI / ICSI registration number." }
        require(cleanPractice.isNotEmpty()) { "Enter your primary practice area." }
        require(cleanCity.isNotEmpty()) { "Enter your city of practice." }
        require(!AdminPolicy.isMainAdminEmail(cleanEmail)) {
            "This email is reserved for a Main Admin. Please use the Admin Portal."
        }
        require(dao.getAccountByEmail(cleanEmail) == null) { "An account with this email already exists." }

        val prefix = when (expertRole) {
            ExpertRole.LAWYER, ExpertRole.IP_ATTORNEY -> if (cleanName.startsWith("Adv.", ignoreCase = true)) "" else "Adv. "
            ExpertRole.CA -> if (cleanName.startsWith("CA ", ignoreCase = true)) "" else "CA "
            ExpertRole.CS -> if (cleanName.startsWith("CS ", ignoreCase = true)) "" else "CS "
        }
        val formattedProName = "$prefix$cleanName".trim()

        val salt = AuthSecurity.generateSalt()
        val hash = AuthSecurity.hashPassword(password, salt)
        val accountId = UUID.randomUUID().toString()
        dao.insertAccount(
            UserAccount(
                id = accountId,
                fullName = formattedProName,
                email = cleanEmail,
                phone = cleanPhone,
                role = AccountRole.PROFESSIONAL.key,
                passwordSalt = salt,
                passwordHash = hash
            )
        )
        val newPro = ProfessionalProfileEntity(
            id = "pro_${UUID.randomUUID().toString().take(8)}",
            accountId = cloudSync?.currentFirebaseUid() ?: accountId,
            name = formattedProName,
            role = expertRole.key,
            credentials = cleanCred.ifEmpty { expertRole.label },
            licenseNumber = cleanLicense,
            experienceYears = experienceYears.coerceIn(0, 60),
            practiceArea = cleanPractice,
            languagesCsv = languages.trim().ifEmpty { "English,Hindi" },
            rating = "4.8",
            consultationsDone = "New",
            city = cleanCity,
            phone = cleanPhone,
            email = cleanEmail,
            verificationStatus = VerificationStatus.PENDING.key,
            isTicketVerified = false,
            isRecommended = false,
            nextAvailable = "Upon Approval"
        )
        dao.upsertProfessional(newPro)
        cloudSync?.pushProfessional(newPro)
        val session = ActiveSession(
            id = 1,
            accountId = accountId,
            role = AccountRole.PROFESSIONAL.key,
            displayName = formattedProName,
            email = cleanEmail,
            phone = cleanPhone
        )
        dao.upsertActiveSession(session)
        Result.success(session)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun claimFirstAdmin(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<ActiveSession> = try {
        val cleanEmail = email.trim().lowercase().take(150)
        val cleanPhone = phone.trim().take(20)
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "Enter a valid Main Admin email." }
        require(AdminPolicy.isMainAdminEmail(cleanEmail)) {
            "Only authorized Main Admin emails (consult.vakeeldesk@gmail.com or buildolive4@gmail.com) can activate Main Admin access."
        }
        require(password.length >= 6) { "Admin password must be at least 6 characters." }
        val defaultName = when (cleanEmail) {
            "consult.vakeeldesk@gmail.com" -> "VakeelDesk Main Admin"
            "buildolive4@gmail.com" -> "Buildolive Main Admin"
            else -> "Main Admin"
        }
        val cleanName = fullName.trim().take(100).ifEmpty { defaultName }

        val existing = dao.getAccountByEmail(cleanEmail)
        val salt = AuthSecurity.generateSalt()
        val hash = AuthSecurity.hashPassword(password, salt)

        val accountId = if (existing != null) {
            require(existing.authProvider == "GOOGLE") {
                "Password is already configured for $cleanEmail. Please use Sign In instead."
            }
            dao.updateAccountPasswordAndRole(
                id = existing.id,
                fullName = cleanName,
                phone = cleanPhone.ifBlank { existing.phone },
                role = AccountRole.ADMIN.key,
                salt = salt,
                hash = hash
            )
            existing.id
        } else {
            val newId = UUID.randomUUID().toString()
            dao.insertAccount(
                UserAccount(
                    id = newId,
                    fullName = cleanName,
                    email = cleanEmail,
                    phone = cleanPhone,
                    role = AccountRole.ADMIN.key,
                    passwordSalt = salt,
                    passwordHash = hash,
                    authProvider = "LOCAL"
                )
            )
            newId
        }

        val session = ActiveSession(
            id = 1,
            accountId = accountId,
            role = AccountRole.ADMIN.key,
            displayName = cleanName,
            email = cleanEmail,
            phone = cleanPhone
        )
        dao.upsertActiveSession(session)
        Result.success(session)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun login(identifier: String, password: String): Result<ActiveSession> = try {
        val cleanId = identifier.trim().lowercase()
        require(cleanId.isNotEmpty() && password.isNotEmpty()) { "Email/Name and password are required." }
        val account = dao.getAccountByIdentifier(cleanId)
            ?: throw IllegalArgumentException("No account found with that email or Co-Admin name.")
        require(account.authProvider != "GOOGLE") {
            "This email is linked with Google Sign-In. Please tap Continue with Google."
        }
        val valid = AuthSecurity.verifyPassword(password, account.passwordSalt, account.passwordHash)
        require(valid) { "Incorrect password. Please try again." }

        val session = ActiveSession(
            id = 1,
            accountId = account.id,
            role = account.role,
            displayName = account.fullName,
            email = account.email,
            phone = account.phone,
            authProvider = account.authProvider
        )
        dao.upsertActiveSession(session)
        Result.success(session)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun signInWithGoogleAccount(
        fullName: String,
        email: String,
        preferredRole: AccountRole = AccountRole.CLIENT,
        phone: String = "",
        expertRole: ExpertRole = ExpertRole.LAWYER,
        licenseNumber: String = "",
        city: String = "Delhi NCR",
        verifiedByGoogle: Boolean = false
    ): Result<ActiveSession> = try {
        val cleanEmail = email.trim().lowercase().take(150)
        val cleanName = fullName.trim().take(100).ifEmpty {
            cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        }
        val cleanPhone = phone.trim().take(20)
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "Enter a valid Google email address." }
        val isAuthorizedMainAdmin = verifiedByGoogle && AdminPolicy.isMainAdminEmail(cleanEmail)

        val existing = dao.getAccountByEmail(cleanEmail)
        if (existing != null) {
            if (!verifiedByGoogle && (AccountRole.fromKey(existing.role).hasAdminAccess() || AdminPolicy.isMainAdminEmail(cleanEmail))) {
                throw IllegalArgumentException(
                    "Main Admin accounts require live Google Sign-In or Email + Password inside the Admin Portal."
                )
            }
            val effectiveRole = if (isAuthorizedMainAdmin) AccountRole.ADMIN.key else existing.role
            if (isAuthorizedMainAdmin && existing.role != AccountRole.ADMIN.key) {
                dao.updateAccountRoleAndProvider(existing.id, AccountRole.ADMIN.key, "GOOGLE")
            }
            val effectiveName = existing.fullName.ifBlank { cleanName }
            dao.upsertUserProfile(
                UserProfile(
                    id = 1,
                    fullName = effectiveName,
                    email = existing.email,
                    phone = existing.phone.ifBlank { cleanPhone }.ifBlank { null }
                )
            )
            val session = ActiveSession(
                id = 1,
                accountId = existing.id,
                role = effectiveRole,
                displayName = effectiveName,
                email = existing.email,
                phone = existing.phone.ifBlank { cleanPhone },
                authProvider = "GOOGLE"
            )
            dao.upsertActiveSession(session)
            return Result.success(session)
        }

        if (!verifiedByGoogle && AdminPolicy.isMainAdminEmail(cleanEmail)) {
            throw IllegalArgumentException(
                "Main Admin accounts require live Google Sign-In or Email + Password inside the Admin Portal."
            )
        }

        val targetRole = when {
            isAuthorizedMainAdmin -> AccountRole.ADMIN
            preferredRole == AccountRole.PROFESSIONAL -> AccountRole.PROFESSIONAL
            else -> AccountRole.CLIENT
        }
        val formattedName = if (targetRole == AccountRole.PROFESSIONAL) {
            val prefix = when (expertRole) {
                ExpertRole.LAWYER, ExpertRole.IP_ATTORNEY -> if (cleanName.startsWith("Adv.", ignoreCase = true)) "" else "Adv. "
                ExpertRole.CA -> if (cleanName.startsWith("CA ", ignoreCase = true)) "" else "CA "
                ExpertRole.CS -> if (cleanName.startsWith("CS ", ignoreCase = true)) "" else "CS "
            }
            "$prefix$cleanName".trim()
        } else cleanName

        val randomSalt = AuthSecurity.generateSalt()
        val unguessableHash = AuthSecurity.hashPassword(UUID.randomUUID().toString() + randomSalt, randomSalt)
        val accountId = UUID.randomUUID().toString()
        dao.insertAccount(
            UserAccount(
                id = accountId,
                fullName = formattedName,
                email = cleanEmail,
                phone = cleanPhone,
                role = targetRole.key,
                passwordSalt = randomSalt,
                passwordHash = unguessableHash,
                authProvider = "GOOGLE"
            )
        )

        if (targetRole == AccountRole.PROFESSIONAL) {
            val cleanLicense = licenseNumber.trim().uppercase().take(40)
                .ifEmpty { "BAR-GOOGLE-${Random.nextInt(1000, 9999)}" }
            val cleanCity = city.trim().take(60).ifEmpty { "Delhi NCR" }
            val newGooglePro = ProfessionalProfileEntity(
                id = "pro_${UUID.randomUUID().toString().take(8)}",
                accountId = cloudSync?.currentFirebaseUid() ?: accountId,
                name = formattedName,
                role = expertRole.key,
                credentials = "${expertRole.label} (Google Verified)",
                licenseNumber = cleanLicense,
                experienceYears = 5,
                practiceArea = "Court, Civil & Advisory",
                languagesCsv = "English,Hindi",
                rating = "4.8",
                consultationsDone = "New",
                city = cleanCity,
                phone = cleanPhone,
                email = cleanEmail,
                verificationStatus = VerificationStatus.PENDING.key,
                isTicketVerified = false,
                isRecommended = false,
                nextAvailable = "Upon Approval"
            )
            dao.upsertProfessional(newGooglePro)
            cloudSync?.pushProfessional(newGooglePro)
        } else {
            dao.upsertUserProfile(
                UserProfile(
                    id = 1,
                    fullName = formattedName,
                    email = cleanEmail,
                    phone = cleanPhone.ifBlank { null }
                )
            )
        }

        val session = ActiveSession(
            id = 1,
            accountId = accountId,
            role = targetRole.key,
            displayName = formattedName,
            email = cleanEmail,
            phone = cleanPhone,
            authProvider = "GOOGLE"
        )
        dao.upsertActiveSession(session)
        Result.success(session)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun continueAsGuest(): Result<ActiveSession> = try {
        val session = ActiveSession(
            id = 1,
            accountId = null,
            role = AccountRole.GUEST.key,
            displayName = "Guest User",
            email = "",
            phone = ""
        )
        dao.upsertActiveSession(session)
        Result.success(session)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun logout(): Result<Unit> = try {
        dao.clearActiveSession()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- ADMIN ACTIONS (Role Checked) ---
    private suspend fun requireAdminSession() {
        val session = dao.getActiveSession()
        val role = AccountRole.fromKey(session?.role.orEmpty())
        require(role.hasAdminAccess()) {
            "Admin sign-in is required for this action."
        }
    }

    private suspend fun requireMainAdminSession() {
        val session = dao.getActiveSession()
        require(session?.role == AccountRole.ADMIN.key) {
            "Only Main Admins can manage Co-Admin accounts."
        }
    }

    suspend fun createCoAdmin(
        fullName: String,
        password: String,
        email: String = "",
        phone: String = ""
    ): Result<Unit> = try {
        requireMainAdminSession()
        val cleanName = fullName.trim().take(80)
        val cleanPhone = phone.trim().take(20)
        require(cleanName.length >= 2) { "Co-Admin name must be at least 2 characters." }
        require(password.length >= 6) { "Password must be at least 6 characters." }
        require(dao.getAdminByName(cleanName.lowercase()) == null) {
            "An Admin or Co-Admin with this name already exists."
        }
        val rawEmail = email.trim().lowercase().take(150)
        val finalEmail = if (rawEmail.isNotEmpty()) {
            require(rawEmail.contains("@") && rawEmail.contains(".")) {
                "Enter a valid optional email or leave it blank."
            }
            require(!AdminPolicy.isMainAdminEmail(rawEmail)) {
                "This email is reserved for a Main Admin."
            }
            require(dao.getAccountByEmail(rawEmail) == null) {
                "An account with this email already exists."
            }
            rawEmail
        } else {
            val slug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), ".").trim('.').ifEmpty { "member" }
            "co.$slug.${Random.nextInt(1000, 9999)}@coadmin.vakeeldesk.local"
        }

        val salt = AuthSecurity.generateSalt()
        val hash = AuthSecurity.hashPassword(password, salt)
        dao.insertAccount(
            UserAccount(
                id = UUID.randomUUID().toString(),
                fullName = cleanName,
                email = finalEmail,
                phone = cleanPhone,
                role = AccountRole.CO_ADMIN.key,
                passwordSalt = salt,
                passwordHash = hash,
                authProvider = "LOCAL"
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteCoAdmin(accountId: String): Result<Unit> = try {
        requireMainAdminSession()
        dao.deleteCoAdminById(accountId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminUpdateService(
        id: String,
        title: String,
        startingPriceInr: Long,
        standardPriceInr: Long,
        turnaroundLabel: String,
        isActive: Boolean,
        requiredDocsCsv: String = ""
    ): Result<Unit> = try {
        requireAdminSession()
        val cleanTitle = title.trim().take(120)
        require(cleanTitle.isNotEmpty()) { "Service title is required." }
        require(startingPriceInr >= 0L && standardPriceInr >= 0L) { "Prices cannot be negative." }
        val normalizedDocs = requiredDocsCsv
            .split("|", "\n", ",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("|")
            .take(800)
        dao.updateManagedServicePricing(
            id = id,
            title = cleanTitle,
            startPrice = startingPriceInr,
            stdPrice = standardPriceInr.coerceAtLeast(startingPriceInr),
            turnaround = turnaroundLabel.trim().ifEmpty { "2–5 Days" }.take(40),
            isActive = isActive,
            requiredDocsCsv = normalizedDocs,
            updatedAt = System.currentTimeMillis()
        )
        dao.getManagedServiceById(id)?.let { updated ->
            cloudSync?.pushManagedService(updated)?.getOrThrow()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminAddService(
        title: String,
        subtitle: String,
        category: ServiceCategory,
        startingPriceInr: Long,
        standardPriceInr: Long,
        govtFeeNote: String,
        turnaroundLabel: String,
        requiredDocsCsv: String = ""
    ): Result<Unit> = try {
        requireAdminSession()
        val cleanTitle = title.trim().take(120)
        require(cleanTitle.isNotEmpty()) { "Service title is required." }
        require(startingPriceInr >= 0L) { "Price must be valid." }
        val normalizedDocs = requiredDocsCsv
            .split("|", "\n", ",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("|")
            .take(800)
        val newEntity = ManagedServiceEntity(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            shortTitle = cleanTitle.take(22),
            subtitle = subtitle.trim().ifEmpty { "Handled by verified VakeelDesk professionals." }.take(220),
            category = category.key,
            startingPriceInr = startingPriceInr,
            standardPriceInr = standardPriceInr.coerceAtLeast(startingPriceInr),
            govtFeeNote = govtFeeNote.trim().ifEmpty { "Fixed professional fee" }.take(80),
            turnaroundLabel = turnaroundLabel.trim().ifEmpty { "2–5 Days" }.take(40),
            rating = "4.9",
            popular = false,
            featuredTop = false,
            isActive = true,
            requiredDocsCsv = normalizedDocs
        )
        dao.upsertManagedService(newEntity)
        cloudSync?.pushManagedService(newEntity)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminUpdatePricingConfig(
        audioCallFeeInr: Long,
        videoCallFeeInr: Long,
        rentAgreementApiBaseUrl: String,
        courtsApiBaseUrl: String = "",
        courtsApiKey: String = "",
        esahayakStampApiKey: String = "",
        razorpayKeyId: String = "",
        razorpayPaymentLinkUrl: String = ""
    ): Result<Unit> = try {
        requireAdminSession()
        require(audioCallFeeInr >= 1L && videoCallFeeInr >= 1L) { "Callback fees must be greater than ₹0." }
        val cleanRentUrl = rentAgreementApiBaseUrl.trim()
        if (cleanRentUrl.isNotEmpty()) {
            require(RentAgreementApiClient.isSafeExternalHttpsUrl(cleanRentUrl)) {
                "Rent Agreement API URL must be a valid public HTTPS URL."
            }
        }
        val cleanCourtsUrl = courtsApiBaseUrl.trim()
        if (cleanCourtsUrl.isNotEmpty()) {
            require(RentAgreementApiClient.isSafeExternalHttpsUrl(cleanCourtsUrl)) {
                "All-Courts Case API URL must be a valid public HTTPS URL."
            }
        }
        val cleanRzpLink = razorpayPaymentLinkUrl.trim()
        if (cleanRzpLink.isNotEmpty()) {
            require(RentAgreementApiClient.isSafeExternalHttpsUrl(cleanRzpLink)) {
                "Razorpay Payment Link URL must be a valid public HTTPS URL."
            }
        }
        val updatedPricing = AppPricingConfig(
            id = 1,
            audioCallFeeInr = audioCallFeeInr,
            videoCallFeeInr = videoCallFeeInr,
            rentAgreementApiBaseUrl = cleanRentUrl,
            courtsApiBaseUrl = cleanCourtsUrl,
            courtsApiKey = courtsApiKey.trim().take(240),
            esahayakStampApiKey = esahayakStampApiKey.trim().take(240),
            razorpayKeyId = razorpayKeyId.trim().take(80),
            razorpayPaymentLinkUrl = cleanRzpLink,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertPricingConfig(updatedPricing)
        cloudSync?.pushPricingConfig(updatedPricing)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminUpdateProfessionalVerification(
        professionalId: String,
        status: VerificationStatus,
        rejectionReason: String? = null
    ): Result<Unit> = try {
        requireAdminSession()
        dao.updateProfessionalVerification(
            id = professionalId,
            status = status.key,
            reason = rejectionReason?.trim()?.takeIf { it.isNotEmpty() }?.take(200),
            updatedAt = System.currentTimeMillis()
        )
        dao.getProfessionalById(professionalId)?.let { pro ->
            cloudSync?.pushProfessional(pro)?.getOrThrow()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminUpdateProfessionalTicketVerified(
        professionalId: String,
        isTicketVerified: Boolean
    ): Result<Unit> = try {
        requireAdminSession()
        dao.updateProfessionalTicketVerified(
            id = professionalId,
            isTicketVerified = isTicketVerified,
            updatedAt = System.currentTimeMillis()
        )
        dao.getProfessionalById(professionalId)?.let { pro ->
            cloudSync?.pushProfessional(pro)?.getOrThrow()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminUpdateProfessionalRecommended(
        professionalId: String,
        isRecommended: Boolean
    ): Result<Unit> = try {
        requireAdminSession()
        dao.updateProfessionalRecommended(
            id = professionalId,
            isRecommended = isRecommended,
            updatedAt = System.currentTimeMillis()
        )
        dao.getProfessionalById(professionalId)?.let { pro ->
            cloudSync?.pushProfessional(pro)?.getOrThrow()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminSaveExpertProfile(
        id: String?,
        name: String,
        role: ExpertRole,
        credentials: String,
        licenseNumber: String,
        experienceYears: Int,
        practiceArea: String,
        languagesCsv: String,
        city: String,
        phone: String,
        email: String,
        chargesLabel: String,
        photoPath: String,
        nextAvailable: String,
        isRecommended: Boolean,
        isTicketVerified: Boolean
    ): Result<Unit> = try {
        requireAdminSession()
        val cleanName = name.trim().take(100)
        val cleanLicense = licenseNumber.trim().uppercase().take(48)
        require(cleanName.isNotEmpty()) { "Expert name is required." }
        require(cleanLicense.isNotEmpty()) { "Bar / ICAI / ICSI number is required." }
        val existing = id?.let { targetId ->
            dao.getProfessionalsCount()
            targetId
        }
        val finalId = existing?.takeIf { it.isNotBlank() } ?: "exp_adm_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val savedPro = ProfessionalProfileEntity(
            id = finalId,
            accountId = null,
            name = cleanName,
            role = role.key,
            credentials = credentials.trim().ifEmpty { role.label }.take(120),
            licenseNumber = cleanLicense,
            experienceYears = experienceYears.coerceIn(0, 70),
            practiceArea = practiceArea.trim().ifEmpty { "Legal & Tax Consultation" }.take(160),
            languagesCsv = languagesCsv.trim().ifEmpty { "English,Hindi" }.take(100),
            rating = "4.9",
            consultationsDone = "Verified",
            city = city.trim().ifEmpty { "Delhi NCR" }.take(60),
            phone = phone.trim().take(20),
            email = email.trim().take(150),
            verificationStatus = VerificationStatus.APPROVED.key,
            rejectionReason = null,
            isTicketVerified = isTicketVerified,
            isRecommended = isRecommended,
            chargesLabel = chargesLabel.trim().ifEmpty { "Audio ₹99 • Video ₹499" }.take(80),
            photoPath = photoPath.trim().take(250_000),
            nextAvailable = nextAvailable.trim().ifEmpty { "Available Today" }.take(60),
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.upsertProfessional(savedPro)
        cloudSync?.pushProfessional(savedPro)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminDeleteExpertProfile(professionalId: String): Result<Unit> = try {
        requireAdminSession()
        dao.deleteProfessionalById(professionalId)
        cloudSync?.deleteProfessional(professionalId)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminDeleteService(serviceId: String): Result<Unit> = try {
        requireAdminSession()
        dao.deleteManagedServiceById(serviceId)
        cloudSync?.deleteManagedService(serviceId)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminSaveContentConfig(config: AppContentConfig): Result<Unit> = try {
        requireAdminSession()
        val updatedContent = config.copy(
            id = 1,
            heroHeadline = config.heroHeadline.trim().ifEmpty { "Your Legal Shield," }.take(80),
            heroHighlightWord = config.heroHighlightWord.trim().take(40),
            heroSubtitle = config.heroSubtitle.trim().ifEmpty { "Verified Bar Advocates, CAs & Company Secretaries • 10-Min Connect" }.take(160),
            priorityTag = config.priorityTag.trim().ifEmpty { "PRIORITY DESK" }.take(32),
            priorityTitle = config.priorityTitle.trim().ifEmpty { "Instant Legal & Tax Callback" }.take(80),
            prioritySubtitle = config.prioritySubtitle.trim().ifEmpty { "Free 5-Min Quick Chat • Verified Experts on Call" }.take(120),
            servicesHubTitle = config.servicesHubTitle.trim().ifEmpty { "What do you need help with?" }.take(80),
            servicesHubSubtitle = config.servicesHubSubtitle.trim().ifEmpty { "Instant court, property & compliance desk" }.take(120),
            liveAnnouncement = config.liveAnnouncement.trim().take(200),
            academyBannerPath = config.academyBannerPath.trim().take(250_000),
            academyTitle = config.academyTitle.trim().ifEmpty { "VakeelDesk Academy" }.take(60),
            academySubtitle = config.academySubtitle.trim().ifEmpty { "DBRAU BA.LL.B • ₹2,000/mo EMI • Free Hostel" }.take(120),
            buttonConfigJson = config.buttonConfigJson.take(16_000),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertContentConfig(updatedContent)
        cloudSync?.pushContentConfig(updatedContent)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminSaveDynamicResource(
        id: String?,
        resourceType: String,
        title: String,
        subtitle: String,
        badge: String,
        targetUrl: String,
        imagePath: String,
        highlighted: Boolean
    ): Result<Unit> = try {
        requireAdminSession()
        val cleanTitle = title.trim().take(120)
        require(cleanTitle.isNotEmpty()) { "Title is required." }
        val cleanUrl = targetUrl.trim()
        if (cleanUrl.isNotEmpty()) {
            require(RentAgreementApiClient.isSafeExternalHttpsUrl(cleanUrl) || cleanUrl.startsWith("http://")) {
                "Enter a valid portal or resource URL (https://...)."
            }
        }
        val savedResource = DynamicResourceEntity(
            id = id?.takeIf { it.isNotBlank() } ?: "res_${UUID.randomUUID().toString().take(8)}",
            resourceType = resourceType.trim().uppercase().take(24),
            title = cleanTitle,
            subtitle = subtitle.trim().take(220),
            badge = badge.trim().ifEmpty { "OFFICIAL" }.take(32),
            targetUrl = cleanUrl.take(300),
            imagePath = imagePath.trim().take(250_000),
            highlighted = highlighted,
            createdAtMillis = System.currentTimeMillis()
        )
        dao.upsertDynamicResource(savedResource)
        cloudSync?.pushDynamicResource(savedResource)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminDeleteDynamicResource(resourceId: String): Result<Unit> = try {
        requireAdminSession()
        dao.deleteDynamicResourceById(resourceId)
        cloudSync?.deleteDynamicResource(resourceId)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminSendBroadcastNotification(
        title: String,
        message: String,
        audience: String,
        category: String,
        actionUrl: String
    ): Result<Unit> = try {
        requireAdminSession()
        val cleanTitle = title.trim().take(140)
        val cleanMessage = message.trim().take(600)
        require(cleanTitle.isNotEmpty()) { "Notification title is required." }
        require(cleanMessage.isNotEmpty()) { "Notification message is required." }
        val cleanUrl = actionUrl.trim().take(360)
        if (cleanUrl.isNotEmpty()) {
            require(RentAgreementApiClient.isSafeExternalHttpsUrl(cleanUrl) || cleanUrl.startsWith("http://")) {
                "Enter a valid link URL (https://...)."
            }
        }
        val session = dao.getActiveSession()
        val senderUid = cloudSync?.currentFirebaseUid() ?: session?.accountId ?: "admin"
        val entity = BroadcastNotificationEntity(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            message = cleanMessage,
            audience = if (audience in listOf("ALL", "PARTNERS", "USERS")) audience else "ALL",
            category = if (category in listOf("JUDGEMENT", "NEW_SERVICE", "OFFER", "ALERT")) category else "ALERT",
            actionUrl = cleanUrl,
            senderUid = senderUid,
            createdAtMillis = System.currentTimeMillis()
        )
        dao.upsertBroadcastNotification(entity)
        cloudSync?.pushBroadcastNotification(entity)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun adminDeleteBroadcastNotification(notificationId: String): Result<Unit> = try {
        requireAdminSession()
        dao.deleteBroadcastNotificationById(notificationId)
        cloudSync?.deleteBroadcastNotification(notificationId)?.getOrThrow()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveVisitingCard(
        id: String?,
        fullName: String,
        designation: String,
        enrollmentNumber: String,
        barCouncilOrFirm: String,
        practiceAreas: String,
        experienceYears: Int,
        cityCourt: String,
        chamberAddress: String,
        phone: String,
        whatsapp: String,
        email: String,
        websiteOrPortal: String,
        photoPath: String
    ): Result<VisitingCardEntity> = try {
        val cleanName = fullName.trim().take(100)
        require(cleanName.isNotEmpty()) { "Partner full name is required." }
        val session = dao.getActiveSession()
        val isVerifiedPartner = session != null && AccountRole.fromKey(session.role).hasAdminAccess()
        val ownerUid = cloudSync?.currentFirebaseUid() ?: session?.accountId.orEmpty()
        val cleanPhone = phone.trim().take(24)
        val cleanWa = whatsapp.trim().ifBlank { cleanPhone }.take(24)
        val card = VisitingCardEntity(
            id = id?.takeIf { it.isNotBlank() } ?: "card_${UUID.randomUUID().toString().take(8)}",
            ownerUid = ownerUid,
            fullName = cleanName,
            designation = designation.trim().ifBlank { "ADVOCATE & LEGAL CONSULTANT" }.take(100),
            enrollmentNumber = enrollmentNumber.trim().uppercase().take(50),
            barCouncilOrFirm = barCouncilOrFirm.trim().take(120),
            practiceAreas = practiceAreas.trim().take(180),
            experienceYears = experienceYears.coerceIn(0, 75),
            cityCourt = cityCourt.trim().take(100),
            chamberAddress = chamberAddress.trim().take(220),
            phone = cleanPhone,
            whatsapp = cleanWa,
            email = email.trim().take(140),
            websiteOrPortal = websiteOrPortal.trim().take(240),
            photoPath = photoPath.trim().take(250_000),
            isVerified = isVerifiedPartner,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertVisitingCard(card)
        cloudSync?.pushVisitingCard(card)
        Result.success(card)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteVisitingCard(cardId: String): Result<Unit> = try {
        dao.deleteVisitingCardById(cardId)
        cloudSync?.deleteVisitingCard(cardId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- TOP 3 FEATURED FLOWS (Court Marriage, Rent Agreement + API, Vehicle/Court Challan) ---
    suspend fun submitCourtMarriage(
        brideName: String,
        groomName: String,
        marriageType: String,
        preferredDate: String,
        city: String,
        state: String,
        phone: String,
        notes: String?,
        feeInr: Long
    ): Result<String> = try {
        val cleanBride = brideName.trim().take(80)
        val cleanGroom = groomName.trim().take(80)
        val cleanPhone = phone.trim().take(20)
        require(cleanBride.isNotEmpty() && cleanGroom.isNotEmpty()) { "Bride & Groom names are required." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }

        val srn = "VD-CM-${Random.nextInt(1000, 9999)}"
        val now = System.currentTimeMillis()
        val summary = buildString {
            append("Type: $marriageType • Date: $preferredDate • City: ${city.trim().ifEmpty { state }}")
            if (!notes.isNullOrBlank()) append(" • ${notes.trim()}")
        }
        val cmApp = ServiceApplication(
            id = UUID.randomUUID().toString(),
            serviceId = "court_marriage",
            serviceTitle = "Court Marriage Registration",
            category = ServiceCategory.COURT_PERSONAL.key,
            planName = marriageType,
            amountInr = feeInr,
            businessName = "$cleanGroom & $cleanBride",
            applicantName = cleanGroom,
            phone = cleanPhone,
            state = state,
            notes = summary.take(500),
            status = ApplicationStage.SUBMITTED.key,
            referenceCode = srn,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertApplication(cmApp)
        cloudSync?.pushServiceApplication(cmApp)
        Result.success(srn)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitRentAgreement(
        landlordName: String,
        tenantName: String,
        propertyAddress: String,
        city: String,
        state: String,
        monthlyRentInr: Long,
        securityDepositInr: Long,
        tenureMonths: Int,
        stampDutyInr: Long,
        phone: String,
        serviceFeeInr: Long,
        extraRequest: RentAgreementApiRequest? = null
    ): Result<Pair<String, RentAgreementSyncResult>> = try {
        val cleanLandlord = landlordName.trim().take(80)
        val cleanTenant = tenantName.trim().take(80)
        val cleanAddr = propertyAddress.trim().take(220)
        val cleanPhone = phone.trim().take(20)
        require(cleanLandlord.isNotEmpty() && cleanTenant.isNotEmpty()) { "Landlord & Tenant names are required." }
        require(cleanAddr.isNotEmpty()) { "Property address is required." }
        require(monthlyRentInr > 0L) { "Enter a valid monthly rent." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }

        val srn = "VD-RA-${Random.nextInt(1000, 9999)}"
        val config = dao.getPricingConfig() ?: AppPricingConfig()
        val payload = (extraRequest ?: RentAgreementApiRequest(
            landlordName = cleanLandlord,
            tenantName = cleanTenant,
            phone = cleanPhone,
            state = state,
            city = city.trim().ifEmpty { state },
            propertyAddress = cleanAddr,
            monthlyRentInr = monthlyRentInr,
            securityDepositInr = securityDepositInr,
            tenureMonths = tenureMonths,
            stampDutyInr = stampDutyInr,
            referenceCode = srn
        )).copy(
            landlordName = cleanLandlord,
            tenantName = cleanTenant,
            phone = cleanPhone,
            state = state,
            city = city.trim().ifEmpty { state },
            propertyAddress = cleanAddr,
            monthlyRentInr = monthlyRentInr,
            securityDepositInr = securityDepositInr,
            tenureMonths = tenureMonths,
            stampDutyInr = stampDutyInr,
            referenceCode = srn
        )

        val syncResult = RentAgreementApiClient.submitIfConfigured(
            adminOverrideUrl = config.rentAgreementApiBaseUrl,
            payload = payload
        )

        val now = System.currentTimeMillis()
        val details = buildString {
            append("${payload.agreementType} • Rent: ₹$monthlyRentInr/mo • Deposit: ₹$securityDepositInr • $tenureMonths mos")
            if (payload.tenancyStartDate.isNotBlank()) append(" • Start: ${payload.tenancyStartDate}")
            append(" • Due: ${payload.rentDueDay}")
            if (payload.lockInMonths > 0) append(" • Lock-in: ${payload.lockInMonths}m")
            append(" • Escalation: ${payload.annualEscalationPct}%")
            append(" • Stamp Duty: Actuals")
            append(" • Address: $cleanAddr")
            if (payload.landlordIdNumber.isNotBlank()) append(" • Landlord ID: ${payload.landlordIdType}")
            if (payload.tenantIdNumber.isNotBlank()) append(" • Tenant ID: ${payload.tenantIdType}")
            if (payload.paymentRef.isNotBlank()) append(" • Payment: ${payload.paymentRef}")
            if (syncResult.syncedWithApi && !syncResult.remoteAgreementId.isNullOrBlank()) {
                append(" • API ID: ${syncResult.remoteAgreementId}")
            }
        }
        val rentApp = ServiceApplication(
            id = UUID.randomUUID().toString(),
            serviceId = "rent_agreement",
            serviceTitle = "Online Rent Agreement (E-Stamp)",
            category = ServiceCategory.LEGAL_DOCS.key,
            planName = if (syncResult.syncedWithApi) "API Synced (${payload.agreementType})" else "Digital Draft (${payload.agreementType})",
            amountInr = serviceFeeInr + stampDutyInr,
            businessName = "$cleanLandlord ↔ $cleanTenant",
            applicantName = cleanTenant,
            phone = cleanPhone,
            state = state,
            notes = details.take(650),
            status = ApplicationStage.SUBMITTED.key,
            referenceCode = srn,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertApplication(rentApp)
        cloudSync?.pushServiceApplication(rentApp)
        Result.success(srn to syncResult)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitVehicleChallan(
        vehicleNumber: String,
        challanNumber: String?,
        challanType: String,
        estimatedFineInr: Long,
        applicantName: String,
        state: String,
        phone: String,
        notes: String?,
        serviceFeeInr: Long
    ): Result<String> = try {
        val cleanVehicle = vehicleNumber.trim().uppercase().replace(" ", "").take(16)
        val cleanApplicant = applicantName.trim().take(80)
        val cleanPhone = phone.trim().take(20)
        require(cleanVehicle.length >= 6) { "Enter a valid vehicle number (e.g., DL01AB1234)." }
        require(cleanApplicant.isNotEmpty()) { "Applicant name is required." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }

        val srn = "VD-CH-${Random.nextInt(1000, 9999)}"
        val now = System.currentTimeMillis()
        val summary = buildString {
            append("Vehicle: $cleanVehicle • Mode: $challanType")
            if (!challanNumber.isNullOrBlank()) append(" • Challan#: ${challanNumber.trim().uppercase()}")
            if (estimatedFineInr > 0L) append(" • Est. Fine: ₹$estimatedFineInr")
            if (!notes.isNullOrBlank()) append(" • ${notes.trim()}")
        }
        val challanApp = ServiceApplication(
            id = UUID.randomUUID().toString(),
            serviceId = "vehicle_challan",
            serviceTitle = "Vehicle & Court Challan Settlement",
            category = ServiceCategory.COURT_PERSONAL.key,
            planName = challanType,
            amountInr = serviceFeeInr,
            businessName = cleanVehicle,
            applicantName = cleanApplicant,
            phone = cleanPhone,
            state = state,
            notes = summary.take(500),
            status = ApplicationStage.SUBMITTED.key,
            referenceCode = srn,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertApplication(challanApp)
        cloudSync?.pushServiceApplication(challanApp)
        Result.success(srn)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- STANDARD SERVICES, CONSULTATIONS, COMPLIANCE & PROFILE ---
    suspend fun saveUserProfile(
        fullName: String,
        email: String?,
        phone: String?,
        companyName: String?,
        entityType: String,
        state: String?,
        gstin: String?
    ): Result<Unit> = try {
        val cleanName = fullName.trim().take(100)
        require(cleanName.isNotEmpty()) { "Full name is required." }
        val profile = UserProfile(
            id = 1,
            fullName = cleanName,
            email = email?.trim()?.takeIf { it.isNotEmpty() }?.take(150),
            phone = phone?.trim()?.takeIf { it.isNotEmpty() }?.take(20),
            companyName = companyName?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
            entityType = EntityTypeOption.fromKey(entityType).key,
            state = state?.trim()?.takeIf { it.isNotEmpty() }?.take(60),
            gstin = gstin?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }?.take(20),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertUserProfile(profile)
        cloudSync?.pushUserProfile(profile)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitApplication(
        service: LegalServiceItem,
        plan: ServicePlan,
        businessName: String,
        applicantName: String,
        phone: String,
        state: String,
        notes: String?
    ): Result<String> = try {
        val cleanBiz = businessName.trim().take(120)
        val cleanApplicant = applicantName.trim().take(100)
        val cleanPhone = phone.trim().take(20)
        val cleanState = state.trim().take(60)
        require(cleanBiz.isNotEmpty()) { "Business, party or brand name is required." }
        require(cleanApplicant.isNotEmpty()) { "Applicant name is required." }
        require(cleanPhone.count { it.isDigit() } >= 6) { "Enter a valid phone number." }
        require(cleanState.isNotEmpty()) { "Please select a state." }

        val srn = "VD-2026-${Random.nextInt(1000, 9999)}"
        val now = System.currentTimeMillis()
        val application = ServiceApplication(
            id = UUID.randomUUID().toString(),
            serviceId = service.id,
            serviceTitle = service.title,
            category = service.category.key,
            planName = plan.name,
            amountInr = plan.priceInr,
            businessName = cleanBiz,
            applicantName = cleanApplicant,
            phone = cleanPhone,
            state = cleanState,
            notes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(500),
            status = ApplicationStage.SUBMITTED.key,
            referenceCode = srn,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertApplication(application)
        cloudSync?.pushServiceApplication(application)
        Result.success(srn)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateApplicationStatus(applicationId: String, newStatus: String): Result<Unit> = try {
        require(applicationId.isNotBlank()) { "Application ID is required." }
        val validatedStatus = ApplicationStage.fromKey(newStatus).key
        dao.updateApplicationStatus(applicationId, validatedStatus, System.currentTimeMillis())
        dao.getApplicationById(applicationId)?.let { updated ->
            cloudSync?.pushServiceApplication(updated, preserveExistingOwner = true)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteApplication(applicationId: String): Result<Unit> = try {
        dao.deleteApplicationById(applicationId)
        cloudSync?.deleteServiceApplication(applicationId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun bookConsultation(
        expert: ExpertSpecialist,
        mode: String,
        scheduledDate: String,
        scheduledSlot: String,
        language: String,
        topicSummary: String
    ): Result<Unit> = try {
        val cleanSummary = topicSummary.trim().take(500)
        require(cleanSummary.isNotEmpty()) { "Please describe your legal or tax query." }
        val normalizedMode = if (mode == "AUDIO") "AUDIO" else "VIDEO"
        val feeInr = if (normalizedMode == "AUDIO") expert.audioFeeInr else expert.videoFeeInr
        val now = System.currentTimeMillis()
        val consultation = ExpertConsultation(
            id = UUID.randomUUID().toString(),
            expertType = expert.role.key,
            expertName = expert.name,
            practiceArea = expert.practiceArea,
            consultationMode = normalizedMode,
            scheduledDate = scheduledDate.trim().take(40),
            scheduledSlot = scheduledSlot.trim().take(40),
            feeInr = feeInr,
            topicSummary = cleanSummary,
            language = language.trim().take(40),
            status = "SCHEDULED",
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertConsultation(consultation)
        cloudSync?.pushExpertConsultation(consultation)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateConsultationStatus(consultationId: String, newStatus: String): Result<Unit> = try {
        val safeStatus = when (newStatus) {
            "COMPLETED", "CANCELLED" -> newStatus
            else -> "SCHEDULED"
        }
        dao.updateConsultationStatus(consultationId, safeStatus, System.currentTimeMillis())
        dao.getConsultationById(consultationId)?.let { updated ->
            cloudSync?.pushExpertConsultation(updated, preserveExistingOwner = true)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteConsultation(consultationId: String): Result<Unit> = try {
        dao.deleteConsultationById(consultationId)
        cloudSync?.deleteExpertConsultation(consultationId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun rescheduleConsultation(
        consultationId: String,
        newDate: String,
        newSlot: String
    ): Result<Unit> = try {
        dao.rescheduleConsultation(
            id = consultationId,
            date = newDate.trim().take(40),
            slot = newSlot.trim().take(40),
            updatedAt = System.currentTimeMillis()
        )
        dao.getConsultationById(consultationId)?.let { updated ->
            cloudSync?.pushExpertConsultation(updated, preserveExistingOwner = true)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun addComplianceTask(
        title: String,
        category: String,
        dueDateLabel: String,
        priority: String,
        notes: String?
    ): Result<Unit> = try {
        val cleanTitle = title.trim().take(120)
        val cleanDue = dueDateLabel.trim().take(40)
        require(cleanTitle.isNotEmpty()) { "Compliance title is required." }
        require(cleanDue.isNotEmpty()) { "Due date is required." }
        val safeCategory = if (category in listOf("GST", "INCOME_TAX", "ROC_MCA", "TRADEMARK", "LABOR_PF")) {
            category
        } else "GST"
        val safePriority = if (priority in listOf("HIGH", "MEDIUM", "LOW")) priority else "MEDIUM"
        val now = System.currentTimeMillis()
        val task = ComplianceTask(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            category = safeCategory,
            dueDateLabel = cleanDue,
            priority = safePriority,
            notes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(400),
            completed = false,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertComplianceTask(task)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun toggleComplianceCompleted(taskId: String, completed: Boolean): Result<Unit> = try {
        dao.updateComplianceCompleted(taskId, completed, System.currentTimeMillis())
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteComplianceTask(taskId: String): Result<Unit> = try {
        dao.deleteComplianceById(taskId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun findApplicationByReference(referenceCode: String): ServiceApplication? {
        val clean = referenceCode.trim().uppercase()
        if (clean.isEmpty()) return null
        return dao.getApplicationByReference(clean)
    }

    suspend fun acceptApplicationLead(applicationId: String, advocateName: String): Result<Unit> = try {
        val session = dao.getActiveSession()
        val role = AccountRole.fromKey(session?.role.orEmpty())
        require(role == AccountRole.PROFESSIONAL || role.hasAdminAccess()) {
            "Advocate or Admin sign-in required to accept leads."
        }
        dao.acceptApplicationLead(
            id = applicationId,
            advocateName = advocateName.trim().ifEmpty { session?.displayName ?: "VakeelDesk Advocate" },
            status = ApplicationStage.DOCS_VERIFICATION.key,
            updatedAt = System.currentTimeMillis()
        )
        dao.getApplicationById(applicationId)?.let { updated ->
            cloudSync?.pushServiceApplication(updated, preserveExistingOwner = true)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitCaCsBooking(
        service: CaCsServiceItem,
        clientName: String,
        phone: String,
        city: String,
        attachedDocs: List<String> = emptyList(),
        paymentRef: String = ""
    ): Result<String> = try {
        val cleanClient = clientName.trim().take(100)
        val cleanPhone = phone.trim().take(20)
        val cleanCity = city.trim().ifEmpty { "India" }.take(60)
        require(cleanClient.isNotEmpty()) { "Full name or business name is required." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }

        val srn = "VD-${Random.nextInt(2000, 9999)}"
        val now = System.currentTimeMillis()
        val notesSummary = buildString {
            append("CA/CS Filing • Docs: ${service.docsHint}")
            if (attachedDocs.isNotEmpty()) {
                append(" • Uploaded (${attachedDocs.size}): ${attachedDocs.joinToString(", ")}")
            }
            if (paymentRef.isNotBlank()) {
                append(" • Payment: $paymentRef")
            }
        }
        val caApp = ServiceApplication(
            id = UUID.randomUUID().toString(),
            serviceId = "cacs_${service.sr}",
            serviceTitle = service.name,
            category = ServiceCategory.TAX_GST.key,
            planName = "${service.category} (Govt ₹${service.govtFeeInr} + Fee ₹${service.serviceFeeInr})",
            amountInr = service.totalFeeInr,
            businessName = cleanClient,
            applicantName = cleanClient,
            phone = cleanPhone,
            state = cleanCity,
            notes = notesSummary.take(650),
            status = ApplicationStage.SUBMITTED.key,
            referenceCode = srn,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertApplication(caApp)
        cloudSync?.pushServiceApplication(caApp)
        Result.success(srn)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitLawCourseAdmission(
        studentName: String,
        fatherName: String,
        phone: String,
        email: String,
        cityState: String,
        courseName: String,
        qualification: String,
        emiRequired: Boolean,
        hostelRequired: Boolean,
        attachedDocs: List<String>,
        registrationFeeInr: Long,
        paymentRef: String
    ): Result<String> = try {
        val cleanStudent = studentName.trim().take(100)
        val cleanPhone = phone.trim().take(20)
        require(cleanStudent.isNotEmpty()) { "Student full name is required." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile / WhatsApp number." }

        val srn = "VD-EDU-${Random.nextInt(1000, 9999)}"
        val now = System.currentTimeMillis()
        val summary = buildString {
            append("University: Dr. Bhimrao Ambedkar University • Course: $courseName")
            if (fatherName.isNotBlank()) append(" • Father: ${fatherName.trim()}")
            if (qualification.isNotBlank()) append(" • Qual: ${qualification.trim()}")
            append(" • Mode: Non-Attending • Monthly EMI: ${if (emiRequired) "Yes" else "No"} • Free Hostel: ${if (hostelRequired) "Yes" else "No"}")
            if (email.isNotBlank()) append(" • Email: ${email.trim()}")
            if (attachedDocs.isNotEmpty()) append(" • Uploaded Docs: ${attachedDocs.joinToString(", ")}")
            if (paymentRef.isNotBlank()) append(" • Payment: $paymentRef")
        }
        val lawApp = ServiceApplication(
            id = UUID.randomUUID().toString(),
            serviceId = "law_course_admission",
            serviceTitle = "Law Admission — $courseName",
            category = ServiceCategory.COURT_PERSONAL.key,
            planName = "Dr. Bhimrao Ambedkar Univ. (Reg. ₹$registrationFeeInr)",
            amountInr = registrationFeeInr,
            businessName = "$cleanStudent ($courseName)",
            applicantName = cleanStudent,
            phone = cleanPhone,
            state = cityState.trim().ifEmpty { "Uttar Pradesh" },
            notes = summary.take(700),
            status = ApplicationStage.SUBMITTED.key,
            referenceCode = srn,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertApplication(lawApp)
        cloudSync?.pushServiceApplication(lawApp)
        Result.success(srn)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun fetchAndTrackCourtCase(
        courtLevel: CourtLevel,
        cnrOrCaseNumber: String
    ): Result<CourtCaseLookupResult> = executeEciCourtSearch(
        EciSearchRequest(
            courtLevel = courtLevel,
            mode = EciSearchMode.CASE_CNR,
            cnr = cnrOrCaseNumber.trim().uppercase().take(32)
        ),
        autoTrackFirst = true
    )

    suspend fun executeEciCourtSearch(
        request: EciSearchRequest,
        autoTrackFirst: Boolean = false
    ): Result<CourtCaseLookupResult> = try {
        val config = dao.getPricingConfig() ?: AppPricingConfig()
        val lookup = CourtCaseApiClient.executeEciSearch(
            adminBaseUrl = config.courtsApiBaseUrl,
            adminApiKey = config.courtsApiKey,
            request = request
        )
        if (autoTrackFirst || (request.mode == EciSearchMode.CASE_CNR && lookup.caseNumber.length >= 4)) {
            val safeNum = lookup.caseNumber.trim().uppercase().take(36)
            val now = System.currentTimeMillis()
            dao.upsertTrackedCase(
                TrackedCaseEntity(
                    id = "case_${safeNum.replace(Regex("[^A-Z0-9]"), "_")}",
                    caseNumber = safeNum,
                    caseTitle = lookup.caseTitle,
                    courtName = lookup.courtName,
                    caseType = lookup.caseType,
                    currentStatus = lookup.currentStatus,
                    nextHearingDate = lookup.nextHearingDate,
                    latestUpdate = lookup.latestUpdate,
                    historyLog = "Synced (${request.courtLevel.shortLabel}) — ${lookup.currentStatus}: ${lookup.latestUpdate}".take(1200),
                    alertsEnabled = true,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        }
        Result.success(lookup)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveEciResultToTracker(
        courtLevel: CourtLevel,
        item: EciSearchResultItem
    ): Result<Unit> = try {
        val safeNum = item.caseNumber.trim().uppercase().take(36).ifBlank { "CASE_${Random.nextInt(1000, 9999)}" }
        val now = System.currentTimeMillis()
        dao.upsertTrackedCase(
            TrackedCaseEntity(
                id = "case_${safeNum.replace(Regex("[^A-Z0-9]"), "_")}",
                caseNumber = safeNum,
                caseTitle = item.caseTitle,
                courtName = item.courtName,
                caseType = item.caseType,
                currentStatus = item.currentStatus,
                nextHearingDate = item.nextHearingDate,
                latestUpdate = item.latestUpdate,
                historyLog = "Saved from E-Courts v17 (${courtLevel.shortLabel}) — ${item.currentStatus}: ${item.latestUpdate}".take(1200),
                alertsEnabled = true,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- eSahayak Stamp API v2.1.0 ---
    private suspend fun getEsahayakKey(): String =
        (dao.getPricingConfig() ?: AppPricingConfig()).esahayakStampApiKey

    suspend fun fetchEsahayakWallet(): Result<EsahayakWalletStatus> =
        EsahayakStampApiClient.fetchWallet(getEsahayakKey())

    suspend fun fetchEsahayakStatesAvailability(activeOnly: Boolean = false): Result<List<EsahayakStateAvailability>> =
        EsahayakStampApiClient.fetchStatesAvailability(getEsahayakKey(), activeOnly)

    suspend fun fetchEsahayakArticles(stateCode: String): Result<List<EsahayakArticleItem>> =
        EsahayakStampApiClient.fetchArticles(getEsahayakKey(), stateCode)

    suspend fun fetchEsahayakDistricts(stateCode: String): Result<List<EsahayakJurisdictionItem>> =
        EsahayakStampApiClient.fetchDistricts(getEsahayakKey(), stateCode)

    suspend fun fetchEsahayakSros(stateCode: String, districtCode: String): Result<List<EsahayakJurisdictionItem>> =
        EsahayakStampApiClient.fetchSros(getEsahayakKey(), stateCode, districtCode)

    suspend fun validateEsahayakStampOrder(stamps: List<EsahayakStampInput>): Result<EsahayakValidationResult> =
        EsahayakStampApiClient.validateStampOrder(getEsahayakKey(), stamps)

    suspend fun createEsahayakStampOrder(
        reference: String,
        stamps: List<EsahayakStampInput>,
        acknowledgeWarnings: Boolean = false
    ): Result<EsahayakOrderRecord> =
        EsahayakStampApiClient.createStampOrder(
            adminApiKey = getEsahayakKey(),
            reference = reference,
            stamps = stamps,
            acknowledgeWarnings = acknowledgeWarnings
        )

    suspend fun listEsahayakStampOrders(): Result<List<EsahayakOrderRecord>> =
        EsahayakStampApiClient.listStampOrders(getEsahayakKey())

    suspend fun listEsahayakOrderStamps(orderId: String): Result<List<EsahayakStampRecord>> =
        EsahayakStampApiClient.listOrderStamps(getEsahayakKey(), orderId)

    suspend fun cancelEsahayakStampOrder(orderId: String): Result<Unit> =
        EsahayakStampApiClient.cancelStampOrder(getEsahayakKey(), orderId)

    suspend fun getEsahayakCertificate(stampId: String, format: String = "pdf"): Result<EsahayakCertificateResult> =
        EsahayakStampApiClient.getStampCertificate(getEsahayakKey(), stampId, format)

    suspend fun simulateEsahayakSandboxStamp(stampId: String, outcome: String = "verified"): Result<String> =
        EsahayakStampApiClient.simulateSandboxStamp(getEsahayakKey(), stampId, outcome)

    suspend fun submitMatchEnquiry(
        fullName: String,
        phone: String,
        city: String,
        category: String,
        mode: String,
        urgency: String,
        description: String
    ): Result<String> = try {
        val cleanName = fullName.trim().take(100)
        val cleanPhone = phone.trim().take(20)
        val cleanCity = city.trim().ifEmpty { "India" }.take(60)
        val cleanDesc = description.trim().take(400)
        require(cleanName.isNotEmpty()) { "Your full name is required." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }
        require(cleanDesc.isNotEmpty()) { "Please briefly describe your legal matter." }

        val srn = "VD-${Random.nextInt(2000, 9999)}"
        val config = dao.getPricingConfig() ?: AppPricingConfig()
        val estFee = if (mode.contains("Video", ignoreCase = true)) config.videoCallFeeInr else config.audioCallFeeInr
        val now = System.currentTimeMillis()
        val matchApp = ServiceApplication(
            id = UUID.randomUUID().toString(),
            serviceId = "match_enquiry",
            serviceTitle = category,
            category = ServiceCategory.COURT_PERSONAL.key,
            planName = "$mode • $urgency",
            amountInr = estFee,
            businessName = "$cleanName ($mode)",
            applicantName = cleanName,
            phone = cleanPhone,
            state = cleanCity,
            notes = "10-Min Match • $cleanDesc".take(500),
            status = ApplicationStage.SUBMITTED.key,
            referenceCode = srn,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertApplication(matchApp)
        cloudSync?.pushServiceApplication(matchApp)
        Result.success(srn)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun bookDirectoryAdvocateConsultation(
        advocate: DirectoryAdvocate,
        mode: String,
        clientName: String,
        phone: String,
        topicSummary: String
    ): Result<String> = try {
        val cleanClient = clientName.trim().take(100)
        val cleanPhone = phone.trim().take(20)
        val cleanSummary = topicSummary.trim().take(400)
        require(cleanClient.isNotEmpty()) { "Your name is required." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }
        require(cleanSummary.isNotEmpty()) { "Please enter your legal query." }

        val config = dao.getPricingConfig() ?: AppPricingConfig()
        val normalizedMode = if (mode == "VIDEO") "VIDEO" else "AUDIO"
        val feeInr = if (normalizedMode == "AUDIO") config.audioCallFeeInr else config.videoCallFeeInr
        val now = System.currentTimeMillis()
        val dirConsult = ExpertConsultation(
            id = UUID.randomUUID().toString(),
            expertType = ExpertRole.LAWYER.key,
            expertName = advocate.name,
            practiceArea = "${advocate.practiceArea} • ${advocate.barCouncil}",
            consultationMode = normalizedMode,
            scheduledDate = "Today",
            scheduledSlot = "Callback in 15 Mins",
            feeInr = feeInr,
            topicSummary = "[$cleanClient • $cleanPhone] $cleanSummary (Enroll: ${advocate.enrollmentNo})".take(500),
            language = "Hindi / English",
            status = "SCHEDULED",
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertConsultation(dirConsult)
        cloudSync?.pushExpertConsultation(dirConsult)
        Result.success("Callback requested with ${advocate.name}")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitReview(
        reviewerName: String,
        city: String,
        stars: Int,
        reviewText: String
    ): Result<Unit> = try {
        val cleanName = reviewerName.trim().take(80)
        val cleanCity = city.trim().ifEmpty { "India" }.take(50)
        val cleanText = reviewText.trim().take(400)
        require(cleanName.isNotEmpty()) { "Please enter your name." }
        require(cleanText.isNotEmpty()) { "Please write a brief review." }
        val newReview = ClientReview(
            id = UUID.randomUUID().toString(),
            reviewerName = cleanName,
            city = cleanCity,
            stars = stars.coerceIn(1, 5),
            reviewText = cleanText,
            createdAtMillis = System.currentTimeMillis()
        )
        dao.insertReview(newReview)
        cloudSync?.pushClientReview(newReview)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun addTrackedCase(
        caseNumber: String,
        caseTitle: String,
        courtName: String,
        caseType: String,
        currentStatus: String,
        nextHearingDate: String,
        latestUpdate: String
    ): Result<Unit> = try {
        val cleanNo = caseNumber.trim().uppercase().take(32)
        val cleanTitle = caseTitle.trim().take(120)
        require(cleanNo.isNotEmpty()) { "Case / CNR number is required." }
        require(cleanTitle.isNotEmpty()) { "Case title is required." }
        val now = System.currentTimeMillis()
        val initialHistory = buildString {
            append("Added today — $currentStatus")
            if (latestUpdate.isNotBlank()) append(": ${latestUpdate.trim()}")
        }
        dao.upsertTrackedCase(
            TrackedCaseEntity(
                id = UUID.randomUUID().toString(),
                caseNumber = cleanNo,
                caseTitle = cleanTitle,
                courtName = courtName.trim().ifEmpty { "District Court" }.take(100),
                caseType = caseType.trim().ifEmpty { "Civil" }.take(50),
                currentStatus = currentStatus.trim().ifEmpty { "Filed / Notice Issued" }.take(60),
                nextHearingDate = nextHearingDate.trim().ifEmpty { "Awaiting Date" }.take(50),
                latestUpdate = latestUpdate.trim().take(300),
                historyLog = initialHistory.take(1200),
                alertsEnabled = true,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateTrackedCaseHearing(
        existing: TrackedCaseEntity,
        newStatus: String,
        newHearingDate: String,
        updateNote: String
    ): Result<Unit> = try {
        val cleanNote = updateNote.trim().ifEmpty { "Status updated to $newStatus" }.take(260)
        val entryLine = "$newHearingDate — $newStatus: $cleanNote"
        val updatedHistory = if (existing.historyLog.isBlank()) {
            entryLine
        } else {
            "$entryLine\n${existing.historyLog}".take(1600)
        }
        dao.upsertTrackedCase(
            existing.copy(
                currentStatus = newStatus.trim().ifEmpty { existing.currentStatus }.take(60),
                nextHearingDate = newHearingDate.trim().ifEmpty { existing.nextHearingDate }.take(50),
                latestUpdate = cleanNote,
                historyLog = updatedHistory,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun toggleTrackedCaseAlerts(caseId: String, enabled: Boolean): Result<Unit> = try {
        dao.updateTrackedCaseAlerts(caseId, enabled, System.currentTimeMillis())
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteTrackedCase(caseId: String): Result<Unit> = try {
        dao.deleteTrackedCaseById(caseId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitEmergencyLegalRequest(
        fullName: String,
        phone: String,
        city: String,
        emergencyType: String,
        details: String
    ): Result<String> = try {
        val cleanName = fullName.trim().take(100)
        val cleanPhone = phone.trim().take(20)
        val cleanCity = city.trim().ifEmpty { "India" }.take(60)
        val cleanDetails = details.trim().take(400)
        require(cleanName.isNotEmpty()) { "Your name is required." }
        require(cleanPhone.count { it.isDigit() } >= 8) { "Enter a valid mobile number." }
        require(cleanDetails.isNotEmpty()) { "Please describe the urgent legal situation." }

        val srn = "VD-SOS-${Random.nextInt(1000, 9999)}"
        val now = System.currentTimeMillis()
        val sosApp = ServiceApplication(
            id = UUID.randomUUID().toString(),
            serviceId = "emergency_sos",
            serviceTitle = "SOS Emergency: $emergencyType",
            category = ServiceCategory.COURT_PERSONAL.key,
            planName = "Priority Emergency Response",
            amountInr = 0L,
            businessName = "$cleanName ($cleanCity)",
            applicantName = cleanName,
            phone = cleanPhone,
            state = cleanCity,
            notes = "URGENT SOS • $cleanDetails".take(500),
            status = ApplicationStage.SUBMITTED.key,
            referenceCode = srn,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertApplication(sosApp)
        cloudSync?.pushServiceApplication(sosApp)
        val sosConsult = ExpertConsultation(
            id = UUID.randomUUID().toString(),
            expertType = ExpertRole.LAWYER.key,
            expertName = "On-Duty Emergency Advocate",
            practiceArea = emergencyType,
            consultationMode = "AUDIO",
            scheduledDate = "IMMEDIATE SOS",
            scheduledSlot = "Priority Callback (< 5 Mins)",
            feeInr = 99L,
            topicSummary = "[$srn • $cleanCity • $cleanPhone] $cleanDetails".take(500),
            language = "Hindi / English",
            status = "SCHEDULED",
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertConsultation(sosConsult)
        cloudSync?.pushExpertConsultation(sosConsult)
        Result.success(srn)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun clearAllLocalData(): Result<Unit> = try {
        dao.clearApplications()
        dao.clearConsultations()
        dao.clearCompliances()
        dao.clearTrackedCases()
        dao.clearProfile()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
