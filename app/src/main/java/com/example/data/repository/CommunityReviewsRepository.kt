package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.WebsiteReviewEntity
import com.example.data.model.DomainTrustSummary
import com.example.data.model.FirestoreAppFeedback
import com.example.data.model.FirestoreWebsiteReview
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

class CommunityReviewsRepository(private val context: Context) {

  private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
  private val dao = AppDatabase.getDatabase(context).websiteReviewDao()
  private var snapshotRegistration: ListenerRegistration? = null

  private val firestore: FirebaseFirestore? by lazy {
    try {
      val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
      if (databaseId.isNotBlank()) {
        FirebaseFirestore.getInstance(databaseId)
      } else null
    } catch (e: Exception) {
      Log.w(TAG, "Firestore unavailable in current runtime: ${e.message}")
      null
    }
  }

  private val helpfulPrefs = context.getSharedPreferences("scamshield_helpful_votes", Context.MODE_PRIVATE)
  private val _votedHelpfulIds = MutableStateFlow<Set<String>>(
    helpfulPrefs.getStringSet("voted_ids", emptySet())?.toSet() ?: emptySet()
  )
  val votedHelpfulIds = _votedHelpfulIds.asStateFlow()

  private val _cloudReviews = MutableStateFlow<List<FirestoreWebsiteReview>>(emptyList())
  val cloudReviews = _cloudReviews.asStateFlow()

  private val _isCloudSynced = MutableStateFlow(false)
  val isCloudSynced = _isCloudSynced.asStateFlow()

  private val authListener = FirebaseAuth.AuthStateListener { auth ->
    val user = auth.currentUser
    if (user != null) {
      scope.launch {
        if (!user.isAnonymous) {
          syncPendingLocalReviewsToCloud()
        }
        listenToCloudReviews()
      }
    } else {
      snapshotRegistration?.remove()
      snapshotRegistration = null
      _isCloudSynced.value = false
    }
  }

  private fun safeCurrentUser(): com.google.firebase.auth.FirebaseUser? {
    return try {
      Firebase.auth.currentUser
    } catch (_: Exception) {
      null
    }
  }

  init {
    scope.launch {
      seedInitialReviewsIfNeeded()
      try {
        Firebase.auth.addAuthStateListener(authListener)
      } catch (e: Exception) {
        Log.w(TAG, "Auth state listener registration skipped: ${e.message}")
      }
    }
  }

  private fun isSbi123Review(
    id: String,
    domain: String,
    url: String,
    reviewText: String,
    authorName: String
  ): Boolean {
    return id.contains("sbi123", ignoreCase = true) ||
      domain.contains("sbi123", ignoreCase = true) ||
      url.contains("sbi123", ignoreCase = true) ||
      reviewText.contains("sbi123", ignoreCase = true) ||
      authorName.contains("sbi123", ignoreCase = true)
  }

  val localReviews: Flow<List<FirestoreWebsiteReview>> = dao.getAllReviews().map { entities ->
    entities
      .filterNot { isSbi123Review(it.id, it.domain, it.url, it.reviewText, it.authorName) }
      .map { it.toModel() }
  }

  fun getReviewsForDomain(domain: String): Flow<List<FirestoreWebsiteReview>> {
    val clean = domain.trim().lowercase().removePrefix("www.")
    return dao.getReviewsForDomain(clean).map { list ->
      list.map { it.toModel() }
    }
  }

  suspend fun getDomainTrustSummary(rawDomain: String): DomainTrustSummary = withContext(Dispatchers.IO) {
    val clean = rawDomain.trim().lowercase()
      .removePrefix("https://").removePrefix("http://")
      .substringBefore('/').removePrefix("www.")

    val localList = dao.getReviewsForDomainDirect(clean)
    if (localList.isEmpty()) {
      return@withContext DomainTrustSummary(
        domain = clean,
        totalReviews = 0,
        averageRating = 0f,
        percentSafe = 50,
        consensusVerdict = "UNREVIEWED",
        reviews = emptyList()
      )
    }

    val total = localList.size
    val avg = localList.map { it.rating }.average().toFloat()
    val safeCount = localList.count { it.verdict == "SAFE" }
    val percentSafe = ((safeCount.toFloat() / total.toFloat()) * 100).toInt()
    val consensus = when {
      percentSafe >= 75 -> "VERIFIED_SAFE"
      percentSafe <= 30 -> "SCAM_ALERT"
      else -> "MIXED_REVIEWS"
    }

    DomainTrustSummary(
      domain = clean,
      totalReviews = total,
      averageRating = avg,
      percentSafe = percentSafe,
      consensusVerdict = consensus,
      reviews = localList.map { it.toModel() }
    )
  }

