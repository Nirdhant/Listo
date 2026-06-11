package com.example.listo.di

import com.example.listo.data.local.SmartNoteDatabase
import com.example.listo.data.remote.GeminiTextEmbedder
import com.example.listo.data.repository.NoteRepositoryImpl
import com.example.listo.domain.repository.NoteRepository
import com.example.listo.domain.usecases.*
import com.example.listo.presentation.NoteViewModel
import com.example.listo.utils.AndroidSystemDataSource
import com.example.listo.utils.K
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

// Database and System injections
val databaseModule = module {
    single { SmartNoteDatabase.getDatabase(androidContext()) }
    single { get<SmartNoteDatabase>().noteDao() }
    single { AndroidSystemDataSource(androidContext()) }
}

// Network and API integrations
val networkModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }
    factory { GeminiTextEmbedder(httpClient = get(), apiKey = K.apiKey) }
}

// Business Logic repositories, Use Cases, and ViewModels
val appModule = module {
    single<NoteRepository> {
        NoteRepositoryImpl(
            noteDao = get(),
            systemActionDataSource = get(),
            embedder = get()
        )
    }

    factory { GetNotesUseCase(repository = get()) }
    factory { SearchNotesUseCase(repository = get()) }
    factory { ExecuteAgentCommandUseCase(repository = get()) }
    factory { SaveNoteUseCase(repository = get()) }
    factory { GetNoteByIdUseCase(repository = get()) }

    viewModel {
        NoteViewModel(
            getNotesUseCase = get(),
            searchNotesUseCase = get(),
            executeAgentCommandUseCase = get(),
            saveNoteUseCase = get(),
            getNoteByIdUseCase = get()
        )
    }
}
