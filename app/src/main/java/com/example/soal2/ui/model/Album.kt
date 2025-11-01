package com.example.soal2.ui.model

data class Album(
    val id: String,
    val title: String,
    val year: Int,
    val genre: String,
    val coverUrl: String,
    val description: String,
    val tracks: List<Track>
)
