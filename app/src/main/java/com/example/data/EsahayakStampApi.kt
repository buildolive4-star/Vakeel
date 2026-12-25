package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

// --- eSahayak Stamp API v2.1.0 Models ---

data class EsahayakWalletStatus(
    val mode: String, // "test" or "live"
    val simulated: Boolean,
    val balance: Double,
    val held: Double,
    val available: Double,
    val currency: String = "INR",
    val serviceFeeBalance: Double = 0.0,
    val serviceFeeHeld: Double = 0.0,
    val serviceFeeAvailable: Double = 0.0
)

data class EsahayakStateAvailability(
    val code: String,
    val name: String,
    val active: Boolean,
    val eStampAvailable: Boolean,
    val traditionalAvailable: Boolean
)

data class EsahayakArticleItem(
    val code: String,
    val description: String,
    val popular: Boolean,
    val minimumAmount: Double,
    val allowedAmounts: List<Double>,
    val isSecondPartyNA: Boolean
)

data class EsahayakJurisdictionItem(
    val code: String,
    val name: String
)

data class EsahayakStampInput(
    val clientReference: String,
    val state: String,
    val category: String = "e_stamp", // "e_stamp" | "traditional_stamp"
    val articleCode: String,
    val denomination: Double,
    val firstPartyName: String,
    val firstPartyAddress: String = "",
    val firstPartyPhone: String = "",
    val firstPartyGender: String = "",
    val secondPartyName: String = "",
    val secondPartyAddress: String = "",
    val purpose: String = "",
    val districtCode: String = "",
    val sroCode: String = "",
    val stampDutyPayer: String = "FIRST_PARTY",
    val payerGender: String = "",
    val quantity: Int = 1
)

data class EsahayakValidationIssue(
    val rowIndex: Int?,
    val code: String,
    val message: String,
    val isWarning: Boolean
)

data class EsahayakQuote(
    val faceValueTotal: Double,
    val serviceFeeTotal: Double,
    val gstTotal: Double,
    val serviceWalletDebitTotal: Double,
    val grandTotal: Double
)

data class EsahayakValidationResult(
    val valid: Boolean,
    val issues: List<EsahayakValidationIssue>,
    val quote: EsahayakQuote?,
    val rawMessage: String
)

data class EsahayakStampRecord(
    val id: String,
    val clientReference: String?,
    val status: String,
    val state: String = "",
    val category: String = "e_stamp",
    val amount: Double = 0.0,
    val uin: String? = null,
    val purpose: String? = null
)

data class EsahayakOrderRecord(
    val id: String,
    val reference: String?,
    val state: String?,
    val status: String,
    val isTest: Boolean,
    val requestedCount: Int,
    val verifiedCount: Int,
    val cancelledCount: Int,
    val createdAt: String,
    val stamps: List<EsahayakStampRecord> = emptyList()
)

data class EsahayakCertificateResult(
    val stampId: String,
    val status: String,
    val certificateNumber: String?,
    val uin: String?,
    val issuedDate: String?,
    val issuedBy: String?,
    val documentUrl: String?,
    val format: String
)

data class EsahayakApiError(
    val httpStatus: Int,
    val code: String,
    val apiMessage: String,
    val requestId: String? = null
) : Exception(
    buildString {
        append(apiMessage)
        if (!requestId.isNullOrBlank()) append(" [Ref: $requestId]")
    }
)

object EsahayakStampApiClient {

    const val BASE_URL = "https://esahayak.io/api/v1"

    fun resolveApiKey(adminApiKey: String): String {
        val adminClean = adminApiKey.trim()
        if (adminClean.isNotEmpty() && !adminClean.startsWith("YOUR_")) return adminClean
        val buildClean = BuildConfig.ESAHAYAK_STAMP_API_KEY.trim()
        return buildClean.takeIf { it.isNotEmpty() && !it.startsWith("YOUR_") }.orEmpty()
    }

    fun hasConfiguredKey(adminApiKey: String): Boolean = resolveApiKey(adminApiKey).isNotEmpty()

