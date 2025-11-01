package com.example.soal2.network

import com.example.soal2.data.dto.ResponseAlbumList
import com.example.soal2.data.dto.ResponseArtist
import com.example.soal2.data.dto.ResponseDetailAlbum
import com.example.soal2.data.dto.ResponseTrack
import retrofit2.http.GET
import retrofit2.http.Query

interface ArtistApiService {
    @GET("search.php")
    suspend fun searchArtist(@Query("s") artistName: String): ResponseArtist

    @GET("searchalbum.php")
    suspend fun getAlbumsByArtist(@Query("s") artistName: String): ResponseAlbumList

    @GET("album.php")
    suspend fun getAlbumById(@Query("m") albumId: String): ResponseDetailAlbum

    @GET("track.php")
    suspend fun getTracksByAlbumId(@Query("m") albumId: String): ResponseTrack
}
