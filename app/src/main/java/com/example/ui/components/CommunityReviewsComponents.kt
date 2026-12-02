package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DomainTrustSummary
import com.example.data.model.FirestoreWebsiteReview
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusSuspicious
import com.example.ui.theme.adaptiveCyan
import com.example.ui.theme.adaptiveDangerColor
import com.example.ui.theme.adaptiveSafeColor
import com.example.ui.theme.adaptiveStarColor
import com.example.ui.theme.adaptiveWarnColor
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbUpOffAlt
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.security.GoogleAuthHelper
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReviewCard(
  review: FirestoreWebsiteReview,
  onHelpfulClick: () -> Unit,
  modifier: Modifier = Modifier,
  canDelete: Boolean = false,
  hasVotedHelpful: Boolean = false,
  onDeleteClick: () -> Unit = {}
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  var showDeleteConfirm by remember { mutableStateOf(false) }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = {
        Text("Delete Review?", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold)
      },
      text = {
        Text(
          text = "This will permanently remove your review for ${review.domain} from Firebase and your device.",
          fontFamily = SpaceGrotesk,
          fontSize = 13.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDeleteClick()
          },
          colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
          modifier = Modifier.testTag("confirm_delete_review_btn")
        ) {
          Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text("Cancel")
        }
      }
    )
  }

  val verdictColor = when (review.verdict.uppercase()) {
    "SAFE" -> adaptiveSafeColor(isDark)
    "SUSPICIOUS" -> adaptiveWarnColor(isDark)
    else -> adaptiveDangerColor(isDark)
  }

  val dateStr = remember(review.createdAt) {
    review.createdAt?.toDate()?.let {
      SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(it)
    } ?: "Recent"
  }

  val helpfulSummary = when (review.helpfulCount) {
    0 -> "No helpful votes yet"
    1 -> "1 person found this helpful"
    else -> "${review.helpfulCount} people found this helpful"
  }

  CyberGlassCard(
    modifier = modifier.fillMaxWidth(),
    cornerRadius = 16.dp,
    glowAccent = verdictColor.copy(alpha = 0.25f),
    contentPadding = 14.dp
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Top Row: Domain + Verdict Badge + Optional Poster Delete
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = review.domain,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.onSurface
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            // Star rating
            Row {
              for (i in 1..5) {
                Icon(
                  imageVector = if (i <= review.rating) Icons.Default.Star else Icons.Default.StarBorder,
                  contentDescription = null,
                  tint = if (i <= review.rating) Color(0xFFFBBF24) else colors.onSurfaceVariant.copy(alpha = 0.4f),
                  modifier = Modifier.size(14.dp)
                )
              }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${review.rating}/5 • by ${review.authorName}",
              fontFamily = SpaceGrotesk,
              fontSize = 11.sp,
              color = colors.onSurfaceVariant
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (canDelete) {
            IconButton(
              onClick = { showDeleteConfirm = true },
              modifier = Modifier
                .size(34.dp)
                .testTag("delete_review_btn_${review.id}")
            ) {
              Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Delete your review",
                tint = StatusDanger,
                modifier = Modifier.size(18.dp)
              )
            }
          }

          // Verdict Badge
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(verdictColor.copy(alpha = 0.16f))
              .border(1.dp, verdictColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = review.verdict,
              fontFamily = JetBrainsMono,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              color = verdictColor
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = review.reviewText,
        fontFamily = SpaceGrotesk,
        fontSize = 13.sp,
        color = colors.onSurface,
        lineHeight = 18.sp
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Bottom Row: Date + Real Helpful Count + Helpful Vote Button
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = dateStr,
            fontFamily = SpaceGrotesk,
            fontSize = 11.sp,
            color = colors.onSurfaceVariant.copy(alpha = 0.7f)
          )
          Text(
            text = helpfulSummary,
            fontFamily = SpaceGrotesk,
            fontSize = 11.sp,
            color = if (review.helpfulCount > 0) cyanAccent else colors.onSurfaceVariant.copy(alpha = 0.8f)
          )
        }

        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
              if (hasVotedHelpful) cyanAccent.copy(alpha = if (isDark) 0.22f else 0.14f)
              else if (isDark) Color(0x22132D4A) else colors.surfaceVariant
            )
            .border(
              1.dp,
              if (hasVotedHelpful) cyanAccent.copy(alpha = 0.6f) else colors.outline.copy(alpha = 0.45f),
              RoundedCornerShape(10.dp)
            )
            .clickable(enabled = !hasVotedHelpful, onClick = onHelpfulClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("helpful_vote_btn_${review.id}"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = if (hasVotedHelpful) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
            contentDescription = "Helpful",
            tint = cyanAccent,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = if (hasVotedHelpful) "Helpful (${review.helpfulCount})" else "Helpful • ${review.helpfulCount}",
            fontFamily = SpaceGrotesk,
            fontWeight = if (hasVotedHelpful) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 11.sp,
            color = cyanAccent
          )
        }
      }
    }
  }
}

