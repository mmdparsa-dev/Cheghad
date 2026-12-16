package com.mmdparsadev.cheghad.data.repository

import android.text.Html
import android.util.Xml
import com.mmdparsadev.cheghad.data.models.NewsAgency
import com.mmdparsadev.cheghad.data.models.NewsArticle
import com.mmdparsadev.cheghad.data.models.NewsCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class NewsRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    companion object {
        val AGENCIES = listOf(
            NewsAgency(
                "fars",
                "خبرگزاری فارس",
                "Fars News",
                "https://www.farsnews.ir/rss/economy",
                "https://www.farsnews.ir",
                0xFF16A085
            ),
            NewsAgency(
                "irna",
                "خبرگزاری ایرنا",
                "IRNA",
                "https://www.irna.ir/rss/tp/20",
                "https://www.irna.ir",
                0xFF2A5298
            ),
            NewsAgency(
                "yjc",
                "باشگاه خبرنگاران جوان",
                "YJC",
                "https://www.yjc.ir/fa/rss/3",
                "https://www.yjc.ir",
                0xFFE67E22
            ),
            NewsAgency(
                "isna",
                "خبرگزاری ایسنا",
                "ISNA",
                "https://www.isna.ir/rss/tp/14",
                "https://www.isna.ir",
                0xFF0072BC
            ),
            NewsAgency(
                "tasnim",
                "خبرگزاری تسنیم",
                "Tasnim",
                "https://www.tasnimnews.ir/fa/rss/feed/0/7/0/",
                "https://www.tasnimnews.ir",
                0xFF0088CC
            ),
            NewsAgency(
                "bbc",
                "بی‌بی‌سی فارسی",
                "BBC Persian",
                "https://feeds.bbci.co.uk/persian/rss.xml",
                "https://www.bbc.com/persian",
                0xFFBB1919
            ),
            NewsAgency(
                "mehr",
                "خبرگزاری مهر",
                "Mehr News",
                "https://www.mehrnews.com/rss/tp/25",
                "https://www.mehrnews.com",
                0xFFC0392B
            ),
            NewsAgency(
                "ilna",
                "خبرگزاری ایلنا",
                "ILNA",
                "https://www.ilna.ir/fa/rss/3",
                "https://www.ilna.ir",
                0xFF8E44AD
            ),
            NewsAgency(
                "moj",
                "خبرگزاری موج",
                "Moj News",
                "https://www.mojnews.com/fa/rss/allnews",
                "https://www.mojnews.com",
                0xFF2980B9
            ),
            NewsAgency(
                "tabnak",
                "تابناک",
                "Tabnak",
                "https://www.tabnak.ir/fa/rss/allnews",
                "https://www.tabnak.ir",
                0xFFD35400
            ),
            NewsAgency(
                "khabaronline",
                "خبرآنلاین",
                "Khabar Online",
                "https://www.khabaronline.ir/rss/tp/11",
                "https://www.khabaronline.ir",
                0xFF27AE60
            ),
            NewsAgency(
                "borna",
                "خبرگزاری برنا",
                "Borna News",
                "https://www.borna.news/fa/rss/allnews",
                "https://www.borna.news",
                0xFFF39C12
            ),
            NewsAgency(
                "ana",
                "خبرگزاری آنا",
                "ANA News",
                "https://ana.ir/fa/rss/allnews",
                "https://ana.ir",
                0xFF16A085
            ),
            NewsAgency(
                "alef",
                "سایت خبری الف",
                "Alef",
                "https://www.alef.ir/rss/allnews",
                "https://www.alef.ir",
                0xFF34495E
            ),
            NewsAgency(
                "irib",
                "خبرگزاری صداوسیما",
                "IRIB News",
                "https://www.iribnews.ir/fa/rss/allnews",
                "https://www.iribnews.ir",
                0xFF005A9C
            ),
            NewsAgency(
                "sputnik",
                "اسپوتنیک فارسی",
                "Sputnik",
                "https://spnfa.ir/export/rss2/archive/index.xml",
                "https://spnfa.ir",
                0xFFE74C3C
            ),
            NewsAgency(
                "independent",
                "ایندیپندنت فارسی",
                "Independent Persian",
                "https://www.independentpersian.com/rss.xml",
                "https://www.independentpersian.com",
                0xFF2C3E50
            ),
            NewsAgency(
                "voa",
                "صدای آمریکا",
                "VOA Persian",
                $$"https://ir.voanews.com/api/z$g_pve-v_",
                "https://ir.voanews.com",
                0xFF1A5276
            ),
            NewsAgency(
                "donya",
                "دنیای اقتصاد",
                "Donya-e-Eqtesad",
                "https://donya-e-eqtesad.com/rss/all",
                "https://donya-e-eqtesad.com",
                0xFF00A859
            ),
            NewsAgency(
                "tgju",
                "شبکه طلا و ارز",
                "TGJU",
                "https://www.tgju.org/news/rss",
                "https://www.tgju.org",
                0xFFD4AF37
            )
        )
    }

    suspend fun fetchLiveNews(
        disabledAgencies: Set<String> = emptySet(),
        isNewsEnabled: Boolean = true
    ): List<NewsArticle> = withContext(Dispatchers.IO) {
        if (!isNewsEnabled) return@withContext emptyList()

        val activeAgencies = AGENCIES.filter { it.id !in disabledAgencies }
        if (activeAgencies.isEmpty()) return@withContext emptyList()

        val fetchedList = coroutineScope {
            activeAgencies.map { agency ->
                async {
                    try {
                        val request = Request.Builder()
                            .url(agency.rssUrl)
                            .header(
                                "User-Agent",
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                            )
                            .header("Accept", "application/rss+xml, application/xml, text/xml, */*")
                            .build()

                        client.newCall(request).execute().use { response ->
                            if (!response.isSuccessful) return@async emptyList()
                            val xmlData = response.body.string()
                            if (xmlData.isNotEmpty()) parseRssFeed(xmlData, agency) else emptyList()
                        }
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll().flatten()
        }

        fetchedList
            .distinctBy { it.title.trim() }
            .sortedByDescending { it.pubTimestamp }
    }

    private fun parseDateToMillis(dateStr: String): Long {
        if (dateStr.isBlank()) return System.currentTimeMillis()
        val trimmed = dateStr.trim()
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss zzz" to false,
            "EEE, dd MMM yyyy HH:mm:ss Z" to false,
            "yyyy-MM-dd'T'HH:mm:ss'Z'" to true,
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" to true,
            "yyyy-MM-dd'T'HH:mm:ssXXX" to false,
            "yyyy-MM-dd HH:mm:ss" to false
        )
        for ([pattern, isUtc] in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (isUtc) sdf.timeZone = TimeZone.getTimeZone("UTC")
                val date = sdf.parse(trimmed)
                if (date != null) return date.time
            } catch (_: Exception) {
            }
        }
        return System.currentTimeMillis()
    }

    private fun parseRssFeed(xmlData: String, agency: NewsAgency): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()
        try {
            val parser: XmlPullParser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(StringReader(xmlData))

            var eventType = parser.eventType
            var currentTitle = ""
            var currentLink = ""
            var currentDesc = ""
            var currentPubDate = ""
            var currentImgUrl: String? = null
            var insideItem = false

            val imgRegex = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)

            while (eventType != XmlPullParser.END_DOCUMENT) {
                val name = parser.name ?: ""
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        if (name.equals("item", ignoreCase = true) || name.equals(
                                "entry",
                                ignoreCase = true
                            )
                        ) {
                            insideItem = true
                            currentTitle = ""
                            currentLink = ""
                            currentDesc = ""
                            currentPubDate = ""
                            currentImgUrl = null
                        } else if (insideItem) {
                            when (name.lowercase(Locale.US)) {
                                "title" -> currentTitle = readElementText(parser)
                                "link" -> {
                                    val href = parser.getAttributeValue(null, "href")
                                    currentLink =
                                        if (!href.isNullOrEmpty()) href else readElementText(parser)
                                }

                                "description", "summary", "content" -> {
                                    val rawDesc = readElementText(parser)
                                    if (currentDesc.isEmpty()) currentDesc = rawDesc
                                    if (currentImgUrl == null) {
                                        currentImgUrl = imgRegex.find(rawDesc)?.groupValues?.get(1)
                                    }
                                }

                                "pubdate", "published", "updated" -> currentPubDate =
                                    readElementText(parser)

                                "enclosure", "media:content", "media:thumbnail" -> {
                                    val url = parser.getAttributeValue(null, "url")
                                    if (!url.isNullOrEmpty()) currentImgUrl = url
                                }
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        if ((name.equals("item", ignoreCase = true) || name.equals(
                                "entry",
                                ignoreCase = true
                            )) && insideItem
                        ) {
                            insideItem = false
                            val cleanTitle = cleanHtml(currentTitle)
                            val cleanDesc = cleanHtml(currentDesc)
                            if (cleanTitle.length > 5) {
                                val resolvedLink = currentLink.trim().ifEmpty { agency.websiteUrl }
                                val parsedTs = parseDateToMillis(currentPubDate)
                                articles.add(
                                    NewsArticle(
                                        id = buildArticleId(agency.id, resolvedLink, cleanTitle),
                                        title = cleanTitle,
                                        summary = if (cleanDesc.length > 180) cleanDesc.take(180) + "..." else cleanDesc,
                                        agency = agency,
                                        pubDate = currentPubDate,
                                        timeAgo = "",
                                        category = categorizeNews(cleanTitle, cleanDesc),
                                        link = resolvedLink,
                                        imageUrl = currentImgUrl,
                                        pubTimestamp = parsedTs
                                    )
                                )
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
        }
        return articles
    }

    private fun buildArticleId(agencyId: String, link: String, title: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$agencyId|$link|$title".toByteArray(Charsets.UTF_8))
        val hex = digest.take(8).joinToString("") { "%02x".format(it) }
        return "${agencyId}_$hex"
    }

    private fun readElementText(parser: XmlPullParser): String {
        val result = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (parser.next()) {
                XmlPullParser.START_TAG -> depth++
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> result.append(parser.text)
                XmlPullParser.END_DOCUMENT -> break
            }
        }
        return result.toString()
    }

    private fun cleanHtml(htmlStr: String): String {
        val stripped = htmlStr.replace(Regex("<[^>]*>"), " ")
        return runCatching {
            Html.fromHtml(stripped, Html.FROM_HTML_MODE_LEGACY).toString()
        }.getOrElse { stripped }
            .replace('\u00A0', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun categorizeNews(title: String, desc: String): NewsCategory {
        val text = "$title $desc".lowercase(Locale.ROOT)
        return when {
            text.contains("طلا") || text.contains("سکه") || text.contains("دلار") || text.contains("ارز") || text.contains(
                "یورو"
            ) -> NewsCategory.CurrencyGold

            text.contains("بورس") || text.contains("سهام") || text.contains("شاخص") || text.contains(
                "فرابورس"
            ) -> NewsCategory.Bourse

            text.contains("بیت کوین") || text.contains("کریپتو") || text.contains("اتریوم") || text.contains(
                "بلاکچین"
            ) -> NewsCategory.Crypto

            text.contains("تحریم") || text.contains("آمریکا") || text.contains("سازمان ملل") || text.contains(
                "مذاکرات"
            ) || text.contains("بین‌الملل") -> NewsCategory.World

            else -> NewsCategory.Economic
        }
    }
}
