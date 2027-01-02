package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.SecureRandom

private const val TAG = "GoogleSignInHelper"

data class GoogleAuthProfile(
    val uid: String,
    val subId: String,
    val displayName: String,
    val email: String
)

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

object GoogleSignInHelper {

    fun resolveWebClientId(context: Context): String {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId == 0) return ""
        return runCatching { context.getString(resId).trim() }.getOrDefault("")
    }

    fun isLiveGoogleClientConfigured(context: Context): Boolean {
        val id = resolveWebClientId(context)
        return id.isNotEmpty() && !id.startsWith("YOUR_", ignoreCase = true)
    }

    private fun generateSecureNonce(byteLength: Int = 32): String {
        val bytes = ByteArray(byteLength)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
    }

    private suspend fun requestCredentialWithFallback(
        credentialManager: CredentialManager,
        activity: Activity,
        webClientId: String
    ): GetCredentialResponse {
        val primaryOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
            .setNonce(generateSecureNonce())
            .build()
        val primaryRequest = GetCredentialRequest.Builder()
            .addCredentialOption(primaryOption)
            .build()

        return try {
            credentialManager.getCredential(request = primaryRequest, context = activity)
        } catch (e: GetCredentialCancellationException) {
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (primaryErr: GetCredentialException) {
            Log.w(TAG, "Primary GetSignInWithGoogleOption failed (${primaryErr.type}): ${primaryErr.message}. Trying GetGoogleIdOption fallback.")
            // Fallback for OEM devices (Oppo/Realme/Vivo/Xiaomi) where the button dialog fails
            val fallbackOption = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .setNonce(generateSecureNonce())
                .build()
            val fallbackRequest = GetCredentialRequest.Builder()
                .addCredentialOption(fallbackOption)
                .build()
            credentialManager.getCredential(request = fallbackRequest, context = activity)
        }
    }

    private fun formatFriendlyError(err: Throwable): String {
        val msg = err.message.orEmpty()
        return when {
            err is GetCredentialCancellationException -> "Google Sign-In cancelled."
            err is NoCredentialException ->
                "No Google account found on this device. Add a Gmail account in phone Settings or enter your email below."
            err is GetCredentialUnsupportedException ->
                "Google Play Services is unavailable or outdated on this device."
            err is FirebaseNetworkException || msg.contains("network", ignoreCase = true) ->
                "Network error contacting Google. Check your internet and try again."
            err is FirebaseAuthException && err.errorCode.equals("ERROR_OPERATION_NOT_ALLOWED", ignoreCase = true) ->
                "Google Sign-In is disabled in Firebase Console. Enable Google under Authentication > Sign-in method."
            msg.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                msg.contains("28444") ||
                msg.contains("10:") ||
                msg.contains("12500") ||
                msg.contains("SHA", ignoreCase = true) ->
                "Google Sign-In fingerprint (SHA-1) mismatch for this APK build. Use the matching debug APK or add this APK's SHA-1 in Firebase Console."
            msg.contains("No credentials available", ignoreCase = true) ->
                "No Google account available on this device. Add a Gmail account in Settings or enter your email below."
            msg.contains("reauth failed", ignoreCase = true) || msg.contains("canceled", ignoreCase = true) ->
                "Google Sign-In was interrupted. Please try again."
            err is GetCredentialException ->
                "Google Sign-In unavailable (${err.message?.take(120) ?: err.type})."
            else -> err.message?.take(140)?.takeIf { it.isNotBlank() }
                ?: "Google Sign-In failed (${err.javaClass.simpleName})."
        }
    }

    suspend fun requestLiveGoogleSignIn(context: Context): Result<GoogleAuthProfile> = try {
        val webClientId = resolveWebClientId(context)
        require(webClientId.isNotEmpty()) {
            "Google Sign-In client ID (default_web_client_id) is missing from google-services.json."
        }
        val activity = context.findActivity()
            ?: throw IllegalStateException("Google Sign-In requires an active screen context.")

        val credentialManager = CredentialManager.create(activity)
        val response = requestCredentialWithFallback(credentialManager, activity, webClientId)
        val credential = response.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
            val firebaseUser = authResult.user
                ?: throw IllegalStateException("Firebase sign-in returned no user.")

            val providerEmail = firebaseUser.providerData
                .firstOrNull { !it.email.isNullOrBlank() }
                ?.email
            val email = listOfNotNull(
                firebaseUser.email?.trim()?.takeIf { it.contains("@") },
                providerEmail?.trim()?.takeIf { it.contains("@") },
                googleCred.id.trim().takeIf { it.contains("@") }
            ).firstOrNull()
                ?: throw IllegalStateException("Google returned no email address for this account.")

            val providerName = firebaseUser.providerData
                .firstOrNull { !it.displayName.isNullOrBlank() }
                ?.displayName
            val name = listOfNotNull(
                firebaseUser.displayName?.trim()?.takeIf { it.isNotEmpty() },
                googleCred.displayName?.trim()?.takeIf { it.isNotEmpty() },
                providerName?.trim()?.takeIf { it.isNotEmpty() }
            ).firstOrNull()
                ?: email.substringBefore("@")
                    .replace(".", " ")
                    .replace("_", " ")
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                    .ifBlank { "VakeelDesk User" }

            Result.success(
                GoogleAuthProfile(
                    uid = firebaseUser.uid,
                    subId = googleCred.id,
                    displayName = name,
                    email = email.lowercase()
                )
            )
        } else {
            Result.failure(IllegalStateException("Unexpected credential type returned by Google."))
        }
    } catch (e: GetCredentialCancellationException) {
        Log.i(TAG, "User cancelled Google Sign-In")
        Result.failure(e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Live Google Sign-In failed: ${e.javaClass.simpleName}: ${e.message}", e)
        Result.failure(IllegalStateException(formatFriendlyError(e), e))
    }

    suspend fun clearCredentialStateSafely(context: Context) {
        runCatching { Firebase.auth.signOut() }
        withContext(NonCancellable) {
            runCatching {
                val credentialManager = CredentialManager.create(context.applicationContext)
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }
}
