package com.example.soal2.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.soal2.data.repository.ArtistRepository
import com.example.soal2.ui.model.Album
import com.example.soal2.ui.model.Artist
import com.example.soal2.ui.model.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed class UiState<out T> {
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    object Loading : UiState<Nothing>()
}

class ArtistViewModel(
    private val repository: ArtistRepository
) : ViewModel() {

    private val _artistsState = MutableStateFlow<UiState<List<Artist>>>(UiState.Loading)
    val artistsState: StateFlow<UiState<List<Artist>>> = _artistsState.asStateFlow()

    private val _artistDetailState = MutableStateFlow<UiState<Artist>>(UiState.Loading)
    val artistDetailState: StateFlow<UiState<Artist>> = _artistDetailState.asStateFlow()

    private val _albumDetailState = MutableStateFlow<UiState<Album>>(UiState.Loading)
    val albumDetailState: StateFlow<UiState<Album>> = _albumDetailState.asStateFlow()

    private val _tracksState = MutableStateFlow<UiState<List<Track>>>(UiState.Loading)
    val tracksState: StateFlow<UiState<List<Track>>> = _tracksState.asStateFlow()

    fun loadArtistDetail(artistId: String) {
        viewModelScope.launch {
            Log.d("ArtistViewModel", "Starting to load artist with ID: $artistId")
            _artistDetailState.value = UiState.Loading
            try {
                val artist = repository.getArtistById(artistId)
                Log.d("ArtistViewModel", "Successfully loaded artist: ${artist.name}")
                _artistDetailState.value = UiState.Success(artist)
            } catch (e: IOException) {
                Log.e("ArtistViewModel", "Network error: ${e.message}", e)
                _artistDetailState.value = UiState.Error("Tidak ada koneksi internet")
            } catch (e: Exception) {
                Log.e("ArtistViewModel", "Error loading artist: ${e.message}", e)
                _artistDetailState.value = UiState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun loadArtists() {
        viewModelScope.launch {
            _artistsState.value = UiState.Loading
            try {
                val artists = repository.getArtists()
                _artistsState.value = UiState.Success(artists)
            } catch (e: IOException) {
                _artistsState.value = UiState.Error("Tidak ada koneksi internet")
            } catch (e: Exception) {
                _artistsState.value = UiState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun loadAlbumDetail(albumId: String) {
        viewModelScope.launch {
            _albumDetailState.value = UiState.Loading
            try {
                val album = repository.getAlbumById(albumId)
                _albumDetailState.value = UiState.Success(album)
            } catch (e: IOException) {
                _albumDetailState.value = UiState.Error("Tidak ada koneksi internet")
            } catch (e: Exception) {
                _albumDetailState.value = UiState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun loadTracks(albumId: String) {
        viewModelScope.launch {
            _tracksState.value = UiState.Loading
            try {
                val tracks = repository.getTracksByAlbumId(albumId)
                _tracksState.value = UiState.Success(tracks)
            } catch (e: IOException) {
                _tracksState.value = UiState.Error("Tidak ada koneksi internet")
            } catch (e: Exception) {
                _tracksState.value = UiState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun retry() {
        loadArtists()
    }
}
