package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.SecureRandom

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

    suspend fun requestLiveGoogleSignIn(context: Context): Result<GoogleAuthProfile> = try {
        val webClientId = resolveWebClientId(context)
        require(webClientId.isNotEmpty()) {
            "Google Sign-In client ID (default_web_client_id) is missing."
        }
        val activity = context.findActivity()
            ?: throw IllegalStateException("Google Sign-In requires an active screen context.")

        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
            .setNonce(generateSecureNonce())
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        val response = credentialManager.getCredential(
            request = request,
            context = activity
        )
        val credential = response.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
            val firebaseUser = authResult.user
                ?: throw IllegalStateException("Firebase sign-in returned no user.")

            val email = (firebaseUser.email ?: googleCred.id).trim()
            val name = firebaseUser.displayName?.trim()?.takeIf { it.isNotEmpty() }
                ?: googleCred.displayName?.trim()?.takeIf { it.isNotEmpty() }
                ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }

            Result.success(
                GoogleAuthProfile(
                    uid = firebaseUser.uid,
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
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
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
