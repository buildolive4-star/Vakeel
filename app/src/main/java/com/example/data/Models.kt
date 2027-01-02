package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

// --- ROOM LOCAL SQLITE ENTITIES ---

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserAccount(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: String, // CLIENT, PROFESSIONAL, ADMIN
    val passwordSalt: String,
    val passwordHash: String,
    val authProvider: String = "LOCAL", // LOCAL, GOOGLE
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "active_session")
data class ActiveSession(
    @PrimaryKey val id: Int = 1,
    val accountId: String? = null,
    val role: String = "GUEST", // GUEST, CLIENT, PROFESSIONAL, ADMIN
    val displayName: String = "Guest",
    val email: String = "",
    val phone: String = "",
    val authProvider: String = "LOCAL", // LOCAL, GOOGLE
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_pricing_config")
data class AppPricingConfig(
    @PrimaryKey val id: Int = 1,
    val audioCallFeeInr: Long = 99L,
    val videoCallFeeInr: Long = 499L,
    val rentAgreementApiBaseUrl: String = "",
    val courtsApiBaseUrl: String = "",
    val courtsApiKey: String = "",
    val esahayakStampApiKey: String = "",
    val razorpayKeyId: String = "",
    val razorpayPaymentLinkUrl: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "managed_services")
data class ManagedServiceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val category: String,
    val startingPriceInr: Long,
    val standardPriceInr: Long,
    val govtFeeNote: String,
    val turnaroundLabel: String,
    val rating: String = "4.9",
    val popular: Boolean = false,
    val featuredTop: Boolean = false,
    val isActive: Boolean = true,
    val requiredDocsCsv: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "professionals")
