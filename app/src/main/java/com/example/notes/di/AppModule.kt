package com.example.notes.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import androidx.work.WorkManager
import com.example.notes.data.local.NoteExportRepositoryImpl
import com.example.notes.data.local.NoteRepositoryImpl
import com.example.notes.data.local.RecycleBinCleanupRepositoryImpl
import com.example.notes.data.local.ThemeRepositoryImpl
import com.example.notes.data.local.db.AppDatabase
import com.example.notes.data.local.mapper.NoteMapper
import com.example.notes.data.remote.QuoteRepositoryImpl
import com.example.notes.data.remote.api.QuoteApi
import com.example.notes.data.remote.mapper.QuoteMapper
import com.example.notes.domain.repository.NoteExportRepository
import com.example.notes.domain.repository.NoteRepository
import com.example.notes.domain.repository.QuoteRepository
import com.example.notes.domain.repository.RecycleBinCleanupRepository
import com.example.notes.domain.repository.ThemeRepository
import com.example.notes.presentation.features.favourites.FavouritesViewModel
import com.example.notes.presentation.features.notecreate.NoteCreateViewModel
import com.example.notes.presentation.features.notedetail.NoteDetailViewModel
import com.example.notes.presentation.features.notelist.NoteListViewModel
import com.example.notes.presentation.features.recyclebin.RecycleBinViewModel
import com.example.notes.presentation.features.theme.ThemeChangeViewModel
import com.example.notes.presentation.navigation.AppNavigator
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val DATABASE_NAME = "notes.db"
private const val SETTINGS_PREFERENCES_NAME = "settings"
private const val QUOTE_BASE_URL = "https://dummyjson.com/"
private const val NETWORK_TIMEOUT_SECONDS = 5L

val appModule = module {

    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            DATABASE_NAME,
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single {
        get<AppDatabase>().noteDao()
    }

    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.create(
            produceFile = {
                androidContext().preferencesDataStoreFile(SETTINGS_PREFERENCES_NAME)
            },
        )
    }

    single {
        WorkManager.getInstance(androidContext())
    }

    single {
        OkHttpClient.Builder()
            .connectTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    single {
        val json = Json {
            ignoreUnknownKeys = true
        }
        Retrofit.Builder()
            .baseUrl(QUOTE_BASE_URL)
            .client(get())
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType()),
            )
            .build()
            .create(QuoteApi::class.java)
    }

    factory {
        NoteMapper()
    }

    factory {
        QuoteMapper()
    }

    single<NoteRepository> {
        NoteRepositoryImpl(
            dao = get(),
            mapper = get(),
        )
    }

    single<NoteExportRepository> {
        NoteExportRepositoryImpl(
            contentResolver = androidContext().contentResolver,
        )
    }

    single<RecycleBinCleanupRepository> {
        RecycleBinCleanupRepositoryImpl(
            workManager = get(),
        )
    }

    single<QuoteRepository> {
        QuoteRepositoryImpl(
            api = get(),
            mapper = get(),
        )
    }

    single<ThemeRepository> {
        ThemeRepositoryImpl(
            dataStore = get(),
        )
    }

    single {
        AppNavigator()
    }

    viewModel {
        NoteListViewModel(
            noteRepository = get(),
            quoteRepository = get(),
            navigator = get(),
        )
    }

    viewModel {
        NoteCreateViewModel(
            noteRepository = get(),
            navigator = get(),
        )
    }

    viewModel {
        NoteDetailViewModel(
            savedStateHandle = get(),
            noteRepository = get(),
            exportRepository = get(),
            navigator = get(),
        )
    }

    viewModel {
        RecycleBinViewModel(
            noteRepository = get(),
            cleanupRepository = get(),
            navigator = get(),
        )
    }

    viewModel {
        FavouritesViewModel(
            noteRepository = get(),
            navigator = get(),
        )
    }

    viewModel {
        ThemeChangeViewModel(
            themeRepository = get(),
        )
    }
}
