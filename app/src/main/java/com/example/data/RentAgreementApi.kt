package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.net.URI
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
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
    val referenceCode: String
)

@JsonClass(generateAdapter = true)
data class RentAgreementApiResponse(
    val status: String? = null,
    val agreementId: String? = null,
    val pdfUrl: String? = null,
    val message: String? = null
)

interface RentAgreementRetrofitService {
    @POST("rent-agreements")
    suspend fun createRentAgreement(
        @Header("Authorization") authHeader: String?,
        @Body request: RentAgreementApiRequest
    ): Response<RentAgreementApiResponse>
}

data class RentAgreementSyncResult(
    val syncedWithApi: Boolean,
    val remoteAgreementId: String? = null,
    val note: String
)

object RentAgreementApiClient {
    private val moshi: Moshi by lazy {
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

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
    ): RentAgreementSyncResult {
        val defaultUrl = BuildConfig.RENT_AGREEMENT_API_BASE_URL.trim()
            .takeIf { it.isNotEmpty() && !it.startsWith("YOUR_") }
            .orEmpty()
        val baseUrl = adminOverrideUrl.trim().ifEmpty { defaultUrl }
        if (baseUrl.isEmpty()) {
            return RentAgreementSyncResult(
                syncedWithApi = false,
                note = "Saved locally. Connect your Rent Agreement API URL in Admin Settings or AI Studio Secrets to enable live API sync."
            )
        }
        if (!isSafeExternalHttpsUrl(baseUrl)) {
            return RentAgreementSyncResult(
                syncedWithApi = false,
                note = "Saved locally. Rent Agreement API URL must be a valid public HTTPS endpoint."
            )
        }
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val apiKey = BuildConfig.RENT_AGREEMENT_API_KEY.trim()
            .takeIf { it.isNotEmpty() && !it.startsWith("YOUR_") }
            .orEmpty()
        val authHeader = if (apiKey.isNotEmpty()) "Bearer $apiKey" else null

        return try {
            val service = Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(RentAgreementRetrofitService::class.java)

            val response = service.createRentAgreement(authHeader, payload)
            if (response.isSuccessful) {
                val body = response.body()
                RentAgreementSyncResult(
                    syncedWithApi = true,
                    remoteAgreementId = body?.agreementId,
                    note = body?.message ?: "Synced with Rent Agreement API successfully."
                )
            } else {
                RentAgreementSyncResult(
                    syncedWithApi = false,
                    note = "Saved locally (Rent Agreement API returned HTTP ${response.code()})."
                )
            }
        } catch (e: Exception) {
            RentAgreementSyncResult(
                syncedWithApi = false,
                note = "Saved locally (API unreachable: ${e.localizedMessage ?: "network error"})."
            )
        }
    }
}