  suspend fun isDomainVettedSafeByCommunity(domain: String): Boolean = withContext(Dispatchers.IO) {
    val summary = getDomainTrustSummary(domain)
    summary.totalReviews >= 1 && summary.percentSafe >= 70 && summary.averageRating >= 3.8f
  }

  suspend fun isDomainFlaggedScamByCommunity(domain: String): Boolean = withContext(Dispatchers.IO) {
    val summary = getDomainTrustSummary(domain)
    summary.totalReviews >= 1 && summary.percentSafe <= 30 && summary.averageRating <= 2.2f
  }

  suspend fun submitReview(
    domain: String,
    url: String,
    rating: Int,
    verdict: String,
    reviewText: String,
    authorName: String
  ): Result<Boolean> = withContext(Dispatchers.IO) {
    try {
      val authUser = safeCurrentUser()
      if (authUser == null || authUser.isAnonymous) {
        return@withContext Result.failure(IllegalStateException("Google Sign-In is required to post a review."))
      }
      val cleanDomain = domain.trim().lowercase()
        .removePrefix("https://").removePrefix("http://")
        .substringBefore('/').removePrefix("www.")
      require(cleanDomain.length in 2..200) { "Domain must be between 2 and 200 characters" }
      val trimmedText = reviewText.trim()
      require(trimmedText.isNotEmpty() && trimmedText.length <= 2000) { "Review text must be 1..2000 characters" }

      val reviewId = UUID.randomUUID().toString()
      val displayName = authorName.ifBlank { authUser.displayName ?: "Verified Google Member" }.take(100)
      val normalizedVerdict = verdict.uppercase().takeIf { it in listOf("SAFE", "SUSPICIOUS", "SCAM", "PHISHING") } ?: "SUSPICIOUS"
      val clampedRating = rating.coerceIn(1, 5)
      val cleanUrl = url.ifBlank { "https://$cleanDomain" }.take(1000)

      val entity = WebsiteReviewEntity(
        id = reviewId,
        domain = cleanDomain,
        url = cleanUrl,
        rating = clampedRating,
        verdict = normalizedVerdict,
        reviewText = trimmedText,
        authorName = displayName,
        userId = authUser.uid,
        helpfulCount = 0,
        timestamp = System.currentTimeMillis()
      )
      dao.insertReview(entity)

      var syncedToFirebase = false
      val db = firestore
      if (db != null) {
        try {
          val payload = hashMapOf(
            "domain" to cleanDomain,
            "url" to cleanUrl,
            "rating" to clampedRating,
            "verdict" to normalizedVerdict,
            "reviewText" to trimmedText,
            "authorName" to displayName,
            "userId" to authUser.uid,
            "helpfulCount" to 0,
            "createdAt" to FieldValue.serverTimestamp()
          )
          db.collection("website_reviews").document(reviewId).set(payload).await()
          syncedToFirebase = true
          Log.i(TAG, "Website review synced to Firebase Firestore: $reviewId")
        } catch (e: CancellationException) {
          throw e
        } catch (cloudEx: Exception) {
          Log.e(TAG, "Firestore write error at website_reviews/$reviewId: ${cloudEx.message}", cloudEx)
        }
      }
      Result.success(syncedToFirebase)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Failed to submit review", e)
      Result.failure(e)
    }
  }

  suspend fun submitAppFeedback(
    rating: Int,
    feedbackText: String,
    authorName: String
  ): Result<Boolean> = withContext(Dispatchers.IO) {
    try {
      val authUser = safeCurrentUser()
      if (authUser == null || authUser.isAnonymous) {
        return@withContext Result.failure(IllegalStateException("Google Sign-In is required to submit app feedback."))
      }
      val feedbackId = UUID.randomUUID().toString()
      val name = authorName.ifBlank { authUser.displayName ?: "ScamShield User" }.take(100)
      val trimmedFeedback = feedbackText.trim()
      require(trimmedFeedback.isNotEmpty() && trimmedFeedback.length <= 2000) { "Feedback must be 1..2000 characters" }

      var syncedToFirebase = false
      val db = firestore
      if (db != null) {
        val payload = hashMapOf(
          "rating" to rating.coerceIn(1, 5),
          "feedbackText" to trimmedFeedback,
          "authorName" to name,
          "userId" to authUser.uid,
          "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("app_feedback").document(feedbackId).set(payload).await()
        syncedToFirebase = true
      }
      Log.i(TAG, "App feedback processed (firebaseSynced=$syncedToFirebase)")
      Result.success(syncedToFirebase)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "App feedback error", e)
      Result.failure(e)
    }
  }

