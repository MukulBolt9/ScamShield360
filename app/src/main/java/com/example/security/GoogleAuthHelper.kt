package com.example.security

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "GoogleAuth"

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

object GoogleAuthHelper {

  @Volatile
  var isAuthFlowInProgress: Boolean = false
    private set

  private fun safeAuth(context: Context): com.google.firebase.auth.FirebaseAuth? {
    return try {
      if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) Firebase.auth else null
    } catch (e: Exception) {
      Log.w(TAG, "FirebaseAuth unavailable: ${e.message}")
      null
    }
  }

  private fun getWebClientId(context: Context): String? {
    return try {
      context.getString(R.string.default_web_client_id).takeIf { it.isNotBlank() }
    } catch (e: Exception) {
      Log.w(TAG, "default_web_client_id not configured: ${e.message}")
      null
    }
  }

  fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit = {},
    onUnauthenticated: () -> Unit = {}
  ) {
    val auth = safeAuth(context)
    if (auth == null) {
      onUnauthenticated()
      return
    }
    if (auth.currentUser != null && !auth.currentUser!!.isAnonymous) {
      onAuthSuccess()
      return
    }
    val clientId = getWebClientId(context)
    if (clientId == null) {
      onUnauthenticated()
      return
    }
    val activity = context.findActivity()
    val effectiveScope = (activity as? LifecycleOwner)?.lifecycleScope ?: scope
    val googleIdOption = GetGoogleIdOption.Builder()
      .setFilterByAuthorizedAccounts(true)
      .setServerClientId(clientId)
      .setAutoSelectEnabled(true)
      .build()
    val request = GetCredentialRequest.Builder()
      .addCredentialOption(googleIdOption)
      .build()
    effectiveScope.launch {
      try {
        val cred = credentialManager.getCredential(activity ?: context, request).credential
        if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
          val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
          auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
          Log.i(TAG, "Silent auto-sign-in succeeded for ${auth.currentUser?.email}")
          onAuthSuccess()
        } else {
          onUnauthenticated()
        }
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        onUnauthenticated()
      }
    }
  }

  fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {}
  ) {
    val auth = safeAuth(context)
    if (auth == null) {
      onAuthError("Firebase authentication is not initialized for this build.")
      return
    }
    val clientId = getWebClientId(context)
    if (clientId == null) {
      onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
      return
    }
    val activity = context.findActivity() ?: run {
      onAuthError("Activity context required for Google Sign-In.")
      return
    }
    val effectiveScope = (activity as? LifecycleOwner)?.lifecycleScope ?: scope
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    isAuthFlowInProgress = true
    effectiveScope.launch {
      try {
        val cred = credentialManager.getCredential(activity, request).credential
        if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
          val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
          auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
          Log.i(TAG, "Google Sign-In completed for ${auth.currentUser?.email}")
          onAuthSuccess()
        } else {
          onAuthError("Unexpected credential format received from Google Play services.")
        }
      } catch (e: GetCredentialCancellationException) {
        Log.w(TAG, "Google Sign-In cancelled or dismissed (check SHA-1 & OAuth config if automatic): ${e.message}", e)
        onAuthCancelled()
      } catch (e: NoCredentialException) {
        Log.w(TAG, "No Google credential available on device: ${e.message}", e)
        onAuthError("No Google account found on this device. Add a Google account in Android Settings to sign in.")
      } catch (e: GetCredentialCustomException) {
        Log.e(TAG, "Google Sign-In custom credential error", e)
        onAuthError(e.errorMessage?.toString() ?: e.localizedMessage ?: "Google Sign-In failed.")
      } catch (e: CancellationException) {
        Log.w(TAG, "Google Sign-In coroutine cancelled: ${e.message}")
        onAuthCancelled()
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Google Sign-In failed", e)
        onAuthError(e.localizedMessage ?: "Google Sign-In failed. Please try again.")
      } finally {
        isAuthFlowInProgress = false
      }
    }
  }

  fun isGoogleMember(user: FirebaseUser?): Boolean {
    return user != null && !user.isAnonymous
  }

  fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    context: Context? = null,
    onSignOutComplete: () -> Unit = {}
  ) {
    val effectiveScope = (context?.findActivity() as? LifecycleOwner)?.lifecycleScope ?: scope
    effectiveScope.launch {
      withContext(NonCancellable) {
        try {
          credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
          Log.w(TAG, "Failed to clear credential state: ${e.message}")
        } finally {
          try {
            Firebase.auth.signOut()
          } catch (_: Exception) {
          }
          onSignOutComplete()
        }
      }
    }
  }
}
