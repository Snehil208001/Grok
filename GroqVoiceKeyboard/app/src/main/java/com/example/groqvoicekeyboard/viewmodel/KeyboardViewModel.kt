package com.example.groqvoicekeyboard.viewmodel

import android.view.inputmethod.InputConnection
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.groqvoicekeyboard.audio.AudioRecorder
import com.example.groqvoicekeyboard.data.repository.TranscriptionRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KeyboardViewModel(
    private val audioRecorder: AudioRecorder,
    private val repository: TranscriptionRepository
) : ViewModel() {

    // Private mutable state that can be changed within the ViewModel
    private val _uiState = MutableStateFlow<KeyboardUiState>(KeyboardUiState.Idle)
    // Public immutable state that the UI can observe
    val uiState: StateFlow<KeyboardUiState> = _uiState.asStateFlow()

    // A reference to the text field the user is typing in
    private var inputConnection: InputConnection? = null

    /**
     * Sets the InputConnection, which is the communication channel to the text field.
     */
    fun setInputConnection(ic: InputConnection?) {
        inputConnection = ic
    }

    /**
     * Called when the user presses the microphone button.
     */
    fun onPress() {
        _uiState.value = KeyboardUiState.Recording
        audioRecorder.start()
    }

    /**
     * Called when the user releases the microphone button.
     */
    fun onRelease() {
        // Stop the recording and get the saved audio file
        val audioFile = audioRecorder.stop()
        if (audioFile != null) {
            // Switch to the processing state
            _uiState.value = KeyboardUiState.Processing
            // Launch a background coroutine to handle the network request
            viewModelScope.launch {
                repository.transcribe(audioFile)
                    .onSuccess { transcribedText ->
                        // On success, commit the text and reset to Idle
                        inputConnection?.commitText(transcribedText, 1)
                        _uiState.value = KeyboardUiState.Idle
                    }
                    .onFailure { error ->
                        // On failure, show an error state
                        _uiState.value = KeyboardUiState.Error(error.message ?: "Unknown error")
                    }
            }
        } else {
            // If there was no file, just go back to Idle
            _uiState.value = KeyboardUiState.Idle
        }
    }
}