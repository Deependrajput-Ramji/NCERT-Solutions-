package com.example.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

private const val TAG = "AppCheckInit"
private const val TOKEN_FETCH_TIMEOUT_MS = 12_000L

private val appCheckInitLock = Any()

@Volatile
private var isAppCheckProviderInstalled = false

/**
 * Configures Firebase App Check before any UI, ViewModel, or Firebase service call.
 *
 * Delegates provider installation to build-variant source sets so:
 * - DEBUG builds (src/debug) exclusively bundle and install DebugAppCheckProviderFactory.
 * - RELEASE builds (src/release) exclusively bundle and install RecaptchaAppCheckProviderFactory
 *   with zero debug App Check SDK code included.
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    synchronized(appCheckInitLock) {
        try {
            val appContext = context.applicationContext
            val firebaseApp = if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            } else {
                FirebaseApp.getInstance()
            }

            if (firebaseApp == null) {
                Log.e(TAG, "FirebaseApp initialization returned null; verify google-services.json.")
                return
            }

            if (installVariantAppCheckProvider(appContext, firebaseApp, intent, isAppCheckProviderInstalled)) {
                isAppCheckProviderInstalled = true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Firebase App Check", e)
        }
    }
}

/**
 * Validates or force-refreshes a Firebase App Check token via the public FirebaseAppCheck API
 * before sending a request to Firebase AI Logic.
 */
suspend fun ensureValidAppCheckToken(forceRefresh: Boolean = false): Result<Unit> {
    if (!isAppCheckProviderInstalled) {
        val err = IllegalStateException("Firebase App Check provider is not initialized.")
        Log.e(TAG, err.message.orEmpty())
        return Result.failure(err)
    }
    return try {
        val tokenResult = withTimeout(TOKEN_FETCH_TIMEOUT_MS) {
            FirebaseAppCheck.getInstance()
                .getAppCheckToken(forceRefresh)
                .await()
        }
        if (tokenResult.token.isBlank()) {
            val emptyErr = IllegalStateException("Firebase App Check returned an empty token.")
            Log.e(TAG, "Rejected blank App Check token (forceRefresh=$forceRefresh).")
            Result.failure(emptyErr)
        } else {
            val ttlSec = ((tokenResult.expireTimeMillis - System.currentTimeMillis()) / 1000L)
                .coerceAtLeast(0L)
            Log.d(TAG, "App Check token validated (forceRefresh=$forceRefresh, ttl=${ttlSec}s).")
            Result.success(Unit)
        }
    } catch (e: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        Log.e(TAG, "App Check token fetch timed out after ${TOKEN_FETCH_TIMEOUT_MS}ms (forceRefresh=$forceRefresh)", e)
        Result.failure(e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "App Check token fetch failed (forceRefresh=$forceRefresh): ${e.message}", e)
        Result.failure(e)
    }
}

/**
 * Detects whether an exception (or any nested cause) stems from an invalid/unverified
 * Firebase App Check token or attestation rejection.
 */
fun isAppCheckTokenError(throwable: Throwable): Boolean {
    return generateSequence(throwable) { it.cause }.any { err ->
        val msg = err.message.orEmpty().lowercase()
        "app check" in msg ||
            "appcheck" in msg ||
            "x-firebase-appcheck" in msg ||
            "token is invalid" in msg ||
            "attestation" in msg ||
            ("403" in msg && ("token" in msg || "unauthenticated" in msg || "attest" in msg))
    }
}

/**
 * Formats a safe, actionable diagnostic error message when App Check token verification fails.
 */
fun formatAppCheckUserMessage(throwable: Throwable): String {
    val buildMode = if (BuildConfig.DEBUG) "DEBUG" else "RELEASE"
    val provider = if (BuildConfig.DEBUG) "DebugAppCheck" else "RecaptchaAppCheck"
    val detail = throwable.localizedMessage?.takeIf { it.isNotBlank() }
        ?: "Firebase App Check token is invalid."
    return if (BuildConfig.DEBUG) {
        "App Check [$buildMode / $provider] failed: $detail. Register this device's Debug App Check secret in Firebase Console -> App Check -> Apps -> com.aistudio.ncertadvanced.rmjkxp -> Manage debug tokens."
    } else {
        "App Check [$buildMode / $provider] failed: $detail. Verify reCAPTCHA Enterprise is active for com.aistudio.ncertadvanced.rmjkxp in Firebase Console -> App Check -> Apps."
    }
}
