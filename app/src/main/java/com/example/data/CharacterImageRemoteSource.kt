package com.example.data

import android.util.Log
import com.example.model.AlbumType
import com.example.model.CardDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class RemoteCharacterCandidate(
    val anilistId: Int?,
    val names: List<String>,
    val imageUrl: String,
    val albumHint: AlbumType? = null
)

class CharacterImageRemoteSource(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {

    suspend fun fetchMissingCharacterImages(
        cards: List<CardDefinition>
    ): Map<String, String> = withContext(Dispatchers.IO) {
        if (cards.isEmpty()) return@withContext emptyMap()

        val resolved = mutableMapOf<String, String>()
        val candidates = mutableListOf<RemoteCharacterCandidate>()

        val needsOnePiece = cards.any { it.album == AlbumType.ONE_PIECE }
        val needsJojo = cards.any { it.album == AlbumType.JOJO }

        // 1. Fetch One Piece top characters in safe 25-item pages
        if (needsOnePiece) {
            runCatching {
                fetchAniListBatch(
                    query = """
                        query {
                          op1: Media(id: 21, type: ANIME) {
                            characters(sort: FAVOURITES_DESC, page: 1, perPage: 25) {
                              nodes { id name { full alternative } image { large } }
                            }
                          }
                          op2: Media(id: 21, type: ANIME) {
                            characters(sort: FAVOURITES_DESC, page: 2, perPage: 25) {
                              nodes { id name { full alternative } image { large } }
                            }
                          }
                        }
                    """.trimIndent(),
                    candidatesOut = candidates,
                    directResolvedOut = resolved
                )
            }.onFailure { Log.w(TAG, "AniList OP pages 1-2 failed", it) }

            resolved.putAll(matchCardsFromCandidates(cards.filter { it.id !in resolved }, candidates))

            if (cards.any { it.album == AlbumType.ONE_PIECE && it.id !in resolved }) {
                runCatching {
                    fetchAniListBatch(
                        query = """
                            query {
                              op3: Media(id: 21, type: ANIME) {
                                characters(sort: FAVOURITES_DESC, page: 3, perPage: 25) {
                                  nodes { id name { full alternative } image { large } }
                                }
                              }
                              op4: Media(id: 21, type: ANIME) {
                                characters(sort: FAVOURITES_DESC, page: 4, perPage: 25) {
                                  nodes { id name { full alternative } image { large } }
                                }
                              }
                            }
                        """.trimIndent(),
                        candidatesOut = candidates,
                        directResolvedOut = resolved
                    )
                }.onFailure { Log.w(TAG, "AniList OP pages 3-4 failed", it) }
            }
        }

        // 2. Fetch JoJo's Parts 1-7 in two clean batches
        if (needsJojo) {
            runCatching {
                fetchAniListBatch(
                    query = """
                        query {
                          jj12: Media(id: 14719, type: ANIME) {
                            characters(sort: FAVOURITES_DESC, page: 1, perPage: 20) {
                              nodes { id name { full alternative } image { large } }
                            }
                          }
                          jj3a: Media(id: 20474, type: ANIME) {
                            characters(sort: FAVOURITES_DESC, page: 1, perPage: 20) {
                              nodes { id name { full alternative } image { large } }
                            }
                          }
                          jj4: Media(id: 21450, type: ANIME) {
                            characters(sort: FAVOURITES_DESC, page: 1, perPage: 20) {
                              nodes { id name { full alternative } image { large } }
                            }
                          }
                        }
                    """.trimIndent(),
                    candidatesOut = candidates,
                    directResolvedOut = resolved
                )
            }.onFailure { Log.w(TAG, "AniList JoJo batch A failed", it) }

            runCatching {
                fetchAniListBatch(
                    query = """
                        query {
                          jj5: Media(id: 102883, type: ANIME) {
                            characters(sort: FAVOURITES_DESC, page: 1, perPage: 20) {
                              nodes { id name { full alternative } image { large } }
                            }
                          }
                          jj6: Media(id: 131942, type: ANIME) {
                            characters(sort: FAVOURITES_DESC, page: 1, perPage: 20) {
                              nodes { id name { full alternative } image { large } }
                            }
                          }
                          jj7: Media(id: 31706, type: MANGA) {
                            characters(sort: FAVOURITES_DESC, page: 1, perPage: 20) {
                              nodes { id name { full alternative } image { large } }
                            }
                          }
                        }
                    """.trimIndent(),
                    candidatesOut = candidates,
                    directResolvedOut = resolved
                )
            }.onFailure { Log.w(TAG, "AniList JoJo batch B failed", it) }
        }

        resolved.putAll(matchCardsFromCandidates(cards.filter { it.id !in resolved }, candidates))

        // 3. Direct AniList Character(id: ...) lookup for any remaining cards that have verified IDs
        val remainingDirectIds = cards.filter { it.id !in resolved && it.anilistId != null }
        if (remainingDirectIds.isNotEmpty()) {
            runCatching {
                val query = buildString {
                    append("query {\n")
                    remainingDirectIds.forEach { card ->
                        val alias = "card_${card.id.replace("-", "_")}"
                        append("$alias: Character(id: ${card.anilistId}) { id name { full alternative } image { large } }\n")
                    }
                    append("}")
                }
                fetchAniListBatch(query, candidates, resolved)
            }.onFailure { Log.w(TAG, "AniList direct ID batch failed", it) }
        }

        // 4. Jikan API v4 fallback for One Piece (covers all characters like Buggy, Roger, Yamato)
        val remainingOp = cards.filter { it.album == AlbumType.ONE_PIECE && it.id !in resolved }
        if (remainingOp.isNotEmpty()) {
            runCatching {
                val jikanOp = fetchJikanCharacters(
                    url = "https://api.jikan.moe/v4/anime/21/characters",
                    albumHint = AlbumType.ONE_PIECE
                )
                resolved.putAll(matchCardsFromCandidates(remainingOp, jikanOp))
            }.onFailure { Log.w(TAG, "Jikan One Piece fallback failed", it) }
        }

        // 5. Jikan API v4 fallback for any remaining JoJo's cards
        val remainingJojo = cards.filter { it.album == AlbumType.JOJO && it.id !in resolved }
        if (remainingJojo.isNotEmpty()) {
            val jojoJikanUrls = listOf(
                "https://api.jikan.moe/v4/anime/14719/characters",
                "https://api.jikan.moe/v4/anime/20899/characters",
                "https://api.jikan.moe/v4/anime/31933/characters",
                "https://api.jikan.moe/v4/anime/37991/characters",
                "https://api.jikan.moe/v4/anime/48661/characters",
                "https://api.jikan.moe/v4/manga/1706/characters"
            )
            val jojoCandidates = mutableListOf<RemoteCharacterCandidate>()
            for (url in jojoJikanUrls) {
                if (cards.none { it.album == AlbumType.JOJO && it.id !in resolved }) break
                runCatching {
                    jojoCandidates.addAll(fetchJikanCharacters(url, AlbumType.JOJO))
                    resolved.putAll(
                        matchCardsFromCandidates(
                            cards.filter { it.album == AlbumType.JOJO && it.id !in resolved },
                            jojoCandidates
                        )
                    )
                }.onFailure { Log.w(TAG, "Jikan JoJo fallback failed for $url", it) }
                delay(360L)
            }
        }

        // 6. Final targeted AniList name search fallback for any single stubborn card
        val stillMissing = cards.filter { it.id !in resolved }
        if (stillMissing.isNotEmpty()) {
            runCatching {
                fetchAniListSearchFallback(stillMissing, resolved)
            }.onFailure { Log.w(TAG, "AniList search fallback failed", it) }
        }

        resolved
    }

    suspend fun fetchOfficialLogos(
        missingLogoKeys: Set<String>
    ): Map<String, String> = withContext(Dispatchers.IO) {
        if (missingLogoKeys.isEmpty()) return@withContext emptyMap()
        val resolved = mutableMapOf<String, String>()
        runCatching {
            val url = "https://commons.wikimedia.org/w/api.php" +
                "?action=query" +
                "&titles=File:One%20piece%20logo.svg|File:JoJo%27s%20Bizarre%20Adventure%20logo%20English.svg|File:JoJo%27s%20Bizarre%20Adventure%20logo.svg" +
                "&prop=imageinfo&iiprop=url&iiurlwidth=700&format=json"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", APP_USER_AGENT)
                .header("Accept", "application/json")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "Wikimedia API HTTP ${response.code}")
                    return@use
                }
                val body = response.body?.string() ?: return@use
                val parsed = parseWikimediaLogoResponse(body)
                for (key in missingLogoKeys) {
                    parsed[key]?.let { resolved[key] = it }
                }
            }
        }.onFailure { err ->
            Log.w(TAG, "Wikimedia logo fetch failed", err)
        }
        resolved
    }

    private fun fetchAniListBatch(
        query: String,
        candidatesOut: MutableList<RemoteCharacterCandidate>,
        directResolvedOut: MutableMap<String, String>
    ) {
        val data = postAniListGraphQl(query) ?: return
        val keys = data.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val obj = data.optJSONObject(key) ?: continue
            if (key.startsWith("card_")) {
                val cardId = key.removePrefix("card_").replace("_", "-")
                val imageUrl = obj.optJSONObject("image")?.optString("large").orEmpty()
                if (isValidCharacterImageUrl(imageUrl)) {
                    directResolvedOut[cardId] = imageUrl
                }
            } else {
                val albumHint = when {
                    key.startsWith("op") -> AlbumType.ONE_PIECE
                    key.startsWith("jj") -> AlbumType.JOJO
                    else -> null
                }
                val nodes = obj.optJSONObject("characters")?.optJSONArray("nodes") ?: continue
                for (i in 0 until nodes.length()) {
                    val node = nodes.optJSONObject(i) ?: continue
                    parseAniListCharacterNode(node, albumHint)?.let { candidatesOut.add(it) }
                }
            }
        }
    }

    private fun fetchAniListSearchFallback(
        missingCards: List<CardDefinition>,
        resolvedOut: MutableMap<String, String>
    ) {
        val query = buildString {
            append("query {\n")
            missingCards.forEachIndexed { idx, card ->
                val searchTerm = (card.anilistNames.firstOrNull() ?: card.name).replace("\"", "\\\"")
                append("s$idx: Character(search: \"$searchTerm\", sort: FAVOURITES_DESC) { id name { full alternative } image { large } }\n")
            }
            append("}")
        }
        val data = postAniListGraphQl(query) ?: return
        missingCards.forEachIndexed { idx, card ->
            val node = data.optJSONObject("s$idx") ?: return@forEachIndexed
            val imageUrl = node.optJSONObject("image")?.optString("large").orEmpty()
            if (isValidCharacterImageUrl(imageUrl)) {
                resolvedOut[card.id] = imageUrl
            }
        }
    }

    private fun postAniListGraphQl(query: String): JSONObject? {
        val payload = JSONObject().put("query", query).toString()
        val request = Request.Builder()
            .url(ANILIST_URL)
            .header("User-Agent", APP_USER_AGENT)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        client.newCall(request).execute().use { response ->
            val body = response.body?.string()
            if (!response.isSuccessful) {
                Log.w(TAG, "AniList HTTP ${response.code}: ${body?.take(240)}")
            }
            if (body.isNullOrBlank()) return null
            return runCatching { JSONObject(body).optJSONObject("data") }.getOrNull()
        }
    }

    private fun fetchJikanCharacters(
        url: String,
        albumHint: AlbumType
    ): List<RemoteCharacterCandidate> {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", APP_USER_AGENT)
            .header("Accept", "application/json")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "Jikan HTTP ${response.code} for $url")
                return emptyList()
            }
            val body = response.body?.string() ?: return emptyList()
            val dataArray = JSONObject(body).optJSONArray("data") ?: return emptyList()
            val result = ArrayList<RemoteCharacterCandidate>(dataArray.length())
            for (i in 0 until dataArray.length()) {
                val entry = dataArray.optJSONObject(i) ?: continue
                val character = entry.optJSONObject("character") ?: continue
                val rawName = character.optString("name")
                val images = character.optJSONObject("images")
                val jpgUrl = images?.optJSONObject("jpg")?.optString("image_url").orEmpty()
                val webpUrl = images?.optJSONObject("webp")?.optString("image_url").orEmpty()
                // Prefer JPG for widest Android compatibility
                val bestUrl = if (isValidCharacterImageUrl(jpgUrl)) jpgUrl else webpUrl
                if (rawName.isNotBlank() && isValidCharacterImageUrl(bestUrl)) {
                    val names = buildList {
                        add(rawName)
                        if (rawName.contains(",")) {
                            val parts = rawName.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                            if (parts.size == 2) {
                                add("${parts[1]} ${parts[0]}")
                            }
                        }
                    }
                    result.add(
                        RemoteCharacterCandidate(
                            anilistId = null,
                            names = names,
                            imageUrl = bestUrl,
                            albumHint = albumHint
                        )
                    )
                }
            }
            return result
        }
    }

    private fun parseAniListCharacterNode(
        node: JSONObject,
        albumHint: AlbumType?
    ): RemoteCharacterCandidate? {
        val imageUrl = node.optJSONObject("image")?.optString("large").orEmpty()
        if (!isValidCharacterImageUrl(imageUrl)) return null
        val id = node.optInt("id", -1).takeIf { it > 0 }
        val nameObj = node.optJSONObject("name")
        val fullName = nameObj?.optString("full").orEmpty()
        val altArray: JSONArray? = nameObj?.optJSONArray("alternative")
        val names = buildList {
            if (fullName.isNotBlank()) add(fullName)
            if (altArray != null) {
                for (i in 0 until altArray.length()) {
                    val alt = altArray.optString(i)
                    if (alt.isNotBlank()) add(alt)
                }
            }
        }
        if (names.isEmpty()) return null
        return RemoteCharacterCandidate(
            anilistId = id,
            names = names,
            imageUrl = imageUrl,
            albumHint = albumHint
        )
    }

    companion object {
        private const val TAG = "CharImgRemote"
        private const val ANILIST_URL = "https://graphql.anilist.co"
        const val APP_USER_AGENT = "SobresTcgAndroidApp/1.0 (https://github.com/android)"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        const val LOGO_ONE_PIECE_KEY = "LOGO_ONE_PIECE"
        const val LOGO_JOJO_KEY = "LOGO_JOJO"
        val ALL_LOGO_KEYS = listOf(LOGO_ONE_PIECE_KEY, LOGO_JOJO_KEY)

        fun parseWikimediaLogoResponse(jsonBody: String): Map<String, String> {
            val result = mutableMapOf<String, String>()
            val root = JSONObject(jsonBody)
            val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return result
            val keys = pages.keys()
            var jojoEnglishUrl: String? = null
            var jojoFallbackUrl: String? = null
            while (keys.hasNext()) {
                val pageId = keys.next()
                val page = pages.optJSONObject(pageId) ?: continue
                val title = page.optString("title")
                val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                val thumbUrl = info.optString("thumburl").ifBlank { info.optString("url") }
                if (!thumbUrl.startsWith("http")) continue
                when {
                    title.contains("One piece logo", ignoreCase = true) -> {
                        result[LOGO_ONE_PIECE_KEY] = thumbUrl
                    }
                    title.contains("English", ignoreCase = true) -> {
                        jojoEnglishUrl = thumbUrl
                    }
                    title.contains("JoJo", ignoreCase = true) -> {
                        jojoFallbackUrl = thumbUrl
                    }
                }
            }
            (jojoEnglishUrl ?: jojoFallbackUrl)?.let { result[LOGO_JOJO_KEY] = it }
            return result
        }

        fun isValidCharacterImageUrl(url: String): Boolean {
            if (url.isBlank() || !url.startsWith("http")) return false
            val lower = url.lowercase()
            return !lower.contains("default.jpg") && !lower.contains("questionmark")
        }

        fun normalizeCharacterName(raw: String): String {
            return raw.lowercase()
                .replace(".", " ")
                .replace("-", " ")
                .replace("'", "")
                .replace(",", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun matchCardsFromCandidates(
            cards: List<CardDefinition>,
            candidates: List<RemoteCharacterCandidate>
        ): Map<String, String> {
            if (cards.isEmpty() || candidates.isEmpty()) return emptyMap()
            val resolved = mutableMapOf<String, String>()

            for (card in cards) {
                val scopedCandidates = candidates.filter {
                    it.albumHint == null || it.albumHint == card.album
                }

                // 1. Exact AniList ID match
                val byId = card.anilistId?.let { targetId ->
                    scopedCandidates.firstOrNull { it.anilistId == targetId }
                        ?: candidates.firstOrNull { it.anilistId == targetId }
                }
                if (byId != null) {
                    resolved[card.id] = byId.imageUrl
                    continue
                }

                // 2. Normalized name variants match
                val targets = (card.anilistNames + card.name)
                    .map(::normalizeCharacterName)
                    .filter { it.isNotBlank() }
                    .toSet()

                val byExactName = scopedCandidates.firstOrNull { candidate ->
                    candidate.names.any { normalizeCharacterName(it) in targets }
                }
                if (byExactName != null) {
                    resolved[card.id] = byExactName.imageUrl
                }
            }
            return resolved
        }
    }
}
