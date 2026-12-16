package com.example.data

import android.content.Context
import android.content.Intent
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

/**
 * Configures Firebase App Check before any Firebase SDK call.
 * Must be called from MainActivity.onCreate() before enableEdgeToEdge() / setContent().
 */
fun configureAppCheck(context: Context, intent: Intent? = null) {
    val app = FirebaseApp.initializeApp(context)
        ?: runCatching { FirebaseApp.getInstance() }.getOrNull()
        ?: return
    if (BuildConfig.DEBUG) {
        val debugToken = intent?.getStringExtra("FIREBASE_APPCHECK_DEBUG_TOKEN")
        if (!debugToken.isNullOrBlank()) {
            val prefsName = "com.google.firebase.appcheck.debug.store.${app.persistenceKey}"
            context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
                .edit()
                .putString("com.google.firebase.appcheck.debug.DEBUG_SECRET", debugToken)
                .commit() // MUST be commit() — apply() races with DebugAppCheckProviderFactory
        }
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
    } else {
        val resId = context.resources.getIdentifier(
            "recaptcha_site_key",
            "string",
            context.packageName
        )
        val siteKey = if (resId != 0) context.getString(resId) else ""
        if (siteKey.isNotBlank()) {
            Firebase.appCheck.installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey)
            )
        }
    }
}
