package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

enum class CourtLevel(
    val key: String,
    val label: String,
    val shortLabel: String,
    val portalName: String,
    val officialPortalUrl: String,
    val eciFolderPath: String
) {
    HIGH_COURT(
        key = "HIGH_COURT",
        label = "High Courts (All States)",
        shortLabel = "High Court",
        portalName = "High Court eCourts",
        officialPortalUrl = "https://hcservices.ecourts.gov.in/hcservices/",
        eciFolderPath = "high-court"
    ),
    SUPREME_COURT(
        key = "SUPREME_COURT",
        label = "Supreme Court of India",
        shortLabel = "Supreme Court",
        portalName = "SCI Case Status",
        officialPortalUrl = "https://www.sci.gov.in/case-status-case-no/",
        eciFolderPath = "supreme-court"
    ),
    DISTRICT_COURT(
        key = "DISTRICT_COURT",
        label = "District & Sessions Courts",
        shortLabel = "District Court",
        portalName = "eCourts Services",
        officialPortalUrl = "https://services.ecourts.gov.in/ecourtindia_v6/",
        eciFolderPath = "district-court"
    ),
    CENTRAL_ADMIN_TRIBUNAL(
        key = "CENTRAL_ADMIN_TRIBUNAL",
        label = "Central Administrative Tribunal",
        shortLabel = "CAT",
        portalName = "CAT Case Status",
        officialPortalUrl = "https://cgat.gov.in/",
        eciFolderPath = "cat"
    ),
    CONSUMER_COMMISSION(
        key = "CONSUMER_COMMISSION",
        label = "Consumer Forum (NCDRC/State)",
        shortLabel = "Consumer",
        portalName = "e-Jagriti Consumer",
        officialPortalUrl = "https://e-jagriti.gov.in/",
        eciFolderPath = "consumer-forum"
    ),
    TRIBUNAL_NCLT(
        key = "TRIBUNAL_NCLT",
        label = "NCLT / DRT / RERA Tribunals",
        shortLabel = "NCLT",
        portalName = "NCLT Case Status",
        officialPortalUrl = "https://nclt.gov.in/case-status",
        eciFolderPath = "nclt"
    ),
    VIRTUAL_TRAFFIC(
        key = "VIRTUAL_TRAFFIC",
        label = "Virtual Traffic Courts",
        shortLabel = "Virtual Court",
        portalName = "Virtual Court Portal",
        officialPortalUrl = "https://vcourts.gov.in/virtualcourt/",
        eciFolderPath = "district-court"
    )
}

enum class EciSearchMode(val label: String, val shortLabel: String) {
    CASE_CNR("CNR / Case Details", "CNR"),
    PARTY_NAME("Party Name", "Party"),
    FILING_NUMBER("Filing Number", "Filing No."),
    ADVOCATE_NAME("Advocate Name", "Advocate")
}

data class EciSearchRequest(
    val courtLevel: CourtLevel,
    val mode: EciSearchMode,
    val cnr: String = "",
    val partyName: String = "",
    val advocateName: String = "",
    val filingNumber: String = "",
    val year: String = "2024",
    val stage: String = "BOTH", // BOTH, PENDING, DISPOSED
    val benchId: String = "0ba5ccaf",
    val caseType: String = "ANY"
)

data class EciSearchResultItem(
    val caseNumber: String,
    val caseTitle: String,
    val courtName: String,
    val caseType: String,
    val currentStatus: String,
    val nextHearingDate: String,
    val latestUpdate: String,
    val advocateName: String = ""
)

data class CourtCaseLookupResult(
    val syncedWithApi: Boolean,
    val caseNumber: String,
    val caseTitle: String,
    val courtName: String,
    val caseType: String,
    val currentStatus: String,
    val nextHearingDate: String,
    val latestUpdate: String,
    val note: String,
    val results: List<EciSearchResultItem> = emptyList(),
    val endpointUsed: String = "",
    val httpStatus: Int? = null
)

object CourtCaseApiClient {

    const val DEFAULT_ECI_BASE_URL = "https://apis.akshit.net/eciapi/17"

    fun resolveBaseUrl(adminBaseUrl: String): String {
        val clean = adminBaseUrl.trim().trimEnd('/')
        return clean.ifEmpty { DEFAULT_ECI_BASE_URL }
    }

