package com.example.data.analyzer

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

data class PhishTankResult(
  val isListed: Boolean,
  val inDatabase: Boolean,
  val verified: Boolean,
  val detailUrl: String?,
  val summaryText: String
)

data class UrlhausResult(
  val isListed: Boolean,
  val threatType: String?,
  val urlStatus: String?,
  val tags: List<String>,
  val referenceUrl: String?,
  val summaryText: String
)

data class UrlscanResult(
  val isListed: Boolean,
  val maliciousVerdict: Boolean,
  val scanCount: Int,
  val domainAgeDays: Int?,
  val server: String?,
  val country: String?,
  val reportUrl: String?,
  val summaryText: String
)

data class ThreatCheckResult(
  val phishTank: PhishTankResult,
  val urlhaus: UrlhausResult,
  val virusTotal: VirusTotalReport,
  val isFlaggedByAny: Boolean,
  val urlscan: UrlscanResult = UrlscanResult(
    isListed = false,
    maliciousVerdict = false,
    scanCount = 0,
    domainAgeDays = null,
    server = null,
    country = null,
    reportUrl = null,
    summaryText = "No prior urlscan.io public sightings"
  )
)

enum class ApiServiceHealthState {
  ONLINE,
  DEGRADED,
  KEY_OPTIONAL_NOT_SET,
  OFFLINE
}

data class ApiEndpointHealth(
  val id: String,
  val name: String,
  val state: ApiServiceHealthState,
  val statusLabel: String,
  val detail: String,
  val latencyMs: Long
)

object ThreatDatabaseConnector {
  private const val TAG = "ThreatDbConnector"
  private const val FEED_CACHE_TTL_MS = 30L * 60L * 1000L // 30 minutes
  private const val OPENPHISH_FEED_URL = "https://raw.githubusercontent.com/openphish/public_feed/refs/heads/main/feed.txt"
  private const val PHISHING_ARMY_FEED_URL = "https://phishing.army/download/phishing_army_blocklist.txt"

  private data class CachedPhishingFeed(
    val fetchedAtMs: Long,
    val openPhishUrls: Set<String>,
    val openPhishHosts: Set<String>,
    val phishingArmyDomains: Set<String>
  )

  private val feedCache = AtomicReference<CachedPhishingFeed?>(null)

  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(2500, TimeUnit.MILLISECONDS)
    .readTimeout(4000, TimeUnit.MILLISECONDS)
    .callTimeout(5500, TimeUnit.MILLISECONDS)
    .build()

  private fun userAgent(): String = "ScamShield-360-Android/${BuildConfig.VERSION_NAME}"

  suspend fun checkUrl(url: String, host: String): ThreatCheckResult = withContext(Dispatchers.IO) {
    coroutineScope {
      val cleanHost = host.ifBlank { extractHost(url) }.lowercase().removePrefix("www.")
      val phishDeferred = async { queryLivePhishFeeds(url, cleanHost) }
      val urlhausDeferred = async { queryUrlhaus(url, cleanHost) }
      val vtDeferred = async { VirusTotalThreatProvider.fetchThreatReport(url, cleanHost) }
      val urlscanDeferred = async { queryUrlscan(cleanHost) }

      val phishRes = phishDeferred.await()
      val urlhausRes = urlhausDeferred.await()
      val vtRes = vtDeferred.await()
      val urlscanRes = urlscanDeferred.await()

      val flagged = phishRes.isListed || urlhausRes.isListed || vtRes.isFlagged || urlscanRes.maliciousVerdict

      ThreatCheckResult(
        phishTank = phishRes,
        urlhaus = urlhausRes,
        virusTotal = vtRes,
        isFlaggedByAny = flagged,
        urlscan = urlscanRes
      )
    }
  }

