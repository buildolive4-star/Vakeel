package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VakilsearchDao {

    // --- AUTH ACCOUNTS & SESSION ---
    @Query("SELECT * FROM user_accounts WHERE LOWER(email) = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccount?

    @Query(
        "SELECT * FROM user_accounts WHERE LOWER(email) = :identifier OR LOWER(TRIM(fullName)) = :identifier " +
            "ORDER BY CASE WHEN LOWER(email) = :identifier THEN 0 ELSE 1 END LIMIT 1"
    )
    suspend fun getAccountByIdentifier(identifier: String): UserAccount?

    @Query("SELECT * FROM user_accounts WHERE role IN ('ADMIN', 'CO_ADMIN') AND LOWER(TRIM(fullName)) = :nameLower LIMIT 1")
    suspend fun getAdminByName(nameLower: String): UserAccount?

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: String): UserAccount?

    @Query("SELECT COUNT(*) FROM user_accounts WHERE role IN ('ADMIN', 'CO_ADMIN')")
    fun observeAdminAccountCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_accounts WHERE role IN ('ADMIN', 'CO_ADMIN')")
    suspend fun getAdminAccountCount(): Int

    @Query(
        "SELECT * FROM user_accounts WHERE role IN ('ADMIN', 'CO_ADMIN') " +
            "ORDER BY CASE WHEN role = 'ADMIN' THEN 0 ELSE 1 END, createdAtMillis DESC"
    )
    fun observeAdminAccounts(): Flow<List<UserAccount>>

    @Query("UPDATE user_accounts SET role = :role, authProvider = :authProvider WHERE id = :id")
    suspend fun updateAccountRoleAndProvider(id: String, role: String, authProvider: String)

    @Query("UPDATE user_accounts SET fullName = :fullName, phone = :phone, role = :role, passwordSalt = :salt, passwordHash = :hash, authProvider = 'LOCAL' WHERE id = :id")
    suspend fun updateAccountPasswordAndRole(
        id: String,
        fullName: String,
        phone: String,
        role: String,
        salt: String,
        hash: String
    )

    @Query("DELETE FROM user_accounts WHERE id = :id AND role = 'CO_ADMIN'")
    suspend fun deleteCoAdminById(id: String)

    @Query("SELECT * FROM user_accounts WHERE authProvider = 'GOOGLE' ORDER BY createdAtMillis DESC")
    fun observeGoogleAccounts(): Flow<List<UserAccount>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: UserAccount)

    @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
    fun observeActiveSession(): Flow<ActiveSession?>

    @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
    suspend fun getActiveSession(): ActiveSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveSession(session: ActiveSession)

    @Query("DELETE FROM active_session")
    suspend fun clearActiveSession()

    // --- APP PRICING CONFIG (Audio ₹99 / Video ₹499 + Rent API URL) ---
    @Query("SELECT * FROM app_pricing_config WHERE id = 1 LIMIT 1")
    fun observePricingConfig(): Flow<AppPricingConfig?>

    @Query("SELECT * FROM app_pricing_config WHERE id = 1 LIMIT 1")
    suspend fun getPricingConfig(): AppPricingConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPricingConfig(config: AppPricingConfig)

    // --- MANAGED SERVICES (Admin Editable Pricing & Availability) ---
    @Query("SELECT * FROM managed_services ORDER BY featuredTop DESC, popular DESC, title ASC")
    fun observeManagedServices(): Flow<List<ManagedServiceEntity>>

    @Query("SELECT COUNT(*) FROM managed_services")
    suspend fun getManagedServicesCount(): Int

    @Query("SELECT * FROM managed_services WHERE id = :id LIMIT 1")
    suspend fun getManagedServiceById(id: String): ManagedServiceEntity?

    @Query("SELECT id FROM managed_services")
    suspend fun getAllManagedServiceIds(): List<String>

    @Query("SELECT * FROM managed_services")
    suspend fun getAllManagedServicesOnce(): List<ManagedServiceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertManagedService(service: ManagedServiceEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertManagedServicesIgnore(services: List<ManagedServiceEntity>)

    @Query("UPDATE managed_services SET title = :title, startingPriceInr = :startPrice, standardPriceInr = :stdPrice, turnaroundLabel = :turnaround, isActive = :isActive, requiredDocsCsv = :requiredDocsCsv, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateManagedServicePricing(
        id: String,
        title: String,
        startPrice: Long,
        stdPrice: Long,
        turnaround: String,
        isActive: Boolean,
        requiredDocsCsv: String,
        updatedAt: Long
    )

    @Query("DELETE FROM managed_services WHERE id = :id")
    suspend fun deleteManagedServiceById(id: String)

    // --- APP CONTENT CONFIG (Admin Customizable Home & Academy Copy / Banner) ---
    @Query("SELECT * FROM app_content_config WHERE id = 1 LIMIT 1")
    fun observeContentConfig(): Flow<AppContentConfig?>

    @Query("SELECT * FROM app_content_config WHERE id = 1 LIMIT 1")
    suspend fun getContentConfig(): AppContentConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContentConfig(config: AppContentConfig)

    // --- DYNAMIC ADMIN RESOURCES (Courses, FIR Portals, Legal Services, Home Banners) ---
    @Query("SELECT * FROM dynamic_resources ORDER BY highlighted DESC, createdAtMillis DESC")
    fun observeDynamicResources(): Flow<List<DynamicResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDynamicResource(resource: DynamicResourceEntity)

    @Query("SELECT id FROM dynamic_resources")
    suspend fun getAllDynamicResourceIds(): List<String>

    @Query("SELECT * FROM dynamic_resources")
    suspend fun getAllDynamicResourcesOnce(): List<DynamicResourceEntity>

    @Query("DELETE FROM dynamic_resources WHERE id = :id")
    suspend fun deleteDynamicResourceById(id: String)

    // --- ADMIN BROADCAST NOTIFICATIONS (Partners / Users / All) ---
    @Query("SELECT * FROM broadcast_notifications ORDER BY createdAtMillis DESC")
    fun observeBroadcastNotifications(): Flow<List<BroadcastNotificationEntity>>

    @Query("SELECT * FROM broadcast_notifications")
    suspend fun getAllBroadcastNotificationsOnce(): List<BroadcastNotificationEntity>

    @Query("SELECT id FROM broadcast_notifications")
    suspend fun getAllBroadcastNotificationIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBroadcastNotification(notification: BroadcastNotificationEntity)

    @Query("DELETE FROM broadcast_notifications WHERE id = :id")
    suspend fun deleteBroadcastNotificationById(id: String)

    // --- PARTNER DIGITAL VISITING CARDS ---
    @Query("SELECT * FROM visiting_cards ORDER BY isVerified DESC, updatedAtMillis DESC")
    fun observeVisitingCards(): Flow<List<VisitingCardEntity>>

    @Query("SELECT * FROM visiting_cards")
    suspend fun getAllVisitingCardsOnce(): List<VisitingCardEntity>

    @Query("SELECT id FROM visiting_cards")
    suspend fun getAllVisitingCardIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVisitingCard(card: VisitingCardEntity)

    @Query("DELETE FROM visiting_cards WHERE id = :id")
    suspend fun deleteVisitingCardById(id: String)

    // --- REGISTERED & VERIFIED PROFESSIONALS (ADV / CA / CS) ---
    @Query("SELECT * FROM professionals ORDER BY CASE verificationStatus WHEN 'PENDING' THEN 0 WHEN 'APPROVED' THEN 1 ELSE 2 END, updatedAtMillis DESC")
    fun observeAllProfessionals(): Flow<List<ProfessionalProfileEntity>>

    @Query("SELECT * FROM professionals WHERE verificationStatus = 'APPROVED' ORDER BY experienceYears DESC, name ASC")
    fun observeApprovedProfessionals(): Flow<List<ProfessionalProfileEntity>>

    @Query("SELECT * FROM professionals WHERE accountId = :accountId LIMIT 1")
    fun observeProfessionalByAccountId(accountId: String): Flow<ProfessionalProfileEntity?>

    @Query("SELECT COUNT(*) FROM professionals")
    suspend fun getProfessionalsCount(): Int

    @Query("SELECT * FROM professionals WHERE id = :id LIMIT 1")
    suspend fun getProfessionalById(id: String): ProfessionalProfileEntity?

    @Query("SELECT id FROM professionals")
    suspend fun getAllProfessionalIds(): List<String>

    @Query("SELECT * FROM professionals")
    suspend fun getAllProfessionalsOnce(): List<ProfessionalProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfessional(professional: ProfessionalProfileEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfessionalsIgnore(professionals: List<ProfessionalProfileEntity>)

    @Query("UPDATE professionals SET verificationStatus = :status, rejectionReason = :reason, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateProfessionalVerification(
        id: String,
        status: String,
        reason: String?,
        updatedAt: Long
    )

    @Query("UPDATE professionals SET isTicketVerified = :isTicketVerified, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateProfessionalTicketVerified(
        id: String,
        isTicketVerified: Boolean,
        updatedAt: Long
    )

    @Query("UPDATE professionals SET isRecommended = :isRecommended, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateProfessionalRecommended(
        id: String,
        isRecommended: Boolean,
        updatedAt: Long
    )

    @Query("DELETE FROM professionals WHERE id = :id")
    suspend fun deleteProfessionalById(id: String)

    // --- USER PROFILE ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfile)

    // --- SERVICE APPLICATIONS ---
    @Query("SELECT * FROM service_applications ORDER BY createdAtMillis DESC")
    fun observeApplications(): Flow<List<ServiceApplication>>

    @Query("SELECT COUNT(*) FROM service_applications")
    suspend fun getApplicationsCount(): Int

    @Query("SELECT * FROM service_applications WHERE UPPER(referenceCode) = UPPER(:refCode) LIMIT 1")
    suspend fun getApplicationByReference(refCode: String): ServiceApplication?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: ServiceApplication)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertApplicationsIgnore(applications: List<ServiceApplication>)

    @Query("UPDATE service_applications SET status = :status, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateApplicationStatus(id: String, status: String, updatedAt: Long)

    @Query("UPDATE service_applications SET status = :status, assignedAdvocateName = :advocateName, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun acceptApplicationLead(id: String, advocateName: String, status: String, updatedAt: Long)

    @Query("UPDATE service_applications SET planName = :planName, amountInr = :amount, notes = :notes WHERE id = :id AND amountInr = :oldAmount")
    suspend fun migrateSampleLead(id: String, planName: String, amount: Long, notes: String, oldAmount: Long)

    @Query("SELECT * FROM service_applications WHERE id = :id LIMIT 1")
    suspend fun getApplicationById(id: String): ServiceApplication?

    @Query("DELETE FROM service_applications WHERE id = :id")
    suspend fun deleteApplicationById(id: String)

    // --- CLIENT REVIEWS ---
    @Query("SELECT * FROM client_reviews ORDER BY createdAtMillis DESC")
    fun observeReviews(): Flow<List<ClientReview>>

    @Query("SELECT COUNT(*) FROM client_reviews")
    suspend fun getReviewsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ClientReview)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReviewsIgnore(reviews: List<ClientReview>)

    // --- EXPERT CONSULTATIONS ---
    @Query("SELECT * FROM expert_consultations ORDER BY createdAtMillis DESC")
    fun observeConsultations(): Flow<List<ExpertConsultation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsultation(consultation: ExpertConsultation)

    @Query("UPDATE expert_consultations SET status = :status, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateConsultationStatus(id: String, status: String, updatedAt: Long)

    @Query("SELECT * FROM expert_consultations WHERE id = :id LIMIT 1")
    suspend fun getConsultationById(id: String): ExpertConsultation?

    @Query("UPDATE expert_consultations SET scheduledDate = :date, scheduledSlot = :slot, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun rescheduleConsultation(id: String, date: String, slot: String, updatedAt: Long)

    @Query("DELETE FROM expert_consultations WHERE id = :id")
    suspend fun deleteConsultationById(id: String)

    // --- COMPLIANCE TASKS ---
    @Query("SELECT * FROM compliance_tasks ORDER BY completed ASC, createdAtMillis DESC")
    fun observeCompliances(): Flow<List<ComplianceTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplianceTask(task: ComplianceTask)

    @Query("UPDATE compliance_tasks SET completed = :completed, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateComplianceCompleted(id: String, completed: Boolean, updatedAt: Long)

    @Query("DELETE FROM compliance_tasks WHERE id = :id")
    suspend fun deleteComplianceById(id: String)

    // --- COURT CASE TRACKING ---
    @Query("SELECT * FROM tracked_cases ORDER BY updatedAtMillis DESC")
    fun observeTrackedCases(): Flow<List<TrackedCaseEntity>>

    @Query("SELECT COUNT(*) FROM tracked_cases")
    suspend fun getTrackedCasesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrackedCase(trackedCase: TrackedCaseEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrackedCasesIgnore(cases: List<TrackedCaseEntity>)

    @Query("UPDATE tracked_cases SET alertsEnabled = :enabled, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateTrackedCaseAlerts(id: String, enabled: Boolean, updatedAt: Long)

    @Query("DELETE FROM tracked_cases WHERE id = :id")
    suspend fun deleteTrackedCaseById(id: String)

    // --- RESET CLIENT WORKSPACE DATA ---
    @Query("DELETE FROM service_applications")
    suspend fun clearApplications()

    @Query("DELETE FROM expert_consultations")
    suspend fun clearConsultations()

    @Query("DELETE FROM compliance_tasks")
    suspend fun clearCompliances()

    @Query("DELETE FROM tracked_cases")
    suspend fun clearTrackedCases()

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}