    fun isSandboxKey(adminApiKey: String): Boolean =
        resolveApiKey(adminApiKey).startsWith("sk_test_", ignoreCase = true)

    suspend fun fetchWallet(adminApiKey: String): Result<EsahayakWalletStatus> = runApi(adminApiKey) { key ->
        val raw = requestJson("GET", "$BASE_URL/wallet", key)
        val json = JSONObject(raw)
        val svc = json.optJSONObject("serviceFee")
        EsahayakWalletStatus(
            mode = json.optString("mode", if (key.startsWith("sk_test_")) "test" else "live"),
            simulated = json.optBoolean("simulated", false),
            balance = json.optDouble("balance", 0.0),
            held = json.optDouble("held", 0.0),
            available = json.optDouble("available", 0.0),
            currency = json.optString("currency", "INR"),
            serviceFeeBalance = svc?.optDouble("balance", 0.0) ?: 0.0,
            serviceFeeHeld = svc?.optDouble("held", 0.0) ?: 0.0,
            serviceFeeAvailable = svc?.optDouble("available", 0.0) ?: 0.0
        )
    }

    suspend fun fetchStatesAvailability(
        adminApiKey: String,
        activeOnly: Boolean = false
    ): Result<List<EsahayakStateAvailability>> = runApi(adminApiKey) { key ->
        val query = if (activeOnly) "?active=true" else ""
        val raw = requestJson("GET", "$BASE_URL/states/availability$query", key)
        val arr = JSONObject(raw).optJSONArray("data") ?: JSONArray()
        (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            EsahayakStateAvailability(
                code = obj.optString("code"),
                name = obj.optString("name"),
                active = obj.optBoolean("active", false),
                eStampAvailable = obj.optBoolean("eStampAvailable", true),
                traditionalAvailable = obj.optBoolean("traditionalAvailable", false)
            )
        }
    }

    suspend fun fetchArticles(
        adminApiKey: String,
        stateCode: String
    ): Result<List<EsahayakArticleItem>> = runApi(adminApiKey) { key ->
        val code = URLEncoder.encode(stateCode.trim().uppercase(), "UTF-8")
        val raw = requestJson("GET", "$BASE_URL/states/$code/articles", key)
        val arr = JSONObject(raw).optJSONArray("data") ?: JSONArray()
        (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            val allowedArr = obj.optJSONArray("allowedAmounts")
            val allowed = if (allowedArr != null) {
                (0 until allowedArr.length()).map { allowedArr.optDouble(it) }.filter { !it.isNaN() }
            } else emptyList()
            EsahayakArticleItem(
                code = obj.optString("code"),
                description = obj.optString("description").ifBlank { obj.optString("code") },
                popular = obj.optBoolean("popular", false),
                minimumAmount = obj.optDouble("minimumAmount", 10.0),
                allowedAmounts = allowed,
                isSecondPartyNA = obj.optBoolean("isSecondPartyNA", false)
            )
        }
    }

    suspend fun fetchDistricts(
        adminApiKey: String,
        stateCode: String
    ): Result<List<EsahayakJurisdictionItem>> = runApi(adminApiKey) { key ->
        val code = URLEncoder.encode(stateCode.trim().uppercase(), "UTF-8")
        val raw = requestJson("GET", "$BASE_URL/states/$code/districts", key)
        val arr = JSONObject(raw).optJSONArray("data") ?: JSONArray()
        (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            EsahayakJurisdictionItem(
                code = obj.optString("code"),
                name = obj.optString("name")
            )
        }
    }

    suspend fun fetchSros(
        adminApiKey: String,
        stateCode: String,
        districtCode: String
    ): Result<List<EsahayakJurisdictionItem>> = runApi(adminApiKey) { key ->
        val sCode = URLEncoder.encode(stateCode.trim().uppercase(), "UTF-8")
        val dCode = URLEncoder.encode(districtCode.trim(), "UTF-8")
        val raw = requestJson("GET", "$BASE_URL/states/$sCode/districts/$dCode/sros", key)
        val arr = JSONObject(raw).optJSONArray("data") ?: JSONArray()
        (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            EsahayakJurisdictionItem(
                code = obj.optString("code"),
                name = obj.optString("name")
            )
        }
    }

