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
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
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

  private fun getWebClientId(context: Context): String? {
    return try {
      val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
      if (resId != 0) context.getString(resId) else null
    } catch (_: Exception) {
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
    val alreadySignedIn = try {
      Firebase.auth.currentUser != null
    } catch (e: Exception) {
      // Firebase not initialized (e.g. google-services.json missing) - run in offline mode
      Log.w(TAG, "Firebase unavailable, skipping auto sign-in: ${e.message}")
      return
    }
    if (alreadySignedIn) {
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
          Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
          Log.i(TAG, "Silent auto-sign-in succeeded for ${Firebase.auth.currentUser?.email}")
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
    val clientId = getWebClientId(context)
    if (clientId == null) {
      onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
      return
    }
    val activity = context.findActivity() ?: run {
      onAuthError("Activity context required for sign-in")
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
          Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
          Log.i(TAG, "Google Sign-In completed for ${Firebase.auth.currentUser?.email}")
          onAuthSuccess()
        } else {
          onAuthError("Unexpected credential format received")
        }
      } catch (e: GetCredentialCancellationException) {
        Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
        onAuthCancelled()
      } catch (e: CancellationException) {
        Log.w(TAG, "Google Sign-In coroutine cancelled: ${e.message}")
        onAuthCancelled()
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Google Sign-In failed", e)
        onAuthError(e.localizedMessage ?: "Sign-in failed")
      } finally {
        isAuthFlowInProgress = false
      }
    }
  }

  fun isGoogleMember(user: com.google.firebase.auth.FirebaseUser?): Boolean {
    return user != null && !user.isAnonymous
  }

  suspend fun ensureAnonymousSession(): com.google.firebase.auth.FirebaseUser? {
    return try {
      val current = Firebase.auth.currentUser
      if (current != null) return current
      val result = Firebase.auth.signInAnonymously().await()
      Log.i(TAG, "Anonymous guest session started for read/like access: ${result.user?.uid}")
      result.user
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "Anonymous sign-in unavailable: ${e.message}")
      null
    }
  }

  fun ensureAnonymousSessionAsync(
    scope: CoroutineScope,
    onSessionReady: () -> Unit = {}
  ) {
    scope.launch {
      val user = ensureAnonymousSession()
      if (user != null) {
        onSessionReady()
      }
    }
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
          } catch (e: Exception) {
            Log.w(TAG, "Sign-out skipped, Firebase unavailable: ${e.message}")
          }
          onSignOutComplete()
        }
      }
    }
  }
}
    }
  }
}