    fun resolveApiKey(adminApiKey: String): String {
        val adminClean = adminApiKey.trim()
        if (adminClean.isNotEmpty() && !adminClean.startsWith("YOUR_")) return adminClean
        val buildClean = BuildConfig.ECOURTS_API_KEY.trim()
        return buildClean.takeIf { it.isNotEmpty() && !it.startsWith("YOUR_") }.orEmpty()
    }

    fun hasConfiguredKey(adminApiKey: String): Boolean = resolveApiKey(adminApiKey).isNotEmpty()

    /**
     * Backward-compatible CNR lookup shortcut.
     */
    suspend fun fetchCaseStatus(
        adminBaseUrl: String,
        adminApiKey: String,
        courtLevel: CourtLevel,
        cnrOrCaseNumber: String
    ): CourtCaseLookupResult = executeEciSearch(
        adminBaseUrl = adminBaseUrl,
        adminApiKey = adminApiKey,
        request = EciSearchRequest(
            courtLevel = courtLevel,
            mode = EciSearchMode.CASE_CNR,
            cnr = cnrOrCaseNumber.trim().uppercase()
        )
    )

    /**
     * Executes E-Courts India API v17.0 POST requests exactly matching:
     * - POST /high-court/case                         { "cnr": "..." }
     * - POST /high-court/search/party                 { "name", "stage", "year", "benchId" }
     * - POST /high-court/search/filing-number         { "filingNumber", "filingYear", "benchId" }
     * - POST /high-court/search/advocate-name         { "name", "stage", "benchId" }
     * - POST /supreme-court/search-party              { "name", "stage", "type", "year" }
     * - Plus folder-based routing for District Court, CAT, Consumer Forum & NCLT.
     */
    suspend fun executeEciSearch(
        adminBaseUrl: String,
        adminApiKey: String,
        request: EciSearchRequest
    ): CourtCaseLookupResult = withContext(Dispatchers.IO) {
        val baseUrl = resolveBaseUrl(adminBaseUrl)
        val apiKey = resolveApiKey(adminApiKey)
        val primaryRef = when (request.mode) {
            EciSearchMode.CASE_CNR -> request.cnr.trim().uppercase()
            EciSearchMode.PARTY_NAME -> request.partyName.trim()
            EciSearchMode.FILING_NUMBER -> "${request.filingNumber.trim()}/${request.year.trim()}"
            EciSearchMode.ADVOCATE_NAME -> request.advocateName.trim()
        }.ifBlank { request.courtLevel.shortLabel }

        if (!RentAgreementApiClient.isSafeExternalHttpsUrl(baseUrl)) {
            return@withContext CourtCaseLookupResult(
                syncedWithApi = false,
                caseNumber = primaryRef,
                caseTitle = "${request.courtLevel.label} — $primaryRef",
                courtName = request.courtLevel.label,
                caseType = defaultCaseType(request.courtLevel),
                currentStatus = "Added Locally",
                nextHearingDate = "Check Live Portal",
                latestUpdate = "E-Courts API Base URL must be a valid public HTTPS endpoint.",
                note = "Invalid E-Courts API URL configured (HTTPS required)."
            )
        }

        val (relativePath, payload) = buildEndpointAndBody(request)
        val endpoint = "$baseUrl/$relativePath"

        if (apiKey.isEmpty()) {
            return@withContext CourtCaseLookupResult(
                syncedWithApi = false,
                caseNumber = primaryRef,
                caseTitle = "${request.courtLevel.label} — $primaryRef",
                courtName = request.courtLevel.label,
                caseType = defaultCaseType(request.courtLevel),
                currentStatus = "API Key Needed",
                nextHearingDate = "Check Live Portal",
                latestUpdate = "E-Courts API v17 endpoint ready ($relativePath). Add ECOURTS_API_KEY in Secrets panel or Admin Desk to fetch live case status.",
                note = "E-Courts v17 ready — add API Key to fetch live data from ${request.courtLevel.shortLabel}, or tap '${request.courtLevel.portalName}'.",
                endpointUsed = endpoint
            )
        }

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 25_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                // Exact Authorization header format from E-Courts India API v17.0 collection
                setRequestProperty("Authorization", apiKey)
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (code in 200..299 && raw.isNotBlank()) {
                val parsedItems = parseEciResponse(raw, request.courtLevel, primaryRef)
                val first = parsedItems.firstOrNull()
                if (first != null) {
                    val countNote = if (parsedItems.size > 1) {
                        "Live E-Courts v17: Found ${parsedItems.size} matching case(s)!"
                    } else {
                        "Synced live from E-Courts India API v17 (${request.courtLevel.shortLabel})!"
                    }
                    return@withContext CourtCaseLookupResult(
                        syncedWithApi = true,
                        caseNumber = first.caseNumber,
                        caseTitle = first.caseTitle,
                        courtName = first.courtName,
                        caseType = first.caseType,
                        currentStatus = first.currentStatus,
                        nextHearingDate = first.nextHearingDate,
                        latestUpdate = first.latestUpdate,
                        note = countNote,
                        results = parsedItems,
                        endpointUsed = endpoint,
                        httpStatus = code
                    )
                }
            }

            val errMessage = runCatching {
                val errObj = JSONObject(raw)
                errObj.optString("message").ifBlank {
                    errObj.optString("error").ifBlank {
                        errObj.optJSONObject("error")?.optString("message").orEmpty()
                    }
                }
            }.getOrNull().orEmpty()

            val detail = if (errMessage.isNotBlank()) " ($errMessage)" else ""
            CourtCaseLookupResult(
                syncedWithApi = false,
                caseNumber = primaryRef,
                caseTitle = "${request.courtLevel.label} — $primaryRef",
                courtName = request.courtLevel.label,
                caseType = defaultCaseType(request.courtLevel),
                currentStatus = if (code == 401 || code == 403) "Auth Failed ($code)" else "HTTP $code",
                nextHearingDate = "Check Live Portal",
                latestUpdate = "E-Courts v17 returned HTTP $code$detail. Tap '${request.courtLevel.portalName}' for direct lookup.",
                note = "E-Courts v17 HTTP $code$detail — saved locally for tracking.",
                endpointUsed = endpoint,
                httpStatus = code
            )
        } catch (e: Exception) {
            CourtCaseLookupResult(
                syncedWithApi = false,
                caseNumber = primaryRef,
                caseTitle = "${request.courtLevel.label} — $primaryRef",
                courtName = request.courtLevel.label,
                caseType = defaultCaseType(request.courtLevel),
                currentStatus = "Added Locally",
                nextHearingDate = "Check Live Portal",
                latestUpdate = "E-Courts API unreachable (${e.localizedMessage ?: "network error"}). Saved locally for tracking.",
                note = "E-Courts API unreachable — saved locally.",
                endpointUsed = endpoint
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun buildEndpointAndBody(req: EciSearchRequest): Pair<String, JSONObject> {
        val folder = req.courtLevel.eciFolderPath
        val cleanStage = req.stage.uppercase().ifBlank { "BOTH" }
        val cleanBench = req.benchId.trim().ifBlank { "0ba5ccaf" }
        val cleanYear = req.year.trim().ifBlank { "2024" }

        return when {
            req.courtLevel == CourtLevel.SUPREME_COURT && req.mode == EciSearchMode.PARTY_NAME -> {
                "supreme-court/search-party" to JSONObject().apply {
                    put("name", req.partyName.trim())
                    put("stage", if (cleanStage == "BOTH") "PENDING" else cleanStage)
                    put("type", req.caseType.uppercase().ifBlank { "ANY" })
                    put("year", cleanYear)
                }
            }
            req.mode == EciSearchMode.PARTY_NAME -> {
                "$folder/search/party" to JSONObject().apply {
                    put("name", req.partyName.trim())
                    put("stage", cleanStage)
                    put("year", cleanYear)
                    put("benchId", cleanBench)
                }
            }
            req.mode == EciSearchMode.FILING_NUMBER -> {
                "$folder/search/filing-number" to JSONObject().apply {
                    put("filingNumber", req.filingNumber.trim())
                    put("filingYear", cleanYear)
                    put("benchId", cleanBench)
                }
            }
            req.mode == EciSearchMode.ADVOCATE_NAME -> {
                "$folder/search/advocate-name" to JSONObject().apply {
                    put("name", req.advocateName.trim())
                    put("stage", cleanStage)
                    put("benchId", cleanBench)
                }
            }
            else -> {
                "$folder/case" to JSONObject().apply {
                    put("cnr", req.cnr.trim().uppercase())
                }
            }
        }
    }

    private fun parseEciResponse(
        raw: String,
        courtLevel: CourtLevel,
        fallbackRef: String
    ): List<EciSearchResultItem> {
        val trimmed = raw.trim()
        val array = when {
            trimmed.startsWith("[") -> runCatching { JSONArray(trimmed) }.getOrNull()
            trimmed.startsWith("{") -> {
                val root = runCatching { JSONObject(trimmed) }.getOrNull() ?: return emptyList()
                root.optJSONArray("cases")
                    ?: root.optJSONArray("results")
                    ?: root.optJSONArray("data")
                    ?: root.optJSONObject("data")?.let { nested ->
                        nested.optJSONArray("cases")
                            ?: nested.optJSONArray("results")
                            ?: JSONArray().put(nested)
                    }
                    ?: JSONArray().put(root)
            }
            else -> null
        } ?: return emptyList()

        val items = mutableListOf<EciSearchResultItem>()
        for (i in 0 until array.length().coerceAtMost(25)) {
            val obj = array.optJSONObject(i) ?: continue
            val cnr = obj.optString("cnr")
                .ifBlank { obj.optString("caseNumber") }
                .ifBlank { obj.optString("case_number") }
                .ifBlank { obj.optString("diaryNumber") }
                .ifBlank { obj.optString("filingNumber") }
                .ifBlank { fallbackRef }
                .uppercase()

            val petitioners = optStringOrFirst(obj, "petitioners", "petitioner")
            val respondents = optStringOrFirst(obj, "respondents", "respondent")
            val partiesTitle = if (petitioners.isNotBlank() || respondents.isNotBlank()) {
                listOf(petitioners, respondents).filter { it.isNotBlank() }.joinToString(" vs ")
            } else {
                ""
            }

            val title = obj.optString("caseTitle")
                .ifBlank { obj.optString("title") }
                .ifBlank { partiesTitle }
                .ifBlank { "${courtLevel.label} — $cnr" }

            val court = obj.optString("courtName")
                .ifBlank { obj.optString("court") }
                .ifBlank { obj.optString("bench") }
                .ifBlank { obj.optString("establishment") }
                .ifBlank { courtLevel.label }

            val statusObj = obj.optJSONObject("status")
            val status = statusObj?.optString("caseStage")?.takeIf { it.isNotBlank() }
                ?: statusObj?.optString("natureOfDisposal")?.takeIf { it.isNotBlank() }
                ?: obj.optString("currentStatus")
                    .ifBlank { obj.optString("status") }
                    .ifBlank { obj.optString("stage") }
                    .ifBlank { "Listed / Pending" }

            val nextDate = statusObj?.optString("nextHearingDate")?.takeIf { it.isNotBlank() }
                ?: obj.optString("nextHearingDate")
                    .ifBlank { obj.optString("next_hearing_date") }
                    .ifBlank { obj.optString("decisionDate") }
                    .ifBlank { "Check Live Portal" }

            val caseType = obj.optString("caseType")
                .ifBlank { obj.optString("type") }
                .ifBlank { defaultCaseType(courtLevel) }

            val advocate = optStringOrFirst(obj, "advocates", "advocateName")
                .ifBlank { obj.optString("petAdvocate") }

            val latest = obj.optString("latestUpdate")
                .ifBlank { obj.optString("purpose") }
                .ifBlank { statusObj?.optString("purpose").orEmpty() }
                .ifBlank {
                    buildString {
                        append("Status: $status")
                        if (nextDate.isNotBlank() && nextDate != "Check Live Portal") {
                            append(" • Next: $nextDate")
                        }
                        if (advocate.isNotBlank()) append(" • Adv: $advocate")
                    }
                }

            items += EciSearchResultItem(
                caseNumber = cnr.take(36),
                caseTitle = title.take(140),
                courtName = court.take(90),
                caseType = caseType.take(40),
                currentStatus = status.take(60),
                nextHearingDate = nextDate.take(40),
                latestUpdate = latest.take(280),
                advocateName = advocate.take(80)
            )
        }
        return items
    }

    private fun optStringOrFirst(obj: JSONObject, arrayKey: String, stringKey: String): String {
        val direct = obj.optString(stringKey)
        if (direct.isNotBlank()) return direct
        val arr = obj.optJSONArray(arrayKey) ?: return ""
        if (arr.length() == 0) return ""
        return (0 until arr.length().coerceAtMost(2))
            .mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
            .joinToString(", ")
    }

    private fun defaultCaseType(level: CourtLevel): String = when (level) {
        CourtLevel.VIRTUAL_TRAFFIC -> "Motor Vehicles / Challan"
        CourtLevel.CONSUMER_COMMISSION -> "Consumer"
        CourtLevel.TRIBUNAL_NCLT -> "Corporate / NCLT"
        CourtLevel.CENTRAL_ADMIN_TRIBUNAL -> "Service / CAT"
        else -> "Civil / Criminal"
    }
}
