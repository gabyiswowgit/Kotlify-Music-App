import model.Playlist
import model.Song
import model.SortField
import persistence.JsonSerializer
import persistence.LibraryData
import service.ArtistService
import service.PlaylistService
import service.SongService
import utils.confirm
import utils.readCostCents
import utils.readDuration
import utils.readInt
import utils.readNextInt
import utils.readRating
import utils.readString
import utils.readStringOrKeep
import utils.readYear
import java.io.File

val songService = SongService()
val playlistService = PlaylistService()
val artistService = ArtistService(songService, playlistService)
val serializer = JsonSerializer(File("kotlify.json"))

fun main() {
    if (!loadLibrary()) {
        return
    }
    runMenu()
    saveLibrary()
}

fun loadLibrary(): Boolean {
    val data =
        try {
            serializer.load()
        } catch (e: Exception) {
            println("Could not read ${serializer.file.name}: ${e.message}")
            return confirm("Continue with an empty library? It will be overwritten when you exit.")
        }
    if (data == null) {
        return true
    }
    applyLibrary(data)
    return true
}

fun loadLibraryFromMenu() {
    if (!serializer.file.exists()) {
        println("No saved library found at ${serializer.file.name}")
        return
    }
    if (!confirm("Replace the current library with the saved one?")) {
        println("Cancelled")
        return
    }
    val data =
        try {
            serializer.load()
        } catch (e: Exception) {
            println("Could not read ${serializer.file.name}: ${e.message}")
            return
        }
    if (data == null) {
        println("No saved library found at ${serializer.file.name}")
        return
    }
    applyLibrary(data)
}

fun applyLibrary(data: LibraryData) {
    songService.replaceAll(data.songs, data.nextSongId)
    playlistService.replaceAll(data.playlists, data.playlistSongs, data.nextPlaylistId)
    println("Loaded ${data.songs.size} songs and ${data.playlists.size} playlists from ${serializer.file.name}")
}

fun saveLibrary(quiet: Boolean = false) {
    val data =
        LibraryData(
            songs = songService.getSongs(),
            playlists = playlistService.getPlaylists(),
            playlistSongs = playlistService.getAllPlaylistSongs(),
            nextSongId = songService.nextId(),
            nextPlaylistId = playlistService.nextId(),
        )
    try {
        serializer.save(data)
        if (!quiet) {
            println("Library saved to ${serializer.file.name}")
        }
    } catch (e: Exception) {
        println("Could not save the library: ${e.message}")
    }
}

fun mainMenu(): Int {
    print(
        """
        |-_-_ Kotlify App -_-_ |
        |
        | 1. Songs             |
        | 2. Playlists         |
        | 3. Artists           |
        | 4. Save library      |
        | 5. Load library      |
        | 0. Exit              |
        """.trimIndent(),
    )
    return readNextInt("\nEnter Option: ")
}

