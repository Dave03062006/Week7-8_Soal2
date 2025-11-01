package com.example.soal2.data.repository

import android.util.Log
import com.example.soal2.data.container.ArtistContainer
import com.example.soal2.ui.model.Album
import com.example.soal2.ui.model.Artist
import com.example.soal2.ui.model.Track

class ArtistRepository {
    private val apiService = ArtistContainer.artistApiService

    suspend fun getArtists(): List<Artist> {
        Log.d("ArtistRepository", "getArtists: Starting")
        val response = apiService.searchArtist("John Mayer")
        Log.d("ArtistRepository", "getArtists: Got response with ${response.artists?.size ?: 0} artists")

        val artistDto = response.artists?.firstOrNull()
            ?: throw Exception("Artist not found - response.artists is null or empty")

        Log.d("ArtistRepository", "getArtists: Found artist ${artistDto.strArtist}")
        val albums = getAlbumsByArtist("John Mayer")
        Log.d("ArtistRepository", "getArtists: Got ${albums.size} albums")

        return listOf(
            Artist(
                id = artistDto.idArtist,
                name = artistDto.strArtist,
                genre = artistDto.strGenre,
                imageUrl = artistDto.strArtistThumb,
                albums = albums
            )
        )
    }

    suspend fun getArtistById(artistId: String): Artist {
        Log.d("ArtistRepository", "getArtistById: Starting with ID $artistId")
        val response = apiService.searchArtist("John Mayer")
        Log.d("ArtistRepository", "getArtistById: Got response with ${response.artists?.size ?: 0} artists")

        val artistDto = response.artists?.firstOrNull()
            ?: throw Exception("Artist not found - response.artists is null or empty")

        Log.d("ArtistRepository", "getArtistById: Found artist ${artistDto.strArtist}")
        val albums = getAlbumsByArtist("John Mayer")
        Log.d("ArtistRepository", "getArtistById: Got ${albums.size} albums")

        return Artist(
            id = artistDto.idArtist,
            name = artistDto.strArtist,
            genre = artistDto.strGenre,
            imageUrl = artistDto.strArtistThumb,
            albums = albums
        )
    }

    suspend fun getAlbumsByArtist(artistName: String): List<Album> {
        Log.d("ArtistRepository", "getAlbumsByArtist: Starting with name $artistName")
        try {
            val response = apiService.getAlbumsByArtist(artistName)

            Log.d("ArtistRepository", "getAlbumsByArtist: RAW RESPONSE = $response")
            Log.d("ArtistRepository", "getAlbumsByArtist: Album list size = ${response.album?.size ?: 0}")

            response.album?.forEachIndexed { index, albumDto ->
                Log.d("ArtistRepository", "Album[$index]: ${albumDto.strAlbum} (${albumDto.intYearReleased}) - ID: ${albumDto.idAlbum}")
                Log.d("ArtistRepository", "Album[$index] Thumb: ${albumDto.strAlbumThumb}")
            }

            if (response.album == null) {
                Log.e("ArtistRepository", "getAlbumsByArtist: Album list is NULL")
                return emptyList()
            }

            val albums = response.album.mapNotNull { albumDto ->
                try {
                    val coverUrl = albumDto.strAlbumThumb
                        ?: albumDto.strAlbumThumbHQ
                        ?: "https://via.placeholder.com/300x300.png?text=${albumDto.strAlbum.replace(" ", "+")}"

                    Log.d("ArtistRepository", "Mapping album: ${albumDto.strAlbum} (${albumDto.intYearReleased})")
                    Log.d("ArtistRepository", "Album cover URL: $coverUrl")

                    Album(
                        id = albumDto.idAlbum,
                        title = albumDto.strAlbum,
                        year = albumDto.intYearReleased?.toIntOrNull() ?: 0,
                        genre = albumDto.strGenre ?: "Unknown",
                        coverUrl = coverUrl,
                        description = albumDto.strDescriptionEN ?: "",
                        tracks = emptyList()
                    )
                } catch (e: Exception) {
                    Log.e("ArtistRepository", "Error mapping album ${albumDto.strAlbum}: ${e.message}")
                    null
                }
            }

            Log.d("ArtistRepository", "getAlbumsByArtist: Successfully mapped ${albums.size} albums")
            albums.forEach { album ->
                Log.d("ArtistRepository", "Mapped Album: ${album.title} - ${album.year} - Cover: ${album.coverUrl}")
            }
            return albums
        } catch (e: Exception) {
            Log.e("ArtistRepository", "getAlbumsByArtist: Exception - ${e.message}", e)
            throw e
        }
    }



    suspend fun getAlbumById(albumId: String): Album {
        Log.d("ArtistRepository", "getAlbumById: Starting with ID $albumId")
        val response = apiService.getAlbumById(albumId)
        val albumDto = response.album?.firstOrNull()
            ?: throw Exception("Album not found")

        val tracks = getTracksByAlbumId(albumId)

        return Album(
            id = albumDto.idAlbum,
            title = albumDto.strAlbum,
            year = albumDto.intYearReleased?.toIntOrNull() ?: 0,
            genre = albumDto.strGenre ?: "",
            coverUrl = albumDto.strAlbumThumb ?: "",
            description = albumDto.strDescriptionEN ?: "",
            tracks = tracks
        )
    }

    suspend fun getTracksByAlbumId(albumId: String): List<Track> {
        Log.d("ArtistRepository", "getTracksByAlbumId: Starting with ID $albumId")
        try {
            val response = apiService.getTracksByAlbumId(albumId)
            Log.d("ArtistRepository", "getTracksByAlbumId: Got ${response.track?.size ?: 0} tracks")

            return response.track?.mapNotNull { trackDto ->
                try {
                    Track(
                        trackNumber = trackDto.intTrackNumber?.toIntOrNull() ?: 0,
                        title = trackDto.strTrack ?: "Unknown",
                        duration = trackDto.intDuration ?: "0"
                    )
                } catch (e: Exception) {
                    Log.e("ArtistRepository", "Error mapping track: ${e.message}")
                    null
                }
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e("ArtistRepository", "getTracksByAlbumId: Exception - ${e.message}", e)
            return emptyList()
        }
    }

}
