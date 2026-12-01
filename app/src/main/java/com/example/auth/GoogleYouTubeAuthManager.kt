package com.example.auth

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.MutableContextWrapper
import android.util.Base64
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed class GoogleYouTubeConnectOutcome {
    data class Connected(
        val email: String,
        val displayName: String,
        val photoUrl: String,
        val accessToken: String
    ) : GoogleYouTubeConnectOutcome()

    data class NeedsConsentResolution(
        val pendingIntent: PendingIntent,
        val email: String,
        val displayName: String,
        val photoUrl: String
    ) : GoogleYouTubeConnectOutcome()

    data object Cancelled : GoogleYouTubeConnectOutcome()

    data class Error(
        val message: String,
        val isOAuthConfigError: Boolean = false
    ) : GoogleYouTubeConnectOutcome()
}

class GoogleYouTubeAuthManager(private val appContext: Context) {
    companion object {
        private const val TAG = "GoogleYouTubeAuth"
        const val YOUTUBE_SCOPE = "https://www.googleapis.com/auth/youtube"
        private val REQUIRED_SCOPES = listOf(
            Scope(YOUTUBE_SCOPE),
            Scope("email"),
            Scope("profile")
        )
    }

    private val credentialManager = CredentialManager.create(appContext)

    fun readOAuthClientId(): String =
        try {
            appContext.getString(R.string.google_oauth_client_id).trim()
        } catch (_: Exception) {
            ""
        }

    fun readCloudApiKey(): String =
        try {
            appContext.getString(R.string.google_cloud_api_key).trim()
        } catch (_: Exception) {
            ""
        }

    fun readCloudProjectId(): String =
        try {
            appContext.getString(R.string.google_cloud_project_id).trim()
        } catch (_: Exception) {
            ""
        }

