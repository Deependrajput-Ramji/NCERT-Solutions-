package com.example.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

private const val TAG = "AppCheckInit"

// AI Studio runtime contract keys for Debug builds in Google AI Studio Preview.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"

/**
 * Debug-only App Check provider installation.
 *
 * Uses DebugAppCheckProviderFactory exclusively. When launched in Google AI Studio Preview
 * with FIREBASE_APPCHECK_DEBUG_TOKEN in the launch intent, persists it synchronously with
 * commit() before installing the factory so Preview attestation succeeds without races.
 */
internal fun installVariantAppCheckProvider(
    appContext: Context,
    firebaseApp: FirebaseApp,
    intent: Intent?,
    alreadyInstalled: Boolean
): Boolean {
    val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()
    var tokenUpdated = false

    if (!debugToken.isNullOrEmpty()) {
        val persistenceKey = firebaseApp.persistenceKey
        val prefs = appContext.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )
        // Synchronous commit() ensures DebugAppCheckProviderFactory reads the token immediately.
        val committed = prefs.edit()
            .putString(DEBUG_SECRET_KEY, debugToken)
            .commit()
        if (committed) {
            tokenUpdated = true
            Log.d(TAG, "App Check debug secret configured from launch intent.")
        } else {
            Log.e(TAG, "Failed to persist App Check debug secret from launch intent.")
        }
    } else {
        Log.d(TAG, "No debug token extra in launch intent; using DebugAppCheckProviderFactory default flow.")
    }

    if (!alreadyInstalled || tokenUpdated) {
        val appCheck = FirebaseAppCheck.getInstance(firebaseApp)
        appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance(),
            /* isTokenAutoRefreshEnabled = */ true
        )
        Log.d(TAG, "DebugAppCheckProviderFactory installed with auto-refresh.")

        if (tokenUpdated) {
            appCheck.getAppCheckToken(true)
                .addOnSuccessListener {
                    Log.d(TAG, "App Check debug token refreshed.")
                }
                .addOnFailureListener { err ->
                    Log.e(TAG, "App Check debug token refresh failed: ${err.message}", err)
                }
        }
    }
    return true
}
