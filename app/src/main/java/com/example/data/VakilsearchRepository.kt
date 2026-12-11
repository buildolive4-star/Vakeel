package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.random.Random

class VakilsearchRepository(
    private val dao: VakilsearchDao
) {
    fun observeUserProfile(): Flow<UserProfile?> = dao.observeUserProfile()

    fun observeApplications(): Flow<List<ServiceApplication>> = dao.observeApplications()

    fun observeConsultations(): Flow<List<ExpertConsultation>> = dao.observeConsultations()

    fun observeCompliances(): Flow<List<ComplianceTask>> = dao.observeCompliances()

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
        require(cleanBiz.isNotEmpty()) { "Business or brand name is required." }
        require(cleanApplicant.isNotEmpty()) { "Applicant name is required." }
        require(cleanPhone.count { it.isDigit() } >= 6) { "Enter a valid phone number." }
        require(cleanState.isNotEmpty()) { "Please select a state." }

        val srn = "VK-2026-${Random.nextInt(1000, 9999)}"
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
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteApplication(applicationId: String): Result<Unit> = try {
        dao.deleteApplicationById(applicationId)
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
        val now = System.currentTimeMillis()
        val consultation = ExpertConsultation(
            id = UUID.randomUUID().toString(),
            expertType = expert.role.key,
            expertName = expert.name,
            practiceArea = expert.practiceArea,
            consultationMode = if (mode == "AUDIO") "AUDIO" else "VIDEO",
            scheduledDate = scheduledDate.trim().take(40),
            scheduledSlot = scheduledSlot.trim().take(40),
            feeInr = expert.feeInr,
            topicSummary = cleanSummary,
            language = language.trim().take(40),
            status = "SCHEDULED",
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.insertConsultation(consultation)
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

    suspend fun clearAllLocalData(): Result<Unit> = try {
        dao.clearApplications()
        dao.clearConsultations()
        dao.clearCompliances()
        dao.clearProfile()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
