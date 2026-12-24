package io.github.vitaliiholoienko.booklytics.data.remote.openlibrary

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

private const val BASE_URL = "https://openlibrary.org"
private const val LIST_FIELDS = "key,title,author_name,cover_i,first_publish_year,number_of_pages_median"
private const val DETAIL_FIELDS = "$LIST_FIELDS,subject,description,series_key,series_name,series_position"
private const val SERIES_FIELDS = "$LIST_FIELDS,series_key,series_position"

class OpenLibraryApi(private val client: HttpClient) {

    suspend fun trending(period: TrendingPeriod, limit: Int = 20): List<OlWorkDto> =
        client.get("$BASE_URL/trending/${period.path}.json") {
            parameter("limit", limit)
        }.body<OlTrendingResponse>().works

    suspend fun search(
        sort: SearchSort,
        subject: String? = null,
        query: String? = null,
        limit: Int = 20,
    ): List<OlWorkDto> =
        client.get("$BASE_URL/search.json") {
            query?.let { parameter("q", it) }
            subject?.let { parameter("subject", it) }
            parameter("sort", sort.value)
            parameter("limit", limit)
            parameter("fields", LIST_FIELDS)
        }.body<OlSearchResponse>().docs

    suspend fun searchText(query: String, limit: Int = 30): List<OlWorkDto> =
        client.get("$BASE_URL/search.json") {
            parameter("q", query)
            parameter("limit", limit)
            parameter("fields", LIST_FIELDS)
        }.body<OlSearchResponse>().docs

    suspend fun workDetails(workId: String): OlWorkDto? =
        client.get("$BASE_URL/search.json") {
            parameter("q", "key:\"/works/$workId\"")
            parameter("fields", DETAIL_FIELDS)
            parameter("limit", 1)
        }.body<OlSearchResponse>().docs.firstOrNull()

    suspend fun ratings(workId: String): OlRatingsResponse =
        client.get("$BASE_URL/works/$workId/ratings.json").body()

    suspend fun series(seriesKey: String, limit: Int = 50): List<OlWorkDto> =
        client.get("$BASE_URL/search.json") {
            parameter("q", "series_key:\"$seriesKey\"")
            parameter("fields", SERIES_FIELDS)
            parameter("limit", limit)
        }.body<OlSearchResponse>().docs
}

enum class TrendingPeriod(val path: String) { Daily("daily"), Weekly("weekly"), Monthly("monthly"), Yearly("yearly") }

enum class SearchSort(val value: String) {
    Rating("rating"),
    ReadingLog("readinglog"),
    WantToRead("want_to_read"),
    New("new"),
}

@Serializable
data class OlTrendingResponse(
    val works: List<OlWorkDto> = emptyList(),
)

@Serializable
data class OlSearchResponse(
    val docs: List<OlWorkDto> = emptyList(),
)

@Serializable
data class OlWorkDto(
    val key: String,
    val title: String,
    @SerialName("author_name") val authorNames: List<String> = emptyList(),
    @SerialName("cover_i") val coverId: Long? = null,
    @SerialName("first_publish_year") val firstPublishYear: Int? = null,
    @SerialName("number_of_pages_median") val pagesMedian: Int? = null,
    @SerialName("subject") val subjects: List<String> = emptyList(),
    val description: JsonElement? = null,
    @SerialName("series_key") val seriesKeys: List<String> = emptyList(),
    @SerialName("series_name") val seriesNames: List<String> = emptyList(),
    @SerialName("series_position") val seriesPositions: List<String> = emptyList(),
)

@Serializable
data class OlRatingsResponse(
    val summary: OlRatingsSummary = OlRatingsSummary(),
)

@Serializable
data class OlRatingsSummary(
    val average: Double? = null,
    val count: Int = 0,
)
