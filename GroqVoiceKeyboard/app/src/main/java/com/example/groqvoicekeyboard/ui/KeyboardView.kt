package com.example.groqvoicekeyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.groqvoicekeyboard.viewmodel.KeyboardUiState
import com.example.groqvoicekeyboard.viewmodel.KeyboardViewModel


@Composable
fun KeyboardView(viewModel: KeyboardViewModel) {
    // Observe the UI state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp) // A standard height for a keyboard
            .background(Color(0xFF212121)),
        contentAlignment = Alignment.Center
    ) {
        val icon: ImageVector
        val tint: Color

        // Determine the icon and color based on the current state
        when (uiState) {
            is KeyboardUiState.Idle -> {
                icon = Icons.Default.Mic
                tint = Color.White
            }
            is KeyboardUiState.Recording -> {
                icon = Icons.Default.Mic
                tint = Color.Red
            }
            is KeyboardUiState.Processing -> {
                // Show a loading indicator instead of an icon
                CircularProgressIndicator(modifier = Modifier.size(80.dp), color = Color.Yellow)
                return@Box // Exit the Box scope early
            }
            is KeyboardUiState.Error -> {
                icon = Icons.Default.Warning
                tint = Color.Red
            }
        }

        // The main microphone button
        Icon(
            imageVector = icon,
            contentDescription = "Record",
            tint = tint,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color.DarkGray)
                // This is the core gesture detection logic
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            viewModel.onPress() // Called when the press gesture starts
                            tryAwaitRelease() // Wait until the finger is lifted
                            viewModel.onRelease() // Called when the press gesture ends
                        }
                    )
                }
                .padding(16.dp)
        )
    }
}