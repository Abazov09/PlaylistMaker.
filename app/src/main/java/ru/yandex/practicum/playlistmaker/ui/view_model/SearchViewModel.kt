package ru.yandex.practicum.playlistmaker.ui.view_model
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import ru.yandex.practicum.playlistmaker.domain.api.TracksRepository
import ru.yandex.practicum.playlistmaker.domain.model.Track
sealed class SearchState { object Initial:SearchState(); object Searching:SearchState(); data class Success(val foundList:List<Track>):SearchState(); data class Fail(val error:String):SearchState() }
class SearchViewModel(private val tracksRepository:TracksRepository):ViewModel() {
 private val _searchScreenState=MutableStateFlow<SearchState>(SearchState.Initial)
 val searchScreenState=_searchScreenState.asStateFlow()
 private var job:Job?=null
 fun search(whatSearch:String) { if(whatSearch.isBlank()) return; job?.cancel(); job=viewModelScope.launch { _searchScreenState.value=SearchState.Searching; try { _searchScreenState.value=SearchState.Success(tracksRepository.searchTracks(whatSearch)) } catch(e:CancellationException) { throw e } catch(e:Exception) { _searchScreenState.value=SearchState.Fail(e.message.orEmpty()) } } }
 fun clearSearch() { job?.cancel(); _searchScreenState.value=SearchState.Initial }
}
