package io.github.vitaliiholoienko.booklytics.di

import io.github.vitaliiholoienko.booklytics.BuildConfig
import io.github.vitaliiholoienko.booklytics.data.DefaultBookRepository
import io.github.vitaliiholoienko.booklytics.data.remote.createHttpClient
import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OpenLibraryApi
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import io.github.vitaliiholoienko.booklytics.feature.home.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Everything that talks to the internet. One HttpClient, shared by all APIs. */
val networkModule = module {
    single { createHttpClient(isDebug = BuildConfig.DEBUG) }
    single { OpenLibraryApi(client = get()) }
}

/**
 * Repositories. This is the line from step 2 that changed:
 * FakeBookRepository → DefaultBookRepository. No screen code changed.
 */
val dataModule = module {
    single<BookRepository> { DefaultBookRepository(openLibrary = get()) }
}

val featureModule = module {
    viewModelOf(::HomeViewModel)
}

/** Root module, started in BooklyticsApp. `includes` keeps startKoin unchanged. */
val appModule = module {
    includes(networkModule, dataModule, featureModule)
}
