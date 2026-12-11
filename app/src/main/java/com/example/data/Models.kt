package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// --- ROOM LOCAL SQLITE ENTITIES ---

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "",
    val email: String? = null,
    val phone: String? = null,
    val companyName: String? = null,
    val entityType: String = "STARTUP",
    val state: String? = null,
    val gstin: String? = null,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_applications")
data class ServiceApplication(
    @PrimaryKey val id: String,
    val serviceId: String,
    val serviceTitle: String,
    val category: String,
    val planName: String,
    val amountInr: Long,
    val businessName: String,
    val applicantName: String,
    val phone: String,
    val state: String,
    val notes: String? = null,
    val status: String = "SUBMITTED",
    val referenceCode: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "expert_consultations")
data class ExpertConsultation(
    @PrimaryKey val id: String,
    val expertType: String,
    val expertName: String,
    val practiceArea: String,
    val consultationMode: String,
    val scheduledDate: String,
    val scheduledSlot: String,
    val feeInr: Long,
    val topicSummary: String,
    val language: String,
    val status: String = "SCHEDULED",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "compliance_tasks")
data class ComplianceTask(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val dueDateLabel: String,
    val priority: String = "MEDIUM",
    val notes: String? = null,
    val completed: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

// --- DOMAIN & CATALOG MODELS ---

enum class ServiceCategory(val key: String, val label: String, val shortLabel: String) {
    BUSINESS_SETUP("BUSINESS_SETUP", "Business Setup", "Business"),
    TAX_GST("TAX_GST", "Tax & GST", "Tax & GST"),
    TRADEMARK_IP("TRADEMARK_IP", "Trademark & IP", "IP & TM"),
    LEGAL_DOCS("LEGAL_DOCS", "Legal Docs", "Legal Docs"),
    LICENSES("LICENSES", "Govt Licenses", "Licenses");

    companion object {
        fun fromKey(raw: String): ServiceCategory =
            entries.firstOrNull { it.key == raw } ?: BUSINESS_SETUP
    }
}

enum class ExpertRole(val key: String, val label: String) {
    LAWYER("LAWYER", "Lawyer"),
    CA("CA", "Chartered Accountant"),
    CS("CS", "Company Secretary"),
    IP_ATTORNEY("IP_ATTORNEY", "IP Attorney");

    companion object {
        fun fromKey(raw: String): ExpertRole =
            entries.firstOrNull { it.key == raw } ?: LAWYER
    }
}

enum class ApplicationStage(val key: String, val label: String, val stepIndex: Int) {
    SUBMITTED("SUBMITTED", "Submitted", 0),
    DOCS_VERIFICATION("DOCS_VERIFICATION", "Docs Verification", 1),
    GOVT_FILING("GOVT_FILING", "Govt Filing", 2),
    COMPLETED("COMPLETED", "Completed", 3),
    CANCELLED("CANCELLED", "Cancelled", -1);

    companion object {
        fun fromKey(raw: String): ApplicationStage =
            entries.firstOrNull { it.key == raw } ?: SUBMITTED
    }
}

enum class EntityTypeOption(val key: String, val label: String) {
    STARTUP("STARTUP", "Startup"),
    SOLO("SOLO", "Proprietorship"),
    PARTNERSHIP("PARTNERSHIP", "Partnership"),
    LLP("LLP", "LLP"),
    OPC("OPC", "OPC"),
    PVT_LTD("PVT_LTD", "Pvt Ltd");

    companion object {
        fun fromKey(raw: String): EntityTypeOption =
            entries.firstOrNull { it.key == raw } ?: STARTUP
    }
}

data class ServicePlan(
    val name: String,
    val priceInr: Long,
    val badge: String? = null,
    val highlights: List<String>
)

data class LegalServiceItem(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val category: ServiceCategory,
    val startingPriceInr: Long,
    val govtFeeNote: String,
    val turnaroundLabel: String,
    val rating: String,
    val popular: Boolean = false,
    val requiredDocs: List<String>,
    val plans: List<ServicePlan>
)

data class ExpertSpecialist(
    val id: String,
    val name: String,
    val role: ExpertRole,
    val credentials: String,
    val experienceYears: Int,
    val practiceArea: String,
    val languages: List<String>,
    val rating: String,
    val consultationsDone: String,
    val feeInr: Long,
    val nextAvailable: String,
    val city: String
)

data class CompliancePreset(
    val title: String,
    val category: String,
    val dueDateLabel: String,
    val priority: String,
    val notes: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
