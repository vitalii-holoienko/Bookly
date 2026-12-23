package io.github.vitaliiholoienko.booklytics.data.remote.openlibrary

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val BASE_URL = "https://openlibrary.org"

// Ask only for the fields we use: smaller responses, faster parsing.
private const val SEARCH_FIELDS = "key,title,author_name,cover_i,first_publish_year,number_of_pages_median"

/**
 * Open Library — free, no API key. Docs: https://openlibrary.org/developers/api
 *
 * Ktor calls are main-safe: the network and JSON parsing run on Ktor's own threads,
 * so these suspend functions can be called from viewModelScope without withContext(IO).
 */
class OpenLibraryApi(private val client: HttpClient) {

    /** What Open Library readers are opening most in the given [period]. */
    suspend fun trending(period: TrendingPeriod, limit: Int = 20): List<OlWorkDto> =
        client.get("$BASE_URL/trending/${period.path}.json") {
            parameter("limit", limit)
        }.body<OlTrendingResponse>().works

    /** Best-rated works for a subject, e.g. "fiction", "mystery", "science_fiction". */
    suspend fun bySubject(subject: String, limit: Int = 20): List<OlWorkDto> =
        client.get("$BASE_URL/search.json") {
            parameter("subject", subject)
            parameter("sort", "rating")
            parameter("limit", limit)
            parameter("fields", SEARCH_FIELDS)
        }.body<OlSearchResponse>().docs
}

enum class TrendingPeriod(val path: String) { Daily("daily"), Weekly("weekly"), Monthly("monthly"), Yearly("yearly") }

// --- DTOs: the exact JSON shape Open Library returns. Never used outside the data layer. ---

@Serializable
data class OlTrendingResponse(
    val works: List<OlWorkDto> = emptyList(),
)

@Serializable
data class OlSearchResponse(
    val docs: List<OlWorkDto> = emptyList(),
)

/** Trending and search return works in the same shape, so one DTO serves both. */
@Serializable
data class OlWorkDto(
    val key: String,                                         // "/works/OL45804W"
    val title: String,
    @SerialName("author_name") val authorNames: List<String> = emptyList(),
    @SerialName("cover_i") val coverId: Long? = null,
    @SerialName("first_publish_year") val firstPublishYear: Int? = null,
    @SerialName("number_of_pages_median") val pagesMedian: Int? = null,
)
