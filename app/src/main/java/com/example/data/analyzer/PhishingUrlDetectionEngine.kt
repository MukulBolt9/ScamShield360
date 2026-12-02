package com.example.data.analyzer

import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.Locale
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * Kotlin port of vaibhavbichave/Phishing-URL-Detection:
 * - Extracts the 30 UCI Phishing URL features (-1 = Phishing, 0 = Suspicious, 1 = Legitimate)
 * - Evaluates the trained 100-tree GradientBoostingClassifier exported from pickle/model.pkl
 */
data class PhishingUrlMlResult(
  val predictedClass: Int, // 1 = SAFE, -1 = PHISHING
  val phishingProbability: Double,
  val safeProbability: Double,
  val phishingScore: Int, // 0..100
  val featureVector: List<Int>,
  val triggeredIndicators: List<String>,
  val featureCoverageMode: String,
  val modelReady: Boolean
)

object PhishingUrlDetectionEngine {
  private const val TAG = "PhishingUrlMlEngine"
  private const val MODEL_RESOURCE_PATH = "/phishing_url_gbc_model.json"

  private val FEATURE_NAMES = listOf(
    "UsingIP",
    "LongURL",
    "ShortURL",
    "Symbol@",
    "Redirecting//",
    "PrefixSuffix-",
    "SubDomains",
    "HTTPS",
    "DomainRegLen",
    "Favicon",
    "NonStdPort",
    "HTTPSDomainURL",
    "RequestURL",
    "AnchorURL",
    "LinksInScriptTags",
    "ServerFormHandler",
    "InfoEmail",
    "AbnormalURL",
    "WebsiteForwarding",
    "StatusBarCust",
    "DisableRightClick",
    "UsingPopupWindow",
    "IframeRedirection",
    "AgeofDomain",
    "DNSRecording",
    "WebsiteTraffic",
    "PageRank",
    "GoogleIndex",
    "LinksPointingToPage",
    "StatsReport"
  )

  private val SHORTENER_REGEX = Regex(
    """(?:bit\.ly|goo\.gl|shorte\.st|go2l\.ink|x\.co|ow\.ly|t\.co|tinyurl|tr\.im|is\.gd|cli\.gs|yfrog\.com|migre\.me|ff\.im|tiny\.cc|url4\.eu|twit\.ac|su\.pr|twurl\.nl|snipurl\.com|short\.to|BudURL\.com|ping\.fm|post\.ly|Just\.as|bkite\.com|snipr\.com|fic\.kr|loopt\.us|doiop\.com|short\.ie|kl\.am|wp\.me|rubyurl\.com|om\.ly|to\.ly|bit\.do|lnkd\.in|db\.tt|qr\.ae|adf\.ly|bitly\.com|cur\.lv|tinyurl\.com|ity\.im|q\.gs|po\.st|bc\.vc|twitthis\.com|u\.to|j\.mp|buzurl\.com|cutt\.us|cutt\.ly|rb\.gy|shorturl\.at|u\.bb|yourls\.org|prettylinkpro\.com|scrnch\.me|filoops\.info|vzturl\.com|qr\.net|1url\.com|tweez\.me|v\.gd|link\.zip\.net)""",
    RegexOption.IGNORE_CASE
  )

  private val STATS_URL_REGEX = Regex(
    """at\.ua|usa\.cc|baltazarpresentes\.com\.br|pe\.hu|esy\.es|hol\.es|sweddy\.com|myjino\.ru|96\.lt|ow\.ly""",
    RegexOption.IGNORE_CASE
  )

  private val STATS_IP_SET = setOf(
    "146.112.61.108", "213.174.157.151", "121.50.168.88", "192.185.217.116",
    "78.46.211.158", "181.174.165.13", "46.242.145.103", "121.50.168.40",
    "83.125.22.219", "46.242.145.98", "107.151.148.44", "107.151.148.107",
    "64.70.19.203", "199.184.144.27", "107.151.148.108", "107.151.148.109",
    "119.28.52.61", "54.83.43.69", "52.69.166.231", "216.58.192.225",
    "118.184.25.86", "67.208.74.71", "23.253.126.58", "104.239.157.210",
    "175.126.123.219", "141.8.224.221", "10.10.10.10", "43.229.108.32",
    "103.232.215.140", "69.172.201.153", "216.218.185.162", "54.225.104.146",
    "103.243.24.98", "199.59.243.120", "31.170.160.61", "213.19.128.77",
    "62.113.226.131", "208.100.26.234", "195.16.127.102", "195.16.127.157",
    "34.196.13.28", "103.224.212.222", "172.217.4.225", "54.72.9.51",
    "192.64.147.141", "198.200.56.183", "23.253.164.103", "52.48.191.26",
    "52.214.197.72", "87.98.255.18", "209.99.17.27", "216.38.62.18",
    "104.130.124.96", "47.89.58.141", "54.86.225.156", "54.82.156.19",
    "37.157.192.102", "204.11.56.48", "110.34.231.42"
  )

