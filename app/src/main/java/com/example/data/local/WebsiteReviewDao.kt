package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WebsiteReviewDao {
  @Query("SELECT * FROM website_reviews ORDER BY timestamp DESC")
  fun getAllReviews(): Flow<List<WebsiteReviewEntity>>

  @Query("SELECT * FROM website_reviews WHERE LOWER(domain) = LOWER(:domain) ORDER BY helpfulCount DESC, timestamp DESC")
  fun getReviewsForDomain(domain: String): Flow<List<WebsiteReviewEntity>>

  @Query("SELECT * FROM website_reviews ORDER BY timestamp DESC")
  suspend fun getAllReviewsDirect(): List<WebsiteReviewEntity>

  @Query("SELECT * FROM website_reviews WHERE LOWER(domain) = LOWER(:domain)")
  suspend fun getReviewsForDomainDirect(domain: String): List<WebsiteReviewEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReview(review: WebsiteReviewEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(reviews: List<WebsiteReviewEntity>)

  @Query("UPDATE website_reviews SET helpfulCount = helpfulCount + 1 WHERE id = :id")
  suspend fun incrementHelpful(id: String)

  @Query("UPDATE website_reviews SET helpfulCount = 0 WHERE id LIKE 'seed_%'")
  suspend fun resetSeedHelpfulCounts()

  @Query("DELETE FROM website_reviews WHERE id = :id")
  suspend fun deleteReviewById(id: String)

  @Query("DELETE FROM website_reviews WHERE id NOT LIKE 'seed_%' AND userId != 'local_pending' AND id NOT IN (:activeIds)")
  suspend fun deleteRemovedCloudReviews(activeIds: List<String>)

  @Query("DELETE FROM website_reviews WHERE LOWER(id) LIKE '%sbi123%' OR LOWER(domain) LIKE '%sbi123%' OR LOWER(url) LIKE '%sbi123%' OR LOWER(reviewText) LIKE '%sbi123%' OR LOWER(authorName) LIKE '%sbi123%'")
  suspend fun deleteSbi123Reviews()

  @Query("DELETE FROM website_reviews WHERE id NOT LIKE 'seed_%' AND userId != 'local_pending'")
  suspend fun deleteAllSyncedCloudReviews()

  @Query("SELECT COUNT(*) FROM website_reviews")
  suspend fun getCount(): Int
}
