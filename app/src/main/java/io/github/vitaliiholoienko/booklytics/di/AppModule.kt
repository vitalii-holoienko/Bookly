package io.github.vitaliiholoienko.booklytics.di

import androidx.room.Room
import io.github.vitaliiholoienko.booklytics.BuildConfig
import io.github.vitaliiholoienko.booklytics.data.DefaultBookRepository
import io.github.vitaliiholoienko.booklytics.data.RoomLibraryRepository
import io.github.vitaliiholoienko.booklytics.data.local.BooklyticsDatabase
import io.github.vitaliiholoienko.booklytics.data.local.MIGRATION_1_2
import io.github.vitaliiholoienko.booklytics.data.prefs.DataStoreUserPreferencesRepository
import io.github.vitaliiholoienko.booklytics.data.prefs.userPreferencesDataStore
import io.github.vitaliiholoienko.booklytics.data.remote.createHttpClient
import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OpenLibraryApi
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import io.github.vitaliiholoienko.booklytics.domain.repository.LibraryRepository
import io.github.vitaliiholoienko.booklytics.domain.repository.UserPreferencesRepository
import io.github.vitaliiholoienko.booklytics.feature.details.BookDetailsViewModel
import io.github.vitaliiholoienko.booklytics.feature.home.HomeViewModel
import io.github.vitaliiholoienko.booklytics.feature.library.LibraryViewModel
import io.github.vitaliiholoienko.booklytics.feature.onboarding.OnboardingViewModel
import io.github.vitaliiholoienko.booklytics.feature.profile.ProfileViewModel
import io.github.vitaliiholoienko.booklytics.feature.scanner.IsbnLookupViewModel
import io.github.vitaliiholoienko.booklytics.feature.search.SearchViewModel
import io.github.vitaliiholoienko.booklytics.ui.AppViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val networkModule = module {
    single { createHttpClient(isDebug = BuildConfig.DEBUG) }
    single { OpenLibraryApi(client = get()) }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), BooklyticsDatabase::class.java, BooklyticsDatabase.NAME)
            .addMigrations(MIGRATION_1_2)
            .build()
    }
    single { get<BooklyticsDatabase>().libraryDao() }
}

val dataModule = module {
    single<BookRepository> { DefaultBookRepository(openLibrary = get()) }
    single<LibraryRepository> { RoomLibraryRepository(dao = get()) }
    single<UserPreferencesRepository> {
        DataStoreUserPreferencesRepository(androidContext().userPreferencesDataStore)
    }
}

val featureModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::LibraryViewModel)
    viewModel { params -> BookDetailsViewModel(bookId = params.get(), books = get(), library = get()) }
    viewModel { params -> IsbnLookupViewModel(isbn = params.get(), books = get()) }
    viewModelOf(::SearchViewModel)
    viewModel { ProfileViewModel(library = get(), preferences = get()) }
}

val appModule = module {
    includes(networkModule, databaseModule, dataModule, featureModule)
}