  private class GbcTreeNode(
    val feature: Int,
    val threshold: Double,
    val left: Int,
    val right: Int,
    val leafValue: Double
  ) {
    val isLeaf: Boolean get() = left < 0
  }

  private class GbcModel(
    val initLogOdds: Double,
    val learningRate: Double,
    val trees: List<List<GbcTreeNode>>
  )

  private val loadedModel: GbcModel? by lazy { loadModelSafely() }

  private fun loadModelSafely(): GbcModel? {
    return try {
      val stream = PhishingUrlDetectionEngine::class.java.getResourceAsStream(MODEL_RESOURCE_PATH)
        ?: PhishingUrlDetectionEngine::class.java.classLoader?.getResourceAsStream("phishing_url_gbc_model.json")
      if (stream == null) {
        Log.e(TAG, "Missing $MODEL_RESOURCE_PATH on classpath")
        return null
      }
      val rawJson = stream.bufferedReader().use { it.readText() }
      val json = JSONObject(rawJson)
      val initLogOdds = json.getDouble("initLogOdds")
      val learningRate = json.getDouble("learningRate")
      val treesJson = json.getJSONArray("trees")
      val trees = ArrayList<List<GbcTreeNode>>(treesJson.length())
      for (i in 0 until treesJson.length()) {
        val nodesArr = treesJson.getJSONArray(i)
        val nodes = ArrayList<GbcTreeNode>(nodesArr.length())
        for (j in 0 until nodesArr.length()) {
          val n = nodesArr.getJSONArray(j)
          if (n.length() == 1) {
            nodes.add(GbcTreeNode(-1, 0.0, -1, -1, n.getDouble(0)))
          } else {
            nodes.add(
              GbcTreeNode(
                feature = n.getInt(0),
                threshold = n.getDouble(1),
                left = n.getInt(2),
                right = n.getInt(3),
                leafValue = 0.0
              )
            )
          }
        }
        trees.add(nodes)
      }
      GbcModel(initLogOdds = initLogOdds, learningRate = learningRate, trees = trees)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to load Phishing-URL-Detection GBC model: ${e.message}", e)
      null
    }
  }

  fun isModelReady(): Boolean = loadedModel != null

  fun getTreeCount(): Int = loadedModel?.trees?.size ?: 0

  fun classifyUrl(
    url: String,
    rawHtml: String = "",
    redirectCount: Int = 0,
    dnsResolved: Boolean = true,
    resolvedIp: String? = null,
    domainAgeDays: Int? = null,
    urlscanScanCount: Int = 0,
    isTopLegitimateDomain: Boolean = false
  ): PhishingUrlMlResult {
    val cleanUrl = TyposquattingDetector.refangUrl(url.trim())
    val features = extractFeatures(
      url = cleanUrl,
      rawHtml = rawHtml,
      redirectCount = redirectCount,
      dnsResolved = dnsResolved,
      resolvedIp = resolvedIp,
      domainAgeDays = domainAgeDays,
      urlscanScanCount = urlscanScanCount,
      isTopLegitimateDomain = isTopLegitimateDomain
    )
    return classifyFeatureVector(
      features = features,
      hasHtmlCoverage = rawHtml.isNotBlank()
    )
  }

