package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "website_reviews",
  indices = [Index(value = ["domain"])]
)
data class WebsiteReviewEntity(
  @PrimaryKey
  val id: String,
  val domain: String,
  val url: String = "",
  val rating: Int,
  val verdict: String,
  val reviewText: String,
  val authorName: String,
  val userId: String,
  val helpfulCount: Int = 0,
  val timestamp: Long = System.currentTimeMillis()
)