    suspend fun validateStampOrder(
        adminApiKey: String,
        stamps: List<EsahayakStampInput>
    ): Result<EsahayakValidationResult> = runApi(adminApiKey) { key ->
        val body = JSONObject().apply {
            put("stamps", JSONArray().apply { stamps.forEach { put(it.toJson()) } })
        }
        val raw = requestJson("POST", "$BASE_URL/stamp-orders/validate", key, body.toString())
        val json = JSONObject(raw)
        val issues = mutableListOf<EsahayakValidationIssue>()
        val errArr = json.optJSONArray("errors")
        if (errArr != null) {
            for (i in 0 until errArr.length()) {
                val e = errArr.optJSONObject(i) ?: continue
                issues += EsahayakValidationIssue(
                    rowIndex = if (e.has("row")) e.optInt("row") else null,
                    code = e.optString("code", "ERROR"),
                    message = e.optString("message", "Validation error"),
                    isWarning = false
                )
            }
        }
        val warnArr = json.optJSONArray("warnings")
        if (warnArr != null) {
            for (i in 0 until warnArr.length()) {
                val w = warnArr.optJSONObject(i) ?: continue
                issues += EsahayakValidationIssue(
                    rowIndex = if (w.has("row")) w.optInt("row") else null,
                    code = w.optString("code", "WARNING"),
                    message = w.optString("message", "Warning"),
                    isWarning = true
                )
            }
        }
        val quoteObj = json.optJSONObject("quote")
        val quote = quoteObj?.let { q ->
            val face = q.optDouble("faceValueTotal", q.optDouble("faceValue", 0.0))
            val fee = q.optDouble("serviceFeeTotal", q.optDouble("serviceFee", 0.0))
            val gst = q.optDouble("gstTotal", q.optDouble("gst", 0.0))
            val grossSvc = q.optDouble("serviceWalletDebitTotal", fee + gst)
            val total = q.optDouble("grandTotal", face + grossSvc)
            EsahayakQuote(
                faceValueTotal = face,
                serviceFeeTotal = fee,
                gstTotal = gst,
                serviceWalletDebitTotal = grossSvc,
                grandTotal = total
            )
        }
        val isValid = json.optBoolean("valid", issues.none { !it.isWarning })
        EsahayakValidationResult(
            valid = isValid,
            issues = issues,
            quote = quote,
            rawMessage = if (isValid) "Validation passed — ready to place order!" else "Please review validation errors below."
        )
    }

    suspend fun createStampOrder(
        adminApiKey: String,
        reference: String,
        stamps: List<EsahayakStampInput>,
        acknowledgeWarnings: Boolean = false,
        idempotencyKey: String = UUID.randomUUID().toString()
    ): Result<EsahayakOrderRecord> = runApi(adminApiKey) { key ->
        val body = JSONObject().apply {
            if (reference.isNotBlank()) put("reference", reference.trim())
            put("acknowledgeWarnings", acknowledgeWarnings)
            put("stamps", JSONArray().apply { stamps.forEach { put(it.toJson()) } })
        }
        val raw = requestJson(
            method = "POST",
            url = "$BASE_URL/stamp-orders",
            apiKey = key,
            jsonBody = body.toString(),
            extraHeaders = mapOf("Idempotency-Key" to idempotencyKey)
        )
        parseOrderObject(JSONObject(raw))
    }

    suspend fun listStampOrders(adminApiKey: String): Result<List<EsahayakOrderRecord>> = runApi(adminApiKey) { key ->
        val raw = requestJson("GET", "$BASE_URL/stamp-orders", key)
        val arr = JSONObject(raw).optJSONArray("data") ?: JSONArray()
        (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.let { parseOrderObject(it) }
        }
    }

