package service

import model.Playlist
import model.Song
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PlaylistServiceTest {

    private lateinit var emptyPlaylistService: PlaylistService
    private lateinit var populatedPlaylistService: PlaylistService
    private lateinit var playlist1: Playlist
    private lateinit var playlist2: Playlist
    private lateinit var song1: Song
    private lateinit var song2: Song
    private lateinit var song3: Song

    @BeforeEach
    fun setUp() {
        playlist1 = Playlist(0, "Chill", "Relaxing tracks")
        playlist2 = Playlist(0, "Gym", "Workout music")

        song1 = Song(10, "Title1", "Artist1", "Album1", "Rock", 200, 1999, 4, 25)
        song2 = Song(11, "Title2", "Artist2", "Album2", "Jazz", 300, 2005, 5, 30)
        song3 = Song(12, "Title3", "Artist1", "Album3", "Rock", 150, 2010, 3, 15)

        emptyPlaylistService = PlaylistService()
        populatedPlaylistService = PlaylistService()

        populatedPlaylistService.addPlaylist(playlist1)
        populatedPlaylistService.addPlaylist(playlist2)
    }

    @Nested
    inner class AddPlaylists {

        @Test
        fun `add playlist to an empty service increases size correctly`() {
            assertEquals(0, emptyPlaylistService.numberOfPlaylists())
            emptyPlaylistService.addPlaylist(playlist1)
            assertEquals(1, emptyPlaylistService.numberOfPlaylists())
        }

        @Test
        fun `add playlist to a populated service increases size correctly`() {
            assertEquals(2, populatedPlaylistService.numberOfPlaylists())
            populatedPlaylistService.addPlaylist(Playlist(0, "Drive", "Late night"))
            assertEquals(3, populatedPlaylistService.numberOfPlaylists())
        }

        @Test
        fun `ids are unique and increase by one`() {
            assertEquals(listOf(0, 1), populatedPlaylistService.getPlaylists().map { it.id })
        }

        @Test
        fun `add playlist stores the correct values`() {
            val playlist = Playlist(0, "Stored", "Saved playlist")
            emptyPlaylistService.addPlaylist(playlist)

            val stored = emptyPlaylistService.getPlaylists().first()
            assertEquals("Stored", stored.name)
            assertEquals("Saved playlist", stored.description)
        }
    }

    @Nested
    inner class GetPlaylists {

        @Test
        fun `getPlaylists returns an empty list when the service is empty`() {
            assertTrue(emptyPlaylistService.getPlaylists().isEmpty())
        }

        @Test
        fun `getPlaylists returns all playlists`() {
            assertEquals(2, populatedPlaylistService.getPlaylists().size)
        }

        @Test
        fun `findPlaylistById returns the matching playlist`() {
            assertEquals("Gym", populatedPlaylistService.findPlaylistById(1)?.name)
        }

        @Test
        fun `findPlaylistById returns null for an unknown id`() {
            assertNull(populatedPlaylistService.findPlaylistById(99))
        }
    }

    @Nested
    inner class UpdatePlaylists {

        @Test
        fun `updating an existing playlist returns true`() {
            assertTrue(populatedPlaylistService.updatePlaylist(1, Playlist(0, "Updated", "Updated")))
        }

        @Test
        fun `updating a playlist changes its stored values`() {
            populatedPlaylistService.updatePlaylist(1, Playlist(0, "Updated", "New description"))

            val stored = populatedPlaylistService.findPlaylistById(1)
            assertEquals("Updated", stored?.name)
            assertEquals("New description", stored?.description)
        }

        @Test
        fun `updating a playlist preserves its id`() {
            populatedPlaylistService.updatePlaylist(1, Playlist(99, "Updated", "Updated"))
            assertEquals(1, populatedPlaylistService.findPlaylistById(1)?.id)
        }

        @Test
        fun `updating a non existing playlist returns false`() {
            assertFalse(populatedPlaylistService.updatePlaylist(99, Playlist(0, "Updated", "Updated")))
        }

        @Test
        fun `updating does not change the number of playlists`() {
            val before = populatedPlaylistService.numberOfPlaylists()
            populatedPlaylistService.updatePlaylist(1, Playlist(0, "Updated", "Updated"))
            assertEquals(before, populatedPlaylistService.numberOfPlaylists())
        }
    }

    @Nested
    inner class DeletePlaylists {

        @Test
        fun `deleting an existing playlist returns true`() {
            assertTrue(populatedPlaylistService.deletePlaylist(1))
        }

        @Test
        fun `deleting a non existing playlist returns false`() {
            assertFalse(populatedPlaylistService.deletePlaylist(1000))
        }

        @Test
        fun `deleting a playlist reduces the number of playlists`() {
            populatedPlaylistService.deletePlaylist(1)
            assertEquals(1, populatedPlaylistService.numberOfPlaylists())
        }

        @Test
        fun `deleting a playlist removes the correct playlist`() {
            populatedPlaylistService.deletePlaylist(1)
            assertNull(populatedPlaylistService.findPlaylistById(1))
            assertEquals("Chill", populatedPlaylistService.findPlaylistById(0)?.name)
        }

        @Test
        fun `deleting a playlist removes its song links`() {
            populatedPlaylistService.addSongToPlaylist(1, song1)
            populatedPlaylistService.deletePlaylist(1)
            assertTrue(populatedPlaylistService.getPlaylistSongIds(1).isEmpty())
        }

        @Test
        fun `deleting a playlist keeps the songs in other playlists`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            populatedPlaylistService.addSongToPlaylist(1, song1)
            populatedPlaylistService.deletePlaylist(1)

            assertEquals(listOf(song1.id), populatedPlaylistService.getPlaylistSongIds(0))
        }
    }

    @Nested
    inner class AddSongsToPlaylists {

        @Test
        fun `adding a song to a playlist returns true`() {
            assertTrue(populatedPlaylistService.addSongToPlaylist(0, song1))
        }

        @Test
        fun `adding the same song twice returns false`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            assertFalse(populatedPlaylistService.addSongToPlaylist(0, song1))
        }

        @Test
        fun `adding the same song twice does not duplicate it`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            populatedPlaylistService.addSongToPlaylist(0, song1)

            assertEquals(1, populatedPlaylistService.numberOfSongsInPlaylist(0))
        }

        @Test
        fun `a song can belong to more than one playlist`() {
            assertTrue(populatedPlaylistService.addSongToPlaylist(0, song1))
            assertTrue(populatedPlaylistService.addSongToPlaylist(1, song1))

            assertEquals(1, populatedPlaylistService.numberOfSongsInPlaylist(0))
            assertEquals(1, populatedPlaylistService.numberOfSongsInPlaylist(1))
        }

        @Test
        fun `songs are added with increasing ID positions`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            populatedPlaylistService.addSongToPlaylist(0, song2)
            populatedPlaylistService.addSongToPlaylist(0, song3)

            assertEquals(listOf(1, 2, 3), populatedPlaylistService.getPlaylistSongs(0).map { it.position })
        }

        @Test
        fun `adding a song to an unknown playlist returns false`() {
            assertFalse(populatedPlaylistService.addSongToPlaylist(1000, song1))
        }
    }

    @Nested
    inner class RemoveSongsFromPlaylists {

        @Test
        fun `removing a song from a playlist returns true`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            assertTrue(populatedPlaylistService.removeSongFromPlaylist(0, song1.id))
        }

        @Test
        fun `removing a song that is not in the playlist returns false`() {
            assertFalse(populatedPlaylistService.removeSongFromPlaylist(0, song1.id))
        }

        @Test
        fun `removing a song reduces the playlist size`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            populatedPlaylistService.addSongToPlaylist(0, song2)
            populatedPlaylistService.removeSongFromPlaylist(0, song1.id)

            assertEquals(1, populatedPlaylistService.numberOfSongsInPlaylist(0))
        }

        @Test
        fun `removing a song renumbers the remaining ID positions`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            populatedPlaylistService.addSongToPlaylist(0, song2)
            populatedPlaylistService.addSongToPlaylist(0, song3)
            populatedPlaylistService.removeSongFromPlaylist(0, song2.id)

            assertEquals(listOf(song1.id, song3.id), populatedPlaylistService.getPlaylistSongIds(0))
            assertEquals(listOf(1, 2), populatedPlaylistService.getPlaylistSongs(0).map { it.position })
        }

        @Test
        fun `removing a song from all playlists returns true`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            populatedPlaylistService.addSongToPlaylist(1, song1)

            assertTrue(populatedPlaylistService.removeSongFromAllPlaylists(song1.id))
            assertTrue(populatedPlaylistService.getPlaylistSongIds(0).isEmpty())
            assertTrue(populatedPlaylistService.getPlaylistSongIds(1).isEmpty())
        }

        @Test
        fun `removing a song from all playlists returns false when it is not linked`() {
            assertFalse(populatedPlaylistService.removeSongFromAllPlaylists(song1.id))
        }

        @Test
        fun `removing a song from one playlist keeps it in another`() {
            populatedPlaylistService.addSongToPlaylist(0, song1)
            populatedPlaylistService.addSongToPlaylist(1, song1)
            populatedPlaylistService.removeSongFromPlaylist(0, song1.id)

            assertEquals(listOf(song1.id), populatedPlaylistService.getPlaylistSongIds(1))
        }
    }
}