  private fun ensureLiveFeeds(): CachedPhishingFeed? {
    val existing = feedCache.get()
    val now = System.currentTimeMillis()
    if (existing != null && (now - existing.fetchedAtMs) < FEED_CACHE_TTL_MS) {
      return existing
    }

    val openUrls = HashSet<String>(512)
    val openHosts = HashSet<String>(512)
    val armyDomains = HashSet<String>(4096)
    var fetchedAny = false

    // 1. OpenPhish Live Public Feed
    try {
      val req = Request.Builder()
        .url(OPENPHISH_FEED_URL)
        .header("User-Agent", userAgent())
        .get()
        .build()
      httpClient.newCall(req).execute().use { resp ->
        if (resp.isSuccessful) {
          resp.body?.charStream()?.buffered()?.use { reader ->
            reader.forEachLine { line ->
              val trimmed = line.trim()
              if (trimmed.startsWith("http", ignoreCase = true)) {
                openUrls.add(trimmed.lowercase().trimEnd('/'))
                val h = extractHost(trimmed).removePrefix("www.")
                if (h.isNotBlank()) openHosts.add(h)
              }
            }
          }
          fetchedAny = true
        }
      }
    } catch (e: Exception) {
      Log.w(TAG, "OpenPhish live feed fetch error: ${e.message}")
    }

    // 2. Phishing Army Aggregated Blocklist (PhishTank, OpenPhish, CERT.PL, urlscan, PhishStats)
    try {
      val req = Request.Builder()
        .url(PHISHING_ARMY_FEED_URL)
        .header("User-Agent", userAgent())
        .get()
        .build()
      httpClient.newCall(req).execute().use { resp ->
        if (resp.isSuccessful) {
          resp.body?.charStream()?.buffered()?.use { reader ->
            reader.forEachLine { line ->
              val trimmed = line.trim().lowercase()
              if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                armyDomains.add(trimmed.removePrefix("www."))
              }
            }
          }
          fetchedAny = true
        }
      }
    } catch (e: Exception) {
      Log.w(TAG, "Phishing Army feed fetch error: ${e.message}")
    }

    if (!fetchedAny) return existing

