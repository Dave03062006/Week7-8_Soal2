// AlbumDetailScreen.kt
package com.example.soal2.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.soal2.ui.model.Album
import com.example.soal2.ui.model.Track
import com.example.soal2.ui.viewmodel.ArtistViewModel
import com.example.soal2.ui.viewmodel.UiState

@Composable
fun AlbumDetailScreen(
    album: Album,
    viewModel: ArtistViewModel = viewModel()
) {
    val tracksState by viewModel.tracksState.collectAsState()

    LaunchedEffect(album.id) {
        viewModel.loadTracks(album.id)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1C))
    ) {
        when (tracksState) {
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen()
            is UiState.Success<*> -> {
                val tracks = (tracksState as UiState.Success<List<Track>>).data

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    item {
                        // Album Title
                        Text(
                            text = album.title,
                            color = Color(0xFFD4AF37),
                            fontSize = 20.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    item {
                        // Album Image
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(350.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C))
                        ) {
                            AsyncImage(
                                model = album.coverUrl,
                                contentDescription = album.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))

                        // Album Info
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = album.title,
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "${album.year} • ${album.genre}",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )

                                album.description?.let {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = it,
                                        color = Color.LightGray,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Tracks",
                            color = Color(0xFFD4AF37),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    itemsIndexed(tracks) { index, track ->
                        TrackItem(
                            trackNumber = index + 1,
                            track = track
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrackItem(trackNumber: Int, track: Track) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trackNumber.toString(),
                    color = Color(0xFFD4AF37),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(30.dp)
                )

                Text(
                    text = track.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            track.duration?.let { duration ->
                val durationInSeconds = duration.toIntOrNull() ?: 0
                val minutes = durationInSeconds / 60000
                val seconds = (durationInSeconds % 60000) / 1000
                Text(
                    text = String.format("%d:%02d", minutes, seconds),
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}
