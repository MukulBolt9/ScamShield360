package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AssistantOverlayActivity
import com.example.data.analyzer.ApiEndpointHealth
import com.example.data.analyzer.DomainAnalysis
import com.example.data.analyzer.ThreatDatabaseConnector
import com.example.data.analyzer.TyposquattingDetector
import com.example.data.local.AppDatabase
import com.example.data.model.DomainTrustSummary
import com.example.data.model.FirestoreWebsiteReview
import com.example.data.model.ScamPreset
import com.example.data.model.ThreatAnalysisResult
import com.example.data.model.ThreatLevel
import com.example.data.repository.CommunityReviewsRepository
import com.example.data.repository.RadarTrend
import com.example.data.repository.ScamPresetRepository
import com.example.data.repository.ScamShieldRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.example.service.LinkGuardianService
import com.example.service.NotificationHelper
import com.example.service.ScreenLinkAccessibilityService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuizQuestion(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class DashboardSecurityMetrics(
  val postureScore: Int,
  val statusLabel: String,
  val activeGuardsCount: Int,
  val totalGuardsCount: Int,
  val threatsBlockedCount: Int,
  val safeChecksCount: Int,
  val totalScansCount: Int
)

class ScamShieldViewModel(application: Application) : AndroidViewModel(application) {

  val communityRepo: CommunityReviewsRepository = CommunityReviewsRepository(application)
  val isCloudSynced: StateFlow<Boolean> = communityRepo.isCloudSynced
  val votedHelpfulIds: StateFlow<Set<String>> = communityRepo.votedHelpfulIds

  private val repository: ScamShieldRepository = ScamShieldRepository(
    dao = AppDatabase.getDatabase(application).threatReportDao(),
    communityRepo = communityRepo
  )

  val savedReports: StateFlow<List<ThreatAnalysisResult>> = repository.savedReports
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _inputText = MutableStateFlow("")
  val inputText: StateFlow<String> = _inputText.asStateFlow()

  private val _inputUrl = MutableStateFlow("")
  val inputUrl: StateFlow<String> = _inputUrl.asStateFlow()

  private val _isAnalyzing = MutableStateFlow(false)
  val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

  private val _analysisProgress = MutableStateFlow("")
  val analysisProgress: StateFlow<String> = _analysisProgress.asStateFlow()

  private val _currentResult = MutableStateFlow<ThreatAnalysisResult?>(null)
  val currentResult: StateFlow<ThreatAnalysisResult?> = _currentResult.asStateFlow()

  // Scan Result Screen visibility
  private val _isViewingScanResult = MutableStateFlow(false)
  val isViewingScanResult: StateFlow<Boolean> = _isViewingScanResult.asStateFlow()

  // Bottom Navigation 5 tabs: 0=Home, 1=Analytics, 2=Scanner, 3=Protection, 4=Settings
  private val _selectedTab = MutableStateFlow(0)
  val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

  // Protection Hub sub-tab: 0=Shields, 1=Threat Vault, 2=Scam Academy
  private val _protectionSubTab = MutableStateFlow(0)
  val protectionSubTab: StateFlow<Int> = _protectionSubTab.asStateFlow()

  private val prefs = application.getSharedPreferences("scamshield_user_prefs", Context.MODE_PRIVATE)

  // Onboarding state (persisted)
  private val _hasCompletedOnboarding = MutableStateFlow(
    prefs.getBoolean("has_completed_onboarding", false)
  )
  val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

  // Theme Mode: Default true = Dark Cyber Experience, persisted in SharedPreferences
  private val _isDarkTheme = MutableStateFlow<Boolean?>(
    if (prefs.contains("is_dark_theme")) prefs.getBoolean("is_dark_theme", true) else true
  )
  val isDarkTheme: StateFlow<Boolean?> = _isDarkTheme.asStateFlow()

  // Biometric App Lock preference (persisted) & session unlock state
  private val _isBiometricLockEnabled = MutableStateFlow(
    prefs.getBoolean("is_biometric_lock_enabled", false)
  )
  val isBiometricLockEnabled: StateFlow<Boolean> = _isBiometricLockEnabled.asStateFlow()

  private val _isAppUnlocked = MutableStateFlow(!_isBiometricLockEnabled.value)
  val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()

  // Dev Mode toggle
  private val _isDevMode = MutableStateFlow(false)
  val isDevMode: StateFlow<Boolean> = _isDevMode.asStateFlow()

  // Notification Permission & Live Update Status Chip
  private val _hasNotificationPermission = MutableStateFlow(false)
  val hasNotificationPermission: StateFlow<Boolean> = _hasNotificationPermission.asStateFlow()

  private val _isNotificationBannerDismissed = MutableStateFlow(false)
  val isNotificationBannerDismissed: StateFlow<Boolean> = _isNotificationBannerDismissed.asStateFlow()

  private val _isBackgroundGuardian = MutableStateFlow(false)
  val isBackgroundGuardian: StateFlow<Boolean> = _isBackgroundGuardian.asStateFlow()

  // Android 16 Live Update Status Chip active indicator
  val isLiveChipActive: StateFlow<Boolean> = _isBackgroundGuardian.asStateFlow()

  // Samsung One UI Now Bar toggle
  private val _isSamsungNowbarEnabled = MutableStateFlow(true)
  val isSamsungNowbarEnabled: StateFlow<Boolean> = _isSamsungNowbarEnabled.asStateFlow()

  // Privacy Mode: Auto-redacts personal tokens and private query params
  private val _isPrivacyMode = MutableStateFlow(true)
  val isPrivacyMode: StateFlow<Boolean> = _isPrivacyMode.asStateFlow()

  // Banking & UPI Privacy Shield
  val isAutomationMode: StateFlow<Boolean> = ScreenLinkAccessibilityService.isAutomationModeEnabled
  val isBankingPrivacyShieldEnabled: StateFlow<Boolean> = ScreenLinkAccessibilityService.isBankingPrivacyShieldEnabled
  val isBankingPrivacyActive: StateFlow<Boolean> = ScreenLinkAccessibilityService.isBankingPrivacyActive
  val detectedBankingAppName: StateFlow<String?> = ScreenLinkAccessibilityService.detectedBankingAppName
  val latestAutoScanResult: StateFlow<ThreatAnalysisResult?> = ScreenLinkAccessibilityService.latestAutoScanResult

  // Screen Link Accessibility Service status
  private val _isAccessibilityEnabled = MutableStateFlow(false)
  val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

  private val _isAccessibilityBannerDismissed = MutableStateFlow(false)
  val isAccessibilityBannerDismissed: StateFlow<Boolean> = _isAccessibilityBannerDismissed.asStateFlow()

  val presets: List<ScamPreset> = ScamPresetRepository.PRESETS
  val radarAlerts: List<RadarTrend> = ScamPresetRepository.LIVE_SCAM_RADAR

  // Utility tool state
  private val _defangInput = MutableStateFlow("")
  val defangInput: StateFlow<String> = _defangInput.asStateFlow()

  private val _defangOutput = MutableStateFlow("")
  val defangOutput: StateFlow<String> = _defangOutput.asStateFlow()

  private val _typosquatInput = MutableStateFlow("")
  val typosquatInput: StateFlow<String> = _typosquatInput.asStateFlow()

  private val _typosquatResult = MutableStateFlow<DomainAnalysis?>(null)
  val typosquatResult: StateFlow<DomainAnalysis?> = _typosquatResult.asStateFlow()

  // Academy Quiz State
  private val _userQuizAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
  val userQuizAnswers: StateFlow<Map<Int, Int>> = _userQuizAnswers.asStateFlow()

  // Community Reviews & Reputation Database
  val communityReviews: StateFlow<List<FirestoreWebsiteReview>> = communityRepo.localReviews
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _domainSearchQuery = MutableStateFlow("")
  val domainSearchQuery: StateFlow<String> = _domainSearchQuery.asStateFlow()

  private val _activeDomainSummary = MutableStateFlow<DomainTrustSummary?>(null)
  val activeDomainSummary: StateFlow<DomainTrustSummary?> = _activeDomainSummary.asStateFlow()

  private val _apiHealthReport = MutableStateFlow<List<ApiEndpointHealth>>(emptyList())
  val apiHealthReport: StateFlow<List<ApiEndpointHealth>> = _apiHealthReport.asStateFlow()

  private val _isCheckingApisHealth = MutableStateFlow(false)
  val isCheckingApisHealth: StateFlow<Boolean> = _isCheckingApisHealth.asStateFlow()

  private fun safeCurrentUser(): FirebaseUser? {
    return try {
      Firebase.auth.currentUser
    } catch (_: Exception) {
      null
    }
  }

  private val _currentUser = MutableStateFlow<FirebaseUser?>(safeCurrentUser())
  val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

  // Real Security Posture Score & Dashboard Statistics computed strictly from real protection states & DB reports
  val dashboardMetrics: StateFlow<DashboardSecurityMetrics> = combine(
    savedReports,
    _isBackgroundGuardian,
    _isPrivacyMode,
    _isAccessibilityEnabled,
    isAutomationMode
  ) { reports, bgGuardian, privacyMode, a11yEnabled, autoMode ->
    val threatsBlocked = reports.count { it.threatLevel == ThreatLevel.DANGER || it.threatLevel == ThreatLevel.SUSPICIOUS }
    val safeChecks = reports.count { it.threatLevel == ThreatLevel.SAFE }
    val totalScans = reports.size

    var guardsActive = 0
    if (bgGuardian) guardsActive++
    if (privacyMode) guardsActive++
    if (a11yEnabled && autoMode) guardsActive++
    if (ScreenLinkAccessibilityService.isBankingPrivacyShieldEnabled.value) guardsActive++

    // Honest protection posture score based on enabled shields (0..100)
    var score = 20 // baseline isolated sandbox analyzer always ready
    if (bgGuardian) score += 25
    if (privacyMode) score += 20
    if (ScreenLinkAccessibilityService.isBankingPrivacyShieldEnabled.value) score += 15
    if (a11yEnabled && autoMode) score += 20
    val clampedScore = score.coerceIn(0, 100)

    val statusLabel = when {
      clampedScore >= 85 -> "Excellent"
      clampedScore >= 65 -> "Strong"
      clampedScore >= 45 -> "Moderate"
      else -> "Needs Attention"
    }

    DashboardSecurityMetrics(
      postureScore = clampedScore,
      statusLabel = statusLabel,
      activeGuardsCount = guardsActive,
      totalGuardsCount = 4,
      threatsBlockedCount = threatsBlocked,
      safeChecksCount = safeChecks,
      totalScansCount = totalScans
    )
  }.stateIn(
    viewModelScope,
    SharingStarted.WhileSubscribed(5000),
    DashboardSecurityMetrics(
      postureScore = 55,
      statusLabel = "Moderate",
      activeGuardsCount = 2,
      totalGuardsCount = 4,
      threatsBlockedCount = 0,
      safeChecksCount = 0,
      totalScansCount = 0
    )
  )

  val academyQuiz = listOf(
    QuizQuestion(
      question = "Which part of 'https://chase.com.security-verify.xyz/login' is the true registered root domain?",
      options = listOf("chase.com", "security-verify.xyz", "login", "com.security"),
      correctIndex = 1,
      explanation = "Scammers place legitimate brand names in subdomains ('chase.com.'). The actual domain you connect to is always the one preceding the top-level suffix: 'security-verify.xyz'."
    ),
    QuizQuestion(
      question = "Why do modern phishing campaigns chain 3 to 4 URL shorteners (e.g., bit.ly -> tinyurl -> target)?",
      options = listOf(
        "To make the website load faster on 5G",
        "To confuse victims by making links shorter",
        "To bypass automated perimeter email and SMS security scanners",
        "Because shortened URLs have better SEO"
      ),
      correctIndex = 2,
      explanation = "Automated email/SMS gateways only inspect the first link. Chaining multi-hop redirects tricks basic scanners while landing victims on the credential trap."
    ),
    QuizQuestion(
      question = "What is the safest action if you receive an unexpected SMS saying your bank card is locked?",
      options = listOf(
        "Click the link immediately to see if your balance is intact",
        "Reply 'STOP' or send your PIN to cancel the alert",
        "Do not click. Open your bank's official app or call the number on the back of your physical card",
        "Forward the link to 5 friends to see if their cards are locked too"
      ),
      correctIndex = 2,
      explanation = "Never use contact information provided in an unsolicited alert. Always initiate contact through known authentic channels (e.g. the phone number on your physical card)."
    )
  )

  // Inputs stay intentionally empty on launch so users can paste or type freely

  fun completeOnboarding() {
    _hasCompletedOnboarding.value = true
    prefs.edit().putBoolean("has_completed_onboarding", true).apply()
  }

  fun replayOnboarding() {
    _hasCompletedOnboarding.value = false
  }

  fun refreshPermissions(context: Context) {
    _isAccessibilityEnabled.value = ScreenLinkAccessibilityService.isAccessibilityServiceEnabled(context)
  }

  fun toggleTheme() {
    val newTheme = !(_isDarkTheme.value ?: true)
    _isDarkTheme.value = newTheme
    prefs.edit().putBoolean("is_dark_theme", newTheme).apply()
  }

  @Volatile
  private var isBiometricPromptInProgress: Boolean = false

  fun setBiometricPromptInProgress(inProgress: Boolean) {
    isBiometricPromptInProgress = inProgress
  }

  fun setBiometricLockEnabled(enabled: Boolean) {
    _isBiometricLockEnabled.value = enabled
    prefs.edit().putBoolean("is_biometric_lock_enabled", enabled).apply()
    _isAppUnlocked.value = true
  }

  fun unlockApp() {
    _isAppUnlocked.value = true
  }

  fun lockAppIfEnabled() {
    if (_isBiometricLockEnabled.value && !isBiometricPromptInProgress && !com.example.security.GoogleAuthHelper.isAuthFlowInProgress) {
      _isAppUnlocked.value = false
    }
  }

  fun toggleDevMode() {
    _isDevMode.value = !_isDevMode.value
  }

  fun togglePrivacyMode() {
    _isPrivacyMode.value = !_isPrivacyMode.value
  }

  fun toggleAutomationMode() {
    val current = ScreenLinkAccessibilityService.isAutomationModeEnabled.value
    ScreenLinkAccessibilityService.setAutomationMode(!current)
  }

  fun toggleBankingPrivacyShield() {
    val current = ScreenLinkAccessibilityService.isBankingPrivacyShieldEnabled.value
    ScreenLinkAccessibilityService.setBankingPrivacyShield(!current)
  }

  fun onNotificationPermissionResult(granted: Boolean, context: Context) {
    _hasNotificationPermission.value = granted
    if (granted) {
      _isBackgroundGuardian.value = true
      LinkGuardianService.startService(context)
    }
  }

  fun dismissNotificationBanner() {
    _isNotificationBannerDismissed.value = true
  }

  fun dismissAccessibilityBanner() {
    _isAccessibilityBannerDismissed.value = true
  }

  fun dismissAutoScanAlert(context: Context? = null) {
    ScreenLinkAccessibilityService.clearLatestAutoScanResult(context)
  }

  fun toggleBackgroundGuardian(context: Context) {
    val newState = !_isBackgroundGuardian.value
    _isBackgroundGuardian.value = newState
    if (newState) {
      LinkGuardianService.startService(context)
    } else {
      LinkGuardianService.stopService(context)
    }
  }

  fun toggleSamsungNowbar(context: Context) {
    val newState = !_isSamsungNowbarEnabled.value
    _isSamsungNowbarEnabled.value = newState
    LinkGuardianService.toggleSamsungNowbar(context, newState)
  }

  fun canPostPromotedNotifications(context: Context): Boolean {
    return NotificationHelper.canPostPromotedNotifications(context)
  }

  fun openPromotionSettings(context: Context) {
    NotificationHelper.openPromotionSettings(context)
  }

  fun launchAssistantOverlayOverAnyApp(context: Context) {
    val intent = Intent(context, AssistantOverlayActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    context.startActivity(intent)
  }

  fun onInputTextChanged(text: String) {
    _inputText.value = text
  }

  fun onInputUrlChanged(url: String) {
    _inputUrl.value = url
  }

  fun selectTab(tab: Int) {
    _selectedTab.value = tab
    _isViewingScanResult.value = false
  }

  fun selectProtectionSubTab(subTab: Int) {
    _protectionSubTab.value = subTab
  }

  fun openProtectionVault() {
    _selectedTab.value = 3
    _protectionSubTab.value = 1
    _isViewingScanResult.value = false
  }

  fun openCommunityReviews() {
    _selectedTab.value = 3
    _protectionSubTab.value = 2
    _isViewingScanResult.value = false
  }

  fun openProtectionAcademy() {
    _selectedTab.value = 3
    _protectionSubTab.value = 3
    _isViewingScanResult.value = false
  }

  fun openCurrentScanResult() {
    if (_currentResult.value != null) {
      _isViewingScanResult.value = true
    } else {
      _selectedTab.value = 2
    }
  }

  fun closeScanResult() {
    _isViewingScanResult.value = false
  }

  fun loadPreset(preset: ScamPreset) {
    _inputText.value = preset.message
    _inputUrl.value = preset.url
    analyzeCurrentPayload(showDelay = true, openResultScreen = true)
  }

  fun analyzeCurrentPayload(
    showDelay: Boolean = true,
    openResultScreen: Boolean = true
  ) {
    val msg = _inputText.value
    val url = _inputUrl.value
    if (msg.isBlank() && url.isBlank()) return

    viewModelScope.launch {
      _isAnalyzing.value = true
      if (showDelay) {
        _analysisProgress.value = "Checking local cache & threat feeds..."
      }

      val result = repository.analyze(msg, url, _isPrivacyMode.value) { stage ->
        if (showDelay) {
          _analysisProgress.value = stage
        }
      }
      _currentResult.value = result
      _isAnalyzing.value = false
      _analysisProgress.value = ""

      val isThreat = result.overallScore >= 35
      LinkGuardianService.updateTelemetry(getApplication(), result.overallScore, isThreat)

      if (openResultScreen) {
        _isViewingScanResult.value = true
      }
    }
  }

  fun selectReport(result: ThreatAnalysisResult) {
    _currentResult.value = result
    _inputText.value = result.inputMessage
    _inputUrl.value = result.inputUrl
    _isViewingScanResult.value = true
  }

  fun deleteReport(id: String) {
    viewModelScope.launch {
      repository.deleteReport(id)
      if (_currentResult.value?.id == id) {
        _currentResult.value = null
        _isViewingScanResult.value = false
      }
    }
  }

  fun clearAllReports() {
    viewModelScope.launch {
      repository.clearAllReports()
      _currentResult.value = null
      _isViewingScanResult.value = false
    }
  }

  fun clearInputs() {
    _inputText.value = ""
    _inputUrl.value = ""
  }

  fun updateDefangInput(text: String) {
    _defangInput.value = text
  }

  fun defangText() {
    _defangOutput.value = TyposquattingDetector.defangUrl(_defangInput.value)
  }

  fun refangText() {
    _defangOutput.value = TyposquattingDetector.refangUrl(_defangInput.value)
  }

  fun updateTyposquatInput(text: String) {
    _typosquatInput.value = text
    if (text.isNotBlank()) {
      _typosquatResult.value = TyposquattingDetector.analyzeDomain(text)
    } else {
      _typosquatResult.value = null
    }
  }

  fun answerQuiz(questionIndex: Int, selectedOption: Int) {
    val map = _userQuizAnswers.value.toMutableMap()
    map[questionIndex] = selectedOption
    _userQuizAnswers.value = map
  }

  fun refreshCurrentUser() {
    _currentUser.value = safeCurrentUser()
    communityRepo.refreshAuthAndSync()
  }

  fun updateDomainSearch(query: String) {
    _domainSearchQuery.value = query
    if (query.isNotBlank()) {
      viewModelScope.launch {
        _activeDomainSummary.value = communityRepo.getDomainTrustSummary(query)
      }
    } else {
      _activeDomainSummary.value = null
    }
  }

  fun submitWebsiteReview(
    domain: String,
    url: String,
    rating: Int,
    verdict: String,
    reviewText: String,
    authorName: String,
    onSuccess: (Boolean) -> Unit = {},
    onError: (String) -> Unit = {}
  ) {
    viewModelScope.launch {
      val res = communityRepo.submitReview(domain, url, rating, verdict, reviewText, authorName)
      if (res.isSuccess) {
        if (_domainSearchQuery.value.isNotBlank()) {
          _activeDomainSummary.value = communityRepo.getDomainTrustSummary(_domainSearchQuery.value)
        }
        onSuccess(res.getOrDefault(false))
      } else {
        onError(res.exceptionOrNull()?.message ?: "Failed to submit review")
      }
    }
  }

  fun submitAppFeedback(
    rating: Int,
    feedbackText: String,
    authorName: String,
    onSuccess: (Boolean) -> Unit = {},
    onError: (String) -> Unit = {}
  ) {
    viewModelScope.launch {
      val res = communityRepo.submitAppFeedback(rating, feedbackText, authorName)
      if (res.isSuccess) onSuccess(res.getOrDefault(false)) else onError(res.exceptionOrNull()?.message ?: "Failed to submit feedback")
    }
  }

  fun markReviewHelpful(id: String) {
    viewModelScope.launch {
      communityRepo.markReviewHelpful(id)
    }
  }

  fun deleteReview(
    id: String,
    onSuccess: () -> Unit = {},
    onError: (String) -> Unit = {}
  ) {
    viewModelScope.launch {
      val res = communityRepo.deleteReview(id)
      if (res.isSuccess) {
        if (_domainSearchQuery.value.isNotBlank()) {
          _activeDomainSummary.value = communityRepo.getDomainTrustSummary(_domainSearchQuery.value)
        }
        onSuccess()
      } else {
        onError(res.exceptionOrNull()?.message ?: "Failed to delete review")
      }
    }
  }

  fun checkAllApisHealth() {
    if (_isCheckingApisHealth.value) return
    viewModelScope.launch {
      _isCheckingApisHealth.value = true
      try {
        _apiHealthReport.value = ThreatDatabaseConnector.checkAllApisHealth(getApplication())
      } finally {
        _isCheckingApisHealth.value = false
      }
    }
  }
}
