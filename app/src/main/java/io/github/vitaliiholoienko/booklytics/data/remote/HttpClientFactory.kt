package io.github.vitaliiholoienko.booklytics.data.remote

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Open Library asks API clients to identify themselves; an identified client
 * gets a higher rate limit and can be contacted instead of blocked.
 */
private const val USER_AGENT = "Booklytics/0.1 (+https://github.com/vitalii-holoienko/Bookly)"

/**
 * One HttpClient for the whole app (Koin `single`). A client owns a connection pool and
 * threads, so creating one per request would waste both.
 */
fun createHttpClient(isDebug: Boolean): HttpClient = HttpClient(OkHttp) {
    // Non-2xx responses throw (ClientRequestException / ServerResponseException)
    // instead of silently trying to parse an error page as JSON.
    expectSuccess = true

    install(ContentNegotiation) {
        json(
            Json {
                // APIs add fields all the time. Without this, one new field = crash.
                ignoreUnknownKeys = true
                // A field that is null in JSON but non-null in our DTO gets its default value.
                coerceInputValues = true
            },
        )
    }

    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 15_000
    }

    install(Logging) {
        logger = object : Logger {
            override fun log(message: String) {
                Log.d("HTTP", message)
            }
        }
        level = if (isDebug) LogLevel.INFO else LogLevel.NONE
    }

    defaultRequest {
        headers.append(HttpHeaders.UserAgent, USER_AGENT)
    }
}
