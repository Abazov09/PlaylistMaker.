package ru.yandex.practicum.playlistmaker

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.google.gson.Gson
import ru.yandex.practicum.playlistmaker.domain.model.Playlist
import ru.yandex.practicum.playlistmaker.domain.model.Track
import ru.yandex.practicum.playlistmaker.ui.view_model.PlaylistsViewModel
import ru.yandex.practicum.playlistmaker.ui.view_model.SearchState
import ru.yandex.practicum.playlistmaker.ui.view_model.SearchViewModel

private object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val PLAYLISTS = "playlists"
    const val FAVORITES = "favorites"
    const val CREATE_PLAYLIST = "create_playlist"
    const val DETAILS = "track/{payload}"
    fun details(track: Track, gson: Gson) = "track/${Uri.encode(gson.toJson(track))}"
}

@Composable
fun PlaylistHost(
    navController: NavHostController,
    gson: Gson,
    searchViewModel: SearchViewModel,
    playlistsViewModel: PlaylistsViewModel
) {
    NavHost(navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            MainScreen(
                onSearch = { navController.navigate(Routes.SEARCH) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onPlaylists = { navController.navigate(Routes.PLAYLISTS) },
                onFavorites = { navController.navigate(Routes.FAVORITES) }
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(searchViewModel, { navController.popBackStack() }) { track ->
                navController.navigate(Routes.details(track, gson))
            }
        }
        composable(Routes.SETTINGS) { SettingsScreen { navController.popBackStack() } }
        composable(Routes.PLAYLISTS) {
            PlaylistsScreen(playlistsViewModel, { navController.navigate(Routes.CREATE_PLAYLIST) }, { navController.popBackStack() })
        }
        composable(Routes.FAVORITES) {
            FavoritesScreen(playlistsViewModel) { navController.popBackStack() }
        }
        composable(Routes.CREATE_PLAYLIST) {
            CreatePlaylistScreen(playlistsViewModel) { navController.popBackStack() }
        }
        composable(Routes.DETAILS, arguments = listOf(navArgument("payload") { type = NavType.StringType })) { entry ->
            val json = entry.arguments?.getString("payload")
            val track = json?.let { runCatching { gson.fromJson(Uri.decode(it), Track::class.java) }.getOrNull() }
            if (track != null) TrackDetailsScreen(track, playlistsViewModel, { navController.popBackStack() })
        }
    }
}

@Composable
fun MainScreen(onSearch: () -> Unit, onSettings: () -> Unit, onPlaylists: () -> Unit, onFavorites: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Blue)) {
        Text("Playlist Maker", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp))
        Surface(Modifier.fillMaxSize(), shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.padding(top = 12.dp)) {
                HomeItem("Поиск", Icons.Default.Search, onSearch)
                HomeItem("Плейлисты", Icons.Default.LibraryMusic, onPlaylists)
                HomeItem("Избранное", Icons.Default.FavoriteBorder, onFavorites)
                HomeItem("Настройки", Icons.Default.Settings, onSettings)
            }
        }
    }
}

@Composable private fun HomeItem(title: String, icon: ImageVector, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(68.dp).clickable(onClick = action).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(26.dp)); Spacer(Modifier.width(14.dp)); Text(title, Modifier.weight(1f), fontSize = 20.sp); Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Header(title: String, back: () -> Unit) {
    TopAppBar(title = { Text(title) }, navigationIcon = { IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") } })
}

@Composable
private fun SearchScreen(viewModel: SearchViewModel, back: () -> Unit, openTrack: (Track) -> Unit) {
    val state by viewModel.searchScreenState.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Header("Поиск", back)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(48.dp).background(Color(0xFFE9E9EB), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, "Искать", Modifier.clickable { viewModel.search(query) }, tint = Color.DarkGray)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text("Поиск", color = Color.Gray)
                BasicTextField(query, { query = it }, singleLine = true, textStyle = TextStyle(color = Color.Black, fontSize = 16.sp), cursorBrush = SolidColor(Blue), modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { viewModel.search(query) }))
            }
            if (query.isNotEmpty()) Icon(Icons.Default.Close, "Очистить", Modifier.clickable { query = ""; viewModel.clearSearch() }, tint = Color.DarkGray)
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (val current = state) {
                SearchState.Initial -> Text("Введите название трека или исполнителя", color = Color.Gray)
                SearchState.Searching -> CircularProgressIndicator()
                is SearchState.Fail -> Text("Не удалось выполнить поиск. ${current.error}", modifier = Modifier.padding(24.dp))
                is SearchState.Success -> if (current.foundList.isEmpty()) Text("Ничего не найдено") else LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) { items(current.foundList) { track -> TrackRow(track) { openTrack(track) } } }
            }
        }
    }
}

@Composable private fun TrackRow(track: Track, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = click).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.MusicNote, null, Modifier.size(44.dp), tint = Blue)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(track.trackName, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 16.sp)
            Text("${track.artistName}  •  ${track.trackTime}", color = Color.Gray, fontSize = 12.sp, maxLines = 1)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
    }
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
}

