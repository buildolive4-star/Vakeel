package com.example.data

import android.content.Context
import android.content.MutableContextWrapper
import android.util.Base64
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import java.security.SecureRandom

data class GoogleAuthProfile(
    val subId: String,
    val displayName: String,
    val email: String
)

object GoogleSignInHelper {

    fun isLiveGoogleClientConfigured(): Boolean {
        val id = runCatching { BuildConfig.GOOGLE_WEB_CLIENT_ID }.getOrDefault("").trim()
        return id.isNotEmpty() && !id.startsWith("YOUR_", ignoreCase = true)
    }

    private fun generateSecureNonce(byteLength: Int = 32): String {
        val bytes = ByteArray(byteLength)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
    }

    suspend fun requestLiveGoogleSignIn(activityContext: Context): Result<GoogleAuthProfile> = try {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        require(isLiveGoogleClientConfigured()) {
            "GOOGLE_WEB_CLIENT_ID is not configured."
        }
        val credentialManager = CredentialManager.create(activityContext)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
            .setNonce(generateSecureNonce())
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        val wrappedContext = MutableContextWrapper(activityContext)
        val response = credentialManager.getCredential(
            request = request,
            context = wrappedContext
        )
        val credential = response.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val email = googleCred.id.trim()
            val name = googleCred.displayName?.trim()?.takeIf { it.isNotEmpty() }
                ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
            Result.success(
                GoogleAuthProfile(
                    subId = googleCred.id,
                    displayName = name,
                    email = email
                )
            )
        } else {
            Result.failure(IllegalStateException("Unexpected credential type returned."))
        }
    } catch (e: GetCredentialCancellationException) {
        Result.failure(IllegalStateException("Google Sign-In cancelled.", e))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun clearCredentialStateSafely(context: Context) {
        runCatching {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        }
    }
}
