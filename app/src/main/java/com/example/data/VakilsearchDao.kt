package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VakilsearchDao {

    // --- AUTH ACCOUNTS & SESSION ---
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccount?

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: String): UserAccount?

    @Query("SELECT COUNT(*) FROM user_accounts WHERE role = 'ADMIN'")
    fun observeAdminAccountCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_accounts WHERE role = 'ADMIN'")
    suspend fun getAdminAccountCount(): Int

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertManagedService(service: ManagedServiceEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertManagedServicesIgnore(services: List<ManagedServiceEntity>)

    @Query("UPDATE managed_services SET title = :title, startingPriceInr = :startPrice, standardPriceInr = :stdPrice, turnaroundLabel = :turnaround, isActive = :isActive, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateManagedServicePricing(
        id: String,
        title: String,
        startPrice: Long,
        stdPrice: Long,
        turnaround: String,
        isActive: Boolean,
        updatedAt: Long
    )

    // --- REGISTERED & VERIFIED PROFESSIONALS (ADV / CA / CS) ---
    @Query("SELECT * FROM professionals ORDER BY CASE verificationStatus WHEN 'PENDING' THEN 0 WHEN 'APPROVED' THEN 1 ELSE 2 END, updatedAtMillis DESC")
    fun observeAllProfessionals(): Flow<List<ProfessionalProfileEntity>>

    @Query("SELECT * FROM professionals WHERE verificationStatus = 'APPROVED' ORDER BY experienceYears DESC, name ASC")
    fun observeApprovedProfessionals(): Flow<List<ProfessionalProfileEntity>>

    @Query("SELECT * FROM professionals WHERE accountId = :accountId LIMIT 1")
    fun observeProfessionalByAccountId(accountId: String): Flow<ProfessionalProfileEntity?>

    @Query("SELECT COUNT(*) FROM professionals")
    suspend fun getProfessionalsCount(): Int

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

    // --- USER PROFILE ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfile)

    // --- SERVICE APPLICATIONS ---
    @Query("SELECT * FROM service_applications ORDER BY createdAtMillis DESC")
    fun observeApplications(): Flow<List<ServiceApplication>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: ServiceApplication)

    @Query("UPDATE service_applications SET status = :status, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateApplicationStatus(id: String, status: String, updatedAt: Long)

    @Query("DELETE FROM service_applications WHERE id = :id")
    suspend fun deleteApplicationById(id: String)

    // --- EXPERT CONSULTATIONS ---
    @Query("SELECT * FROM expert_consultations ORDER BY createdAtMillis DESC")
    fun observeConsultations(): Flow<List<ExpertConsultation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsultation(consultation: ExpertConsultation)

    @Query("UPDATE expert_consultations SET status = :status, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateConsultationStatus(id: String, status: String, updatedAt: Long)

    @Query("UPDATE expert_consultations SET scheduledDate = :date, scheduledSlot = :slot, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun rescheduleConsultation(id: String, date: String, slot: String, updatedAt: Long)

    // --- COMPLIANCE TASKS ---
    @Query("SELECT * FROM compliance_tasks ORDER BY completed ASC, createdAtMillis DESC")
    fun observeCompliances(): Flow<List<ComplianceTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplianceTask(task: ComplianceTask)

    @Query("UPDATE compliance_tasks SET completed = :completed, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateComplianceCompleted(id: String, completed: Boolean, updatedAt: Long)

    @Query("DELETE FROM compliance_tasks WHERE id = :id")
    suspend fun deleteComplianceById(id: String)

    // --- RESET CLIENT WORKSPACE DATA ---
    @Query("DELETE FROM service_applications")
    suspend fun clearApplications()

    @Query("DELETE FROM expert_consultations")
    suspend fun clearConsultations()

    @Query("DELETE FROM compliance_tasks")
    suspend fun clearCompliances()

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}
