package model

/**
 * Links a song to a playlist and stores its position in that playlist.
 */
data class PlaylistSong(
    var playlistId: Int = 0,
    var songId: Int = 0,
    var position: Int = 0,
)