  suspend fun deleteReview(id: String): Result<Unit> = withContext(Dispatchers.IO) {
    try {
      val authUser = safeCurrentUser()
      if (authUser == null || authUser.isAnonymous) {
        return@withContext Result.failure(IllegalStateException("Google Sign-In is required to delete your review."))
      }
      val db = firestore
      if (db != null && !id.startsWith("seed_")) {
        db.collection("website_reviews").document(id).delete().await()
      }
      dao.deleteReviewById(id)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Failed to delete review $id", e)
      Result.failure(e)
    }
  }

  suspend fun markReviewHelpful(id: String): Result<Boolean> = withContext(Dispatchers.IO) {
    if (_votedHelpfulIds.value.contains(id)) {
      return@withContext Result.success(false)
    }
    val updatedVotes = _votedHelpfulIds.value + id
    _votedHelpfulIds.value = updatedVotes
    helpfulPrefs.edit().putStringSet("voted_ids", updatedVotes).apply()

    dao.incrementHelpful(id)
    val authUser = safeCurrentUser()
    val db = firestore
    if (authUser != null && !authUser.isAnonymous && db != null && !id.startsWith("seed_")) {
      try {
        db.collection("website_reviews").document(id)
          .update("helpfulCount", FieldValue.increment(1))
          .await()
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.w(TAG, "Cloud helpful update skipped for $id (${authUser.uid}): ${e.message}")
      }
    }
    Result.success(true)
  }

  suspend fun syncPendingLocalReviewsToCloud() = withContext(Dispatchers.IO) {
    val authUser = safeCurrentUser() ?: return@withContext
    if (authUser.isAnonymous) return@withContext
    val db = firestore ?: return@withContext
    try {
      val pending = dao.getAllReviewsDirect().filter { it.userId == "local_pending" }
      for (item in pending) {
        val updated = item.copy(userId = authUser.uid)
        val payload = hashMapOf(
          "domain" to updated.domain,
          "url" to updated.url,
          "rating" to updated.rating,
          "verdict" to updated.verdict,
          "reviewText" to updated.reviewText,
          "authorName" to updated.authorName,
          "userId" to authUser.uid,
          "helpfulCount" to updated.helpfulCount,
          "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("website_reviews").document(updated.id).set(payload).await()
        dao.insertReview(updated)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "Pending cloud review sync skipped: ${e.message}")
    }
  }

  fun refreshAuthAndSync() {
    val authUser = safeCurrentUser()
    if (authUser != null) {
      scope.launch {
        syncPendingLocalReviewsToCloud()
        listenToCloudReviews()
      }
    }
  }

  private fun listenToCloudReviews() {
    val authUser = safeCurrentUser() ?: return
    val db = firestore ?: return
    snapshotRegistration?.remove()
    snapshotRegistration = db.collection("website_reviews")
      .orderBy("createdAt", Query.Direction.DESCENDING)
      .limit(50)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          if (safeCurrentUser()?.uid == authUser.uid) {
            Log.w(TAG, "Firestore listener error on website_reviews: ${error.code} ${error.message}")
          }
          _isCloudSynced.value = false
          return@addSnapshotListener
        }
        if (snapshot != null) {
          _isCloudSynced.value = true
          val allSynced = snapshot.documents.mapNotNull { doc ->
            try {
              doc.toObject(FirestoreWebsiteReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } catch (_: Exception) { null }
          }
          val removedSbi = allSynced.filter { isSbi123Review(it.id, it.domain, it.url, it.reviewText, it.authorName) }
          if (removedSbi.isNotEmpty() && !authUser.isAnonymous) {
            removedSbi.filter { it.userId == authUser.uid && it.id.isNotBlank() }.forEach { stale ->
              db.collection("website_reviews").document(stale.id).delete()
            }
          }
          val reviews = allSynced.filterNot { isSbi123Review(it.id, it.domain, it.url, it.reviewText, it.authorName) }
          _cloudReviews.value = reviews
          scope.launch {
            dao.deleteSbi123Reviews()
            val entities = reviews.map { r ->
              WebsiteReviewEntity(
                id = r.id.ifBlank { UUID.randomUUID().toString() },
                domain = r.domain,
                url = r.url,
                rating = r.rating,
                verdict = r.verdict,
                reviewText = r.reviewText,
                authorName = r.authorName,
                userId = r.userId,
                helpfulCount = r.helpfulCount,
                timestamp = r.createdAt?.toDate()?.time ?: System.currentTimeMillis()
              )
            }
            if (entities.isNotEmpty()) {
              dao.insertAll(entities)
              dao.deleteRemovedCloudReviews(entities.map { it.id })
            } else {
              dao.deleteAllSyncedCloudReviews()
            }
          }
        }
      }
  }