fun runMenu() {
    while (true) {
        when (mainMenu()) {
            1 -> {
                runSongMenu()
                saveLibrary(quiet = true)
            }

            2 -> {
                runPlaylistMenu()
                saveLibrary(quiet = true)
            }

            3 -> {
                runArtistMenu()
                saveLibrary(quiet = true)
            }

            4 -> {
                saveLibrary()
            }

            5 -> {
                loadLibraryFromMenu()
            }

            0 -> {
                println("Thank you for using Kotlify. Goodbye!")
                return
            }

            else -> {
                println("Invalid option")
            }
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
        """.trimIndent(),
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
    val song =
        Song(
            title = readString("Title"),
            artist = readString("Artist"),
            album = readString("Album"),
            genre = readString("Genre"),
            durationSeconds = readDuration(),
            releaseYear = readYear(),
            rating = readRating() ?: 0,
            playCostCents = readCostCents(),
        )
    songService.addSong(song)
    println("Added: ${song.title} by ${song.artist} (ID: ${song.id}).")
}

fun editSong() {
    val song = pickSong("edit") ?: return
    println("-_-_ Editing '${song.title}' (press Enter to keep a value) _-_-")
    val updated =
        Song(
            title = readStringOrKeep("Title", song.title),
            artist = readStringOrKeep("Artist", song.artist),
            album = readStringOrKeep("Album", song.album),
            genre = readStringOrKeep("Genre", song.genre),
            durationSeconds = readDuration(song.durationSeconds),
            releaseYear = readYear(song.releaseYear),
            rating = readRating(song.rating) ?: song.rating,
            playCostCents = readCostCents(song.playCostCents),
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
        playlistService.removeSongFromAllPlaylists(song.id)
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
            | Cost:     ${song.costFormatted()}
        """.trimMargin(),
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
        """.trimIndent(),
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
        "%-4s %-24s %-18s %-18s %-10s %-6s %-5s %-7s %s".format(
            "ID",
            "Title",
            "Artist",
            "Album",
            "Genre",
            "Length",
            "Year",
            "Cost(c)",
            "Rating",
        ),
    )
    println("-".repeat(108))
    songs.forEach {
        println(
            "%-4d %-24s %-18s %-18s %-10s %-6s %-5d %-7d %s".format(
                it.id,
                it.title.take(23),
                it.artist.take(17),
                it.album.take(17),
                it.genre.take(9),
                it.durationFormatted(),
                it.releaseYear,
                it.playCostCents,
                it.ratingFormatted(),
            ),
        )
    }
}

fun playlistMenu(): Int {
    print(
        """
        |                        |
        |_-_- PLAYLISTS _-_-      |
        |1. Add playlist         |
        |2. Edit playlist        |
        |3. Delete playlist      |
        |4. View playlist        |
        |5. List all playlists   |
        |6. Add song to playlist |
        |7. Remove song          |
        |0. Back                 |
        """.trimIndent(),
    )
    return readNextInt("\nEnter Option: ")
}

fun runPlaylistMenu() {
    while (true) {
        when (playlistMenu()) {
            1 -> addPlaylist()
            2 -> editPlaylist()
            3 -> deletePlaylist()
            4 -> viewPlaylist()
            5 -> printPlaylistTable(playlistService.getPlaylists())
            6 -> addSongToPlaylist()
            7 -> removeSongFromPlaylist()
            0 -> return
            else -> println("Invalid option")
        }
    }
}

fun addPlaylist() {
    println("-_-_ Add Playlist -_-_")
    val playlist =
        Playlist(
            name = readString("Name"),
            description = readString("Description"),
        )
    playlistService.addPlaylist(playlist)
    println("Added: ${playlist.name} (ID: ${playlist.id}).")
}

fun editPlaylist() {
    val playlist = pickPlaylist("edit") ?: return
    println("-_-_ Editing '${playlist.name}' (press Enter to keep a value) _-_-")
    val updated =
        Playlist(
            name = readStringOrKeep("Name", playlist.name),
            description = readStringOrKeep("Description", playlist.description),
        )
    if (playlistService.updatePlaylist(playlist.id, updated)) {
        println("Playlist updated")
    } else {
        println("Error: update failed")
    }
}

fun deletePlaylist() {
    val playlist = pickPlaylist("delete") ?: return
    if (confirm("Delete '${playlist.name}'?")) {
        playlistService.deletePlaylist(playlist.id)
        println("Playlist deleted")
    } else {
        println("Cancelled")
    }
}

fun viewPlaylist() {
    val playlist = pickPlaylist("view") ?: return
    val songs = songsInPlaylist(playlist.id)
    println(
        """
            |-_-_ Playlist Details -_-_
            |
            | ID:          ${playlist.id}
            | Name:        ${playlist.name}
            | Description: ${playlist.description}
            | Tracks:      ${songs.size}
            | Total time:  ${formatTotalDuration(songs.sumOf { it.durationSeconds })}
        """.trimMargin(),
    )
    printTable(songs)
}

fun addSongToPlaylist() {
    val playlist = pickPlaylist("add a song to") ?: return
    val song = pickSong("add to '${playlist.name}'") ?: return
    if (playlistService.addSongToPlaylist(playlist.id, song)) {
        println("Added '${song.title}' to '${playlist.name}'")
    } else {
        println("Error: '${song.title}' is already in '${playlist.name}'")
    }
}

fun removeSongFromPlaylist() {
    val playlist = pickPlaylist("remove a song from") ?: return
    val songs = songsInPlaylist(playlist.id)
    if (songs.isEmpty()) {
        println("'${playlist.name}' has no songs")
        return
    }
    printTable(songs)
    val id = readNextInt("Enter the ID of the song to remove: ")
    if (playlistService.removeSongFromPlaylist(playlist.id, id)) {
        println("Song removed from '${playlist.name}'")
    } else {
        println("Error: no song with ID $id in '${playlist.name}'")
    }
}

fun pickPlaylist(action: String): Playlist? {
    val playlists = playlistService.getPlaylists()
    if (playlists.isEmpty()) {
        println("No playlists yet. Add one first")
        return null
    }
    printPlaylistTable(playlists)
    val id = readNextInt("Enter the ID of the playlist to $action: ")
    val playlist = playlistService.findPlaylistById(id)
    if (playlist == null) {
        println("Error: no playlist with ID $id")
    }
    return playlist
}

fun songsInPlaylist(playlistId: Int): List<Song> =
    playlistService.getPlaylistSongIds(playlistId).mapNotNull {
        songService.findSongById(it)
    }

fun printPlaylistTable(playlists: List<Playlist>) {
    if (playlists.isEmpty()) {
        println("No playlists to display")
        return
    }
    println("%-4s %-22s %-30s %-7s %s".format("ID", "Name", "Description", "Tracks", "Time"))
    println("-".repeat(78))
    playlists.forEach {
        val songs = songsInPlaylist(it.id)
        println(
            "%-4d %-22s %-30s %-7d %s".format(
                it.id,
                it.name.take(21),
                it.description.take(29),
                songs.size,
                formatTotalDuration(songs.sumOf { song -> song.durationSeconds }),
            ),
        )
    }
}

fun formatTotalDuration(seconds: Int): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, secs)
    } else {
        "%d:%02d".format(minutes, secs)
    }
}

fun artistMenu(): Int {
    print(
        """
        |                        |
        |_-_- ARTISTS _-_-        |
        |1. List artists          |
        |2. View artist earnings  |
        |3. View playlist earnings|
        |0. Back                  |
        """.trimIndent(),
    )
    return readNextInt("\nEnter Option: ")
}

fun runArtistMenu() {
    while (true) {
        when (artistMenu()) {
            1 -> listArtists()
            2 -> viewArtistEarnings()
            3 -> viewPlaylistEarnings()
            0 -> return
            else -> println("Invalid option")
        }
    }
}

fun listArtists() {
    val artists = artistService.getArtistNames()
    if (artists.isEmpty()) {
        println("No artists yet. Add a song first")
        return
    }
    println("%-24s %-6s %s".format("Artist", "Songs", "Earnings"))
    println("-".repeat(56))
    var total = 0
    artists.forEach { artist ->
        val songs = artistService.songsByArtist(artist)
        val earnings = artistService.totalEarningsForArtist(artist)
        total += earnings
        println("%-24s %-6d %s".format(artist.take(23), songs.size, formatEarnings(earnings)))
    }
    println("-".repeat(56))
    println("%-24s %-6s %s".format("Total", "", formatEarnings(total)))
}

fun viewArtistEarnings() {
    val artist = pickArtist("view earnings for") ?: return
    val songs = artistService.songsByArtist(artist)
    println(
        """
            |-_-_ Artist Earnings -_-_
            |
            | Artist: $artist
            | Songs:  ${songs.size}
            | Total:  ${formatEarnings(artistService.totalEarningsForArtist(artist))}
        """.trimMargin(),
    )
    println("%-4s %-24s %-8s %-12s %s".format("ID", "Title", "Cost(c)", "Playlists", "Earned(c)"))
    println("-".repeat(72))
    songs.forEach { song ->
        println(
            "%-4d %-24s %-8d %-12d %d".format(
                song.id,
                song.title.take(23),
                song.playCostCents,
                artistService.playlistCountForSong(song.id),
                artistService.earningsForSong(song.id),
            ),
        )
    }
}

fun viewPlaylistEarnings() {
    val playlist = pickPlaylist("view earnings for") ?: return
    val songs = songsInPlaylist(playlist.id)
    println(
        """
            |-_-_ Playlist Earnings -_-_
            |
            | Playlist: ${playlist.name}
            | Tracks:   ${songs.size}
            | Total:    ${formatEarnings(artistService.earningsForPlaylist(playlist.id))}
        """.trimMargin(),
    )
    if (songs.isEmpty()) return
    val counts = artistService.songCountByArtistForPlaylist(playlist.id)
    val earnings = artistService.earningsByArtistForPlaylist(playlist.id)
    println("%-24s %-6s %s".format("Artist", "Songs", "Earnings"))
    println("-".repeat(50))
    earnings.forEach { (artist, cents) ->
        println("%-24s %-6d %s".format(artist.take(23), counts[artist] ?: 0, formatEarnings(cents)))
    }
}

fun pickArtist(action: String): String? {
    val artists = artistService.getArtistNames()
    if (artists.isEmpty()) {
        println("No artists yet. Add a song first")
        return null
    }
    artists.forEachIndexed { index, artist ->
        println("%d. %s".format(index + 1, artist))
    }
    val choice = readInt("Enter the number of the artist to $action", 1..artists.size)
    return artists[choice - 1]
}

fun formatEarnings(cents: Int): String = "%,d cents".format(cents)