@Composable
fun DomainTrustSummaryCard(
  summary: DomainTrustSummary,
  onAddReviewClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  val consensusColor = when (summary.consensusVerdict) {
    "VERIFIED_SAFE" -> adaptiveSafeColor(isDark)
    "SCAM_ALERT" -> adaptiveDangerColor(isDark)
    else -> adaptiveWarnColor(isDark)
  }

  CyberGlassCard(
    modifier = modifier.fillMaxWidth(),
    cornerRadius = 18.dp,
    glowAccent = consensusColor,
    contentPadding = 16.dp
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = summary.domain,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = colors.onSurface
          )
          Text(
            text = "${summary.totalReviews} Community Reviews • ${summary.percentSafe}% Voted Safe",
            fontFamily = SpaceGrotesk,
            fontSize = 12.sp,
            color = colors.onSurfaceVariant
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(consensusColor.copy(alpha = 0.18f))
            .border(1.dp, consensusColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
          Text(
            text = summary.consensusVerdict.replace('_', ' '),
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = consensusColor
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = String.format(Locale.US, "%.1f", summary.averageRating),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = colors.onSurface
          )
          Spacer(modifier = Modifier.width(6.dp))
          Row {
            for (i in 1..5) {
              val fill = i <= summary.averageRating.toInt()
              Icon(
                imageVector = if (fill) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = null,
                tint = if (fill) Color(0xFFFBBF24) else colors.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }

        Button(
          onClick = onAddReviewClick,
          colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
          shape = RoundedCornerShape(10.dp),
          contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Icon(Icons.Default.RateReview, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("+ Review", fontFamily = SpaceGrotesk, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
      }
    }
  }
}

@Composable
fun WriteReviewDialog(
  initialDomain: String = "",
  currentUser: FirebaseUser? = null,
  onAuthStateChanged: () -> Unit = {},
  onDismiss: () -> Unit,
  onSubmit: (domain: String, url: String, rating: Int, verdict: String, text: String, name: String) -> Unit
) {
  val context = LocalContext.current
  val lifecycleScope = LocalLifecycleOwner.current.lifecycleScope
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val isGoogleSignedIn = GoogleAuthHelper.isGoogleMember(currentUser)
  var domain by remember { mutableStateOf(initialDomain) }
  var rating by remember { mutableIntStateOf(5) }
  var verdict by remember { mutableStateOf("SAFE") }
  var reviewText by remember { mutableStateOf("") }
  var authorName by remember { mutableStateOf(currentUser?.displayName.orEmpty()) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isSigningIn by remember { mutableStateOf(false) }

  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)
  val warnAccent = adaptiveWarnColor(isDark)
  val dangerAccent = adaptiveDangerColor(isDark)
  val starTextAccent = adaptiveStarColor(isDark)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.RateReview, contentDescription = null, tint = cyanAccent)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Submit Website Review", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = "Share your rating and experience with the ScamShield Firebase community. Posting is restricted to signed-in Google members.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant
        )

        if (!isGoogleSignedIn) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(warnAccent.copy(alpha = 0.12f))
              .border(1.dp, warnAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Lock, contentDescription = null, tint = warnAccent, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "Google Sign-In Required to Post",
                  fontFamily = SpaceGrotesk,
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp,
                  color = warnAccent
                )
                Text(
                  text = "Sign in with Google to publish or manage your website reviews.",
                  fontFamily = SpaceGrotesk,
                  fontSize = 10.sp,
                  color = colors.onSurfaceVariant
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
              enabled = !isSigningIn,
              onClick = {
                isSigningIn = true
                errorMessage = null
                GoogleAuthHelper.onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  scope = lifecycleScope,
                  onAuthSuccess = {
                    isSigningIn = false
                    onAuthStateChanged()
                    Toast.makeText(context.applicationContext, "Signed in with Google! You can now post reviews.", Toast.LENGTH_SHORT).show()
                  },
                  onAuthError = { err ->
                    isSigningIn = false
                    errorMessage = err
                  },
                  onAuthCancelled = {
                    isSigningIn = false
                  }
                )
              },
              shape = RoundedCornerShape(8.dp),
              contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.testTag("dialog_google_signin_btn")
            ) {
              Text(
                text = if (isSigningIn) "..." else "Sign in",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = cyanAccent
              )
            }
          }
        } else {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(safeAccent.copy(alpha = 0.12f))
              .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.CloudDone, contentDescription = null, tint = safeAccent, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Posting as ${currentUser?.email ?: currentUser?.displayName ?: "Signed-in Member"}",
              fontFamily = SpaceGrotesk,
              fontSize = 11.sp,
              color = safeAccent
            )
          }
        }

        OutlinedTextField(
          value = domain,
          onValueChange = { domain = it },
          label = { Text("Website Domain or URL") },
          placeholder = { Text("e.g. google.com or sbi-kyc-verify.xyz") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("review_domain_input")
        )

        // Prominent Interactive Star Rating Picker
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, colors.outline.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
          val ratingMeaning = when (rating) {
            5 -> "5/5 • Fully Trusted"
            4 -> "4/5 • Mostly Safe"
            3 -> "3/5 • Mixed / Caution"
            2 -> "2/5 • Suspicious"
            else -> "1/5 • Confirmed Scam"
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Star Rating", fontFamily = SpaceGrotesk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(
              text = ratingMeaning,
              fontFamily = JetBrainsMono,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = starTextAccent
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            for (i in 1..5) {
              IconButton(
                onClick = { rating = i },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("review_star_$i")
              ) {
                Icon(
                  imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                  contentDescription = "Rate $i out of 5 stars",
                  tint = if (i <= rating) Color(0xFFFBBF24) else colors.onSurfaceVariant.copy(alpha = 0.45f),
                  modifier = Modifier.size(30.dp)
                )
              }
            }
          }
        }

        // Verdict selection
        Text("Verdict Classification:", fontFamily = SpaceGrotesk, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          listOf("SAFE", "SUSPICIOUS", "SCAM", "PHISHING").forEach { v ->
            val selected = verdict == v
            val chipColor = when (v) {
              "SAFE" -> safeAccent
              "SUSPICIOUS" -> warnAccent
              else -> dangerAccent
            }
            FilterChip(
              selected = selected,
              onClick = { verdict = v },
              label = { Text(v, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = chipColor.copy(alpha = if (isDark) 0.25f else 0.16f),
                selectedLabelColor = chipColor
              ),
              modifier = Modifier.testTag("verdict_chip_$v")
            )
          }
        }

        OutlinedTextField(
          value = reviewText,
          onValueChange = { reviewText = it },
          label = { Text("Review Comments & Details") },
          placeholder = { Text("Explain why this site is safe or describe the scam tactics observed...") },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier.fillMaxWidth().testTag("review_text_input")
        )

        OutlinedTextField(
          value = authorName,
          onValueChange = { authorName = it },
          label = { Text("Your Display Name (Optional)") },
          placeholder = { Text("e.g. Mukul S.") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
          Text(text = errorMessage!!, color = StatusDanger, fontSize = 12.sp, fontFamily = SpaceGrotesk)
        }
      }
    },
    confirmButton = {
      Button(
        enabled = isGoogleSignedIn,
        onClick = {
          if (!isGoogleSignedIn) {
            errorMessage = "Please sign in with Google above to publish a review."
            return@Button
          }
          if (domain.isBlank()) {
            errorMessage = "Please enter a domain or website URL"
            return@Button
          }
          if (reviewText.isBlank()) {
            errorMessage = "Please enter your review comments"
            return@Button
          }
          onSubmit(domain.trim(), domain.trim(), rating, verdict, reviewText.trim(), authorName.trim())
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
        modifier = Modifier.testTag("submit_review_dialog_btn")
      ) {
        Text(
          text = if (isGoogleSignedIn) "Publish Review" else "Sign in to Publish",
          color = Color.Black,
          fontWeight = FontWeight.Bold
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun AppFeedbackDialog(
  onDismiss: () -> Unit,
  onSubmit: (rating: Int, text: String, name: String) -> Unit
) {
  val isDark = MaterialTheme.colorScheme.background.red < 0.5f
  var rating by remember { mutableIntStateOf(5) }
  var feedbackText by remember { mutableStateOf("") }
  var authorName by remember { mutableStateOf("") }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = adaptiveCyan(isDark))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Rate ScamShield 360", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = "Your feedback directly improves our threat database, background scanning intelligence, and false positive defenses.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("App Rating:", fontFamily = SpaceGrotesk, fontSize = 13.sp)
          Row {
            for (i in 1..5) {
              IconButton(onClick = { rating = i }, modifier = Modifier.size(32.dp)) {
                Icon(
                  imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                  contentDescription = "$i stars",
                  tint = if (i <= rating) Color(0xFFFBBF24) else Color.Gray,
                  modifier = Modifier.size(22.dp)
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = feedbackText,
          onValueChange = { feedbackText = it },
          label = { Text("Feedback & Suggestions") },
          placeholder = { Text("What do you think of ScamShield 360? Any features you'd like added?") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = authorName,
          onValueChange = { authorName = it },
          label = { Text("Name (Optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
          Text(text = errorMessage!!, color = StatusDanger, fontSize = 12.sp)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (feedbackText.isBlank()) {
            errorMessage = "Please enter your feedback"
            return@Button
          }
          onSubmit(rating, feedbackText.trim(), authorName.trim())
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan)
      ) {
        Text("Send Feedback", color = Color.Black, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}
