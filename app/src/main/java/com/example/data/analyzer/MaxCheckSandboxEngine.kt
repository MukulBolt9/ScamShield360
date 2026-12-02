package com.example.data.analyzer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class MaxCheckTelemetry(
  val targetUrl: String,
  val sandboxStatus: String,
  val isUnreachableHost: Boolean,
  val redirectHopsExecuted: List<String>,
  val formFieldsDetected: List<String>,
  val syntheticCanaryInjected: String?,
  val exfiltrationEndpointCaptured: String?,
  val stealthDownloadAttempt: String?,
  val threatScoreBoost: Int,
  val sandboxVerdict: String,
  val telemetryLog: List<String>
)

object MaxCheckSandboxEngine {

  suspend fun executeActiveSandboxCheck(
    url: String,
    messageContext: String,
    domainAnalysis: DomainAnalysis?,
    probeNotes: String,
    detectedForms: Boolean = false,
    redirectChain: List<String> = emptyList()
  ): MaxCheckTelemetry = withContext(Dispatchers.IO) {
    val cleanUrl = TyposquattingDetector.refangUrl(url)
    val host = domainAnalysis?.domain ?: cleanUrl.lowercase()
    val isUnreachable = probeNotes.contains("refused", ignoreCase = true) ||
      probeNotes.contains("unreachable", ignoreCase = true) ||
      probeNotes.contains("nxdomain", ignoreCase = true) ||
      probeNotes.contains("not found", ignoreCase = true)

    val logs = mutableListOf<String>()
    logs.add("Initializing isolated HTTP/DNS probe for $host...")

    val fields = mutableListOf<String>()
    val redirects = redirectChain.toMutableList()
    var boost = 0

    if (domainAnalysis?.targetBrandImpersonated != null) {
      val brand = domainAnalysis.targetBrandImpersonated
      logs.add("Brand impersonation detected: mimics $brand on unverified host $host")
      boost += 40
    }

    if (detectedForms) {
      fields.add("Observed HTML password/credential <input> form")
      logs.add("Credential input form detected in HTTP response DOM")
      boost += 25
    }

    val stealthDownload = if (cleanUrl.lowercase().endsWith(".apk") || cleanUrl.lowercase().contains(".apk?")) {
      logs.add("Direct Android APK binary payload detected at destination URL")
      boost += 35
      "Direct APK Download ($cleanUrl)"
    } else null

    if (isUnreachable) {
      logs.add("Host resolution status: NXDOMAIN / unreachable ($host)")
      boost += 25
    } else if (redirects.isEmpty()) {
      redirects.add("$cleanUrl ($probeNotes)")
    }

    val verdict = when {
      boost >= 60 || domainAnalysis?.targetBrandImpersonated != null -> "CRITICAL: HIGH-RISK IMPERSONATION OR PAYLOAD TRAP"
      boost >= 30 || isUnreachable -> "ELEVATED RISK: UNVERIFIED OR DISPOSABLE INFRASTRUCTURE"
      else -> "CLEAN: Isolated HTTP/DNS probe completed without credential trap signals"
    }

    logs.add("Sandbox audit concluded: $verdict")

    MaxCheckTelemetry(
      targetUrl = cleanUrl,
      sandboxStatus = if (isUnreachable) "Unreachable / NXDOMAIN" else "Isolated Probe Complete",
      isUnreachableHost = isUnreachable,
      redirectHopsExecuted = redirects,
      formFieldsDetected = fields,
      syntheticCanaryInjected = null,
      exfiltrationEndpointCaptured = null,
      stealthDownloadAttempt = stealthDownload,
      threatScoreBoost = boost,
      sandboxVerdict = verdict,
      telemetryLog = logs
    )
  }
}