@Composable
private fun PlaylistsScreen(vm: PlaylistsViewModel, create: () -> Unit, back: () -> Unit) {
    val playlists by vm.playlists.collectAsState()
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Header("Плейлисты", back)
            if (playlists.isEmpty()) EmptyContent("Пока нет плейлистов", "Создайте первый плейлист")
            else LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) { items(playlists) { playlist -> PlaylistRow(playlist) } }
        }
        FloatingActionButton(onClick = create, modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp), containerColor = Blue, contentColor = Color.White, shape = CircleShape) { Icon(Icons.Default.Add, "Создать плейлист") }
    }
}

@Composable private fun PlaylistRow(playlist: Playlist) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(58.dp).background(Color(0xFFE5E7EB), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.MusicNote, null, tint = Color.Gray) }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(playlist.name, fontSize = 17.sp, fontWeight = FontWeight.Medium)
            Text("${playlist.tracks.size} трек(ов)", color = Color.Gray, fontSize = 13.sp)
        }
    }
    HorizontalDivider(color = Color.LightGray.copy(alpha = .5f))
}

@Composable private fun CreatePlaylistScreen(vm: PlaylistsViewModel, back: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Header("Новый плейлист", back)
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Название", fontWeight = FontWeight.Medium)
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), placeholder = { Text("Например, Любимые песни") }, singleLine = true)
            Spacer(Modifier.height(18.dp))
            Text("Описание", fontWeight = FontWeight.Medium)
            OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth().height(120.dp), placeholder = { Text("Добавьте описание плейлиста") })
            Spacer(Modifier.height(28.dp))
            Button(onClick = { vm.createPlaylist(name, description, back) }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Сохранить") }
        }
    }
}

@Composable private fun FavoritesScreen(vm: PlaylistsViewModel, back: () -> Unit) {
    val favorites by vm.favorites.collectAsState()
    Column(Modifier.fillMaxSize()) {
        Header("Избранное", back)
        if (favorites.isEmpty()) EmptyContent("В избранном пока пусто", "Добавляйте понравившиеся треки")
        else LazyColumn(Modifier.padding(horizontal = 16.dp)) { items(favorites) { track -> TrackRow(track) {} } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun TrackDetailsScreen(track: Track, vm: PlaylistsViewModel, back: () -> Unit) {
    var currentTrack by remember(track.id) { mutableStateOf(track) }
    val playlists by vm.playlists.collectAsState()
    var showSheet by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize()) {
        Header("Информация о треке", back)
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(230.dp).background(Color(0xFFE7E9ED), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.MusicNote, null, Modifier.size(100.dp), tint = Color.Gray) }
            Spacer(Modifier.height(24.dp))
            Text(currentTrack.trackName, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(currentTrack.artistName, color = Color.Gray, fontSize = 16.sp)
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { vm.toggleFavorite(currentTrack) { currentTrack = it } }) { Icon(if (currentTrack.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Избранное", tint = if (currentTrack.favorite) Color.Red else MaterialTheme.colorScheme.onSurface) }
                    Text("В избранное", fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { showSheet = true }) { Icon(Icons.Default.PlaylistAdd, "Добавить в плейлист") }
                    Text("В плейлист", fontSize = 12.sp)
                }
            }
            message?.let { Text(it, color = Blue, modifier = Modifier.padding(top = 12.dp)) }
        }
    }
    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Text("Добавить в плейлист", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                if (playlists.isEmpty()) Text("Сначала создайте плейлист")
                playlists.forEach { playlist ->
                    Row(Modifier.fillMaxWidth().clickable {
                        vm.addTrack(currentTrack, playlist.id) { added ->
                            message = if (added) "Добавлено в «${playlist.name}»" else "Трек уже есть в этом плейлисте"
                        }
                        showSheet = false
                    }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.QueueMusic, null, tint = Blue)
                        Spacer(Modifier.width(12.dp))
                        Text(playlist.name, Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable private fun EmptyContent(title: String, subtitle: String) {
    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.LibraryMusic, null, Modifier.size(76.dp), tint = Color.Gray)
        Spacer(Modifier.height(18.dp)); Text(title, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp)); Text(subtitle, color = Color.Gray)
    }
}

@Composable private fun SettingsScreen(back: () -> Unit) {
    val context = LocalContext.current
    val dark = LocalDark.current
    val updateTheme = LocalThemeChange.current
    Column(Modifier.fillMaxSize()) {
        Header(stringResource(R.string.settings), back)
        Row(Modifier.fillMaxWidth().clickable { updateTheme(!dark) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.dark_theme), Modifier.weight(1f)); Switch(dark, updateTheme)
        }
        SettingRow(stringResource(R.string.share_app), Icons.Default.Share) {
            val text = context.getString(R.string.share_link)
            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Поделиться приложением"))
        }
        SettingRow(stringResource(R.string.support), Icons.Default.Email) {
            val email = context.getString(R.string.support_email)
            val subject = context.getString(R.string.support_subject)
            val body = context.getString(R.string.support_body)
            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")))
        }
        SettingRow(stringResource(R.string.agreement), Icons.Default.ChevronRight) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.agreement_link))))
        }
        Spacer(Modifier.weight(1f))
        Text("Абазов Расул Ибрагимович", modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp), color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable private fun SettingRow(title: String, icon: ImageVector, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = action).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), fontSize = 16.sp); Icon(icon, null, tint = Color.Gray)
    }
}