    suspend fun listOrderStamps(
        adminApiKey: String,
        orderId: String
    ): Result<List<EsahayakStampRecord>> = runApi(adminApiKey) { key ->
        val safeId = URLEncoder.encode(orderId.trim(), "UTF-8")
        val raw = requestJson("GET", "$BASE_URL/stamp-orders/$safeId/stamps", key)
        val arr = JSONObject(raw).optJSONArray("data") ?: JSONArray()
        (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.let { parseStampObject(it) }
        }
    }

    suspend fun cancelStampOrder(
        adminApiKey: String,
        orderId: String
    ): Result<Unit> = runApi(adminApiKey) { key ->
        val safeId = URLEncoder.encode(orderId.trim(), "UTF-8")
        requestJson("POST", "$BASE_URL/stamp-orders/$safeId/cancel", key, "{}")
        Unit
    }

    suspend fun getStampCertificate(
        adminApiKey: String,
        stampId: String,
        format: String = "pdf"
    ): Result<EsahayakCertificateResult> = runApi(adminApiKey) { key ->
        val safeId = URLEncoder.encode(stampId.trim(), "UTF-8")
        val safeFmt = if (format == "image") "image" else "pdf"
        val raw = requestJson("GET", "$BASE_URL/stamps/$safeId/certificate?format=$safeFmt", key)
        val json = JSONObject(raw)
        val cert = json.optJSONObject("certificate")
        EsahayakCertificateResult(
            stampId = json.optString("id", stampId),
            status = json.optString("status", "VERIFIED"),
            certificateNumber = cert?.optString("certificateNumber")?.takeIf { it.isNotBlank() },
            uin = cert?.optString("uin")?.takeIf { it.isNotBlank() },
            issuedDate = cert?.optString("issuedDate")?.takeIf { it.isNotBlank() },
            issuedBy = cert?.optString("issuedBy")?.takeIf { it.isNotBlank() },
            documentUrl = json.optString("documentUrl").takeIf { it.startsWith("https://", ignoreCase = true) },
            format = json.optString("format", safeFmt)
        )
    }

    suspend fun simulateSandboxStamp(
        adminApiKey: String,
        stampId: String,
        outcome: String = "verified"
    ): Result<String> = runApi(adminApiKey) { key ->
        val safeId = URLEncoder.encode(stampId.trim(), "UTF-8")
        val body = JSONObject().put("outcome", if (outcome == "failed") "failed" else "verified")
        val raw = requestJson("POST", "$BASE_URL/sandbox/stamps/$safeId/simulate", key, body.toString())
        JSONObject(raw).optString("status", "VERIFIED")
    }

    private fun EsahayakStampInput.toJson(): JSONObject = JSONObject().apply {
        if (clientReference.isNotBlank()) put("clientReference", clientReference.trim())
        put("state", state.trim())
        put("category", category)
        put("articleCode", articleCode.trim())
        put("denomination", denomination)
        put("quantity", quantity.coerceIn(1, 1000))
        if (purpose.isNotBlank()) put("purpose", purpose.trim())
        if (districtCode.isNotBlank()) put("district", districtCode.trim())
        if (sroCode.isNotBlank()) put("sro", sroCode.trim())
        if (stampDutyPayer.isNotBlank()) put("stampDutyPayer", stampDutyPayer.trim())
        if (firstPartyPhone.isNotBlank()) put("payerPhone", firstPartyPhone.trim())
        if (payerGender.isNotBlank()) put("payerGender", payerGender.uppercase())
        put(
            "firstParty",
            JSONObject().apply {
                put("name", firstPartyName.trim())
                if (firstPartyAddress.isNotBlank()) put("address", firstPartyAddress.trim())
                if (firstPartyPhone.isNotBlank()) put("phone", firstPartyPhone.trim())
                if (firstPartyGender.isNotBlank()) put("gender", firstPartyGender.uppercase())
            }
        )
        if (secondPartyName.isNotBlank()) {
            put(
                "secondParty",
                JSONObject().apply {
                    put("name", secondPartyName.trim())
                    if (secondPartyAddress.isNotBlank()) put("address", secondPartyAddress.trim())
                }
            )
        }
    }

