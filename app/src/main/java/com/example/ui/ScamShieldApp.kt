package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.example.R
import com.example.ui.components.CyberAmbientBackdrop
import com.example.ui.components.CyberBrandGradient
import com.example.ui.components.CyberFloatingBottomBar
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProtectionHubScreen
import com.example.ui.screens.ScanResultScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThreatGraphScreen
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.SpaceGrotesk

@Composable
fun ScamShieldApp(
  viewModel: ScamShieldViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  val hasCompletedOnboarding by viewModel.hasCompletedOnboarding.collectAsStateWithLifecycle()
  val isViewingScanResult by viewModel.isViewingScanResult.collectAsStateWithLifecycle()
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val protectionSubTab by viewModel.protectionSubTab.collectAsStateWithLifecycle()
  val dashboardMetrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
  val isDarkThemePref by viewModel.isDarkTheme.collectAsStateWithLifecycle()

  val inputText by viewModel.inputText.collectAsStateWithLifecycle()
  val inputUrl by viewModel.inputUrl.collectAsStateWithLifecycle()
  val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
  val analysisProgress by viewModel.analysisProgress.collectAsStateWithLifecycle()
  val currentResult by viewModel.currentResult.collectAsStateWithLifecycle()
  val savedReports by viewModel.savedReports.collectAsStateWithLifecycle()

  val isDevMode by viewModel.isDevMode.collectAsStateWithLifecycle()
  val isBiometricLockEnabled by viewModel.isBiometricLockEnabled.collectAsStateWithLifecycle()
  val isBackgroundGuardian by viewModel.isBackgroundGuardian.collectAsStateWithLifecycle()
  val isSamsungNowbarEnabled by viewModel.isSamsungNowbarEnabled.collectAsStateWithLifecycle()
  val hasNotificationPermission by viewModel.hasNotificationPermission.collectAsStateWithLifecycle()
  val isNotificationBannerDismissed by viewModel.isNotificationBannerDismissed.collectAsStateWithLifecycle()
  val isPrivacyMode by viewModel.isPrivacyMode.collectAsStateWithLifecycle()
  val isAutomationMode by viewModel.isAutomationMode.collectAsStateWithLifecycle()
  val isBankingPrivacyShield by viewModel.isBankingPrivacyShieldEnabled.collectAsStateWithLifecycle()
  val isBankingPrivacyActive by viewModel.isBankingPrivacyActive.collectAsStateWithLifecycle()
  val detectedBankingAppName by viewModel.detectedBankingAppName.collectAsStateWithLifecycle()
  val latestAutoScanResult by viewModel.latestAutoScanResult.collectAsStateWithLifecycle()
  val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsStateWithLifecycle()
  val isAccessibilityBannerDismissed by viewModel.isAccessibilityBannerDismissed.collectAsStateWithLifecycle()

  val defangInput by viewModel.defangInput.collectAsStateWithLifecycle()
  val defangOutput by viewModel.defangOutput.collectAsStateWithLifecycle()
  val typosquatInput by viewModel.typosquatInput.collectAsStateWithLifecycle()
  val typosquatResult by viewModel.typosquatResult.collectAsStateWithLifecycle()
  val userQuizAnswers by viewModel.userQuizAnswers.collectAsStateWithLifecycle()
  val communityReviews by viewModel.communityReviews.collectAsStateWithLifecycle()
  val domainSearchQuery by viewModel.domainSearchQuery.collectAsStateWithLifecycle()
  val activeDomainSummary by viewModel.activeDomainSummary.collectAsStateWithLifecycle()
  val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
  val isCloudSynced by viewModel.isCloudSynced.collectAsStateWithLifecycle()
  val votedHelpfulIds by viewModel.votedHelpfulIds.collectAsStateWithLifecycle()
  val apiHealthReport by viewModel.apiHealthReport.collectAsStateWithLifecycle()
  val isCheckingApisHealth by viewModel.isCheckingApisHealth.collectAsStateWithLifecycle()

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    viewModel.onNotificationPermissionResult(isGranted, context)
  }

  val requestNotifPermission: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      viewModel.onNotificationPermissionResult(true, context)
    }
  }

  // Screen 1: Onboarding Flow
  if (!hasCompletedOnboarding) {
    OnboardingScreen(
      onFinishOnboarding = viewModel::completeOnboarding,
      modifier = modifier
    )
    return
  }

  // Screen 3: Scan Result Overlay Screen
  if (isViewingScanResult && currentResult != null) {
    val result = currentResult!!
    val statusPadding = WindowInsets.statusBars.asPaddingValues()
    val navPadding = WindowInsets.navigationBars.asPaddingValues()
    CyberAmbientBackdrop(modifier = modifier) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
        ) {
          ScanResultScreen(
            result = result,
            isDevMode = isDevMode,
            isAccessibilityEnabled = isAccessibilityEnabled,
            currentUser = currentUser,
            onAuthStateChanged = viewModel::refreshCurrentUser,
            onBack = viewModel::closeScanResult,
            onSubmitReview = { d, u, r, v, t, a ->
              viewModel.submitWebsiteReview(d, u, r, v, t, a)
            },
            contentPadding = PaddingValues(
              top = statusPadding.calculateTopPadding(),
              bottom = navPadding.calculateBottomPadding()
            )
          )
        }
      }
    }
    return
  }

  // Back button from secondary tabs returns to Home (Tab 0)
  if (selectedTab != 0) {
    BackHandler {
      viewModel.selectTab(0)
    }
  }

  val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val contentBackdrop = rememberLayerBackdrop()

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 720.dp

    if (isWideScreen) {
      // Wide / Foldable / Tablet Layout with Liquid Glass Side NavigationRail
      Box(modifier = Modifier.fillMaxSize()) {
        CyberAmbientBackdrop(
          modifier = Modifier
            .fillMaxSize()
            .layerBackdrop(contentBackdrop)
        ) {}

        Row(modifier = Modifier.fillMaxSize()) {
          NavigationRail(
            modifier = Modifier
              .windowInsetsPadding(WindowInsets.statusBars)
              .windowInsetsPadding(WindowInsets.navigationBars)
              .drawBackdrop(
                backdrop = contentBackdrop,
                shape = { RectangleShape },
                effects = {
                  vibrancy()
                  blur(6.dp.toPx())
                  lens(
                    refractionHeight = 14.dp.toPx(),
                    refractionAmount = 28.dp.toPx(),
                    depthEffect = true,
                    chromaticAberration = true
                  )
                },
                highlight = { Highlight.Default },
                onDrawSurface = {
                  drawRect(
                    if (isDark) Color(0x280D2036) else Color.White.copy(alpha = 0.42f)
                  )
                }
              )
              .testTag("wide_nav_rail"),
            containerColor = Color.Transparent,
            contentColor = colors.onSurface,
            header = {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, CyberBrandGradient, CircleShape)
                    .padding(6.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Image(
                    painter = painterResource(id = R.drawable.ic_scamshield_logo),
                    contentDescription = "ScamShield 360",
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Shield 360",
                  fontFamily = SpaceGrotesk,
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp,
                  color = CyberCyan
                )
              }
            }
          ) {
            val railItems = listOf(
              Triple(0, "Home", Pair(Icons.Filled.Home, Icons.Outlined.Home)),
              Triple(1, "Analytics", Pair(Icons.AutoMirrored.Filled.ShowChart, Icons.AutoMirrored.Filled.ShowChart)),
              Triple(2, "Scanner", Pair(Icons.Filled.AutoAwesome, Icons.Filled.AutoAwesome)),
              Triple(3, "Protection", Pair(Icons.Filled.Shield, Icons.Outlined.Shield)),
              Triple(4, "Settings", Pair(Icons.Filled.Settings, Icons.Outlined.Settings))
            )

            railItems.forEach { (idx, label, icons) ->
              NavigationRailItem(
                selected = selectedTab == idx,
                onClick = { viewModel.selectTab(idx) },
                icon = {
                  Icon(
                    imageVector = if (selectedTab == idx) icons.first else icons.second,
                    contentDescription = label,
                    modifier = Modifier.size(22.dp)
                  )
                },
                label = {
                  Text(label, fontFamily = SpaceGrotesk, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = Color.White,
                  selectedTextColor = CyberCyan,
                  indicatorColor = CyberBlue,
                  unselectedIconColor = colors.onSurfaceVariant,
                  unselectedTextColor = colors.onSurfaceVariant
                )
              )
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(
              onClick = viewModel::toggleTheme,
              modifier = Modifier
                .padding(bottom = 16.dp)
                .size(48.dp)
            ) {
              Icon(
                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = "Toggle Theme",
                tint = colors.onSurfaceVariant
              )
            }
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 800.dp)
            ) {
              MainTabContent(
                selectedTab = selectedTab,
                protectionSubTab = protectionSubTab,
                viewModel = viewModel,
                dashboardMetrics = dashboardMetrics,
                isDarkTheme = isDarkThemePref ?: isDark,
                isBiometricLockEnabled = isBiometricLockEnabled,
                inputText = inputText,
                inputUrl = inputUrl,
                isAnalyzing = isAnalyzing,
                analysisProgress = analysisProgress,
                currentResult = currentResult,
                savedReports = savedReports,
                isDevMode = isDevMode,
                isPrivacyMode = isPrivacyMode,
                isAutomationMode = isAutomationMode,
                isBankingPrivacyShield = isBankingPrivacyShield,
                isBankingPrivacyActive = isBankingPrivacyActive,
                detectedBankingAppName = detectedBankingAppName,
                isBackgroundGuardian = isBackgroundGuardian,
                isSamsungNowbarEnabled = isSamsungNowbarEnabled,
                hasNotificationPermission = hasNotificationPermission,
                isNotificationBannerDismissed = isNotificationBannerDismissed,
                isAccessibilityEnabled = isAccessibilityEnabled,
                isAccessibilityBannerDismissed = isAccessibilityBannerDismissed,
                latestAutoScanResult = latestAutoScanResult,
                defangInput = defangInput,
                defangOutput = defangOutput,
                typosquatInput = typosquatInput,
                typosquatResult = typosquatResult,
                userQuizAnswers = userQuizAnswers,
                communityReviews = communityReviews,
                domainSearchQuery = domainSearchQuery,
                activeDomainSummary = activeDomainSummary,
                currentUser = currentUser,
                isCloudSynced = isCloudSynced,
                votedHelpfulIds = votedHelpfulIds,
                apiHealthReport = apiHealthReport,
                isCheckingApisHealth = isCheckingApisHealth,
                onRequestNotificationPermission = requestNotifPermission,
                contentPadding = PaddingValues(top = statusTopPadding)
              )
            }
          }
        }
      }
    } else {
      // Mobile Portrait Layout with Floating Liquid Glass Bottom Navigation Bar
      Box(modifier = Modifier.fillMaxSize()) {
        CyberAmbientBackdrop(
          modifier = Modifier
            .fillMaxSize()
            .layerBackdrop(contentBackdrop)
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 680.dp)
              .align(Alignment.TopCenter)
          ) {
            MainTabContent(
              selectedTab = selectedTab,
              protectionSubTab = protectionSubTab,
              viewModel = viewModel,
              dashboardMetrics = dashboardMetrics,
              isDarkTheme = isDarkThemePref ?: isDark,
              isBiometricLockEnabled = isBiometricLockEnabled,
              inputText = inputText,
              inputUrl = inputUrl,
              isAnalyzing = isAnalyzing,
              analysisProgress = analysisProgress,
              currentResult = currentResult,
              savedReports = savedReports,
              isDevMode = isDevMode,
              isPrivacyMode = isPrivacyMode,
              isAutomationMode = isAutomationMode,
              isBankingPrivacyShield = isBankingPrivacyShield,
              isBankingPrivacyActive = isBankingPrivacyActive,
              detectedBankingAppName = detectedBankingAppName,
              isBackgroundGuardian = isBackgroundGuardian,
              isSamsungNowbarEnabled = isSamsungNowbarEnabled,
              hasNotificationPermission = hasNotificationPermission,
              isNotificationBannerDismissed = isNotificationBannerDismissed,
              isAccessibilityEnabled = isAccessibilityEnabled,
              isAccessibilityBannerDismissed = isAccessibilityBannerDismissed,
              latestAutoScanResult = latestAutoScanResult,
              defangInput = defangInput,
              defangOutput = defangOutput,
              typosquatInput = typosquatInput,
              typosquatResult = typosquatResult,
              userQuizAnswers = userQuizAnswers,
              communityReviews = communityReviews,
              domainSearchQuery = domainSearchQuery,
              activeDomainSummary = activeDomainSummary,
              currentUser = currentUser,
              isCloudSynced = isCloudSynced,
              votedHelpfulIds = votedHelpfulIds,
              apiHealthReport = apiHealthReport,
              isCheckingApisHealth = isCheckingApisHealth,
              onRequestNotificationPermission = requestNotifPermission,
              contentPadding = PaddingValues(top = statusTopPadding)
            )
          }
        }

        CyberFloatingBottomBar(
          selectedTab = selectedTab,
          onSelectTab = viewModel::selectTab,
          backdrop = contentBackdrop,
          modifier = Modifier.align(Alignment.BottomCenter)
        )
      }
    }
  }
}

