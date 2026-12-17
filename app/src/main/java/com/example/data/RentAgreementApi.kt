package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

data class RentAgreementApiRequest(
    val landlordName: String,
    val tenantName: String,
    val phone: String,
    val state: String,
    val city: String,
    val propertyAddress: String,
    val monthlyRentInr: Long,
    val securityDepositInr: Long,
    val tenureMonths: Int,
    val stampDutyInr: Long,
    val referenceCode: String,
    val agreementType: String = "Residential",
    val agreementDate: String = "",
    val furnishedItems: String = "",
    val tenancyStartDate: String = "",
    val rentDueDay: String = "5th",
    val maintenanceIncluded: Boolean = false,
    val lockInMonths: Int = 0,
    val annualEscalationPct: String = "5",
    val lateInterestPct: String = "1.5",
    val additionalClauses: String = "",
    val landlordPartyType: String = "Individual",
    val landlordIdType: String = "Aadhaar",
    val landlordIdNumber: String = "",
    val landlordAddress: String = "",
    val coLandlordName: String = "",
    val tenantPartyType: String = "Individual",
    val tenantIdType: String = "Aadhaar",
    val tenantIdNumber: String = "",
    val tenantAddress: String = "",
    val coTenantName: String = "",
    val paymentRef: String = ""
)

data class RentAgreementSyncResult(
    val syncedWithApi: Boolean,
    val remoteAgreementId: String? = null,
    val note: String
)

object RentAgreementApiClient {

    fun isSafeExternalHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase() ?: return false
            val host = uri.host?.lowercase() ?: return false
            if (scheme != "https") return false
            val blockedHosts = setOf("localhost", "127.0.0.1", "0.0.0.0", "::1", "169.254.169.254")
            if (host in blockedHosts) return false
            if (host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("169.254.")) return false
            if (host.startsWith("172.")) {
                val secondOctet = host.split(".").getOrNull(1)?.toIntOrNull()
                if (secondOctet != null && secondOctet in 16..31) return false
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun hasConfiguredBuildConfigUrl(): Boolean {
        val v = BuildConfig.RENT_AGREEMENT_API_BASE_URL.trim()
        return v.isNotEmpty() && !v.startsWith("YOUR_")
    }

    suspend fun submitIfConfigured(
        adminOverrideUrl: String,
        payload: RentAgreementApiRequest
    ): RentAgreementSyncResult = withContext(Dispatchers.IO) {
        val defaultUrl = BuildConfig.RENT_AGREEMENT_API_BASE_URL.trim()
            .takeIf { it.isNotEmpty() && !it.startsWith("YOUR_") }
            .orEmpty()
        val baseUrl = adminOverrideUrl.trim().ifEmpty { defaultUrl }
        if (baseUrl.isEmpty()) {
            return@withContext RentAgreementSyncResult(
                syncedWithApi = false,
                note = "Saved locally. Connect your Rent Agreement API URL in Admin Settings anytime."
            )
        }
        if (!isSafeExternalHttpsUrl(baseUrl)) {
            return@withContext RentAgreementSyncResult(
                syncedWithApi = false,
                note = "Saved locally. Rent Agreement API URL must be a valid public HTTPS endpoint."
            )
        }
        val endpoint = (if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/") + "rent-agreements"
        val apiKey = BuildConfig.RENT_AGREEMENT_API_KEY.trim()
            .takeIf { it.isNotEmpty() && !it.startsWith("YOUR_") }
            .orEmpty()

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 20_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                if (apiKey.isNotEmpty()) {
                    setRequestProperty("Authorization", "Bearer $apiKey")
                }
            }

            val bodyJson = JSONObject().apply {
                put("referenceCode", payload.referenceCode)
                put("agreementType", payload.agreementType)
                put("agreementDate", payload.agreementDate)
                put("state", payload.state)
                put("city", payload.city)
                put("propertyAddress", payload.propertyAddress)
                put("furnishedItems", payload.furnishedItems)
                put("tenancyStartDate", payload.tenancyStartDate)
                put("tenureMonths", payload.tenureMonths)
                put("monthlyRentInr", payload.monthlyRentInr)
                put("rentDueDay", payload.rentDueDay)
                put("securityDepositInr", payload.securityDepositInr)
                put("maintenanceIncluded", payload.maintenanceIncluded)
                put("lockInMonths", payload.lockInMonths)
                put("annualEscalationPct", payload.annualEscalationPct)
                put("lateInterestPct", payload.lateInterestPct)
                put("additionalClauses", payload.additionalClauses)
                put("stampDutyInr", payload.stampDutyInr)
                put("phone", payload.phone)
                put("paymentRef", payload.paymentRef)
                put(
                    "landlord",
                    JSONObject().apply {
                        put("partyType", payload.landlordPartyType)
                        put("fullName", payload.landlordName)
                        put("idType", payload.landlordIdType)
                        put("idNumber", payload.landlordIdNumber)
                        put("currentAddress", payload.landlordAddress)
                        if (payload.coLandlordName.isNotBlank()) put("coLandlordName", payload.coLandlordName)
                    }
                )
                put(
                    "tenant",
                    JSONObject().apply {
                        put("partyType", payload.tenantPartyType)
                        put("fullName", payload.tenantName)
                        put("idType", payload.tenantIdType)
                        put("idNumber", payload.tenantIdNumber)
                        put("currentAddress", payload.tenantAddress)
                        if (payload.coTenantName.isNotBlank()) put("coTenantName", payload.coTenantName)
                    }
                )
                // Flat legacy keys for backward API compatibility
                put("landlordName", payload.landlordName)
                put("tenantName", payload.tenantName)
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(bodyJson.toString())
                writer.flush()
            }

            val code = connection.responseCode
            if (code in 200..299) {
                val respText = connection.inputStream.bufferedReader().use { it.readText() }
                val parsed = runCatching { JSONObject(respText) }.getOrNull()
                RentAgreementSyncResult(
                    syncedWithApi = true,
                    remoteAgreementId = parsed?.optString("agreementId")?.takeIf { it.isNotBlank() }
                        ?: parsed?.optString("id")?.takeIf { it.isNotBlank() },
                    note = parsed?.optString("message")?.takeIf { it.isNotBlank() }
                        ?: "Synced with Rent Agreement API successfully."
                )
            } else {
                RentAgreementSyncResult(
                    syncedWithApi = false,
                    note = "Saved locally (Rent Agreement API returned HTTP $code)."
                )
            }
        } catch (e: Exception) {
            RentAgreementSyncResult(
                syncedWithApi = false,
                note = "Saved locally (API unreachable: ${e.localizedMessage ?: "network error"})."
            )
        } finally {
            connection?.disconnect()
        }
    }
}
