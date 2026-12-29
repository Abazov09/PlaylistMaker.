package ru.yandex.practicum.playlistmaker.data
import kotlinx.coroutines.delay
import java.io.IOException
import ru.yandex.practicum.playlistmaker.domain.model.Track
import ru.yandex.practicum.playlistmaker.domain.api.TracksRepository
import java.util.Locale

data class TrackDto(val id:Int,val trackName:String,val artistName:String,val trackTimeMillis:Long)
class Storage { val tracks = listOf(
TrackDto(1,"Yesterday (Remastered 2009)","The Beatles",125000), TrackDto(2,"Here Comes The Sun (Remastered...)","The Beatles",187000), TrackDto(3,"No Reply","The Beatles",152000), TrackDto(4,"Let It Be","The Beatles",243000), TrackDto(5,"Girl","The Beatles",138000), TrackDto(6,"Michelle","The Beatles",167000), TrackDto(7,"Eleanor Rigby","The Beatles",198000), TrackDto(8,"Come Together","The Beatles",259000)) }
interface NetworkClient { suspend fun search(expression:String): List<TrackDto> }
class RetrofitNetworkClient(private val storage:Storage):NetworkClient {
 override suspend fun search(expression:String):List<TrackDto> { delay(3000); if(expression.equals("error",true)) throw IOException("Ошибка соединения"); return storage.tracks.filter { it.trackName.contains(expression,true)||it.artistName.contains(expression,true) } }
}
class TracksRepositoryImpl(private val networkClient:NetworkClient):TracksRepository {
 override suspend fun searchTracks(expression:String):List<Track> = networkClient.search(expression).map { val sec=it.trackTimeMillis/1000; Track(it.id,it.trackName,it.artistName,String.format(Locale.ROOT,"%02d:%02d",sec/60,sec%60)) }
}