@Composable
private fun MainTabContent(
  selectedTab: Int,
  protectionSubTab: Int,
  viewModel: ScamShieldViewModel,
  dashboardMetrics: DashboardSecurityMetrics,
  isDarkTheme: Boolean,
  isBiometricLockEnabled: Boolean,
  inputText: String,
  inputUrl: String,
  isAnalyzing: Boolean,
  analysisProgress: String,
  currentResult: com.example.data.model.ThreatAnalysisResult?,
  savedReports: List<com.example.data.model.ThreatAnalysisResult>,
  isDevMode: Boolean,
  isPrivacyMode: Boolean,
  isAutomationMode: Boolean,
  isBankingPrivacyShield: Boolean,
  isBankingPrivacyActive: Boolean,
  detectedBankingAppName: String?,
  isBackgroundGuardian: Boolean,
  isSamsungNowbarEnabled: Boolean,
  hasNotificationPermission: Boolean,
  isNotificationBannerDismissed: Boolean,
  isAccessibilityEnabled: Boolean,
  isAccessibilityBannerDismissed: Boolean,
  latestAutoScanResult: com.example.data.model.ThreatAnalysisResult?,
  defangInput: String,
  defangOutput: String,
  typosquatInput: String,
  typosquatResult: com.example.data.analyzer.DomainAnalysis?,
  userQuizAnswers: Map<Int, Int>,
  communityReviews: List<com.example.data.model.FirestoreWebsiteReview> = emptyList(),
  domainSearchQuery: String = "",
  activeDomainSummary: com.example.data.model.DomainTrustSummary? = null,
  currentUser: com.google.firebase.auth.FirebaseUser? = null,
  isCloudSynced: Boolean = false,
  votedHelpfulIds: Set<String> = emptySet(),
  apiHealthReport: List<com.example.data.analyzer.ApiEndpointHealth> = emptyList(),
  isCheckingApisHealth: Boolean = false,
  onRequestNotificationPermission: () -> Unit,
  contentPadding: PaddingValues
) {
  val context = LocalContext.current

  AnimatedContent(
    targetState = selectedTab,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "tab_transition"
  ) { tab ->
    when (tab) {
      0 -> HomeDashboardScreen(
        metrics = dashboardMetrics,
        isDevMode = isDevMode,
        isBankingPrivacyActive = isBankingPrivacyActive,
        hasNotificationPermission = hasNotificationPermission,
        latestAutoScanResult = latestAutoScanResult,
        savedReportsCount = savedReports.size,
        onNotificationClick = {
          if (!hasNotificationPermission) {
            onRequestNotificationPermission()
          } else {
            viewModel.selectTab(3)
            viewModel.selectProtectionSubTab(0)
          }
        },
        onOpenSmartScan = { viewModel.selectTab(2) },
        onLaunchScreenOverlay = { viewModel.launchAssistantOverlayOverAnyApp(context) },
        onOpenDomainAudit = { viewModel.selectTab(1) },
        onOpenPrivacyShields = {
          viewModel.selectTab(3)
          viewModel.selectProtectionSubTab(0)
        },
        onOpenVault = viewModel::openProtectionVault,
        onInspectLatestAlert = viewModel::selectReport,
        onToggleDevMode = viewModel::toggleDevMode,
        contentPadding = contentPadding
      )

      1 -> ThreatGraphScreen(
        currentResult = currentResult,
        savedReports = savedReports,
        defangInput = defangInput,
        defangOutput = defangOutput,
        typosquatInput = typosquatInput,
        typosquatResult = typosquatResult,
        isDevMode = isDevMode,
        onDefangInputChanged = viewModel::updateDefangInput,
        onDefangText = viewModel::defangText,
        onRefangText = viewModel::refangText,
        onTyposquatInputChanged = viewModel::updateTyposquatInput,
        contentPadding = contentPadding
      )

      2 -> ScannerScreen(
        inputText = inputText,
        inputUrl = inputUrl,
        isAnalyzing = isAnalyzing,
        analysisProgress = analysisProgress,
        currentResult = currentResult,
        presets = viewModel.presets,
        hasNotificationPermission = hasNotificationPermission,
        isNotificationBannerDismissed = isNotificationBannerDismissed,
        isAccessibilityEnabled = isAccessibilityEnabled,
        isAccessibilityBannerDismissed = isAccessibilityBannerDismissed,
        latestAutoScanResult = latestAutoScanResult,
        onDismissAutoScanAlert = { viewModel.dismissAutoScanAlert(context) },
        onRequestNotificationPermission = onRequestNotificationPermission,
        onDismissNotificationBanner = viewModel::dismissNotificationBanner,
        onDismissAccessibilityBanner = viewModel::dismissAccessibilityBanner,
        onInputTextChanged = viewModel::onInputTextChanged,
        onInputUrlChanged = viewModel::onInputUrlChanged,
        onClearInputs = viewModel::clearInputs,
        onLoadPreset = viewModel::loadPreset,
        onAnalyze = { viewModel.analyzeCurrentPayload(showDelay = true, openResultScreen = true) },
        onOpenCurrentResult = viewModel::openCurrentScanResult,
        onOpenAssistantOverlay = { viewModel.launchAssistantOverlayOverAnyApp(context) },
        onOpenCommunityReviews = viewModel::openCommunityReviews,
        contentPadding = contentPadding
      )

      3 -> ProtectionHubScreen(
        selectedSubTab = protectionSubTab,
        onSelectSubTab = viewModel::selectProtectionSubTab,
        isBackgroundGuardian = isBackgroundGuardian,
        isSamsungNowbarEnabled = isSamsungNowbarEnabled,
        isPrivacyMode = isPrivacyMode,
        isAutomationMode = isAutomationMode,
        isAccessibilityEnabled = isAccessibilityEnabled,
        isBankingPrivacyShield = isBankingPrivacyShield,
        isBankingAppCurrentlyActive = isBankingPrivacyActive,
        detectedBankingAppName = detectedBankingAppName,
        savedReports = savedReports,
        radarAlerts = viewModel.radarAlerts,
        quizQuestions = viewModel.academyQuiz,
        userQuizAnswers = userQuizAnswers,
        communityReviews = communityReviews,
        votedHelpfulIds = votedHelpfulIds,
        domainSearchQuery = domainSearchQuery,
        activeDomainSummary = activeDomainSummary,
        currentUser = currentUser,
        isCloudSynced = isCloudSynced,
        onAuthStateChanged = viewModel::refreshCurrentUser,
        onUpdateDomainSearch = viewModel::updateDomainSearch,
        onSubmitWebsiteReview = { d, u, r, v, t, a ->
          viewModel.submitWebsiteReview(d, u, r, v, t, a)
        },
        onSubmitAppFeedback = { r, t, a ->
          viewModel.submitAppFeedback(r, t, a)
        },
        onMarkReviewHelpful = viewModel::markReviewHelpful,
        onDeleteReview = { id ->
          viewModel.deleteReview(id)
        },
        onToggleBackgroundGuardian = { viewModel.toggleBackgroundGuardian(context) },
        onToggleSamsungNowbar = { viewModel.toggleSamsungNowbar(context) },
        onOpenPromotionSettings = { viewModel.openPromotionSettings(context) },
        onTogglePrivacyMode = viewModel::togglePrivacyMode,
        onToggleAutomationMode = viewModel::toggleAutomationMode,
        onToggleBankingPrivacyShield = viewModel::toggleBankingPrivacyShield,
        onSelectReport = viewModel::selectReport,
        onDeleteReport = viewModel::deleteReport,
        onClearAllReports = viewModel::clearAllReports,
        onAnswerQuiz = viewModel::answerQuiz,
        contentPadding = contentPadding
      )

      4 -> SettingsScreen(
        isDarkTheme = isDarkTheme,
        isDevMode = isDevMode,
        isBiometricLockEnabled = isBiometricLockEnabled,
        hasNotificationPermission = hasNotificationPermission,
        isAccessibilityEnabled = isAccessibilityEnabled,
        apiHealthReport = apiHealthReport,
        isCheckingApis = isCheckingApisHealth,
        onCheckAllApis = viewModel::checkAllApisHealth,
        onToggleTheme = viewModel::toggleTheme,
        onToggleDevMode = viewModel::toggleDevMode,
        onSetBiometricLockEnabled = viewModel::setBiometricLockEnabled,
        onSetBiometricPromptInProgress = viewModel::setBiometricPromptInProgress,
        onRequestNotificationPermission = onRequestNotificationPermission,
        onOpenPromotionSettings = { viewModel.openPromotionSettings(context) },
        onLaunchOverlay = { viewModel.launchAssistantOverlayOverAnyApp(context) },
        onReplayOnboarding = viewModel::replayOnboarding,
        contentPadding = contentPadding
      )
    }
  }
}
