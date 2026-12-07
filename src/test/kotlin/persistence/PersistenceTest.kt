package persistence

import model.Playlist
import model.PlaylistSong
import model.Song
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import service.PlaylistService
import service.SongService
import java.nio.file.Path

class PersistenceTest {
    @TempDir
    lateinit var tempDir: Path

    private lateinit var file: java.io.File
    private lateinit var serializer: JsonSerializer

    @BeforeEach
    fun setUp() {
        file = tempDir.resolve("library.json").toFile()
        serializer = JsonSerializer(file)
    }

    @Nested
    inner class SaveAndLoad {
        @Test
        fun `a missing file loads as null`() {
            assertNull(serializer.load())
        }

        @Test
        fun `saving and loading keeps the songs`() {
            val songs =
                listOf(
                    Song(0, "One More Time", "Daft Punk", "Discovery", "Electronic", 320, 2001, 5, 25),
                    Song(1, "Windowlicker", "Aphex Twin", "Windowlicker", "Electronic", 366, 1999, 4, 15),
                )

            serializer.save(LibraryData(songs = songs, nextSongId = 2))
            val loaded = serializer.load()

            assertEquals(songs, loaded?.songs)
            assertEquals(2, loaded?.nextSongId)
        }

        @Test
        fun `saving and loading keeps playlists and their songs`() {
            val data =
                LibraryData(
                    playlists = listOf(Playlist(0, "Chill", "Relaxing tracks")),
                    playlistSongs = listOf(PlaylistSong(0, 10, 1), PlaylistSong(0, 11, 2)),
                    nextPlaylistId = 1,
                )

            serializer.save(data)
            val loaded = serializer.load()

            assertEquals(data, loaded)
        }

        @Test
        fun `saving again replaces the previous contents`() {
            serializer.save(LibraryData(songs = listOf(Song(0, "First"))))
            serializer.save(LibraryData(songs = listOf(Song(0, "Second"))))

            assertEquals(listOf("Second"), serializer.load()?.songs?.map { it.title })
        }

        @Test
        fun `invalid json is rejected`() {
            file.writeText("{ this is not json")

            assertThrows(Exception::class.java) {
                serializer.load()
            }
        }
    }

    @Nested
    inner class Services {
        @Test
        fun `loaded songs keep their ids and the next id continues`() {
            val service = SongService()
            service.replaceAll(listOf(Song(4, "A"), Song(9, "B")), 10)

            service.addSong(Song(0, "C"))

            assertEquals(3, service.numberOfSongs())
            assertEquals("C", service.findSongById(10)?.title)
        }

        @Test
        fun `loaded playlists keep their songs and the next id continues`() {
            val service = PlaylistService()
            service.replaceAll(
                listOf(Playlist(3, "Chill", "Relax")),
                listOf(PlaylistSong(3, 7, 1), PlaylistSong(3, 8, 2)),
                4,
            )

            service.addPlaylist(Playlist(0, "Gym", "Workout"))

            assertEquals(listOf(7, 8), service.getPlaylistSongIds(3))
            assertEquals("Gym", service.findPlaylistById(4)?.name)
        }
    }
}
