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

  @Query("SELECT COUNT(*) FROM website_reviews")
  suspend fun getCount(): Int
}
