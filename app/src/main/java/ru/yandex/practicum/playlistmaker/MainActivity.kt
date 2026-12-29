package ru.yandex.practicum.playlistmaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.google.gson.Gson
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.yandex.practicum.playlistmaker.ui.view_model.PlaylistsViewModel
import ru.yandex.practicum.playlistmaker.ui.view_model.SearchViewModel

val Blue = androidx.compose.ui.graphics.Color(0xFF3772E7)
val Dark = androidx.compose.ui.graphics.Color(0xFF1A1B22)
val LocalDark = androidx.compose.runtime.compositionLocalOf { false }
val LocalThemeChange = androidx.compose.runtime.compositionLocalOf<(Boolean) -> Unit> { {} }

class MainActivity : ComponentActivity() {
    private val searchViewModel: SearchViewModel by viewModel()
    private val playlistsViewModel: PlaylistsViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = getSharedPreferences("playlist_settings", MODE_PRIVATE)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkMode by remember { mutableStateOf(preferences.getBoolean("dark_mode", systemDark)) }
            val background = if (darkMode) Dark else androidx.compose.ui.graphics.Color.White
            CompositionLocalProvider(
                LocalDark provides darkMode,
                LocalThemeChange provides { enabled ->
                    darkMode = enabled
                    preferences.edit().putBoolean("dark_mode", enabled).apply()
                }
            ) {
                MaterialTheme(colorScheme = if (darkMode) darkColorScheme(primary = Blue, background = background, surface = background) else lightColorScheme(primary = Blue, background = background, surface = background)) {
                    Surface(Modifier.fillMaxSize(), color = background) {
                        PlaylistHost(rememberNavController(), remember { Gson() }, searchViewModel, playlistsViewModel)
                    }
                }
            }
        }
    }
}