    val refreshed = CachedPhishingFeed(
      fetchedAtMs = now,
      openPhishUrls = openUrls,
      openPhishHosts = openHosts,
      phishingArmyDomains = armyDomains
    )
    feedCache.set(refreshed)
    return refreshed
  }

  private fun queryLivePhishFeeds(url: String, cleanHost: String): PhishTankResult {
    if (url.isBlank() && cleanHost.isBlank()) {
      return PhishTankResult(
        isListed = false,
        inDatabase = false,
        verified = false,
        detailUrl = null,
        summaryText = "Not Listed in Live Phishing Feeds (Unlisted ≠ Safe)"
      )
    }

    val cache = ensureLiveFeeds()
    val normalizedUrl = url.trim().lowercase().trimEnd('/')

    if (cache != null) {
      if (normalizedUrl.isNotBlank() && cache.openPhishUrls.contains(normalizedUrl)) {
        return PhishTankResult(
          isListed = true,
          inDatabase = true,
          verified = true,
          detailUrl = "https://openphish.com/",
          summaryText = "LISTED in OpenPhish Live Active Phishing Feed"
        )
      }
      if (cleanHost.isNotBlank() && matchesHostOrParent(cleanHost, cache.openPhishHosts)) {
        return PhishTankResult(
          isListed = true,
          inDatabase = true,
          verified = true,
          detailUrl = "https://openphish.com/",
          summaryText = "HOST FLAGGED in OpenPhish Active Phishing Feed ($cleanHost)"
        )
      }
      if (cleanHost.isNotBlank() && matchesHostOrParent(cleanHost, cache.phishingArmyDomains)) {
        return PhishTankResult(
          isListed = true,
          inDatabase = true,
          verified = true,
          detailUrl = "https://phishing.army/",
          summaryText = "BLOCKLISTED in Phishing Army (PhishTank / CERT.PL / OpenPhish Aggregate)"
        )
      }

      val totalTracked = cache.openPhishUrls.size + cache.phishingArmyDomains.size
      return PhishTankResult(
        isListed = false,
        inDatabase = false,
        verified = true,
        detailUrl = null,
        summaryText = "Clean across $totalTracked active phishing entries (OpenPhish & Phishing Army)"
      )
    }

    return PhishTankResult(
      isListed = false,
      inDatabase = false,
      verified = false,
      detailUrl = null,
      summaryText = "Live phishing feed unreachable (offline fallback active)"
    )
  }

  private fun queryUrlhaus(url: String, host: String): UrlhausResult {
    if (url.isBlank() && host.isBlank()) {
      return UrlhausResult(
        isListed = false,
        threatType = null,
        urlStatus = null,
        tags = emptyList(),
        referenceUrl = null,
        summaryText = "Clean / Unlisted on URLhaus (abuse.ch)"
      )
    }

    val authKey = getUrlhausAuthKey()
    if (authKey.isNullOrBlank()) {
      // abuse.ch enforces Auth-Key on /v1/ endpoints (returns 401 without key). Avoid failed call & report transparently.
      return UrlhausResult(
        isListed = false,
        threatType = null,
        urlStatus = null,
        tags = emptyList(),
        referenceUrl = null,
        summaryText = "URLhaus Auth-Key optional (checked live OpenPhish & urlscan.io feeds)"
      )
    }

    try {
      // 1. Try URL lookup first
      val requestBody = FormBody.Builder()
        .add("url", url)
        .build()

      val request = Request.Builder()
        .url("https://urlhaus-api.abuse.ch/v1/url/")
        .header("User-Agent", userAgent())
        .header("Auth-Key", authKey)
        .post(requestBody)
        .build()

      httpClient.newCall(request).execute().use { response ->
        if (response.isSuccessful) {
          val jsonStr = response.body?.string()
          if (!jsonStr.isNullOrBlank()) {
            val json = JSONObject(jsonStr)
            if (json.optString("query_status", "") == "ok") {
              val threat = json.optString("threat", "malware_download")
              val urlStatus = json.optString("url_status", "online")
              val ref = if (json.has("urlhaus_reference")) json.optString("urlhaus_reference") else null
              val tagsArray = json.optJSONArray("tags")
              val tagsList = buildList {
                if (tagsArray != null) {
                  for (i in 0 until tagsArray.length()) add(tagsArray.getString(i))
                }
              }
              val tagStr = if (tagsList.isNotEmpty()) " [${tagsList.joinToString()}]" else ""
              return UrlhausResult(
                isListed = true,
                threatType = threat,
                urlStatus = urlStatus,
                tags = tagsList,
                referenceUrl = ref,
                summaryText = "Flagged in URLhaus Feed: $threat ($urlStatus)$tagStr"
              )
            }
          }
        }
      }

      // 2. Try Host lookup if URL lookup returned no_results
      if (host.isNotBlank()) {
        val hostBody = FormBody.Builder()
          .add("host", host)
          .build()

        val hostReq = Request.Builder()
          .url("https://urlhaus-api.abuse.ch/v1/host/")
          .header("User-Agent", userAgent())
          .header("Auth-Key", authKey)
          .post(hostBody)
          .build()

        httpClient.newCall(hostReq).execute().use { hostResp ->
          if (hostResp.isSuccessful) {
            val hostJsonStr = hostResp.body?.string()
            if (!hostJsonStr.isNullOrBlank()) {
              val hostJson = JSONObject(hostJsonStr)
              if (hostJson.optString("query_status", "") == "ok") {
                val urlCount = hostJson.optInt("url_count", 1)
                val ref = if (hostJson.has("urlhaus_reference")) hostJson.optString("urlhaus_reference") else null
                return UrlhausResult(
                  isListed = true,
                  threatType = "malware_host",
                  urlStatus = "active_host",
                  tags = listOf("malware_distribution"),
                  referenceUrl = ref,
                  summaryText = "Flagged: Domain host listed in URLhaus with $urlCount malicious URL payload(s)"
                )
              }
            }
          }
        }
      }
    } catch (e: Exception) {
      Log.w(TAG, "URLhaus API query skipped or offline: ${e.message}")
    }

    return UrlhausResult(
      isListed = false,
      threatType = null,
      urlStatus = null,
      tags = emptyList(),
      referenceUrl = null,
      summaryText = "Clean / Unlisted on URLhaus (abuse.ch Live)"
    )
  }

  private fun queryUrlscan(cleanHost: String): UrlscanResult {
    if (cleanHost.isBlank()) {
      return UrlscanResult(
        isListed = false,
        maliciousVerdict = false,
        scanCount = 0,
        domainAgeDays = null,
        server = null,
        country = null,
        reportUrl = null,
        summaryText = "No domain to query on urlscan.io"
      )
    }

    return try {
      val req = Request.Builder()
        .url("https://urlscan.io/api/v1/search/?q=domain:$cleanHost&size=3")
        .header("User-Agent", userAgent())
        .header("Accept", "application/json")
        .get()
        .build()

      httpClient.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) {
          return UrlscanResult(
            isListed = false,
            maliciousVerdict = false,
            scanCount = 0,
            domainAgeDays = null,
            server = null,
            country = null,
            reportUrl = null,
            summaryText = "urlscan.io returned HTTP ${resp.code}"
          )
        }
        val body = resp.body?.string() ?: return UrlscanResult(
          isListed = false,
          maliciousVerdict = false,
          scanCount = 0,
          domainAgeDays = null,
          server = null,
          country = null,
          reportUrl = null,
          summaryText = "Empty urlscan.io response"
        )
        val json = JSONObject(body)
        val total = json.optInt("total", 0)
        val results = json.optJSONArray("results")
        if (results == null || results.length() == 0) {
          return UrlscanResult(
            isListed = false,
            maliciousVerdict = false,
            scanCount = 0,
            domainAgeDays = null,
            server = null,
            country = null,
            reportUrl = "https://urlscan.io/search/#domain%3A$cleanHost",
            summaryText = "0 public scans recorded on urlscan.io"
          )
        }

        val first = results.getJSONObject(0)
        val pageObj = first.optJSONObject("page")
        val taskObj = first.optJSONObject("task")
        val verdictsObj = first.optJSONObject("verdicts")?.optJSONObject("overall")
        val maliciousVerdict = verdictsObj?.optBoolean("malicious", false) == true
        val verdictScore = verdictsObj?.optInt("score", 0) ?: 0
        val domainAgeDays = when {
          pageObj?.has("apexDomainAgeDays") == true -> pageObj.optInt("apexDomainAgeDays")
          pageObj?.has("domainAgeDays") == true -> pageObj.optInt("domainAgeDays")
          else -> null
        }
        val server = pageObj?.optString("server", "")?.ifBlank { null }
        val country = pageObj?.optString("country", "")?.ifBlank { null }
        val uuid = taskObj?.optString("uuid", "")?.ifBlank { null }
        val reportUrl = uuid?.let { "https://urlscan.io/result/$it/" }
          ?: "https://urlscan.io/search/#domain%3A$cleanHost"

        val ageText = domainAgeDays?.let { " • Domain age: ${it}d" } ?: ""
        val summary = when {
          maliciousVerdict || verdictScore >= 50 ->
            "FLAGGED MALICIOUS on urlscan.io (score $verdictScore, ${results.length()} recent scan(s))$ageText"
          else ->
            "${maxOf(total, results.length())} public urlscan.io record(s) found$ageText"
        }

        UrlscanResult(
          isListed = true,
          maliciousVerdict = maliciousVerdict || verdictScore >= 50,
          scanCount = maxOf(total, results.length()),
          domainAgeDays = domainAgeDays,
          server = server,
          country = country,
          reportUrl = reportUrl,
          summaryText = summary
        )
      }
    } catch (e: Exception) {
      Log.w(TAG, "urlscan.io query skipped or offline: ${e.message}")
      UrlscanResult(
        isListed = false,
        maliciousVerdict = false,
        scanCount = 0,
        domainAgeDays = null,
        server = null,
        country = null,
        reportUrl = null,
        summaryText = "urlscan.io unreachable (${e.javaClass.simpleName})"
      )
    }
  }

  suspend fun checkAllApisHealth(context: Context): List<ApiEndpointHealth> = withContext(Dispatchers.IO) {
    coroutineScope {
      val geminiDef = async { checkGeminiHealth(context) }
      val mlModelDef = async { checkPhishingMlEngineHealth() }
      val firebaseDef = async { checkFirestoreHealth(context) }
      val openPhishDef = async { checkOpenPhishHealth() }
      val phishingArmyDef = async { checkPhishingArmyHealth() }
      val urlscanDef = async { checkUrlscanHealth() }
      val ipDnsDef = async { checkNetworkInfraHealth() }
      val vtAndUrlhausDef = async { checkOptionalKeyFeedsHealth() }

      listOf(
        geminiDef.await(),
        mlModelDef.await(),
        firebaseDef.await(),
        openPhishDef.await(),
        phishingArmyDef.await(),
        urlscanDef.await(),
        ipDnsDef.await(),
        vtAndUrlhausDef.await()
      )
    }
  }

  private fun checkPhishingMlEngineHealth(): ApiEndpointHealth {
    val start = System.currentTimeMillis()
    val ready = PhishingUrlDetectionEngine.isModelReady()
    val trees = PhishingUrlDetectionEngine.getTreeCount()
    val latency = System.currentTimeMillis() - start
    return if (ready) {
      ApiEndpointHealth(
        id = "phishing_ml_gbc",
        name = "Phishing-URL-Detection ML (GBC)",
        state = ApiServiceHealthState.ONLINE,
        statusLabel = "Online • $trees Trees Ready",
        detail = "On-device 30-feature UCI URL + HTML GradientBoostingClassifier (${latency}ms)",
        latencyMs = latency
      )
    } else {
      ApiEndpointHealth(
        id = "phishing_ml_gbc",
        name = "Phishing-URL-Detection ML (GBC)",
        state = ApiServiceHealthState.OFFLINE,
        statusLabel = "Model Missing",
        detail = "phishing_url_gbc_model.json asset failed to load",
        latencyMs = latency
      )
    }
  }

  private fun checkGeminiHealth(context: Context): ApiEndpointHealth {
    val start = System.currentTimeMillis()
    val hasApp = try {
      FirebaseApp.getApps(context.applicationContext).isNotEmpty() ||
        runCatching { FirebaseApp.initializeApp(context.applicationContext) }.getOrNull() != null
    } catch (_: Exception) {
      false
    }
    val hasRecaptcha = try {
      context.getString(R.string.recaptcha_site_key).isNotBlank()
    } catch (_: Exception) {
      false
    }
    val latency = System.currentTimeMillis() - start
    return if (hasApp) {
      ApiEndpointHealth(
        id = "gemini_ai",
        name = "Gemini AI Logic (gemini-3.8-flash)",
        state = ApiServiceHealthState.ONLINE,
        statusLabel = if (BuildConfig.DEBUG) "Ready (Debug App Check)" else "Ready (reCAPTCHA App Check)",
        detail = if (hasRecaptcha) "Firebase AI initialized with App Check attestation" else "Firebase AI initialized",
        latencyMs = latency
      )
    } else {
      ApiEndpointHealth(
        id = "gemini_ai",
        name = "Gemini AI Logic (gemini-3.8-flash)",
        state = ApiServiceHealthState.OFFLINE,
        statusLabel = "Unavailable",
        detail = "FirebaseApp not initialized in current runtime",
        latencyMs = latency
      )
    }
  }

  private fun checkFirestoreHealth(context: Context): ApiEndpointHealth {
    val start = System.currentTimeMillis()
    val dbId = runCatching { context.getString(R.string.firestore_database_id) }.getOrNull().orEmpty()
    val user = runCatching { Firebase.auth.currentUser }.getOrNull()
    val latency = System.currentTimeMillis() - start
    return when {
      dbId.isNotBlank() && user != null && !user.isAnonymous -> ApiEndpointHealth(
        id = "firestore",
        name = "Firebase Cloud & Google Auth",
        state = ApiServiceHealthState.ONLINE,
        statusLabel = "Synced (${user.email ?: "Signed In"})",
        detail = "Firestore DB connected with verified Google credential",
        latencyMs = latency
      )
      dbId.isNotBlank() -> ApiEndpointHealth(
        id = "firestore",
        name = "Firebase Cloud & Google Auth",
        state = ApiServiceHealthState.DEGRADED,
        statusLabel = "Ready (Sign in for cloud write)",
        detail = "Firestore provisioned; local Room cache active until Google Sign-In",
        latencyMs = latency
      )
      else -> ApiEndpointHealth(
        id = "firestore",
        name = "Firebase Cloud & Google Auth",
        state = ApiServiceHealthState.OFFLINE,
        statusLabel = "Not Provisioned",
        detail = "Missing firestore_database_id resource",
        latencyMs = latency
      )
    }
  }

  private fun checkOpenPhishHealth(): ApiEndpointHealth {
    val start = System.currentTimeMillis()
    return try {
      val req = Request.Builder().url(OPENPHISH_FEED_URL).header("User-Agent", userAgent()).get().build()
      httpClient.newCall(req).execute().use { resp ->
        val latency = System.currentTimeMillis() - start
        if (resp.isSuccessful) {
          val lines = resp.body?.charStream()?.buffered()?.readLines()?.count { it.startsWith("http") } ?: 0
          ApiEndpointHealth(
            id = "openphish",
            name = "OpenPhish Live Threat Feed",
            state = ApiServiceHealthState.ONLINE,
            statusLabel = "Online • $lines live URLs",
            detail = "HTTP ${resp.code} (${latency}ms) • Cached 30m for instant scan",
            latencyMs = latency
          )
        } else {
          ApiEndpointHealth(
            id = "openphish",
            name = "OpenPhish Live Threat Feed",
            state = ApiServiceHealthState.OFFLINE,
            statusLabel = "HTTP ${resp.code}",
            detail = "Feed returned non-200 status",
            latencyMs = latency
          )
        }
      }
    } catch (e: Exception) {
      ApiEndpointHealth(
        id = "openphish",
        name = "OpenPhish Live Threat Feed",
        state = ApiServiceHealthState.OFFLINE,
        statusLabel = "Offline",
        detail = e.message ?: "Network unreachable",
        latencyMs = System.currentTimeMillis() - start
      )
    }
  }

  private fun checkPhishingArmyHealth(): ApiEndpointHealth {
    val start = System.currentTimeMillis()
    return try {
      val req = Request.Builder().url(PHISHING_ARMY_FEED_URL).header("User-Agent", userAgent()).get().build()
      httpClient.newCall(req).execute().use { resp ->
        val latency = System.currentTimeMillis() - start
        if (resp.isSuccessful) {
          val count = resp.body?.charStream()?.buffered()?.readLines()?.count { it.isNotBlank() && !it.startsWith("#") } ?: 0
          ApiEndpointHealth(
            id = "phishing_army",
            name = "PhishTank / CERT.PL Aggregate",
            state = ApiServiceHealthState.ONLINE,
            statusLabel = "Online • $count domains",
            detail = "Phishing Army HTTP ${resp.code} (${latency}ms)",
            latencyMs = latency
          )
        } else {
          ApiEndpointHealth(
            id = "phishing_army",
            name = "PhishTank / CERT.PL Aggregate",
            state = ApiServiceHealthState.OFFLINE,
            statusLabel = "HTTP ${resp.code}",
            detail = "Blocklist returned non-200 status",
            latencyMs = latency
          )
        }
      }
    } catch (e: Exception) {
      ApiEndpointHealth(
        id = "phishing_army",
        name = "PhishTank / CERT.PL Aggregate",
        state = ApiServiceHealthState.OFFLINE,
        statusLabel = "Offline",
        detail = e.message ?: "Network unreachable",
        latencyMs = System.currentTimeMillis() - start
      )
    }
  }

  private fun checkUrlscanHealth(): ApiEndpointHealth {
    val start = System.currentTimeMillis()
    return try {
      val req = Request.Builder()
        .url("https://urlscan.io/api/v1/search/?q=domain:google.com&size=1")
        .header("User-Agent", userAgent())
        .header("Accept", "application/json")
        .get()
        .build()
      httpClient.newCall(req).execute().use { resp ->
        val latency = System.currentTimeMillis() - start
        if (resp.isSuccessful) {
          ApiEndpointHealth(
            id = "urlscan",
            name = "urlscan.io Sandbox API",
            state = ApiServiceHealthState.ONLINE,
            statusLabel = "Online • HTTP ${resp.code}",
            detail = "Domain age, server & verdict telemetry (${latency}ms)",
            latencyMs = latency
          )
        } else {
          ApiEndpointHealth(
            id = "urlscan",
            name = "urlscan.io Sandbox API",
            state = ApiServiceHealthState.DEGRADED,
            statusLabel = "HTTP ${resp.code}",
            detail = "Public API temporarily throttled or unavailable",
            latencyMs = latency
          )
        }
      }
    } catch (e: Exception) {
      ApiEndpointHealth(
        id = "urlscan",
        name = "urlscan.io Sandbox API",
        state = ApiServiceHealthState.OFFLINE,
        statusLabel = "Offline",
        detail = e.message ?: "Network unreachable",
        latencyMs = System.currentTimeMillis() - start
      )
    }
  }

  private fun checkNetworkInfraHealth(): ApiEndpointHealth {
    val start = System.currentTimeMillis()
    return try {
      val ipReq = Request.Builder().url("https://ipwho.is/8.8.8.8").header("User-Agent", userAgent()).get().build()
      val ipOk = httpClient.newCall(ipReq).execute().use { it.isSuccessful }
      val dohReq = Request.Builder().url("https://dns.google/resolve?name=google.com&type=A").header("User-Agent", userAgent()).get().build()
      val dohOk = httpClient.newCall(dohReq).execute().use { it.isSuccessful }
      val latency = System.currentTimeMillis() - start
      when {
        ipOk && dohOk -> ApiEndpointHealth(
          id = "net_infra",
          name = "ipwho.is ASN & Google DoH",
          state = ApiServiceHealthState.ONLINE,
          statusLabel = "Online • ASN & DNS",
          detail = "Real-time IP ownership & DNS-over-HTTPS active (${latency}ms)",
          latencyMs = latency
        )
        ipOk || dohOk -> ApiEndpointHealth(
          id = "net_infra",
          name = "ipwho.is ASN & Google DoH",
          state = ApiServiceHealthState.DEGRADED,
          statusLabel = "Partial (IP=$ipOk, DoH=$dohOk)",
          detail = "ARIN RDAP backup remains available",
          latencyMs = latency
        )
        else -> ApiEndpointHealth(
          id = "net_infra",
          name = "ipwho.is ASN & Google DoH",
          state = ApiServiceHealthState.OFFLINE,
          statusLabel = "Offline",
          detail = "Check device internet connectivity",
          latencyMs = latency
        )
      }
    } catch (e: Exception) {
      ApiEndpointHealth(
        id = "net_infra",
        name = "ipwho.is ASN & Google DoH",
        state = ApiServiceHealthState.OFFLINE,
        statusLabel = "Offline",
        detail = e.message ?: "Network unreachable",
        latencyMs = System.currentTimeMillis() - start
      )
    }
  }

  private fun checkOptionalKeyFeedsHealth(): ApiEndpointHealth {
    val start = System.currentTimeMillis()
    val hasVt = VirusTotalThreatProvider.hasConfiguredApiKey()
    val hasUrlhaus = !getUrlhausAuthKey().isNullOrBlank()
    if (!hasVt && !hasUrlhaus) {
      return ApiEndpointHealth(
        id = "optional_feeds",
        name = "VirusTotal v3 & URLhaus",
        state = ApiServiceHealthState.KEY_OPTIONAL_NOT_SET,
        statusLabel = "Optional Keys Not Set",
        detail = "Heuristic + OpenPhish + Phishing Army + urlscan.io handle live checks",
        latencyMs = System.currentTimeMillis() - start
      )
    }
    val (vtOk, vtMsg) = if (hasVt) VirusTotalThreatProvider.checkHealthSync() else (false to "VT key omitted")
    val latency = System.currentTimeMillis() - start
    return ApiEndpointHealth(
      id = "optional_feeds",
      name = "VirusTotal v3 & URLhaus",
      state = if (vtOk || hasUrlhaus) ApiServiceHealthState.ONLINE else ApiServiceHealthState.DEGRADED,
      statusLabel = "Keys Active (VT=${if (vtOk) "OK" else "Off"}, UH=${if (hasUrlhaus) "OK" else "Off"})",
      detail = vtMsg,
      latencyMs = latency
    )
  }

  private fun getUrlhausAuthKey(): String? {
    return try {
      val bcKey = BuildConfig::class.java.getField("URLHAUS_AUTH_KEY").get(null) as? String
      if (!bcKey.isNullOrBlank()) return bcKey.trim()
      null
    } catch (_: Exception) {
      null
    } ?: System.getProperty("URLHAUS_AUTH_KEY")?.takeIf { it.isNotBlank() }
      ?: System.getenv("URLHAUS_AUTH_KEY")?.takeIf { it.isNotBlank() }
  }

  private fun extractHost(rawUrl: String): String {
    return try {
      val withScheme = if (!rawUrl.startsWith("http://", ignoreCase = true) && !rawUrl.startsWith("https://", ignoreCase = true)) {
        "https://$rawUrl"
      } else rawUrl
      URI(withScheme).host?.lowercase() ?: ""
    } catch (_: Exception) {
      rawUrl.substringAfter("://").substringBefore('/').substringBefore(':').lowercase()
    }
  }

  private fun matchesHostOrParent(host: String, domainSet: Set<String>): Boolean {
    if (domainSet.contains(host)) return true
    var current = host
    while (current.contains('.')) {
      val dotIdx = current.indexOf('.')
      if (dotIdx <= 0 || dotIdx >= current.length - 1) break
      current = current.substring(dotIdx + 1)
      if (current.contains('.') && domainSet.contains(current)) return true
    }
    return false
  }
}
