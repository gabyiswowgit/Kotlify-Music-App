package model

/**
 * A song in the library.
 */
data class Song(
    var id: Int = 0,
    var title: String = "",
    var artist: String = "",
    var album: String = "",
    var genre: String = "",
    var durationSeconds: Int = 0,
    var releaseYear: Int = 0,
    var rating: Int = 0,
    var playCostCents: Int = 0,
) {
    fun durationFormatted(): String = "%d:%02d".format(durationSeconds / 60, durationSeconds % 60)

    fun ratingFormatted(): String = if (rating == 0) "Unrated" else "$rating/5"

    fun costFormatted(): String = "$playCostCents cents"
}
