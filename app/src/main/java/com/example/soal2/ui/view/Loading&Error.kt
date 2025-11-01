// LoadingScreen.kt and ErrorScreen.kt
package com.example.soal2.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Loading...",
            color = Color(0xFFD4AF37),
            fontSize = 20.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        CircularProgressIndicator(
            color = Color(0xFFD4AF37)
        )
    }
}

@Composable
fun ErrorScreen(onRetryClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error",
            color = Color(0xFFD4AF37),
            fontSize = 20.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Error: Tidak ada koneksi internet",
            color = Color(0xFFE74C3C),
            fontSize = 14.sp
        )
    }
}