  fun classifyFeatureVector(
    features: List<Int>,
    hasHtmlCoverage: Boolean = true
  ): PhishingUrlMlResult {
    require(features.size == 30) { "Expected 30 Phishing-URL-Detection features, got ${features.size}" }
    val model = loadedModel
    if (model == null) {
      return PhishingUrlMlResult(
        predictedClass = 1,
        phishingProbability = 0.0,
        safeProbability = 1.0,
        phishingScore = 0,
        featureVector = features,
        triggeredIndicators = emptyList(),
        featureCoverageMode = if (hasHtmlCoverage) "FULL_HTML_ML" else "FAST_URL_ML",
        modelReady = false
      )
    }

    var rawScore = model.initLogOdds
    for (tree in model.trees) {
      var idx = 0
      while (true) {
        val node = tree[idx]
        if (node.isLeaf) {
          rawScore += model.learningRate * node.leafValue
          break
        }
        val fVal = features[node.feature].toDouble()
        idx = if (fVal <= node.threshold) node.left else node.right
      }
    }

    val clamped = rawScore.coerceIn(-50.0, 50.0)
    val safeProb = 1.0 / (1.0 + exp(-clamped))
    val phishingProb = (1.0 - safeProb).coerceIn(0.0, 1.0)
    val predictedClass = if (safeProb >= 0.5) 1 else -1

    val triggered = mutableListOf<String>()
    features.forEachIndexed { idx, value ->
      if (value == -1) {
        triggered.add("${FEATURE_NAMES[idx]} (-1 High-Risk)")
      } else if (value == 0 && idx in listOf(2, 6, 13, 14, 15, 18)) {
        triggered.add("${FEATURE_NAMES[idx]} (0 Suspicious)")
      }
    }

    return PhishingUrlMlResult(
      predictedClass = predictedClass,
      phishingProbability = phishingProb,
      safeProbability = safeProb,
      phishingScore = (phishingProb * 100.0).roundToInt().coerceIn(0, 100),
      featureVector = features,
      triggeredIndicators = triggered,
      featureCoverageMode = if (hasHtmlCoverage) "FULL_HTML_ML" else "FAST_URL_ML",
      modelReady = true
    )
  }

