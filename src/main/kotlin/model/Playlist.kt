package model

/**
 * A named list of songs.
 */
data class Playlist(
    var id: Int = 0,
    var name: String = "",
    var description: String = "",
)
