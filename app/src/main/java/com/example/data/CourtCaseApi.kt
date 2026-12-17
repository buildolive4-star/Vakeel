package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

enum class CourtLevel(
    val key: String,
    val label: String,
    val portalName: String,
    val officialPortalUrl: String
) {
    SUPREME_COURT(
        key = "SUPREME_COURT",
        label = "Supreme Court of India",
        portalName = "SCI Case Status",
        officialPortalUrl = "https://www.sci.gov.in/case-status-case-no/"
    ),
    HIGH_COURT(
        key = "HIGH_COURT",
        label = "High Courts (All States)",
        portalName = "High Court eCourts",
        officialPortalUrl = "https://hcservices.ecourts.gov.in/hcservices/"
    ),
    DISTRICT_COURT(
        key = "DISTRICT_COURT",
        label = "District & Sessions Courts",
        portalName = "eCourts Services",
        officialPortalUrl = "https://services.ecourts.gov.in/ecourtindia_v6/"
    ),
    VIRTUAL_TRAFFIC(
        key = "VIRTUAL_TRAFFIC",
        label = "Virtual Traffic Courts",
        portalName = "Virtual Court Portal",
        officialPortalUrl = "https://vcourts.gov.in/virtualcourt/"
    ),
    CONSUMER_COMMISSION(
        key = "CONSUMER_COMMISSION",
        label = "Consumer Courts (NCDRC/State)",
        portalName = "e-Jagriti Consumer",
        officialPortalUrl = "https://e-jagriti.gov.in/"
    ),
    TRIBUNAL_NCLT(
        key = "TRIBUNAL_NCLT",
        label = "Tribunals (NCLT / DRT / RERA)",
        portalName = "NCLT Case Status",
        officialPortalUrl = "https://nclt.gov.in/case-status"
    )
}

data class CourtCaseLookupResult(
    val syncedWithApi: Boolean,
    val caseNumber: String,
    val caseTitle: String,
    val courtName: String,
    val caseType: String,
    val currentStatus: String,
    val nextHearingDate: String,
    val latestUpdate: String,
    val note: String
)

object CourtCaseApiClient {

    suspend fun fetchCaseStatus(
        adminBaseUrl: String,
        adminApiKey: String,
        courtLevel: CourtLevel,
        cnrOrCaseNumber: String
    ): CourtCaseLookupResult = withContext(Dispatchers.IO) {
        val cleanCnr = cnrOrCaseNumber.trim().uppercase()
        val baseUrl = adminBaseUrl.trim()
        if (baseUrl.isEmpty()) {
            return@withContext CourtCaseLookupResult(
                syncedWithApi = false,
                caseNumber = cleanCnr,
                caseTitle = "${courtLevel.label} — $cleanCnr",
                courtName = courtLevel.label,
                caseType = when (courtLevel) {
                    CourtLevel.VIRTUAL_TRAFFIC -> "Motor Vehicles / Challan"
                    CourtLevel.CONSUMER_COMMISSION -> "Consumer"
                    CourtLevel.TRIBUNAL_NCLT -> "Corporate / Tribunal"
                    else -> "Civil / Criminal"
                },
                currentStatus = "Added for Live Tracking",
                nextHearingDate = "Check Live Portal / Pending Date",
                latestUpdate = "Connect All-Courts API URL in Admin Settings for automatic live eCourts JSON sync, or tap '${courtLevel.portalName}' for instant official lookup.",
                note = "Courts API URL not set yet — case added locally & ready for 1-tap official ${courtLevel.portalName} lookup."
            )
        }
        if (!RentAgreementApiClient.isSafeExternalHttpsUrl(baseUrl)) {
            return@withContext CourtCaseLookupResult(
                syncedWithApi = false,
                caseNumber = cleanCnr,
                caseTitle = "${courtLevel.label} — $cleanCnr",
                courtName = courtLevel.label,
                caseType = "Civil",
                currentStatus = "Added Locally",
                nextHearingDate = "Awaiting Date",
                latestUpdate = "Courts API Base URL must be a valid public HTTPS endpoint.",
                note = "Invalid Courts API URL configured in Admin Settings (HTTPS required)."
            )
        }

        val encodedCnr = URLEncoder.encode(cleanCnr, "UTF-8")
        val encodedCourt = URLEncoder.encode(courtLevel.key, "UTF-8")
        val prefix = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val endpoint = "${prefix}cases/lookup?court=$encodedCourt&cnr=$encodedCnr"

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 20_000
                setRequestProperty("Accept", "application/json")
                if (adminApiKey.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer ${adminApiKey.trim()}")
                    setRequestProperty("x-api-key", adminApiKey.trim())
                }
            }
            val code = connection.responseCode
            if (code in 200..299) {
                val raw = connection.inputStream.bufferedReader().use { it.readText() }
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (json != null) {
                    val data = json.optJSONObject("data") ?: json
                    val title = data.optString("caseTitle")
                        .ifBlank { data.optString("title") }
                        .ifBlank { "${courtLevel.label} — $cleanCnr" }
                    val court = data.optString("courtName")
                        .ifBlank { data.optString("court") }
                        .ifBlank { courtLevel.label }
                    val type = data.optString("caseType")
                        .ifBlank { "Court Case" }
                    val status = data.optString("currentStatus")
                        .ifBlank { data.optString("status") }
                        .ifBlank { "Listed / Pending" }
                    val nextDate = data.optString("nextHearingDate")
                        .ifBlank { data.optString("next_hearing_date") }
                        .ifBlank { "Awaiting Next Date" }
                    val latest = data.optString("latestUpdate")
                        .ifBlank { data.optString("stage") }
                        .ifBlank { "Live status synced from ${courtLevel.label} API." }

                    return@withContext CourtCaseLookupResult(
                        syncedWithApi = true,
                        caseNumber = cleanCnr,
                        caseTitle = title,
                        courtName = court,
                        caseType = type,
                        currentStatus = status,
                        nextHearingDate = nextDate,
                        latestUpdate = latest,
                        note = "Synced live from ${courtLevel.label} API!"
                    )
                }
            }
            CourtCaseLookupResult(
                syncedWithApi = false,
                caseNumber = cleanCnr,
                caseTitle = "${courtLevel.label} — $cleanCnr",
                courtName = courtLevel.label,
                caseType = "Court Case",
                currentStatus = "Added Locally",
                nextHearingDate = "Check Live Portal",
                latestUpdate = "Courts API returned HTTP $code. Added locally — tap '${courtLevel.portalName}' for direct lookup.",
                note = "Courts API returned HTTP $code — saved locally."
            )
        } catch (e: Exception) {
            CourtCaseLookupResult(
                syncedWithApi = false,
                caseNumber = cleanCnr,
                caseTitle = "${courtLevel.label} — $cleanCnr",
                courtName = courtLevel.label,
                caseType = "Court Case",
                currentStatus = "Added Locally",
                nextHearingDate = "Check Live Portal",
                latestUpdate = "API unreachable (${e.localizedMessage ?: "network error"}). Saved locally for tracking.",
                note = "Courts API unreachable — saved locally."
            )
        } finally {
            connection?.disconnect()
        }
    }
}