  fun extractFeatures(
    url: String,
    rawHtml: String = "",
    redirectCount: Int = 0,
    dnsResolved: Boolean = true,
    resolvedIp: String? = null,
    domainAgeDays: Int? = null,
    urlscanScanCount: Int = 0,
    isTopLegitimateDomain: Boolean = false
  ): List<Int> {
    val parsedUri = runCatching {
      val withScheme = if (!url.startsWith("http://", ignoreCase = true) &&
        !url.startsWith("https://", ignoreCase = true)
      ) {
        "https://$url"
      } else url
      URI(withScheme)
    }.getOrNull()

    val scheme = parsedUri?.scheme?.lowercase(Locale.US) ?: ""
    val authority = parsedUri?.rawAuthority ?: ""
    val host = (parsedUri?.host ?: url.substringAfter("://").substringBefore('/').substringBefore(':'))
      .lowercase(Locale.US)
    val hostNoWww = host.removePrefix("www.")
    val port = parsedUri?.port ?: -1
    val hasHtml = rawHtml.isNotBlank()
    val htmlLower = if (hasHtml) rawHtml.lowercase(Locale.US) else ""

    // 1. UsingIP
    val isIpv4 = host.matches(Regex("^\\d{1,3}(?:\\.\\d{1,3}){3}$"))
    val isHexIp = host.matches(Regex("^0x[0-9a-f]+(?:\\.0x[0-9a-f]+)*$")) ||
      host.all { it.isDigit() } && host.isNotEmpty()
    val usingIp = if (isIpv4 || isHexIp) -1 else 1

    // 2. LongURL
    val longUrl = when {
      url.length < 54 -> 1
      url.length <= 75 -> 0
      else -> -1
    }

    // 3. ShortURL
    val shortUrl = if (SHORTENER_REGEX.containsMatchIn(hostNoWww) || SHORTENER_REGEX.containsMatchIn(url)) -1 else 1

    // 4. Symbol@
    val symbolAt = if (url.contains('@') || authority.contains('@')) -1 else 1

    // 5. Redirecting//
    val schemeOffset = url.indexOf("://").let { if (it >= 0) it + 3 else 0 }
    val redirecting = if (url.indexOf("//", startIndex = schemeOffset) >= 0) -1 else 1

    // 6. PrefixSuffix-
    val prefixSuffix = if (host.contains('-')) -1 else 1

    // 7. SubDomains (host dot count excluding www.)
    val dotCount = hostNoWww.count { it == '.' }
    val subDomains = when {
      dotCount <= 1 -> 1
      dotCount == 2 -> 0
      else -> -1
    }

    // 8. HTTPS
    val httpsFeature = if (scheme == "https") 1 else -1

    // 9. DomainRegLen (from urlscan apex age or DNS failure)
    val domainRegLen = when {
      isTopLegitimateDomain -> 1
      domainAgeDays != null -> if (domainAgeDays >= 365) 1 else -1
      !dnsResolved -> -1
      else -> 0
    }

    // 10. Favicon
    val favicon = if (hasHtml) {
      val favMatch = Regex("""<link[^>]+rel=["'][^"']*icon[^"']*["'][^>]+href=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        .find(rawHtml)
      val href = favMatch?.groupValues?.getOrNull(1)
      if (href != null && href.startsWith("http", ignoreCase = true) && !href.lowercase(Locale.US).contains(hostNoWww)) -1 else 1
    } else 1

    // 11. NonStdPort
    val nonStdPort = if (port != -1 && port != 80 && port != 443) -1 else 1

    // 12. HTTPSDomainURL ("https" token disguised inside host name)
    val httpsDomainUrl = if (host.contains("https")) -1 else 1

    // 13. RequestURL (external % across img, audio, embed, iframe)
    val requestUrl = if (hasHtml && hostNoWww.isNotBlank()) {
      val mediaSrcMatches = Regex("""<(?:img|audio|embed|iframe)\b[^>]*\bsrc=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        .findAll(rawHtml).toList()
      if (mediaSrcMatches.isEmpty()) {
        1
      } else {
        var externalCount = 0
        for (m in mediaSrcMatches) {
          val src = m.groupValues[1].lowercase(Locale.US)
          val isExternal = src.startsWith("http") && !src.contains(hostNoWww)
          if (isExternal) externalCount++
        }
        val pct = (externalCount * 100.0) / mediaSrcMatches.size
        when {
          pct < 22.0 -> 1
          pct < 61.0 -> 0
          else -> -1
        }
      }
    } else 0

    // 14. AnchorURL
    val anchorMatches = if (hasHtml) {
      Regex("""<a\b[^>]*\bhref=["']([^"']*)["']""", RegexOption.IGNORE_CASE).findAll(rawHtml).toList()
    } else emptyList()

    val anchorUrl = if (hasHtml && hostNoWww.isNotBlank()) {
      if (anchorMatches.isEmpty()) {
        0
      } else {
        var unsafe = 0
        for (m in anchorMatches) {
          val href = m.groupValues[1].trim().lowercase(Locale.US)
          val isUnsafe = href == "#" || href.startsWith("javascript:") || href.startsWith("mailto:") ||
            (href.startsWith("http") && !href.contains(hostNoWww))
          if (isUnsafe) unsafe++
        }
        val pct = (unsafe * 100.0) / anchorMatches.size
        when {
          pct < 31.0 -> 1
          pct < 67.0 -> 0
          else -> -1
        }
      }
    } else 0

    // 15. LinksInScriptTags
    val linksInScriptTags = if (hasHtml && hostNoWww.isNotBlank()) {
      val tagUrls = mutableListOf<String>()
      Regex("""<link\b[^>]*\bhref=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        .findAll(rawHtml).forEach { tagUrls.add(it.groupValues[1].lowercase(Locale.US)) }
      Regex("""<script\b[^>]*\bsrc=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        .findAll(rawHtml).forEach { tagUrls.add(it.groupValues[1].lowercase(Locale.US)) }
      if (tagUrls.isEmpty()) {
        1
      } else {
        var externalCount = 0
        for (src in tagUrls) {
          if (src.startsWith("http") && !src.contains(hostNoWww)) externalCount++
        }
        val pct = (externalCount * 100.0) / tagUrls.size
        when {
          pct < 17.0 -> 1
          pct < 81.0 -> 0
          else -> -1
        }
      }
    } else 0

    // 16. ServerFormHandler
    val serverFormHandler = if (hasHtml) {
      val forms = Regex("""<form\b[^>]*\baction=["']([^"']*)["']""", RegexOption.IGNORE_CASE)
        .findAll(rawHtml).toList()
      when {
        forms.isEmpty() -> {
          val hasBlankForm = htmlLower.contains("<form") && (htmlLower.contains("action=\"\"") || htmlLower.contains("action=''"))
          if (hasBlankForm) -1 else 1
        }
        else -> {
          var worst = 1
          for (f in forms) {
            val act = f.groupValues[1].trim().lowercase(Locale.US)
            if (act.isEmpty() || act == "about:blank" || act == "#") {
              worst = -1
              break
            } else if (act.startsWith("http") && hostNoWww.isNotBlank() && !act.contains(hostNoWww)) {
              worst = minOf(worst, 0)
            }
          }
          worst
        }
      }
    } else 1

    // 17. InfoEmail
    val infoEmail = if (hasHtml && (htmlLower.contains("mailto:") || htmlLower.contains("mail("))) -1 else 1

    // 18. AbnormalURL
    val abnormalUrl = if (!dnsResolved || (usingIp == -1)) -1 else 1

    // 19. WebsiteForwarding
    val websiteForwarding = when {
      redirectCount <= 1 -> 1
      redirectCount <= 4 -> 0
      else -> -1
    }

    // 20. StatusBarCust
    val statusBarCust = if (hasHtml && Regex("""onmouseover\s*=.*window\.status""", RegexOption.IGNORE_CASE).containsMatchIn(rawHtml)) -1 else 1

    // 21. DisableRightClick
    val disableRightClick = if (hasHtml && Regex("""event\.button\s*==\s*2|oncontextmenu\s*=\s*["']return false""", RegexOption.IGNORE_CASE).containsMatchIn(rawHtml)) -1 else 1

    // 22. UsingPopupWindow
    val usingPopupWindow = if (hasHtml && Regex("""\b(?:alert|prompt)\s*\(""", RegexOption.IGNORE_CASE).containsMatchIn(rawHtml)) -1 else 1

    // 23. IframeRedirection
    val iframeRedirection = if (hasHtml && Regex("""<iframe\b[^>]*frameborder\s*=\s*["']?0""", RegexOption.IGNORE_CASE).containsMatchIn(rawHtml)) -1 else 1

    // 24. AgeofDomain
    val ageOfDomain = when {
      isTopLegitimateDomain -> 1
      domainAgeDays != null -> if (domainAgeDays >= 180) 1 else -1
      !dnsResolved -> -1
      else -> 0
    }

    // 25. DNSRecording
    val dnsRecording = if (dnsResolved) 1 else -1

    // 26. WebsiteTraffic
    val websiteTraffic = when {
      isTopLegitimateDomain || urlscanScanCount >= 10 -> 1
      urlscanScanCount >= 1 -> 0
      !dnsResolved -> -1
      else -> 0
    }

    // 27. PageRank
    val pageRank = when {
      isTopLegitimateDomain || urlscanScanCount >= 10 -> 1
      !dnsResolved -> -1
      else -> 0
    }

    // 28. GoogleIndex
    val googleIndex = if (isTopLegitimateDomain || dnsResolved || urlscanScanCount >= 1) 1 else -1

    // 29. LinksPointingToPage
    val linksPointingToPage = if (hasHtml) {
      val anchorCount = anchorMatches.size
      val hasPasswordForm = htmlLower.contains("type=\"password\"") || htmlLower.contains("type='password'")
      when {
        anchorCount == 0 && hasPasswordForm -> -1
        anchorCount <= 2 -> 0
        else -> 1
      }
    } else 0

    // 30. StatsReport
    val statsReport = if (
      STATS_URL_REGEX.containsMatchIn(url) ||
      (resolvedIp != null && STATS_IP_SET.contains(resolvedIp))
    ) -1 else 1

    return listOf(
      usingIp,
      longUrl,
      shortUrl,
      symbolAt,
      redirecting,
      prefixSuffix,
      subDomains,
      httpsFeature,
      domainRegLen,
      favicon,
      nonStdPort,
      httpsDomainUrl,
      requestUrl,
      anchorUrl,
      linksInScriptTags,
      serverFormHandler,
      infoEmail,
      abnormalUrl,
      websiteForwarding,
      statusBarCust,
      disableRightClick,
      usingPopupWindow,
      iframeRedirection,
      ageOfDomain,
      dnsRecording,
      websiteTraffic,
      pageRank,
      googleIndex,
      linksPointingToPage,
      statsReport
    )
  }
}
