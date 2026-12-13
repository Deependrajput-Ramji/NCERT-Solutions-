package com.example.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Release-only App Check provider installation.
 *
 * Uses RecaptchaAppCheckProviderFactory exclusively with automatic token refresh enabled
 * and contains zero debug App Check dependencies or token logic.
 */
internal fun installVariantAppCheckProvider(
    appContext: Context,
    firebaseApp: FirebaseApp,
    @Suppress("UNUSED_PARAMETER") intent: Intent?,
    alreadyInstalled: Boolean
): Boolean {
    if (alreadyInstalled) {
        return true
    }
    val resId = appContext.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        appContext.packageName
    )
    if (resId == 0) {
        Log.e(TAG, "recaptcha_site_key string resource not found in package.")
        return false
    }
    val siteKey = appContext.getString(resId).trim()
    if (siteKey.isBlank()) {
        Log.e(TAG, "recaptcha_site_key resource string is blank.")
        return false
    }

    FirebaseAppCheck.getInstance(firebaseApp).installAppCheckProviderFactory(
        RecaptchaAppCheckProviderFactory.getInstance(siteKey),
        /* isTokenAutoRefreshEnabled = */ true
    )
    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed with auto-refresh.")
    return true
}