  private suspend fun seedInitialReviewsIfNeeded() {
    dao.deleteSbi123Reviews()
    if (!helpfulPrefs.getBoolean("real_helpful_counts_v1", false)) {
      if (dao.getCount() > 0) {
        dao.resetSeedHelpfulCounts()
      }
      helpfulPrefs.edit().putBoolean("real_helpful_counts_v1", true).apply()
    }
    if (dao.getCount() > 0) return

    val seeds = listOf(
      WebsiteReviewEntity(
        id = "seed_google",
        domain = "google.com",
        url = "https://google.com",
        rating = 5,
        verdict = "SAFE",
        reviewText = "Official Google Search and services. Zero threat detected, SSL transport cryptographically verified.",
        authorName = "CyberSec Guard #1",
        userId = "system_verified",
        helpfulCount = 0,
        timestamp = System.currentTimeMillis() - 86400000L * 5
      ),
      WebsiteReviewEntity(
        id = "seed_gmail",
        domain = "gmail.com",
        url = "https://gmail.com",
        rating = 5,
        verdict = "SAFE",
        reviewText = "Authentic Google Webmail interface. Fully verified official infrastructure.",
        authorName = "NetDefender Pro",
        userId = "system_verified",
        helpfulCount = 0,
        timestamp = System.currentTimeMillis() - 86400000L * 4
      ),
      WebsiteReviewEntity(
        id = "seed_sbi",
        domain = "sbi.co.in",
        url = "https://sbi.co.in",
        rating = 5,
        verdict = "SAFE",
        reviewText = "Official State Bank of India portal. Legitimate corporate banking website with authorized RBI credentials.",
        authorName = "BankingWatch India",
        userId = "system_verified",
        helpfulCount = 0,
        timestamp = System.currentTimeMillis() - 86400000L * 3
      ),
      WebsiteReviewEntity(
        id = "seed_amazon",
        domain = "amazon.com",
        url = "https://amazon.com",
        rating = 5,
        verdict = "SAFE",
        reviewText = "Official Amazon e-commerce platform. Cryptographic SSL certs match Amazon Technologies Inc.",
        authorName = "ShopGuard",
        userId = "system_verified",
        helpfulCount = 0,
        timestamp = System.currentTimeMillis() - 86400000L * 2
      ),
      WebsiteReviewEntity(
        id = "seed_sbi_trap",
        domain = "sbi-kyc-verify.xyz",
        url = "https://sbi-kyc-verify.xyz/portal",
        rating = 1,
        verdict = "PHISHING",
        reviewText = "🚨 CRITICAL SCAM! Sends fake SMS saying SBI account is suspended and prompts for pan card and netbanking password! Steals OTP!",
        authorName = "Mukul S. (Victim Alert)",
        userId = "system_verified",
        helpfulCount = 0,
        timestamp = System.currentTimeMillis() - 86400000L * 1
      ),
      WebsiteReviewEntity(
        id = "seed_usps_trap",
        domain = "usps-redelivery-fee.top",
        url = "https://usps-redelivery-fee.top/track",
        rating = 1,
        verdict = "SCAM",
        reviewText = "Fake postal delivery smishing site demanding a $1.99 redelivery fee with your credit card. Unregistered disposable host.",
        authorName = "PostalInspector",
        userId = "system_verified",
        helpfulCount = 0,
        timestamp = System.currentTimeMillis() - 3600000L * 12
      )
    )
    dao.insertAll(seeds)
    Log.i(TAG, "Seeded ${seeds.size} community website reputation reviews")
  }

  private fun WebsiteReviewEntity.toModel(): FirestoreWebsiteReview {
    return FirestoreWebsiteReview(
      id = this.id,
      domain = this.domain,
      url = this.url,
      rating = this.rating,
      verdict = this.verdict,
      reviewText = this.reviewText,
      authorName = this.authorName,
      userId = this.userId,
      helpfulCount = this.helpfulCount,
      createdAt = com.google.firebase.Timestamp(java.util.Date(this.timestamp))
    )
  }

  companion object {
    private const val TAG = "CommunityReviewsRepo"
  }
}