    private fun parseOrderObject(obj: JSONObject): EsahayakOrderRecord {
        val counts = obj.optJSONObject("counts")
        val stampsArr = obj.optJSONArray("stamps")
        val stamps = if (stampsArr != null) {
            (0 until stampsArr.length()).mapNotNull { i ->
                stampsArr.optJSONObject(i)?.let { parseStampObject(it) }
            }
        } else emptyList()

        return EsahayakOrderRecord(
            id = obj.optString("id"),
            reference = obj.optString("reference").takeIf { it.isNotBlank() && it != "null" },
            state = obj.optString("state").takeIf { it.isNotBlank() && it != "null" },
            status = obj.optString("status", "PLACED"),
            isTest = obj.optBoolean("isTest", false),
            requestedCount = counts?.optInt("requested", stamps.size) ?: obj.optInt("stampCount", stamps.size),
            verifiedCount = counts?.optInt("verified", 0) ?: 0,
            cancelledCount = counts?.optInt("cancelled", 0) ?: 0,
            createdAt = obj.optString("createdAt", ""),
            stamps = stamps
        )
    }

    private fun parseStampObject(obj: JSONObject): EsahayakStampRecord = EsahayakStampRecord(
        id = obj.optString("id"),
        clientReference = obj.optString("clientReference").takeIf { it.isNotBlank() && it != "null" },
        status = obj.optString("status", "PLACED"),
        state = obj.optString("state", ""),
        category = obj.optString("category", "e_stamp"),
        amount = obj.optDouble("amount", 0.0),
        uin = obj.optString("uin").takeIf { it.isNotBlank() && it != "null" },
        purpose = obj.optString("purpose").takeIf { it.isNotBlank() && it != "null" }
    )

    private suspend fun <T> runApi(adminApiKey: String, block: (String) -> T): Result<T> =
        withContext(Dispatchers.IO) {
            val key = resolveApiKey(adminApiKey)
            if (key.isEmpty()) {
                return@withContext Result.failure(
                    EsahayakApiError(
                        httpStatus = 401,
                        code = "KEY_MISSING",
                        apiMessage = "Online e-Stamp service is currently being enabled. Please submit your Rent Agreement request and our desk will arrange your official e-Stamp."
                    )
                )
            }
            try {
                Result.success(block(key))
            } catch (e: EsahayakApiError) {
                Result.failure(e)
            } catch (e: Exception) {
                Result.failure(
                    EsahayakApiError(
                        httpStatus = 0,
                        code = "NETWORK_ERROR",
                        apiMessage = e.localizedMessage ?: "Unable to reach eSahayak Stamp API."
                    )
                )
            }
        }

    private fun requestJson(
        method: String,
        url: String,
        apiKey: String,
        jsonBody: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): String {
        if (!RentAgreementApiClient.isSafeExternalHttpsUrl(url)) {
            throw EsahayakApiError(0, "INVALID_URL", "eSahayak endpoint must be a valid public HTTPS URL.")
        }
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15_000
                readTimeout = 25_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Authorization", "Bearer $apiKey")
                extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
                if (jsonBody != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
            }
            if (jsonBody != null) {
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(jsonBody)
                    writer.flush()
                }
            }
            val code = connection.responseCode
            val requestId = connection.getHeaderField("x-request-id")
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) {
                return body.ifBlank { "{}" }
            }
            val env = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
            throw EsahayakApiError(
                httpStatus = code,
                code = env?.optString("code").orEmpty().ifBlank { "HTTP_$code" },
                apiMessage = env?.optString("message").orEmpty().ifBlank { "eSahayak API returned HTTP $code" },
                requestId = env?.optString("requestId")?.takeIf { it.isNotBlank() } ?: requestId
            )
        } finally {
            connection?.disconnect()
        }
    }
}
