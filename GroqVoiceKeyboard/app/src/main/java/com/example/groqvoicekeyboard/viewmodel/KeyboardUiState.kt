package com.example.groqvoicekeyboard.viewmodel

sealed class KeyboardUiState{
    object Idle : KeyboardUiState()
    object Recording : KeyboardUiState()
    object Processing : KeyboardUiState()
    data class Error (val message: String) : KeyboardUiState()
}