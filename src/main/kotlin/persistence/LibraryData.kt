package persistence

import model.Playlist
import model.PlaylistSong
import model.Song

/**
 * The data that is saved to disk: songs, playlists and the songs in each playlist.
 */
data class LibraryData(
    val songs: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val playlistSongs: List<PlaylistSong> = emptyList(),
    val nextSongId: Int = 0,
    val nextPlaylistId: Int = 0,
)