    suspend fun signInAndAuthorizeYouTube(activity: Activity): GoogleYouTubeConnectOutcome {
        val clientId = readOAuthClientId()
        if (clientId.isBlank()) {
            return GoogleYouTubeConnectOutcome.Error(
                "Google OAuth Client ID is missing. Ensure OAuth setup completed.",
                isOAuthConfigError = true
            )
        }

        // Step 1: Sign in with Google via Jetpack Credential Manager (one option per request)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId)
            .setNonce(generateSecureNonce())
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        var email = ""
        var displayName = ""
        var photoUrl = ""

        try {
            val mutableContext = MutableContextWrapper(activity)
            val result = credentialManager.getCredential(
                context = mutableContext,
                request = request
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdCred = GoogleIdTokenCredential.createFrom(credential.data)
                email = googleIdCred.id
                displayName = googleIdCred.displayName.orEmpty()
                photoUrl = googleIdCred.profilePictureUri?.toString().orEmpty()
            } else {
                return GoogleYouTubeConnectOutcome.Error("Unexpected Google credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            return GoogleYouTubeConnectOutcome.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential returned via CredentialManager; falling back to AuthorizationClient", e)
            // Proceed to AuthorizationClient which can also prompt account selection + YouTube consent
        } catch (e: GetCredentialException) {
            Log.e(TAG, "CredentialManager sign-in failed", e)
            val msg = e.localizedMessage.orEmpty()
            if (msg.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                msg.contains("caller", ignoreCase = true) ||
                msg.contains("10", ignoreCase = true)
            ) {
                return GoogleYouTubeConnectOutcome.Error(
                    "Android OAuth client for ${appContext.packageName} is not registered yet in Google Cloud project ${readCloudProjectId()}.",
                    isOAuthConfigError = true
                )
            }
            return GoogleYouTubeConnectOutcome.Error(msg.ifBlank { "Google Sign-In failed." })
        }

        // Step 2: Automatically request YouTube Music / YouTube Data API OAuth scope
        return authorizeYouTubeScopes(
            activity = activity,
            email = email,
            displayName = displayName,
            photoUrl = photoUrl
        )
    }

    suspend fun authorizeYouTubeScopes(
        activity: Activity,
        email: String = "",
        displayName: String = "",
        photoUrl: String = ""
    ): GoogleYouTubeConnectOutcome {
        return try {
            val authRequest = AuthorizationRequest.builder()
                .setRequestedScopes(REQUIRED_SCOPES)
                .build()
            val result = authorizeAwait(activity, authRequest)
            if (result.hasResolution()) {
                val pending = result.pendingIntent
                    ?: return GoogleYouTubeConnectOutcome.Error("Authorization UI unavailable.")
                GoogleYouTubeConnectOutcome.NeedsConsentResolution(
                    pendingIntent = pending,
                    email = email,
                    displayName = displayName,
                    photoUrl = photoUrl
                )
            } else {
                val token = result.accessToken.orEmpty()
                if (token.isBlank()) {
                    GoogleYouTubeConnectOutcome.Error("No YouTube OAuth access token received.")
                } else {
                    GoogleYouTubeConnectOutcome.Connected(
                        email = email,
                        displayName = displayName,
                        photoUrl = photoUrl,
                        accessToken = token
                    )
                }
            }
        } catch (e: ApiException) {
            Log.e(TAG, "AuthorizationClient ApiException status=${e.statusCode}", e)
            val isConfig = e.statusCode == CommonStatusCodes.DEVELOPER_ERROR ||
                e.statusCode == 10 ||
                e.message?.contains("unknown calling package", ignoreCase = true) == true
            val msg = if (isConfig) {
                "Add Android OAuth Client (${appContext.packageName}) with debug SHA-1 in Cloud Console project ${readCloudProjectId()} to enable one-tap OAuth."
            } else {
                e.localizedMessage ?: "YouTube authorization failed (${e.statusCode})."
            }
            GoogleYouTubeConnectOutcome.Error(msg, isOAuthConfigError = isConfig)
        } catch (e: Exception) {
            Log.e(TAG, "Authorization failed", e)
            GoogleYouTubeConnectOutcome.Error(e.localizedMessage ?: "YouTube authorization failed.")
        }
    }

    fun parseAuthorizationIntentResult(
        context: Context,
        intent: Intent?,
        pendingEmail: String,
        pendingDisplayName: String,
        pendingPhotoUrl: String
    ): GoogleYouTubeConnectOutcome {
        if (intent == null) return GoogleYouTubeConnectOutcome.Cancelled
        return try {
            val authResult = Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(intent)
            val token = authResult.accessToken.orEmpty()
            if (token.isBlank()) {
                GoogleYouTubeConnectOutcome.Cancelled
            } else {
                GoogleYouTubeConnectOutcome.Connected(
                    email = pendingEmail,
                    displayName = pendingDisplayName,
                    photoUrl = pendingPhotoUrl,
                    accessToken = token
                )
            }
        } catch (e: ApiException) {
            if (e.statusCode == CommonStatusCodes.CANCELED) {
                GoogleYouTubeConnectOutcome.Cancelled
            } else {
                GoogleYouTubeConnectOutcome.Error(e.localizedMessage ?: "YouTube permission was not granted.")
            }
        } catch (e: Exception) {
            GoogleYouTubeConnectOutcome.Error(e.localizedMessage ?: "Failed to read authorization response.")
        }
    }

    suspend fun attemptSilentYouTubeToken(): String? {
        return try {
            val authRequest = AuthorizationRequest.builder()
                .setRequestedScopes(REQUIRED_SCOPES)
                .build()
            val result = authorizeAwait(appContext, authRequest)
            if (!result.hasResolution()) result.accessToken else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun attemptSilentSignInProfile(): GoogleIdTokenCredential? {
        val clientId = readOAuthClientId()
        if (clientId.isBlank()) return null
        return try {
            val option = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val cred = credentialManager.getCredential(appContext, request).credential
            if (cred is CustomCredential &&
                cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                GoogleIdTokenCredential.createFrom(cred.data)
            } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear CredentialManager state: ${e.message}")
            }
        }
    }

    private suspend fun authorizeAwait(
        context: Context,
        request: AuthorizationRequest
    ): AuthorizationResult = suspendCancellableCoroutine { cont ->
        val client = if (context is Activity) {
            Identity.getAuthorizationClient(context)
        } else {
            Identity.getAuthorizationClient(context.applicationContext)
        }
        client.authorize(request)
            .addOnSuccessListener { res ->
                if (cont.isActive) cont.resume(res)
            }
            .addOnFailureListener { err ->
                if (cont.isActive) cont.resumeWithException(err)
            }
    }

    private fun generateSecureNonce(byteLength: Int = 32): String {
        val bytes = ByteArray(byteLength)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
    }
}
