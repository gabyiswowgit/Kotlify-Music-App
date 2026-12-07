package service

import model.Playlist
import model.PlaylistSong
import model.Song

class PlaylistService {

    private val playlists = ArrayList<Playlist>()
    private val playlistSongs = ArrayList<PlaylistSong>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    fun addPlaylist(playlist: Playlist) {
        playlist.id = getId()
        playlists.add(playlist)
    }

    fun getPlaylists(): List<Playlist> {
        return playlists
    }

    fun findPlaylistById(id: Int): Playlist? {
        return playlists.find { it.id == id }
    }

    fun updatePlaylist(id: Int, updated: Playlist): Boolean {
        val index = playlists.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            playlists[index] = updated
            return true
        }
        return false
    }

    fun deletePlaylist(id: Int): Boolean {
        playlistSongs.removeIf { it.playlistId == id }
        return playlists.removeIf { it.id == id }
    }

    fun numberOfPlaylists(): Int {
        return playlists.size
    }

    fun replaceAll(newPlaylists: List<Playlist>, newPlaylistSongs: List<PlaylistSong>, nextId: Int) {
        playlists.clear()
        playlists.addAll(newPlaylists)
        playlistSongs.clear()
        playlistSongs.addAll(newPlaylistSongs)
        lastId = nextId
    }

    fun getAllPlaylistSongs(): List<PlaylistSong> {
        return playlistSongs
    }

    fun nextId(): Int {
        return lastId
    }

    fun addSongToPlaylist(playlistId: Int, song: Song): Boolean {
        if (findPlaylistById(playlistId) == null) return false
        if (playlistSongs.any { it.playlistId == playlistId && it.songId == song.id }) return false
        val position = playlistSongs.count { it.playlistId == playlistId } + 1
        playlistSongs.add(PlaylistSong(playlistId, song.id, position))
        return true
    }

    fun removeSongFromPlaylist(playlistId: Int, songId: Int): Boolean {
        val removed = playlistSongs.removeIf { it.playlistId == playlistId && it.songId == songId }
        if (removed) {
            renumber(playlistId)
        }
        return removed
    }

    fun removeSongFromAllPlaylists(songId: Int): Boolean {
        val removed = playlistSongs.removeIf { it.songId == songId }
        if (removed) {
            playlists.forEach { renumber(it.id) }
        }
        return removed
    }

    fun getPlaylistSongs(playlistId: Int): List<PlaylistSong> {
        return playlistSongs.filter { it.playlistId == playlistId }.sortedBy { it.position }
    }

    fun getPlaylistSongIds(playlistId: Int): List<Int> {
        return getPlaylistSongs(playlistId).map { it.songId }
    }

    fun numberOfSongsInPlaylist(playlistId: Int): Int {
        return playlistSongs.count { it.playlistId == playlistId }
    }

    private fun renumber(playlistId: Int) {
        getPlaylistSongs(playlistId).forEachIndexed { index, playlistSong ->
            playlistSong.position = index + 1
        }
    }
}
