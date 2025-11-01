package com.example.soal2.ui.model

data class Artist(
    val id: String,
    val name: String,
    val genre: String,
    val imageUrl: String,
    val albums: List<Album>
)