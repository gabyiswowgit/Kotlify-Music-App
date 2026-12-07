package service

import model.Song
import model.SortField

class SongService {

    private val songs = ArrayList<Song>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    fun addSong(song: Song) {
        song.id = getId()
        songs.add(song)
    }

    fun getSongs(): List<Song> {
        return songs
    }

    fun deleteSong(id: Int): Boolean {
        return songs.removeIf { it.id == id }
    }

    fun updateSong(id: Int, updated: Song): Boolean {
        val index = songs.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            songs[index] = updated
            return true
        }
        return false
    }

    fun findSongById(id: Int): Song? {
        return songs.find { it.id == id }
    }

    fun numberOfSongs(): Int {
        return songs.size
    }

    fun replaceAll(newSongs: List<Song>, nextId: Int) {
        songs.clear()
        songs.addAll(newSongs)
        lastId = nextId
    }

    fun nextId(): Int {
        return lastId
    }

    fun getSongsSorted(field: SortField, ascending: Boolean): List<Song> {
        val comparator: Comparator<Song> = when (field) {
            SortField.TITLE -> compareBy { it.title.lowercase() }
            SortField.ARTIST -> compareBy { it.artist.lowercase() }
            SortField.ALBUM -> compareBy { it.album.lowercase() }
            SortField.GENRE -> compareBy { it.genre.lowercase() }
            SortField.RELEASE_YEAR -> compareBy { it.releaseYear }
            SortField.RATING -> compareBy { it.rating }
            SortField.DURATION -> compareBy { it.durationSeconds }
        }
        return if (ascending) songs.sortedWith(comparator) else songs.sortedWith(comparator.reversed())
    }
}
