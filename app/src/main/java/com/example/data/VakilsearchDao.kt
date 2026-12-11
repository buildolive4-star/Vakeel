package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VakilsearchDao {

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

    // --- RESET ALL LOCAL DATA ---
    @Query("DELETE FROM service_applications")
    suspend fun clearApplications()

    @Query("DELETE FROM expert_consultations")
    suspend fun clearConsultations()

    @Query("DELETE FROM compliance_tasks")
    suspend fun clearCompliances()

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}
