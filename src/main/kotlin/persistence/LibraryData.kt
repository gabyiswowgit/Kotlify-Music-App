package persistence

import model.Playlist
import model.PlaylistSong
import model.Song

data class LibraryData(
    val songs: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val playlistSongs: List<PlaylistSong> = emptyList(),
    val nextSongId: Int = 0,
    val nextPlaylistId: Int = 0
)
