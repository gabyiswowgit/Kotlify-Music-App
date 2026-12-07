package service

import model.Playlist
import model.Song
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ArtistServiceTest {

    private lateinit var songService: SongService
    private lateinit var playlistService: PlaylistService
    private lateinit var artistService: ArtistService
    private lateinit var song1: Song
    private lateinit var song2: Song
    private lateinit var song3: Song
    private lateinit var playlist1: Playlist
    private lateinit var playlist2: Playlist

    @BeforeEach
    fun setUp() {
        songService = SongService()
        playlistService = PlaylistService()
        artistService = ArtistService(songService, playlistService)

        song1 = Song(0, "One More Time", "Daft Punk", "Discovery", "Electronic", 320, 2001, 5, 25)
        song2 = Song(0, "Aerodynamic", "Daft Punk", "Discovery", "Electronic", 212, 2001, 5, 30)
        song3 = Song(0, "Windowlicker", "Aphex Twin", "Windowlicker", "Electronic", 366, 1999, 4, 15)
        songService.addSong(song1)
        songService.addSong(song2)
        songService.addSong(song3)

        playlist1 = Playlist(0, "Chill", "Relaxing tracks")
        playlist2 = Playlist(0, "Gym", "Workout music")
        playlistService.addPlaylist(playlist1)
        playlistService.addPlaylist(playlist2)

        playlistService.addSongToPlaylist(playlist1.id, song1)
        playlistService.addSongToPlaylist(playlist1.id, song2)
        playlistService.addSongToPlaylist(playlist2.id, song1)
        playlistService.addSongToPlaylist(playlist2.id, song3)
    }

    @Nested
    inner class Artists {

        @Test
        fun `artists are listed once and sorted`() {
            assertEquals(listOf("Aphex Twin", "Daft Punk"), artistService.getArtistNames())
        }

        @Test
        fun `songs by artist is case insensitive`() {
            assertEquals(2, artistService.songsByArtist("daft punk").size)
        }

        @Test
        fun `unknown artist has no songs`() {
            assertTrue(artistService.songsByArtist("Nobody").isEmpty())
        }

        @Test
        fun `there are no artists in an empty library`() {
            val emptyService = ArtistService(SongService(), PlaylistService())
            assertTrue(emptyService.getArtistNames().isEmpty())
        }
    }

    @Nested
    inner class SongEarnings {

        @Test
        fun `a song in two playlists earns its cost twice`() {
            assertEquals(50, artistService.earningsForSong(song1.id))
        }

        @Test
        fun `a song in one playlist earns its cost once`() {
            assertEquals(30, artistService.earningsForSong(song2.id))
        }

        @Test
        fun `a song in no playlists earns nothing`() {
            val song4 = Song(0, "Untouched", "Daft Punk", "Album", "Pop", 100, 2020, 3, 20)
            songService.addSong(song4)
            assertEquals(0, artistService.earningsForSong(song4.id))
        }

        @Test
        fun `playlist count is correct for each song`() {
            assertEquals(2, artistService.playlistCountForSong(song1.id))
            assertEquals(1, artistService.playlistCountForSong(song2.id))
            assertEquals(1, artistService.playlistCountForSong(song3.id))
        }

        @Test
        fun `an unknown song earns nothing`() {
            assertEquals(0, artistService.earningsForSong(999))
        }
    }

    @Nested
    inner class ArtistTotals {

        @Test
        fun `artist total adds up their songs`() {
            assertEquals(80, artistService.totalEarningsForArtist("Daft Punk"))
        }

        @Test
        fun `artist total only counts their own songs`() {
            assertEquals(15, artistService.totalEarningsForArtist("Aphex Twin"))
        }

        @Test
        fun `an unknown artist earns nothing`() {
            assertEquals(0, artistService.totalEarningsForArtist("Nobody"))
        }
    }

    @Nested
    inner class PlaylistEarnings {

        @Test
        fun `playlist earnings add up the play cost of its songs`() {
            assertEquals(55, artistService.earningsForPlaylist(playlist1.id))
            assertEquals(40, artistService.earningsForPlaylist(playlist2.id))
        }

        @Test
        fun `an empty playlist earns nothing`() {
            val empty = Playlist(0, "Empty", "No songs")
            playlistService.addPlaylist(empty)
            assertEquals(0, artistService.earningsForPlaylist(empty.id))
        }

        @Test
        fun `an unknown playlist earns nothing`() {
            assertEquals(0, artistService.earningsForPlaylist(999))
        }

        @Test
        fun `playlist earnings are split by artist`() {
            assertEquals(mapOf("Daft Punk" to 55), artistService.earningsByArtistForPlaylist(playlist1.id))
            assertEquals(
                mapOf("Aphex Twin" to 15, "Daft Punk" to 25),
                artistService.earningsByArtistForPlaylist(playlist2.id)
            )
        }

        @Test
        fun `playlist song counts are split by artist`() {
            assertEquals(mapOf("Daft Punk" to 2), artistService.songCountByArtistForPlaylist(playlist1.id))
            assertEquals(
                mapOf("Aphex Twin" to 1, "Daft Punk" to 1),
                artistService.songCountByArtistForPlaylist(playlist2.id)
            )
        }
    }
}