data class ProfessionalProfileEntity(
    @PrimaryKey val id: String,
    val accountId: String? = null,
    val name: String,
    val role: String, // LAWYER, CA, CS, IP_ATTORNEY
    val credentials: String,
    val licenseNumber: String,
    val experienceYears: Int,
    val practiceArea: String,
    val languagesCsv: String,
    val rating: String = "4.8",
    val consultationsDone: String = "New",
    val city: String,
    val phone: String = "",
    val email: String = "",
    val verificationStatus: String = "PENDING", // PENDING, APPROVED, REJECTED
    val rejectionReason: String? = null,
    val isTicketVerified: Boolean = false,
    val isRecommended: Boolean = true,
    val chargesLabel: String = "Audio ₹99 • Video ₹499",
    val photoPath: String = "",
    val nextAvailable: String = "Available Today",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_content_config")
data class AppContentConfig(
    @PrimaryKey val id: Int = 1,
    val heroHeadline: String = "Your Legal Shield,",
    val heroHighlightWord: String = "Simplified.",
    val heroSubtitle: String = "Verified Bar Advocates, CAs & Company Secretaries • 10-Min Connect",
    val priorityTag: String = "PRIORITY DESK",
    val priorityTitle: String = "Instant Legal & Tax Callback",
    val prioritySubtitle: String = "Free 5-Min Quick Chat • Verified Experts on Call",
    val servicesHubTitle: String = "What do you need help with?",
    val servicesHubSubtitle: String = "Instant court, property & compliance desk",
    val liveAnnouncement: String = "",
    val academyBannerPath: String = "",
    val academyTitle: String = "VakeelDesk Academy",
    val academySubtitle: String = "DBRAU BA.LL.B • ₹2,000/mo EMI • Free Hostel",
    val buttonConfigJson: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class AppButtonControlConfig(
    val enotaryUrl: String = DEFAULT_ENOTARY_URL,
    val docDispatchUrl: String = DEFAULT_DOC_DISPATCH_URL,
    val lawyersLoanUrl: String = DEFAULT_LAWYERS_LOAN_URL,
    val lawMartUrl: String = DEFAULT_LAWMART_URL,
    val propertyVerifyUrl: String = "",
    val supportPhone: String = "",
    val labels: Map<String, String> = emptyMap(),
    val urlOverrides: Map<String, String> = emptyMap(),
    val hiddenKeys: Set<String> = emptySet()
) {
    fun isVisible(key: String): Boolean = key !in hiddenKeys

    fun labelFor(key: String, defaultLabel: String): String =
        labels[key]?.takeIf { it.isNotBlank() } ?: defaultLabel

    fun urlFor(key: String, defaultUrl: String): String =
        urlOverrides[key]?.takeIf { it.isNotBlank() } ?: defaultUrl

    fun toJsonString(): String = JSONObject().apply {
        put("enotaryUrl", enotaryUrl.trim())
        put("docDispatchUrl", docDispatchUrl.trim())
        put("lawyersLoanUrl", lawyersLoanUrl.trim())
        put("lawMartUrl", lawMartUrl.trim())
        put("propertyVerifyUrl", propertyVerifyUrl.trim())
        put("supportPhone", supportPhone.trim())
        put("labels", JSONObject().apply {
            labels.forEach { (k, v) ->
                if (k.isNotBlank() && v.isNotBlank()) put(k.trim(), v.trim())
            }
        })
        put("urlOverrides", JSONObject().apply {
            urlOverrides.forEach { (k, v) ->
                if (k.isNotBlank() && v.isNotBlank()) put(k.trim(), v.trim())
            }
        })
        put("hiddenKeys", JSONArray().apply {
            hiddenKeys.filter { it.isNotBlank() }.forEach { put(it.trim()) }
        })
    }.toString()

    companion object {
        const val DEFAULT_ENOTARY_URL = "https://enotary.tech/notarise"
        const val DEFAULT_DOC_DISPATCH_URL = "https://app.indiapost.gov.in/customer-selfservice/login"
        const val DEFAULT_LAWYERS_LOAN_URL = "https://www.bajajfinserv.in/loan-for-lawyers"
        const val DEFAULT_LAWMART_URL = "https://www.lawmart.in/"
        const val DEFAULT_SUPPORT_EMAIL = "consult.vakeeldesk@gmail.com"

        fun fromJson(raw: String?): AppButtonControlConfig {
            if (raw.isNullOrBlank()) return AppButtonControlConfig()
            return runCatching {
                val obj = JSONObject(raw)
                val labelsObj = obj.optJSONObject("labels")
                val labelsMap = buildMap {
                    if (labelsObj != null) {
                        val keys = labelsObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = labelsObj.optString(k, "").trim()
                            if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                        }
                    }
                }
                val urlsObj = obj.optJSONObject("urlOverrides")
                val urlsMap = buildMap {
                    if (urlsObj != null) {
                        val keys = urlsObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = urlsObj.optString(k, "").trim()
                            if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                        }
                    }
                }
                val hiddenArr = obj.optJSONArray("hiddenKeys")
                val hiddenSet = buildSet {
                    if (hiddenArr != null) {
                        for (i in 0 until hiddenArr.length()) {
                            val item = hiddenArr.optString(i, "").trim()
                            if (item.isNotEmpty()) add(item)
                        }
                    }
                }
                AppButtonControlConfig(
                    enotaryUrl = obj.optString("enotaryUrl", "").trim().ifBlank { DEFAULT_ENOTARY_URL },
                    docDispatchUrl = obj.optString("docDispatchUrl", "").trim().ifBlank { DEFAULT_DOC_DISPATCH_URL },
                    lawyersLoanUrl = obj.optString("lawyersLoanUrl", "").trim().ifBlank { DEFAULT_LAWYERS_LOAN_URL },
                    lawMartUrl = obj.optString("lawMartUrl", "").trim().ifBlank { DEFAULT_LAWMART_URL },
                    propertyVerifyUrl = obj.optString("propertyVerifyUrl", "").trim(),
                    supportPhone = obj.optString("supportPhone", "").trim(),
                    labels = labelsMap,
                    urlOverrides = urlsMap,
                    hiddenKeys = hiddenSet
                )
            }.getOrDefault(AppButtonControlConfig())
        }
    }
}

