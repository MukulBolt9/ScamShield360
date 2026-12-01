package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class FirestoreWebsiteReview(
  @DocumentId val id: String = "",
  val domain: String = "",
  val url: String = "",
  val rating: Int = 5,
  val verdict: String = "SAFE",
  val reviewText: String = "",
  val authorName: String = "",
  val userId: String = "",
  val helpfulCount: Int = 0,
  val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreAppFeedback(
  @DocumentId val id: String = "",
  val rating: Int = 5,
  val feedbackText: String = "",
  val authorName: String = "",
  val userId: String = "",
  val createdAt: Timestamp? = null
)

data class DomainTrustSummary(
  val domain: String,
  val totalReviews: Int,
  val averageRating: Float,
  val percentSafe: Int,
  val consensusVerdict: String,
  val reviews: List<FirestoreWebsiteReview> = emptyList()
)
