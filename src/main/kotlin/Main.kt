import model.Song
import model.SortField
import service.SongService
import utils.confirm
import utils.readDuration
import utils.readInt
import utils.readNextInt
import utils.readRating
import utils.readString
import utils.readStringOrKeep
import utils.readYear

val songService = SongService()

fun main() {
    runMenu()
}

fun mainMenu(): Int {
    print(
        """
            |-_-_ Kotlify App -_-_ |
            |
            | 1. Songs             |
            | 0. Exit              |
        """.trimIndent()
    )
    return readNextInt("\nEnter Option: ")
}

fun runMenu() {
    while (true) {
        when (mainMenu()) {
            1 -> runSongMenu()
            0 -> {
                println("Thank you for using Kotlify. Goodbye!")
                return
            }
            else -> println("Invalid option")
        }
    }
}

fun songMenu(): Int {
    print(
        """
            |                       |
            |_-_- SONGS _-_-        |
            |1. Add song            |
            |2. Edit song           |
            |3. Delete song         |
            |4. View song details   |
            |5. List all songs      |
            |6. Sort songs          |
            |0. Back                |
        """.trimIndent()
    )
    return readNextInt("\nEnter Option: ")
}

fun runSongMenu() {
    while (true) {
        when (songMenu()) {
            1 -> addSong()
            2 -> editSong()
            3 -> deleteSong()
            4 -> viewSong()
            5 -> printTable(songService.getSongs())
            6 -> sortSongs()
            0 -> return
            else -> println("Invalid option")
        }
    }
}

fun addSong() {
    println("-_-_ Add Song -_-_")
    val song = Song(
        title = readString("Title"),
        artist = readString("Artist"),
        album = readString("Album"),
        genre = readString("Genre"),
        durationSeconds = readDuration(),
        releaseYear = readYear(),
        rating = readRating() ?: 0
    )
    songService.addSong(song)
    println("Added: ${song.title} by ${song.artist} (ID: ${song.id}).")
}

fun editSong() {
    val song = pickSong("edit") ?: return
    println("-_-_ Editing '${song.title}' (press Enter to keep a value) _-_-")
    val updated = Song(
        title = readStringOrKeep("Title", song.title),
        artist = readStringOrKeep("Artist", song.artist),
        album = readStringOrKeep("Album", song.album),
        genre = readStringOrKeep("Genre", song.genre),
        durationSeconds = readDuration(song.durationSeconds),
        releaseYear = readYear(song.releaseYear),
        rating = readRating(song.rating) ?: song.rating
    )
    if (songService.updateSong(song.id, updated)) {
        println("Song updated")
    } else {
        println("Error: update failed")
    }
}

fun deleteSong() {
    val song = pickSong("delete") ?: return
    if (confirm("Delete '${song.title}' by ${song.artist}?")) {
        songService.deleteSong(song.id)
        println("Song deleted")
    } else {
        println("Cancelled")
    }
}

fun viewSong() {
    val song = pickSong("view") ?: return
    println(
        """
            |-_-_ Song Details -_-_
            |
            | ID:       ${song.id}
            | Title:    ${song.title}
            | Artist:   ${song.artist}
            | Album:    ${song.album}
            | Genre:    ${song.genre}
            | Length:   ${song.durationFormatted()}
            | Released: ${song.releaseYear}
            | Rating:   ${song.ratingFormatted()}
        """.trimMargin()
    )
}

fun sortSongs() {
    println(
        """
            |_-_- Sort by _-_- |
            | 1. Title         |
            | 2. Artist        |
            | 3. Album         |
            | 4. Genre         |
            | 5. Release Year  |
            | 6. Rating        |
            | 7. Duration      |
            | 0. Back          |
        """.trimIndent()
    )
    val choice = readNextInt("Enter Option: ")
    if (choice == 0) return
    val field = SortField.entries.getOrNull(choice - 1)
    if (field == null) {
        println("Invalid option")
        return
    }
    val ascending = readInt("1 = Ascending, 2 = Descending", 1..2) == 1
    printTable(songService.getSongsSorted(field, ascending))
}

fun pickSong(action: String): Song? {
    val songs = songService.getSongs()
    if (songs.isEmpty()) {
        println("No songs yet. Add one first")
        return null
    }
    printTable(songs)
    val id = readNextInt("Enter the ID of the song to $action: ")
    val song = songService.findSongById(id)
    if (song == null) {
        println("Error: no song with ID $id")
    }
    return song
}

fun printTable(songs: List<Song>) {
    if (songs.isEmpty()) {
        println("No songs to display")
        return
    }
    println(
        "%-4s %-24s %-18s %-18s %-10s %-6s %-5s %s".format(
            "ID", "Title", "Artist", "Album", "Genre", "Length", "Year", "Rating"
        )
    )
    println("-".repeat(100))
    songs.forEach {
        println(
            "%-4d %-24s %-18s %-18s %-10s %-6s %-5d %s".format(
                it.id,
                it.title.take(23),
                it.artist.take(17),
                it.album.take(17),
                it.genre.take(9),
                it.durationFormatted(),
                it.releaseYear,
                it.ratingFormatted()
            )
        )
    }
}