fun AppContentConfig.parsedButtonControl(): AppButtonControlConfig =
    AppButtonControlConfig.fromJson(buttonConfigJson)

@Entity(tableName = "dynamic_resources")
data class DynamicResourceEntity(
    @PrimaryKey val id: String,
    val resourceType: String, // COURSE, FIR_PORTAL, LEGAL_SERVICE, HOME_BANNER, COURT_PORTAL, HIGH_COURT, AIBE_PYQ, AIBE_SYLLABUS, LATEST_JUDGEMENT, SERVICE_BUTTON
    val title: String,
    val subtitle: String,
    val badge: String = "OFFICIAL",
    val targetUrl: String = "",
    val imagePath: String = "",
    val highlighted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "broadcast_notifications")
data class BroadcastNotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val audience: String = "ALL", // ALL, PARTNERS, USERS
    val category: String = "ALERT", // JUDGEMENT, NEW_SERVICE, OFFER, ALERT
    val actionUrl: String = "",
    val senderUid: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "visiting_cards")
data class VisitingCardEntity(
    @PrimaryKey val id: String,
    val ownerUid: String = "",
    val fullName: String,
    val designation: String = "ADVOCATE & LEGAL CONSULTANT",
    val enrollmentNumber: String = "",
    val barCouncilOrFirm: String = "",
    val practiceAreas: String = "",
    val experienceYears: Int = 5,
    val cityCourt: String = "",
    val chamberAddress: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val email: String = "",
    val websiteOrPortal: String = "",
    val photoPath: String = "",
    val isVerified: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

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
    val assignedAdvocateName: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "client_reviews")
data class ClientReview(
    @PrimaryKey val id: String,
    val reviewerName: String,
    val city: String,
    val stars: Int,
    val reviewText: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "expert_consultations")
