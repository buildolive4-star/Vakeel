package com.example.data

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"
private const val RECAPTCHA_PENDING_PLACEHOLDER = "recaptcha-site-key-pending-publish"

/**
 * Configures Firebase App Check before any Firebase SDK call.
 * Must be called from MainActivity.onCreate() before enableEdgeToEdge() / setContent().
 */
fun configureAppCheck(context: Context, intent: Intent? = null) {
    try {
        val app = if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        } else {
            runCatching { FirebaseApp.getInstance() }.getOrNull()
        } ?: return

        val recaptchaSiteKey = resolveRecaptchaSiteKey(context)
        val hasValidRecaptchaKey = recaptchaSiteKey.isNotBlank() &&
            !recaptchaSiteKey.equals(RECAPTCHA_PENDING_PLACEHOLDER, ignoreCase = true)

        if (BuildConfig.DEBUG) {
            val prefsName = "$DEBUG_STORE_PREFIX${app.persistenceKey}"
            val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            val intentDebugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim().orEmpty()

            if (intentDebugToken.isNotEmpty()) {
                // MUST use commit() instead of apply() so DebugAppCheckProviderFactory sees it immediately.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, intentDebugToken)
                    .commit()
                Firebase.appCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "DebugAppCheckProviderFactory installed from intent token.")
                return
            }

            val existingDebugToken = prefs.getString(DEBUG_SECRET_KEY, null)?.trim().orEmpty()
            if (existingDebugToken.isNotEmpty()) {
                Firebase.appCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "DebugAppCheckProviderFactory installed from persisted token.")
                return
            }

            // Sideloaded debug APK on a user's physical device has no harness debug token.
            // Prefer real reCAPTCHA Enterprise attestation when configured so AI calls do not fail
            // with "Firebase App Check token is invalid." from an unregistered random UUID.
            if (hasValidRecaptchaKey) {
                Firebase.appCheck.installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(recaptchaSiteKey)
                )
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed for standalone debug APK.")
            } else {
                Firebase.appCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.w(TAG, "No debug token or reCAPTCHA key available; installed DebugAppCheckProviderFactory.")
            }
        } else {
            if (hasValidRecaptchaKey) {
                Firebase.appCheck.installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(recaptchaSiteKey)
                )
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed for release build.")
            } else {
                Log.e(TAG, "recaptcha_site_key string resource is missing or placeholder.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private fun resolveRecaptchaSiteKey(context: Context): String {
    val preferredResName = if (context.packageName.endsWith(".admin")) {
        "admin_recaptcha_site_key"
    } else {
        RECAPTCHA_SITE_KEY_RES
    }
    val preferredId = context.resources.getIdentifier(
        preferredResName,
        "string",
        context.packageName
    )
    if (preferredId != 0) {
        val preferred = context.getString(preferredId).trim()
        if (preferred.isNotBlank() && !preferred.equals(RECAPTCHA_PENDING_PLACEHOLDER, ignoreCase = true)) {
            return preferred
        }
    }
    val fallbackId = context.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        context.packageName
    )
    return if (fallbackId != 0) context.getString(fallbackId).trim() else ""
}
