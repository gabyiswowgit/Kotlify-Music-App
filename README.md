# Kotlify

![Gradle build](https://github.com/gabyiswowgit/Kotlify-Music-App/actions/workflows/gradle.yml/badge.svg)

Kotlify is a console music library and playlist manager written in Kotlin. It keeps a personal collection of songs, lets you build playlists, and shows what artists earn from their songs.

## Songs

- Add a song
- Edit a song
- Delete a song
- View song details
- List all songs
- Sort by title, artist, album, genre, release year, rating or duration
- Store title, artist, album, genre, length, release year, rating and play cost in cents
- JUnit tests for adding, editing, deleting, viewing and sorting

## Playlists

- Create, edit, delete and view playlists
- Add a song to a playlist
- Remove a song from a playlist
- Stop the same song being added twice
- Keep track positions in order and renumber them after a removal
- Show the track count and total duration
- Many-to-many relationship between songs and playlists
- JUnit tests for playlist CRUD, the relationship, duplicates, positions and cascading deletes

## Artists

- List artists with their song count and total earnings
- View an artist's earnings with a per-song breakdown
- View a playlist's earnings split by artist
- JUnit tests for artist totals, song earnings and playlist earnings

## Earnings model

A song earns its play cost (in cents) each time it is added to a playlist.

- Song earnings = play cost x number of playlists containing the song
- Artist earnings = sum of their songs' earnings
- Playlist earnings = sum of the play costs of its songs

## Persistence

- Save songs, playlists and playlist songs to `kotlify.json`
- Load the library automatically on startup
- Save and load from the main menu (options 4 and 5)
- JUnit tests for saving, loading, a missing file and a corrupted file

## JUnit tests

83 JUnit 5 tests cover the main functionality and edge cases, including duplicates, unknown ids, empty playlists, cascading deletes and invalid saved data. The coverage gate fails the build if `model` or `service` drops below 80% line coverage.

## Gradle lab build tasks

- Fat jar with all dependencies included
- ktlint for code style
- JaCoCo coverage report and an 80% line coverage gate on `model` and `service`
- Dokka documentation generated from the KDoc comments
- `qualityCheck` task that runs ktlint, the tests and the coverage gate
- `projectInfo` task that prints the project name, version, group and Java version

## GitHub workflow

- GitHub Actions runs on every push to `main` and every pull request
- Runs `qualityCheck`, builds the fat jar, generates the Dokka site and prints `projectInfo`
- Uploads the JUnit report, coverage report, jar and documentation as artifacts

## Project structure

```
src/main/kotlin/
  Main.kt              menus and console flow
  model/               Song, Playlist, PlaylistSong, SortField
  service/             SongService, PlaylistService, ArtistService
  persistence/         LibraryData, JsonSerializer
  utils/               console input helpers
src/test/kotlin/
  persistence/         PersistenceTest
  service/             SongServiceTest, PlaylistServiceTest, ArtistServiceTest
```

## Data

The library is saved to `kotlify.json` in the working directory whenever you leave a menu, and again when you exit. It is loaded automatically on the next run. Delete the file to start with an empty library.
