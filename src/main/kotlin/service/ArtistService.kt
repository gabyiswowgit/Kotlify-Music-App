package service

import model.Song

/**
 * Works out what each artist earns from their songs being added to playlists.
 */
class ArtistService(
    private val songService: SongService,
    private val playlistService: PlaylistService,
) {
    fun getArtistNames(): List<String> =
        songService
            .getSongs()
            .map { it.artist }
            .distinct()
            .sortedBy { it.lowercase() }

    fun songsByArtist(artist: String): List<Song> = songService.getSongs().filter { it.artist.equals(artist, ignoreCase = true) }

    fun playlistCountForSong(songId: Int): Int =
        playlistService.getPlaylists().count { playlist ->
            playlistService.getPlaylistSongIds(playlist.id).contains(songId)
        }

    fun earningsForSong(songId: Int): Int {
        val song = songService.findSongById(songId) ?: return 0
        return song.playCostCents * playlistCountForSong(songId)
    }

    fun totalEarningsForArtist(artist: String): Int = songsByArtist(artist).sumOf { earningsForSong(it.id) }

    fun earningsForPlaylist(playlistId: Int): Int =
        playlistService.getPlaylistSongIds(playlistId).sumOf { songId ->
            songService.findSongById(songId)?.playCostCents ?: 0
        }

    fun songCountByArtistForPlaylist(playlistId: Int): Map<String, Int> =
        playlistService
            .getPlaylistSongIds(playlistId)
            .mapNotNull { songService.findSongById(it) }
            .groupingBy { it.artist }
            .eachCount()
            .toSortedMap(String.CASE_INSENSITIVE_ORDER)

    fun earningsByArtistForPlaylist(playlistId: Int): Map<String, Int> {
        val earnings = linkedMapOf<String, Int>()
        playlistService.getPlaylistSongIds(playlistId).forEach { songId ->
            val song = songService.findSongById(songId) ?: return@forEach
            earnings[song.artist] = (earnings[song.artist] ?: 0) + song.playCostCents
        }
        return earnings.toSortedMap(String.CASE_INSENSITIVE_ORDER)
    }
}
