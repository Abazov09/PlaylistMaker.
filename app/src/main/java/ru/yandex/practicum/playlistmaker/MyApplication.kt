package ru.yandex.practicum.playlistmaker

import android.app.Application
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.startKoin
import org.koin.dsl.module
import ru.yandex.practicum.playlistmaker.data.NetworkClient
import ru.yandex.practicum.playlistmaker.data.RetrofitNetworkClient
import ru.yandex.practicum.playlistmaker.data.Storage
import ru.yandex.practicum.playlistmaker.domain.api.TracksRepository
import ru.yandex.practicum.playlistmaker.data.TracksRepositoryImpl
import ru.yandex.practicum.playlistmaker.ui.view_model.PlaylistsViewModel
import ru.yandex.practicum.playlistmaker.ui.view_model.SearchViewModel

private val appModule = module {
    single { Storage() }
    single<NetworkClient> { RetrofitNetworkClient(get()) }
    single<TracksRepository> { TracksRepositoryImpl(get()) }
    viewModel { SearchViewModel(get()) }
    viewModel { PlaylistsViewModel() }
}

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin { modules(appModule) }
    }
}
