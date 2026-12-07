package service

import model.Song
import model.SortField
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class SongServiceTest {

    private lateinit var emptySongService: SongService
    private lateinit var populatedSongService: SongService
    private lateinit var song1: Song
    private lateinit var song2: Song
    private lateinit var song3: Song

    @BeforeEach
    fun setUp() {
        song1 = Song(0, "Title1", "Artist1", "Album1", "Rock", 200, 1999, 4)
        song2 = Song(0, "Title2", "Artist2", "Album2", "Jazz", 300, 2005, 5)
        song3 = Song(0, "Title3", "Artist1", "Album3", "Rock", 150, 2010, 3)

        emptySongService = SongService()
        populatedSongService = SongService()

        populatedSongService.addSong(song1)
        populatedSongService.addSong(song2)
        populatedSongService.addSong(song3)
    }

    @Nested
    inner class AddSongs {

        @Test
        fun `add song to an empty service increases size correctly`() {
            assertEquals(0, emptySongService.numberOfSongs())
            emptySongService.addSong(song1)
            assertEquals(1, emptySongService.numberOfSongs())
        }

        @Test
        fun `add song to a populated service increases size correctly`() {
            assertEquals(3, populatedSongService.numberOfSongs())
            populatedSongService.addSong(Song(0, "Title4", "Artist3", "Album4", "Pop", 100, 2020, 2))
            assertEquals(4, populatedSongService.numberOfSongs())
        }

        @Test
        fun `ids are unique and increase by one`() {
            assertEquals(listOf(0, 1, 2), populatedSongService.getSongs().map { it.id })
        }

        @Test
        fun `add song stores the correct values`() {
            val song = Song(0, "Stored", "Artist", "Album", "Pop", 180, 2001, 5)
            emptySongService.addSong(song)

            val stored = emptySongService.getSongs().first()
            assertEquals("Stored", stored.title)
            assertEquals("Artist", stored.artist)
            assertEquals("Album", stored.album)
            assertEquals("Pop", stored.genre)
            assertEquals(180, stored.durationSeconds)
            assertEquals(2001, stored.releaseYear)
            assertEquals(5, stored.rating)
        }

        @Test
        fun `add song stores the play cost`() {
            val song = Song(0, "Paid", "Artist", "Album", "Pop", 180, 2001, 5, 250)
            emptySongService.addSong(song)

            assertEquals(250, emptySongService.getSongs().first().playCostCents)
        }
    }

    @Nested
    inner class GetSongs {

        @Test
        fun `getSongs returns an empty list when the service is empty`() {
            assertTrue(emptySongService.getSongs().isEmpty())
        }

        @Test
        fun `getSongs returns all songs`() {
            assertEquals(3, populatedSongService.getSongs().size)
        }

        @Test
        fun `findSongById returns the matching song`() {
            assertEquals("Title2", populatedSongService.findSongById(1)?.title)
        }

        @Test
        fun `findSongById returns null for an unknown id`() {
            assertNull(populatedSongService.findSongById(99))
        }
    }

    @Nested
    inner class UpdateSongs {

        @Test
        fun `updating an existing song returns true`() {
            val updated = Song(0, "Updated", "Artist1", "Album1", "Rock", 210, 2000, 4)
            assertTrue(populatedSongService.updateSong(1, updated))
        }

        @Test
        fun `updating a song changes its stored values`() {
            val updated = Song(0, "Updated", "Artist9", "Album9", "Pop", 210, 2021, 1)
            populatedSongService.updateSong(1, updated)

            val stored = populatedSongService.findSongById(1)
            assertEquals("Updated", stored?.title)
            assertEquals("Artist9", stored?.artist)
            assertEquals("Album9", stored?.album)
            assertEquals("Pop", stored?.genre)
            assertEquals(210, stored?.durationSeconds)
            assertEquals(2021, stored?.releaseYear)
            assertEquals(1, stored?.rating)
        }

        @Test
        fun `updating a song preserves its id`() {
            val updated = Song(99, "Updated", "Artist1", "Album1", "Rock", 210, 2000, 4)
            populatedSongService.updateSong(1, updated)
            assertEquals(1, populatedSongService.findSongById(1)?.id)
        }

        @Test
        fun `updating a non existing song returns false`() {
            val updated = Song(0, "Updated", "Artist1", "Album1", "Rock", 210, 2000, 4)
            assertFalse(populatedSongService.updateSong(99, updated))
        }

        @Test
        fun `updating does not change the number of songs`() {
            val before = populatedSongService.numberOfSongs()
            populatedSongService.updateSong(1, Song(0, "Updated", "Artist1", "Album1", "Rock", 210, 2000, 4))
            assertEquals(before, populatedSongService.numberOfSongs())
        }
    }

    @Nested
    inner class DeleteSongs {

        @Test
        fun `deleting an existing song returns true`() {
            assertTrue(populatedSongService.deleteSong(1))
        }

        @Test
        fun `deleting a non existing song returns false`() {
            assertFalse(populatedSongService.deleteSong(1000))
        }

        @Test
        fun `deleting a song reduces the number of songs`() {
            populatedSongService.deleteSong(1)
            assertEquals(2, populatedSongService.numberOfSongs())
        }

        @Test
        fun `deleting a song removes the correct song`() {
            populatedSongService.deleteSong(1)
            assertNull(populatedSongService.findSongById(1))
            assertEquals("Title1", populatedSongService.findSongById(0)?.title)
            assertEquals("Title3", populatedSongService.findSongById(2)?.title)
        }

        @Test
        fun `deleting from an empty service returns false`() {
            assertFalse(emptySongService.deleteSong(0))
        }
    }

    @Nested
    inner class SortingSongs {

        @Test
        fun `sort by title ascending`() {
            val sorted = populatedSongService.getSongsSorted(SortField.TITLE, true)
            assertEquals(listOf("Title1", "Title2", "Title3"), sorted.map { it.title })
        }

        @Test
        fun `sort by title descending`() {
            val sorted = populatedSongService.getSongsSorted(SortField.TITLE, false)
            assertEquals(listOf("Title3", "Title2", "Title1"), sorted.map { it.title })
        }

        @Test
        fun `sort by duration ascending`() {
            val sorted = populatedSongService.getSongsSorted(SortField.DURATION, true)
            assertEquals(listOf(150, 200, 300), sorted.map { it.durationSeconds })
        }

        @Test
        fun `sort by release year descending`() {
            val sorted = populatedSongService.getSongsSorted(SortField.RELEASE_YEAR, false)
            assertEquals(listOf(2010, 2005, 1999), sorted.map { it.releaseYear })
        }

        @Test
        fun `sort by rating ascending`() {
            val sorted = populatedSongService.getSongsSorted(SortField.RATING, true)
            assertEquals(listOf(3, 4, 5), sorted.map { it.rating })
        }
    }

    @Nested
    inner class Formatting {

        @Test
        fun `duration is shown as minutes and seconds`() {
            assertEquals("3:20", song1.durationFormatted())
        }

        @Test
        fun `a missing rating is shown as unrated`() {
            assertEquals("Unrated", Song(0, "No rating").ratingFormatted())
        }

        @Test
        fun `play cost is shown in cents`() {
            assertEquals("250 cents", Song(0, "Paid", playCostCents = 250).costFormatted())
        }
    }
}