data class ExpertConsultation(
    @PrimaryKey val id: String,
    val expertType: String,
    val expertName: String,
    val practiceArea: String,
    val consultationMode: String, // AUDIO, VIDEO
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

@Entity(tableName = "tracked_cases")
data class TrackedCaseEntity(
    @PrimaryKey val id: String,
    val caseNumber: String,
    val caseTitle: String,
    val courtName: String,
    val caseType: String,
    val currentStatus: String,
    val nextHearingDate: String,
    val latestUpdate: String,
    val historyLog: String,
    val alertsEnabled: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

// --- DOMAIN & CATALOG MODELS ---

enum class AccountRole(val key: String, val label: String) {
    GUEST("GUEST", "Guest"),
    CLIENT("CLIENT", "Client"),
    PROFESSIONAL("PROFESSIONAL", "ADV / CA / CS"),
    ADMIN("ADMIN", "Main Admin"),
    CO_ADMIN("CO_ADMIN", "Co-Admin");

    fun hasAdminAccess(): Boolean = this == ADMIN || this == CO_ADMIN

    companion object {
        fun fromKey(raw: String): AccountRole =
            entries.firstOrNull { it.key == raw } ?: GUEST
    }
}

object AdminPolicy {
    val MAIN_ADMIN_EMAILS: Set<String> = setOf(
        "consult.vakeeldesk@gmail.com",
        "buildolive4@gmail.com"
    )

    fun isMainAdminEmail(email: String): Boolean =
        email.trim().lowercase() in MAIN_ADMIN_EMAILS
}

enum class VerificationStatus(val key: String, val label: String) {
    PENDING("PENDING", "Pending Review"),
    APPROVED("APPROVED", "Verified & Live"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromKey(raw: String): VerificationStatus =
            entries.firstOrNull { it.key == raw } ?: PENDING
    }
}

enum class ServiceCategory(val key: String, val label: String, val shortLabel: String) {
    COURT_PERSONAL("COURT_PERSONAL", "Court, Marriage & Challan", "Court & Docs"),
    BUSINESS_SETUP("BUSINESS_SETUP", "Business Setup", "Business"),
    TAX_GST("TAX_GST", "Tax & GST", "Tax & GST"),
    TRADEMARK_IP("TRADEMARK_IP", "Trademark & IP", "IP & TM"),
    LEGAL_DOCS("LEGAL_DOCS", "Legal Docs & Agreements", "Agreements"),
    LICENSES("LICENSES", "Govt Licenses", "Licenses");

    companion object {
        fun fromKey(raw: String): ServiceCategory =
            entries.firstOrNull { it.key == raw } ?: BUSINESS_SETUP
    }
}

enum class ExpertRole(val key: String, val label: String, val shortCode: String) {
    LAWYER("LAWYER", "Advocate (ADV)", "ADV"),
    CA("CA", "Chartered Accountant (CA)", "CA"),
    CS("CS", "Company Secretary (CS)", "CS"),
    IP_ATTORNEY("IP_ATTORNEY", "IP Attorney", "IP");

    companion object {
        fun fromKey(raw: String): ExpertRole =
            entries.firstOrNull { it.key == raw } ?: LAWYER
    }
}

enum class ApplicationStage(val key: String, val label: String, val stepIndex: Int) {
    SUBMITTED("SUBMITTED", "Submitted", 0),
    DOCS_VERIFICATION("DOCS_VERIFICATION", "Docs Verification", 1),
    GOVT_FILING("GOVT_FILING", "Govt / Court Filing", 2),
    COMPLETED("COMPLETED", "Completed", 3),
    CANCELLED("CANCELLED", "Cancelled", -1);

    companion object {
        fun fromKey(raw: String): ApplicationStage =
            entries.firstOrNull { it.key == raw } ?: SUBMITTED
    }
}

enum class EntityTypeOption(val key: String, val label: String) {
    STARTUP("STARTUP", "Startup"),
    SOLO("SOLO", "Individual / Solo"),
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
    val featuredTop: Boolean = false,
    val isActive: Boolean = true,
    val requiredDocs: List<String>,
    val plans: List<ServicePlan>
)

data class ExpertSpecialist(
    val id: String,
    val name: String,
    val role: ExpertRole,
    val credentials: String,
    val licenseNumber: String,
    val experienceYears: Int,
    val practiceArea: String,
    val languages: List<String>,
    val rating: String,
    val consultationsDone: String,
    val audioFeeInr: Long,
    val videoFeeInr: Long,
    val nextAvailable: String,
    val city: String,
    val verificationStatus: VerificationStatus = VerificationStatus.APPROVED,
    val isRecommended: Boolean = true,
    val chargesLabel: String = "Audio ₹99 • Video ₹499",
    val photoPath: String = ""
)

data class CaCsServiceItem(
    val sr: Int,
    val name: String,
    val govtFeeInr: Long,
    val serviceFeeInr: Long,
    val category: String,
    val docsHint: String
) {
    val totalFeeInr: Long get() = govtFeeInr + serviceFeeInr
}

data class DirectoryAdvocate(
    val name: String,
    val enrollmentNo: String,
    val barRef: String,
    val barCouncil: String,
    val practiceArea: String,
    val courts: String
)

data class PracticeAreaSolution(
    val id: String,
    val title: String,
    val matchCategory: String,
    val description: String,
    val accentHex: Long
)

data class FaqItem(
    val question: String,
    val answer: String
)

data class PartnerPlan(
    val id: String,
    val name: String,
    val priceLabel: String,
    val subtitle: String,
    val highlights: List<String>,
    val badge: String? = null
)

data class CompliancePreset(
    val title: String,
    val category: String,
    val dueDateLabel: String,
    val priority: String,
    val notes: String
)

data class FreeLegalCourse(
    val id: String,
    val title: String,
    val provider: String,
    val duration: String,
    val level: String,
    val summary: String,
    val url: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
